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
  val priceProp       = ObjectProperty[Double](price)
  val stockProp       = ObjectProperty[Int](stock)
  val farmerNameProp  = StringProperty(farmer.farmName)
}
