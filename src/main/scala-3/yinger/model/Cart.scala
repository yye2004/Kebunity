package yinger.model

// Generic Cart implemented via an internal typeclass, so no extra files are needed.

final case class CartItem[T](product: T, quantity: Int)

object Cart:

  /** Typeclass that tells Cart how to get an id and a price for T. */
  trait PriceOf[T]:
    def id(t: T): String
    def price(t: T): Double

  object PriceOf:
    /** Default instance for Product so existing code works with Cart[Product]. */
    given productPriceOf: PriceOf[Product] with
      def id(p: Product): String    = p.id
      def price(p: Product): Double = p.price

  class Cart[T](using P: Cart.PriceOf[T]):
    private var items: List[CartItem[T]] = Nil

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

    def remove(productId: String): Unit =
      items = items.filterNot(ci => P.id(ci.product) == productId)

    def update(productId: String, qty: Int): Unit =
      items = items.map(i =>
        if P.id(i.product) == productId then i.copy(quantity = qty)
        else i
      )

    def total: Double =
      items.map(i => P.price(i.product) * i.quantity).sum

    def all: List[CartItem[T]] = items

    /** Rebind cart items to the latest instances by id. */
    def syncWith(latest: Iterable[T]): Unit =
      items = items.flatMap { ci =>
        latest.find(x => P.id(x) == P.id(ci.product))
          .map(updated => ci.copy(product = updated))
      }
