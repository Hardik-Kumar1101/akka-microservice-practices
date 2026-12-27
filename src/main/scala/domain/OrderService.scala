package domain

import repository.OrderRepository

import scala.concurrent.{ExecutionContext, Future}
import scala.util.control.NonFatal

class OrderService(
                    repository: OrderRepository
                  )(implicit ec: ExecutionContext) {

  def createOrder(
                   order: Order
                 ): Future[Either[OrderError, Order]] = {

    val completedOrder = order.copy(
      status = "COMPLETED"
    )

    repository.save(completedOrder)
      .map(savedOrder => Right(savedOrder))
      .recover {
        case NonFatal(exception) =>
          Left(
            PersistenceError(
              s"Failed to save order: ${exception.getMessage}"
            )
          )
      }
  }

  def getOrder(
                orderId: String
              ): Future[Option[Order]] = {

    repository.findById(orderId)
  }

  def getAllOrders(): Future[Seq[Order]] = {
    repository.findAll()
  }
}
