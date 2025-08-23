package yinger.model

// cart item hold product + qty
final case class CartItem[T](product: T, quantity: Int)

object Cart:

  // typeclass to get id + price from any type
  trait PriceOf[T]:
    def id(t: T): String
    def price(t: T): Double

  object PriceOf:
    // default for product
    given productPriceOf: PriceOf[Product] with
      def id(p: Product): String    = p.id
      def price(p: Product): Double = p.price

  // generic cart
  class Cart[T](using P: Cart.PriceOf[T]):
    private var items: List[CartItem[T]] = Nil

    // add product
    def add(product: T, qty: Int): Unit =
      val pid = P.id(product)
      val existing = items.find(ci => P.id(ci.product) == pid)
      items = existing match
        case Some(_) =>
          items.map(i =>
            if P.id(i.product) == pid then i.copy(quantity = i.quantity + qty)
            else i
          )
        case None =>
          items :+ CartItem(product, qty)

    // remove product
    def remove(productId: String): Unit =
      items = items.filterNot(ci => P.id(ci.product) == productId)

    // update qty
    def update(productId: String, qty: Int): Unit =
      items = items.map(i =>
        if P.id(i.product) == productId then i.copy(quantity = qty)
        else i
      )

    // calc total price
    def total: Double =
      items.map(i => P.price(i.product) * i.quantity).sum

    // get all items
    def all: List[CartItem[T]] = items

    // refresh cart with latest product info
    def syncWith(latest: Iterable[T]): Unit =
      items = items.flatMap { ci =>
        latest.find(x => P.id(x) == P.id(ci.product))
          .map(updated => ci.copy(product = updated))
      }
