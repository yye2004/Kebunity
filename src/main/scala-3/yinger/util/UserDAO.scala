package yinger.util

import scalikejdbc.*
import yinger.model.{User, Farmer, Customer, Role}

object UserDAO extends Database:

  private def rowToUser(rs: WrappedResultSet): User =
    rs.string("role") match
      case "Farmer"   => new Farmer(rs.string("username"), rs.string("password_hash"), rs.stringOpt("farm_name").getOrElse(""))
      case "Customer" => new Customer(rs.string("username"), rs.string("password_hash"))
      case other      => throw new IllegalArgumentException(s"Unknown role: $other")

  def find(username: String): Option[User] =
    DB readOnly { implicit s =>
      sql"SELECT * FROM users WHERE username = ${username}"
        .map(rowToUser).single.apply()
    }

  def insert(u: User): Int =
    val (roleStr, farmNameOpt) = u.role match
      case Role.Farmer   => ("Farmer", Some(u.asInstanceOf[Farmer].farmName))
      case Role.Customer => ("Customer", None)
    DB localTx { implicit s =>
      sql"""
        INSERT INTO users(username, password_hash, role, farm_name)
        VALUES (${u.username}, ${u.passwordHash}, ${roleStr}, ${farmNameOpt})
      """.update.apply()
    }

  def all(): List[User] =
    DB readOnly { implicit s =>
      sql"SELECT * FROM users".map(rowToUser).list.apply()
    }
