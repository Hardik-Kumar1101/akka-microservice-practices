
package api

import akka.actor.typed.{ActorRef, ActorSystem, Scheduler}
import akka.actor.typed.scaladsl.AskPattern._
import akka.util.Timeout

import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import akka.http.scaladsl.model.StatusCodes
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._

import messages.OrderMessages
import domain.{Order, OrderError, ValidationError, PersistenceError}

import scala.concurrent.duration._

class OrderRoutes(
                   orderActor: ActorRef[OrderMessages.Command]
                 )(implicit system: ActorSystem[_])
  extends OrderJsonFormats {

  implicit val timeout: Timeout = 3.seconds
  implicit val scheduler: Scheduler = system.scheduler

  val routes: Route =
    pathPrefix("orders") {
      pathEndOrSingleSlash {
        post {
          entity(as[CreateOrderRequest]) { request =>

            val response =
              orderActor.ask[Either[OrderError, Order]](
                replyTo =>
                  OrderMessages.CreateOrder(
                    request.customerId,
                    request.amount,
                    replyTo
                  )
              )

            onSuccess(response) {

              case Right(order) => complete(StatusCodes.Created, order)

              case Left(error: ValidationError) => complete(StatusCodes.BadRequest, error.message)

              case Left(error: PersistenceError) =>
                complete(
                  StatusCodes.InternalServerError,
                  error.message
                )
            }
          }
        }
      }
    }
}
