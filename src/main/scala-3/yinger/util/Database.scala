package yinger.util

import scala.collection.mutable
import yinger.model._


object DataStore {
  val users:    mutable.Buffer[User]    = mutable.Buffer.empty
  val products: mutable.Buffer[Product] = mutable.Buffer.empty
  val orders:   mutable.Buffer[(Customer, List[CartItem], Double)] = mutable.Buffer.empty

  def addUser(u: User): Unit = users += u
  def findUser(username: String): Option[User] = users.find(_.username == username)

  def addProduct(p: Product): Unit = products += p
  def updateProduct(updated: Product): Unit = {
    val idx = products.indexWhere(_.id == updated.id)
    if (idx >= 0) products.update(idx, updated)
  }
  def removeProduct(id: String): Unit = products.indexWhere(_.id == id) match
    case -1 => ()
    case i  => products.remove(i)
}
