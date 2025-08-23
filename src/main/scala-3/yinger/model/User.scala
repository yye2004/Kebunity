package yinger.model

// role types
sealed trait Role
object Role {
  case object Farmer extends Role
  case object Customer extends Role
}

// base user class
abstract class User(val username: String, val passwordHash: String, val role: Role) {
  // go home screen
  def goHome(): Unit
  // show username + role
  override def toString: String = s"$username ($role)"
}
