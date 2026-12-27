package domain

case class Order(
                  orderId: String,
                  customerId: String,
                  amount: Double,
                  status: String
                )
