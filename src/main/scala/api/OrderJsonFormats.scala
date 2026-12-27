package api

import spray.json._
import domain.Order

object OrderJsonFormats extends DefaultJsonProtocol {

  implicit val createOrderRequestFormat: RootJsonFormat[CreateOrderRequest] =
    jsonFormat4(CreateOrderRequest.apply)

  implicit val errorResponseFormat: RootJsonFormat[ErrorResponse] =
    jsonFormat1(ErrorResponse.apply)

  implicit val orderFormat: RootJsonFormat[Order] =
    jsonFormat7(Order.apply)
}
