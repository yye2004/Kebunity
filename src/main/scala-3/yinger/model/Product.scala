package yinger.model

import scalafx.beans.property.{StringProperty, ObjectProperty, DoubleProperty, IntegerProperty}

case class Product(
  id: String,
  name: String,
  description: String,
  price: Double,
  stock: Int,
  farmer: Farmer
) {
  // JavaFX/ScalaFX properties for table binding (mirrors your Person.scala style)
  val idProp          = StringProperty(id)
  val nameProp        = StringProperty(name)
  val descProp        = StringProperty(description)
  val priceProp       = DoubleProperty(price)
  val stockProp       = IntegerProperty(stock)
  val farmerNameProp  = StringProperty(farmer.farmName)
}

//companion object as helpers to get call from anywhere as Product.default / Product.formatPrice
object Product {
  def default(f: Farmer): Product =
    Product("NEW-ID", "New Product", "Describe me", 1.0, 0, f)

  def formatPrice(v: Double): String =
    f"RM $v%.2f"
}
