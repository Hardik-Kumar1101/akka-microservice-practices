package messages

import akka.actor.typed.ActorRef
import domain.{Order, OrderError}

object OrderMessages {

  trait Command

  case class CreateOrder(
                          customerId: String,
                          amount: Double,
                          replyTo: ActorRef[Either[OrderError, Order]]
                        ) extends Command

  case class GetOrder(
                       orderId: String,
                       replyTo: ActorRef[Either[OrderError, Option[Order]]]
                     ) extends Command

  case class GetAllOrders(
                           replyTo: ActorRef[Either[OrderError, Seq[Order]]]
                         ) extends Command

  case class UpdateOrderStatus(
                                orderId: String,
                                status: String,
                                replyTo: ActorRef[Either[OrderError, Option[Order]]]
                              ) extends Command
}