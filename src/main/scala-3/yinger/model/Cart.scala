package yinger.model

case class CartItem(product: Product, quantity: Int)

class Cart {
  private var items: List[CartItem] = Nil

  def add(product: Product, qty: Int): Unit = {
    val existing = items.find(_.product.id == product.id)
    items = existing match
      case Some(ci) => items.map(i => if i.product.id == product.id then i.copy(quantity = i.quantity + qty) else i)
      case None     => items :+ CartItem(product, qty)
  }

  def remove(productId: String): Unit =
    items = items.filterNot(_.product.id == productId)

  def update(productId: String, qty: Int): Unit =
    items = items.map(i => if i.product.id == productId then i.copy(quantity = qty) else i)

  def total: Double = items.map(i => i.product.price * i.quantity).sum

  def all: List[CartItem] = items
  //update cart items to point at the latest Product instances
  def syncWith(latestProducts: Iterable[Product]): Unit =
    items = items.flatMap { ci =>
      latestProducts.find(_.id == ci.product.id).map(updated => ci.copy(product = updated))
    }
}
