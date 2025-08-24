package yinger.util

import scalikejdbc.*
import yinger.model.{Product, Farmer}

object ProductDAO extends Database:
  // turn db row into product
  // lookup farmer from userdao
  private def rowToProduct(rs: WrappedResultSet): Product =
    val farmerU = rs.string("farmer_username")
    val farmer  = UserDAO.find(farmerU).collect { case f: Farmer => f }
      .getOrElse(new Farmer(farmerU, "", rs.stringOpt("farm_name").getOrElse(""))) // fallback
    Product(
      id          = rs.string("id"),
      name        = rs.string("name"),
      description = rs.stringOpt("description").getOrElse(""),
      price       = rs.double("price"),
      stock       = rs.int("stock"),
      farmer      = farmer
    )
  // get all products
  def all(): List[Product] =
    DB readOnly { implicit s =>
      sql"SELECT p.* FROM products p".map(rowToProduct).list.apply()
    }

  // insert or update product
  // if product exist (match id) update, else insert new
  def upsert(p: Product): Int =
    DB localTx { implicit s =>
      val updated = sql"""
        UPDATE products SET
          name = ${p.name}, description = ${p.description},
          price = ${p.price}, stock = ${p.stock},
          farmer_username = ${p.farmer.username}
        WHERE id = ${p.id}
      """.update.apply()
      if updated == 0 then
        sql"""
          INSERT INTO products(id, name, description, price, stock, farmer_username)
          VALUES (${p.id}, ${p.name}, ${p.description}, ${p.price}, ${p.stock}, ${p.farmer.username})
        """.update.apply()
      else updated
    }

  // delete product by id
  def delete(id: String): Int =
    DB localTx { implicit s =>
      sql"DELETE FROM products WHERE id = ${id}".update.apply()
    }

  // change stock for product (after buy or farmer edit)
  def updateStock(id: String, newStock: Int): Int =
    DB localTx { implicit s =>
      sql"UPDATE products SET stock = ${newStock} WHERE id = ${id}".update.apply()
    }
