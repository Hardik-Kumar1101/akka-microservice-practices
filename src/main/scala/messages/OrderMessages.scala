
package messages

import akka.actor.typed.ActorRef
import domain.{Order, OrderError}

object OrderMessages {

  sealed trait Command

  // API request
  case class CreateOrder(
                          customerId: String,
                          productName: String,
                          quantity: Int,
                          amount: Double,
                          replyTo: ActorRef[Response]
                        ) extends Command

  // Inventory response
  case class StockChecked(
                           orderId: String,
                           customerId: String,
                           productName: String,
                           quantity: Int,
                           amount: Double,
                           available: Boolean,
                           replyTo: ActorRef[Response]
                         ) extends Command

  // Payment response
  case class PaymentCompleted(
                               orderId: String,
                               customerId: String,
                               productName: String,
                               quantity: Int,
                               amount: Double,
                               successful: Boolean,
                               replyTo: ActorRef[Response]
                             ) extends Command

  // Shipping response
  case class ShipmentPrepared(
                               orderId: String,
                               customerId: String,
                               productName: String,
                               quantity: Int,
                               amount: Double,
                               trackingId: String,
                               replyTo: ActorRef[Response]
                             ) extends Command

  // Internal persistence response
  case class PersistenceCompleted(
                                   result: Either[OrderError, Order],
                                   replyTo: ActorRef[Response]
                                 ) extends Command

  sealed trait Response

  case class OrderCreated(order: Order) extends Response

  case class OrderFailed(error: OrderError) extends Response
}
