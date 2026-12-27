package domain

import repository.OrderRepository

import java.util.UUID
import scala.concurrent.{ExecutionContext, Future}

class OrderService(repository: OrderRepository
                  )(implicit ec: ExecutionContext) {

  def createOrder(
                   customerId: String,
                   amount: Double
                 ): Future[Either[OrderError, Order]] = {

    if (customerId.trim.isEmpty) {
      Future.successful(
        Left(ValidationError("Customer ID is required"))
      )
    } else if (amount <= 0) {
      Future.successful(
        Left(ValidationError("Amount must be greater than zero"))
      )
    } else {

      val order = Order(
        UUID.randomUUID().toString,
        customerId,
        amount,
        "CREATED"
      )

      repository.save(order).map { savedOrder =>
        Right(savedOrder)
      }
    }
  }
}
