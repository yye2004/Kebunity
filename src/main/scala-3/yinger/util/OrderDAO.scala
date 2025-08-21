package yinger.util

import scalikejdbc._
import java.time.Instant
import java.sql.Timestamp
import yinger.model.{CartItem, OrderSummary}

/** A single line in an order (joined with product name). */
case class OrderLine(productName: String, quantity: Int, price: Double) {
  def lineTotal: Double = price * quantity
}

object OrderDAO extends Database:

  /** Save order + items. Returns new order id. */
  def createOrder(
                   customerUsername: String,
                   items: List[CartItem],
                   total: Double,
                   paymentMethod: Option[String],
                   shippingMethod: Option[String]
                 ): Long =
    DB.localTx { implicit s =>
      val nowTs: Timestamp = Timestamp.from(Instant.now())

      val id: Long =
        sql"""
          INSERT INTO orders
            (customer_username, created_at, total_amount, payment_method, shipping_method)
          VALUES
            (${customerUsername}, ${nowTs}, ${total}, ${paymentMethod}, ${shippingMethod})
        """.updateAndReturnGeneratedKey.apply()

      items.foreach { ci =>
        sql"""
          INSERT INTO order_items (order_id, product_id, quantity, price_each)
          VALUES (${id}, ${ci.product.id}, ${ci.quantity}, ${ci.product.price})
        """.update.apply()
      }
      id
    }

  /** Summarized orders for a customer (for Order History list). */
  def summariesForUser(username: String): Seq[OrderSummary] =
    DB.readOnly { implicit s =>
      sql"""
        SELECT
          o.id,
          o.customer_username,
          o.created_at,
          o.total_amount,
          o.payment_method,
          o.shipping_method,
          CAST(COALESCE(SUM(oi.quantity), 0) AS INT) AS item_count
        FROM orders o
        LEFT JOIN order_items oi ON oi.order_id = o.id
        WHERE o.customer_username = ${username}
        GROUP BY
          o.id, o.customer_username, o.created_at, o.total_amount, o.payment_method, o.shipping_method
        ORDER BY o.created_at DESC
      """.map { rs =>
        val created = rs.timestampOpt("created_at").map(_.toInstant).getOrElse(Instant.EPOCH)
        OrderSummary(
          id               = rs.long("id"),
          customerUsername = rs.string("customer_username"),
          total            = rs.double("total_amount"),
          itemCount        = rs.int("item_count"),
          paymentMethod    = rs.stringOpt("payment_method"),
          shippingMethod   = rs.stringOpt("shipping_method"),
          createdAt        = created
        )
      }.list.apply()
    }

  /** Line items for a single order (for the details view). */
  def linesForOrder(orderId: Long): Seq[OrderLine] =
    DB.readOnly { implicit s =>
      sql"""
        SELECT
          p.name      AS product_name,
          oi.quantity AS quantity,
          oi.price_each AS price_each
        FROM order_items oi
        JOIN products p ON p.id = oi.product_id
        WHERE oi.order_id = ${orderId}
      """.map { rs =>
        OrderLine(
          productName = rs.string("product_name"),
          quantity    = rs.int("quantity"),
          price       = rs.double("price_each")
        )
      }.list.apply()
    }
end OrderDAO
