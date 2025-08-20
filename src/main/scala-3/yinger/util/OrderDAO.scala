package yinger.util

import scalikejdbc.*
import java.time.Instant
import yinger.model.{CartItem}

object OrderDAO extends Database:

  /** Save order + items. Returns new order id. */
  def createOrder(customerUsername: String, items: List[CartItem], total: Double,
                  paymentMethod: Option[String], shippingMethod: Option[String]): Long =
    DB localTx { implicit s =>
      val id: Long = sql"""
        INSERT INTO orders (customer_username, created_at, total_amount, payment_method, shipping_method)
        VALUES (${customerUsername}, ${Instant.now()}, ${total}, ${paymentMethod}, ${shippingMethod})
      """.updateAndReturnGeneratedKey.apply()
      items.foreach { ci =>
        sql"""
          INSERT INTO order_items(order_id, product_id, quantity, price_each)
          VALUES (${id}, ${ci.product.id}, ${ci.quantity}, ${ci.product.price})
        """.update.apply()
      }
      id
    }
