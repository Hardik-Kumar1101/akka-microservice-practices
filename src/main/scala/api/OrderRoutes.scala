
package api

import akka.actor.typed.{ActorRef, ActorSystem, Scheduler}
import akka.actor.typed.scaladsl.AskPattern.*
import akka.http.scaladsl.server.Directives.*
import akka.http.scaladsl.server.Route
import akka.http.scaladsl.model.StatusCodes
import akka.util.Timeout
import messages.OrderMessages

import scala.concurrent.{ExecutionContext, Future}
import scala.concurrent.duration.*
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import api.OrderJsonFormats._

class OrderRoutes(
                   orderActor: ActorRef[OrderMessages.Command]
                 )(implicit system: ActorSystem[_]) {

  implicit val timeout: Timeout = 5.seconds

  implicit val scheduler: Scheduler = system.scheduler

  implicit val executionContext: ExecutionContext =
    system.executionContext

  val routes: Route =

    pathPrefix("orders") {

      pathEndOrSingleSlash {

        post {
          entity(as[CreateOrderRequest]) { request =>

            val response: Future[OrderMessages.Response] =
              orderActor.ask { replyTo =>
                OrderMessages.CreateOrder(
                  request.customerId,
                  request.productName,
                  request.quantity,
                  request.amount,
                  replyTo
                )
              }

            onSuccess(response) {

              case OrderMessages.OrderCreated(order) =>

                complete(
                  StatusCodes.Created -> order
                )

              case OrderMessages.OrderFailed(error) =>

                complete(
                  StatusCodes.BadRequest ->
                    ErrorResponse(error.message)
                )
            }
          }
        }
      }
    }
}
