
package domain

sealed trait OrderError {
  def message: String
}

case class PersistenceError(message: String) extends OrderError
case class InventoryError(message: String) extends OrderError
case class PaymentError(message: String) extends OrderError
case class ShippingError(message: String) extends OrderError
