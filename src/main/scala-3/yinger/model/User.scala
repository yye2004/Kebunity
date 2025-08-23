package yinger.model

sealed trait Role
object Role {
  case object Farmer extends Role
  case object Customer extends Role
}

abstract class User(val username: String, val passwordHash: String, val role: Role) {
  def goHome(): Unit
  override def toString: String = s"$username ($role)"
}
