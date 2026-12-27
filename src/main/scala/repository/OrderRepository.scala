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
    def amount = column[Double]("amount")
    def status = column[String]("status")

    def * : ProvenShape[Order] =
      (orderId, customerId, amount, status) <> (
        (row: (String, String, Double, String)) =>
          Order(
            row._1,
            row._2,
            row._3,
            row._4
          ),
        (order: Order) =>
          Some((
            order.orderId,
            order.customerId,
            order.amount,
            order.status
          ))
      )
  }

  private val orders = TableQuery[Orders]

  def save(order: Order): Future[Order] =
    db.run(orders += order).map(_ => order)

  def findById(orderId: String): Future[Option[Order]] =
    db.run(orders.filter(_.orderId === orderId).result.headOption)

  def findAll(): Future[Seq[Order]] =
    db.run(orders.result)

  def updateStatus(orderId: String, status: String): Future[Int] =
    db.run(
      orders.filter(_.orderId === orderId)
        .map(_.status)
        .update(status)
    )

  def initializeSchema(): Future[Int] =
    db.run(sqlu"""
      CREATE TABLE IF NOT EXISTS orders (
        order_id VARCHAR(36) PRIMARY KEY,
        customer_id VARCHAR(100) NOT NULL,
        amount DOUBLE PRECISION NOT NULL,
        status VARCHAR(30) NOT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
      )
    """)
}