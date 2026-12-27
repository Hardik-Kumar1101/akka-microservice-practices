
package domain

case class Order(
                  orderId: String,
                  customerId: String,
                  productName: String,
                  quantity: Int,
                  amount: Double,
                  status: String,
                  trackingId: Option[String] = None
                )
