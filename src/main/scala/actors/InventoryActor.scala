
package actors

import akka.actor.typed.{ActorRef, Behavior}
import akka.actor.typed.scaladsl.Behaviors

import messages.OrderMessages

object InventoryActor {

  sealed trait Command

  case class CheckStock(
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

      case CheckStock(
        orderId,
        customerId,
        productName,
        quantity,
        amount,
        replyTo,
        apiReplyTo
      ) =>

        println(s"[InventoryActor] Checking $productName")

        val available = quantity > 0

        replyTo ! OrderMessages.StockChecked(
          orderId,
          customerId,
          productName,
          quantity,
          amount,
          available,
          apiReplyTo
        )

        Behaviors.same
    }
}
