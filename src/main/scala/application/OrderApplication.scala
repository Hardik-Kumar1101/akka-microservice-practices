
package application

import akka.actor.typed.*
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.server.Route
import config.DatabaseConfig
import repository.OrderRepository
import domain.OrderService
import actors.OrderActor
import api.OrderRoutes

import scala.concurrent.ExecutionContextExecutor
import scala.util.{Failure, Success}

object OrderApplication {

  sealed trait StartupMessage

  case object DatabaseInitialized extends StartupMessage

  case class DatabaseInitializationFailed(
                                           exception: Throwable
                                         ) extends StartupMessage

  case class HttpServerStarted(
                                binding: Http.ServerBinding
                              ) extends StartupMessage

  case class HttpServerFailed(
                               exception: Throwable
                             ) extends StartupMessage

  def main(args: Array[String]): Unit = {

    val rootBehavior = Behaviors.setup[StartupMessage] { context =>

      implicit val ec: ExecutionContextExecutor = context.executionContext

      val db = DatabaseConfig.db

      val repository = new OrderRepository(db)

      val orderService = new OrderService(repository)

      // Create the main actor system's order actor as a child.
      val orderActor =
        context.spawn(
          Behaviors.supervise(OrderActor(orderService))
            .onFailure[Exception](
              SupervisorStrategy.restart
            ),
          "order-actor"
        )

      // Create HTTP routes using the same actor system.
      val orderRoutes =
        new OrderRoutes(orderActor)(using context.system)

      // Initialize database asynchronously.
      context.pipeToSelf(repository.initializeSchema()) {
        case Success(_) =>
          DatabaseInitialized

        case Failure(exception) =>
          DatabaseInitializationFailed(exception)
      }

      Behaviors.receiveMessage {

        case DatabaseInitialized =>

          context.log.info(
            "Database schema initialized successfully"
          )

          Http()(using context.system.classicSystem)
            .newServerAt("localhost", 8080)
            .bind(
              Route.toFunction(orderRoutes.routes)(
                using context.system.classicSystem
              )
            )
            .onComplete {
              case Success(binding) =>
                context.self ! HttpServerStarted(binding)

              case Failure(exception) =>
                context.self ! HttpServerFailed(exception)
            }

          Behaviors.same

        case HttpServerStarted(binding) =>

          context.log.info(
            "Order service started at {}",
            binding.localAddress
          )

          Behaviors.same

        case HttpServerFailed(exception) =>

          context.log.error(
            "HTTP server startup failed",
            exception
          )

          Behaviors.stopped

        case DatabaseInitializationFailed(exception) =>

          context.log.error(
            "Database initialization failed",
            exception
          )

          Behaviors.stopped
      }
    }

    ActorSystem[StartupMessage](
      rootBehavior,
      "OrderSystem"
    )
  }
}
