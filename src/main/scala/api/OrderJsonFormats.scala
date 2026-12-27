package api

import domain.Order
import spray.json._

case class CreateOrderRequest(
                               customerId: String,
                               amount: Double
                             )

trait OrderJsonFormats extends DefaultJsonProtocol {

  implicit val createOrderRequestFormat: RootJsonFormat[CreateOrderRequest] =
    jsonFormat2(CreateOrderRequest.apply)

  implicit val orderFormat: RootJsonFormat[Order] =
    jsonFormat4(Order.apply)
}