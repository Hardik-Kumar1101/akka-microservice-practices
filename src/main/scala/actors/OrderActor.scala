
package actors

import akka.actor.typed.{ActorRef, Behavior}
import akka.actor.typed.scaladsl.Behaviors

import domain.{
  Order,
  OrderError,
  OrderService,
  PersistenceError
}

import messages.OrderMessages._

import scala.util.{Success, Failure}

object OrderActor {

  private case class CreateCompleted(
                                      result: Either[OrderError, Order],
                                      replyTo: ActorRef[Either[OrderError, Order]]
                                    ) extends Command

  private case class CreateFailed(
                                   exception: Throwable,
                                   replyTo: ActorRef[Either[OrderError, Order]]
                                 ) extends Command

  def apply(
             orderService: OrderService
           ): Behavior[Command] = {

    Behaviors.setup { context =>

      Behaviors.receiveMessage {

        case CreateOrder(customerId, amount, replyTo) =>

          context.pipeToSelf(orderService.createOrder(customerId, amount)) {
            case Success(result) => CreateCompleted(result, replyTo)
            case Failure(exception) => CreateFailed(exception, replyTo)
          }

          Behaviors.same

        case CreateCompleted(result, replyTo) =>

          context.log.info(
            "Order creation completed successfully"
          )

          replyTo ! result

          Behaviors.same

        // 3. Handle failed Future completion
        case CreateFailed(exception, replyTo) =>

          context.log.error(
            "Order creation failed",
            exception
          )

          replyTo ! Left(
            PersistenceError(
              "Failed to save order: " + exception.getMessage
            )
          )

          Behaviors.same

        // 4. Handle other commands
        case other =>

          context.log.warn(
            "Unhandled command: {}",
            other
          )

          Behaviors.unhandled
      }
    }
  }
}
