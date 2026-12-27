
package actors

import akka.actor.typed.{ActorRef, Behavior}
import akka.actor.typed.scaladsl.Behaviors

import messages.OrderMessages

object ShippingActor {

  sealed trait Command

  case class PrepareShipment(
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

      case PrepareShipment(
        orderId,
        customerId,
        productName,
        quantity,
        amount,
        replyTo,
        apiReplyTo
      ) =>

        println(
          s"[ShippingActor] Preparing shipment for $orderId"
        )

        val trackingId = s"TRACK-$orderId"

        replyTo ! OrderMessages.ShipmentPrepared(
          orderId,
          customerId,
          productName,
          quantity,
          amount,
          trackingId,
          apiReplyTo
        )

        Behaviors.same
    }
}
