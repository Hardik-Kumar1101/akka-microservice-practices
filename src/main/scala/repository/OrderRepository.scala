
package repository

import domain.Order
import slick.jdbc.PostgresProfile.api.*
import slick.jdbc.JdbcBackend.Database
import slick.lifted.ProvenShape

import scala.concurrent.{ExecutionContext, Future}

class OrderRepository(
                       db: Database
                     )(implicit ec: ExecutionContext) {

  private class Orders(tag: Tag) extends Table[Order](tag, "orders") {

    def orderId = column[String]("order_id", O.PrimaryKey)
    def customerId = column[String]("customer_id")
    def productName = column[String]("product_name")
    def quantity = column[Int]("quantity")
    def amount = column[Double]("amount")
    def status = column[String]("status")
    def trackingId = column[Option[String]]("tracking_id")

    def * : ProvenShape[Order] =
      (
        orderId,
        customerId,
        productName,
        quantity,
        amount,
        status,
        trackingId
      ) <> (
        {
          case (id, customer, product, qty, total, orderStatus, tracking) =>
            Order(
              id,
              customer,
              product,
              qty,
              total,
              orderStatus,
              tracking
            )
        },
        (order: Order) =>
          Some((
            order.orderId,
            order.customerId,
            order.productName,
            order.quantity,
            order.amount,
            order.status,
            order.trackingId
          ))
      )
  }

  private val orders = TableQuery[Orders]

  def save(order: Order): Future[Order] =
    db.run(orders += order).map(_ => order)

  def findById(orderId: String): Future[Option[Order]] =
    db.run(
      orders.filter(_.orderId === orderId).result.headOption
    )

  def findAll(): Future[Seq[Order]] =
    db.run(orders.result)

  def updateStatus(orderId: String, status: String): Future[Int] =
    db.run(
      orders
        .filter(_.orderId === orderId)
        .map(_.status)
        .update(status)
    )

  def initializeSchema(): Future[Int] =
    db.run(
      sqlu"""
        CREATE TABLE IF NOT EXISTS orders (
          order_id VARCHAR(36) PRIMARY KEY,
          customer_id VARCHAR(100) NOT NULL,
          product_name VARCHAR(255) NOT NULL,
          quantity INTEGER NOT NULL,
          amount DOUBLE PRECISION NOT NULL,
          status VARCHAR(30) NOT NULL,
          tracking_id VARCHAR(100),
          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        )
      """
    )
}
