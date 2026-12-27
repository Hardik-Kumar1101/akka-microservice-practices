
package actors

import akka.actor.typed.{ActorRef, Behavior}
import akka.actor.typed.scaladsl.Behaviors
import domain.{Order, OrderError, OrderService}
import messages.OrderMessages.*
import akka.actor.typed.SupervisorStrategy

import java.util.UUID
import scala.concurrent.duration.DurationInt

object OrderActor {

  def apply(
             orderService: OrderService
           ): Behavior[Command] =

    Behaviors.setup { context =>
      val restartStrategy = SupervisorStrategy.restart.withLimit(maxNrOfRetries = 3, withinTimeRange = 1.minute)

      val inventoryActor = context.spawn(
        Behaviors.supervise(InventoryActor())
          .onFailure[Exception](SupervisorStrategy.restart),
        "inventory-actor"
      )

      val shippingActor = context.spawn(
        Behaviors.supervise(ShippingActor())
          .onFailure[Exception](SupervisorStrategy.restart),
        "shipping-actor"
      )

      val paymentActor = context.spawn(
        Behaviors.supervise(PaymentActor())
          .onFailure[Exception](restartStrategy),
        "payment-actor"
      )

      context.log.info("Order management actors initialized")

      Behaviors.receiveMessage {

        // 1. Receive API request
        case CreateOrder(
          customerId,
          productName,
          quantity,
          amount,
          replyTo
        ) =>

          val orderId = UUID.randomUUID().toString

          context.log.info(s"New order received: $orderId")

          inventoryActor ! InventoryActor.CheckStock(
            orderId,
            customerId,
            productName,
            quantity,
            amount,
            context.self,
            replyTo
          )

          Behaviors.same


        // 2. Inventory response
        case StockChecked(
          orderId,
          customerId,
          productName,
          quantity,
          amount,
          available,
          replyTo
        ) =>

          if (available) {

            context.log.info(s"Stock verified: $orderId")

            paymentActor ! PaymentActor.ProcessPayment(
              orderId,
              customerId,
              productName,
              quantity,
              amount,
              context.self,
              replyTo
            )

          } else {

            replyTo ! OrderFailed(
              domain.InventoryError("Product quantity unavailable")
            )

          }

          Behaviors.same


        // 3. Payment response
        case PaymentCompleted(
          orderId,
          customerId,
          productName,
          quantity,
          amount,
          successful,
          replyTo
        ) =>

          if (successful) {

            context.log.info(s"Payment completed: $orderId")

            shippingActor ! ShippingActor.PrepareShipment(
              orderId,
              customerId,
              productName,
              quantity,
              amount,
              context.self,
              replyTo
            )

          } else {

            replyTo ! OrderFailed(
              domain.PaymentError("Payment failed")
            )

          }

          Behaviors.same


        // 4. Shipping response
        case ShipmentPrepared(
          orderId,
          customerId,
          productName,
          quantity,
          amount,
          trackingId,
          replyTo
        ) =>

          context.log.info(s"Shipment prepared: $trackingId")

          val order = Order(
            orderId = orderId,
            customerId = customerId,
            productName = productName,
            quantity = quantity,
            amount = amount,
            status = "COMPLETED",
            trackingId = Some(trackingId)
          )

          // 5. Save order through service
          context.pipeToSelf(
            orderService.createOrder(order)
          ) {
            case scala.util.Success(result) =>
              PersistenceCompleted(result, replyTo)

            case scala.util.Failure(exception) =>
              PersistenceCompleted(
                Left(
                  domain.PersistenceError(exception.getMessage)
                ),
                replyTo
              )
          }

          Behaviors.same


        // 6. Persistence response
        case PersistenceCompleted(result, replyTo) =>

          result match {

            case Right(order) =>

              context.log.info(
                s"Order saved successfully: ${order.orderId}"
              )

              replyTo ! OrderCreated(order)

            case Left(error) =>

              context.log.error(
                s"Order persistence failed: ${error.message}"
              )

              replyTo ! OrderFailed(error)
          }

          Behaviors.same
      }
    }
}
