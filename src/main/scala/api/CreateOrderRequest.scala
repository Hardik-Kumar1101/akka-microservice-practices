package api

case class CreateOrderRequest(
                               customerId: String,
                               productName: String,
                               quantity: Int,
                               amount: Double
                             )

case class ErrorResponse(
                          message: String
                        )
