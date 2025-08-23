package yinger.util

import scalikejdbc.*
import scala.util.control.NonFatal

// database setup + schema
trait Database:

  private val derbyDriver = "org.apache.derby.jdbc.EmbeddedDriver"
  private val dbURL       = "jdbc:derby:kebunityDB;create=true;"  // db file in project dir

  // init driver & pool once
  Class.forName(derbyDriver)
  ConnectionPool.singleton(dbURL, "me", "mine")

  // default implicit session
  given AutoSession = AutoSession

  // create tables if not exist
  def setupDB(): Unit =
    using(DB(ConnectionPool.borrow())) { implicit db =>
      implicit val s: DBSession = AutoSession

      // USERS table
      try
        sql"""
          CREATE TABLE users (
            username        VARCHAR(128) PRIMARY KEY,
            password_hash   VARCHAR(256) NOT NULL,
            role            VARCHAR(32)  NOT NULL,   -- 'Customer' | 'Farmer'
            farm_name       VARCHAR(256)
          )
        """.execute.apply()
      catch case NonFatal(_) => ()

      // add extra cols if missing
      try
        sql"ALTER TABLE users ADD COLUMN shipping_address VARCHAR(512)".execute.apply()
      catch case NonFatal(_) => ()
      try
        sql"ALTER TABLE users ADD COLUMN payment_method VARCHAR(128)".execute.apply()
      catch case NonFatal(_) => ()

      // PRODUCTS table
      try
        sql"""
          CREATE TABLE products (
            id              VARCHAR(64)  PRIMARY KEY,
            name            VARCHAR(256) NOT NULL,
            description     VARCHAR(1024),
            price           DOUBLE       NOT NULL,
            stock           INT          NOT NULL,
            farmer_username VARCHAR(128) NOT NULL,
            CONSTRAINT fk_farmer FOREIGN KEY (farmer_username) REFERENCES users(username)
          )
        """.execute.apply()
      catch
        case NonFatal(_) => ()

      // ORDERS table
      try
        sql"""
          CREATE TABLE orders (
            id                INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
            customer_username VARCHAR(128) NOT NULL,
            created_at        TIMESTAMP    NOT NULL,
            total_amount      DOUBLE       NOT NULL,
            payment_method    VARCHAR(64),
            shipping_method   VARCHAR(64),
            CONSTRAINT fk_cust FOREIGN KEY (customer_username) REFERENCES users(username)
          )
        """.execute.apply()
      catch case NonFatal(_) => ()

      // ORDER ITEMS table
      try
        sql"""
          CREATE TABLE order_items (
            order_id     INT NOT NULL,
            product_id   VARCHAR(64) NOT NULL,
            quantity     INT NOT NULL,
            price_each   DOUBLE NOT NULL,
            CONSTRAINT pk_oi PRIMARY KEY (order_id, product_id),
            CONSTRAINT fk_oi_o FOREIGN KEY (order_id) REFERENCES orders(id),
            CONSTRAINT fk_oi_p FOREIGN KEY (product_id) REFERENCES products(id)
          )
        """.execute.apply()
      catch
        case NonFatal(_) => ()

      // REVIEWS
      try
        sql"""
          CREATE TABLE reviews (
            id                INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
            product_id        VARCHAR(64)  NOT NULL,
            customer_username VARCHAR(128) NOT NULL,
            rating            INT          NOT NULL,
            comment           VARCHAR(1024),
            created_at        TIMESTAMP    NOT NULL,
            CONSTRAINT fk_r_p FOREIGN KEY (product_id) REFERENCES products(id),
            CONSTRAINT fk_r_c FOREIGN KEY (customer_username) REFERENCES users(username)
          )
        """.execute.apply()
      catch
        case NonFatal(_) => ()
    }
end Database

// single instance
object Database extends Database
