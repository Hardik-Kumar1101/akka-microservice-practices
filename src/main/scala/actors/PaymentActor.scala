
package actors

import akka.actor.typed.{ActorRef, Behavior}
import akka.actor.typed.scaladsl.Behaviors

import messages.OrderMessages

object PaymentActor {

  sealed trait Command

  case class ProcessPayment(
                             orderId: String,
                             customerId: String,
                             productName: String,
                             quantity: Int,
                             amount: Double,
                             replyTo: ActorRef[OrderMessages.Command],
                             apiReplyTo: ActorRef[OrderMessages.Response]
                           ) extends Command

  def apply(): Behavior[Command] =

    Behaviors.receiveMessage {

      case ProcessPayment(
        orderId,
        customerId,
        productName,
        quantity,
        amount,
        replyTo,
        apiReplyTo
      ) =>

        println(
          s"[PaymentActor] Processing payment for $orderId"
        )
        throw new RuntimeException("Payment service crashed!")

        val successful = amount > 0

        replyTo ! OrderMessages.PaymentCompleted(
          orderId,
          customerId,
          productName,
          quantity,
          amount,
          successful,
          apiReplyTo
        )

        Behaviors.same
    }
}
