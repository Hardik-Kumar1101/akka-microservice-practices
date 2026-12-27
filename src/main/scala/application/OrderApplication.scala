
package application

import akka.actor.typed._
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.server.Route

import config.DatabaseConfig
import repository.OrderRepository
import domain.OrderService
import actors.OrderActor
import api.OrderRoutes

import scala.concurrent.ExecutionContext
import scala.util.{Success, Failure}

object OrderApplication {

  sealed trait StartupMessage

  case object DatabaseInitialized extends StartupMessage

  case class DatabaseInitializationFailed(
                                           exception: Throwable
                                         ) extends StartupMessage

  def main(args: Array[String]): Unit = {

    val rootBehavior = Behaviors.setup[StartupMessage] { context =>

      implicit val ec: ExecutionContext =
        context.executionContext

      val db = DatabaseConfig.db

      val repository = new OrderRepository(db)

      val orderService = new OrderService(repository)

      val orderActor = context.spawn(
        OrderActor(orderService),
        "order-actor"
      )

      // Initialize database asynchronously
      context.pipeToSelf(repository.initializeSchema()) {
        case Success(_) => DatabaseInitialized
        case Failure(exception) => DatabaseInitializationFailed(exception)
      }

      Behaviors.receiveMessage {

        case DatabaseInitialized =>

          context.log.info(
            "Database schema initialized successfully"
          )

          val orderRoutes =
            new OrderRoutes(orderActor)(using context.system)

          Http()(using context.system.classicSystem)
            .newServerAt("localhost", 8080)
            .bind(
              Route.toFunction(orderRoutes.routes)(
                using context.system.classicSystem
              )
            )
            .onComplete {
              case Success(binding) =>
                println(
                  s"Order service started at ${binding.localAddress}"
                )

              case Failure(exception) =>
                println(
                  s"HTTP server startup failed: ${exception.getMessage}"
                )
            }

          Behaviors.same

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
