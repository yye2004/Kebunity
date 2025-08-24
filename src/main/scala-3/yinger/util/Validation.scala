package yinger.util

import scala.util.Try

object Validation {
  // check string not null and not empty
  def nonEmpty(s: String): Boolean = s != null && s.trim.nonEmpty
  // check price > 0
  def priceOK(p: Double): Boolean  = p > 0
  // check stock >= 0
  def stockOK(q: Int): Boolean     = q >= 0

  // parse string to int safe way
  def parseInt(s: String): Option[Int] =
    Option(s).map(_.trim).filter(_.nonEmpty).flatMap(t => Try(t.toInt).toOption)

  // parse string to double safe way
  def parseDouble(s: String): Option[Double] =
    Option(s).map(_.trim).filter(_.nonEmpty).flatMap(t => Try(t.toDouble).toOption)

  // need field not empty
  def requireNonEmpty(field: String, s: String): Option[String] =
    if nonEmpty(s) then None else Some(s"$field is required.")

  // need value positive
  def requirePositive(field: String, v: Double): Option[String] =
    if v > 0 then None else Some(s"$field must be > 0.")

  // need int >= 0
  def requireNonNegative(field: String, v: Int): Option[String] =
    if v >= 0 then None else Some(s"$field must be ≥ 0.")

  // check money text positive number
  def requirePositiveMoney(field: String, s: String): Option[String] =
    parseDouble(s) match
      case Some(v) if v > 0 => None
      case Some(_)          => Some(s"$field must be > 0.")
      case None             => Some(s"$field must be a number.")

  // check int text non negative
  def requireNonNegativeInt(field: String, s: String): Option[String] =
    parseInt(s) match
      case Some(v) if v >= 0 => None
      case Some(_)           => Some(s"$field must be a whole number (≥ 0).")
      case None              => Some(s"$field must be a whole number.")

  // check length not exceed max
  def maxLength(field: String, s: String, n: Int): Option[String] =
    val len = Option(s).map(_.length).getOrElse(0)
    if len <= n then None else Some(s"$field must be ≤ $n characters (was $len).")

  // gather all error message into list
  def collect(results: Option[String]*): List[String] =
    results.flatten.toList

  // quick validate for product form
  def validateProductFields(name: String, priceText: String, stockText: String, desc: String = ""): List[String] =
    collect(
      requireNonEmpty("Name", name),
      requirePositiveMoney("Price", priceText),
      requireNonNegativeInt("Stock", stockText),
      maxLength("Description", desc, 200)
    )
}
