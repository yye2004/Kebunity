package yinger.util

import scala.util.Try

object Validation {
  // --- existing API (unchanged) ---
  def nonEmpty(s: String): Boolean = s != null && s.trim.nonEmpty
  def priceOK(p: Double): Boolean  = p > 0
  def stockOK(q: Int): Boolean     = q >= 0

  // --- additive helpers (safe, no breaking changes) ---

  // Safe parsing (no exceptions)
  def parseInt(s: String): Option[Int] =
    Option(s).map(_.trim).filter(_.nonEmpty).flatMap(t => Try(t.toInt).toOption)

  def parseDouble(s: String): Option[Double] =
    Option(s).map(_.trim).filter(_.nonEmpty).flatMap(t => Try(t.toDouble).toOption)

  // Field-level validators that return an error message if invalid
  def requireNonEmpty(field: String, s: String): Option[String] =
    if nonEmpty(s) then None else Some(s"$field is required.")

  def requirePositive(field: String, v: Double): Option[String] =
    if v > 0 then None else Some(s"$field must be > 0.")

  def requireNonNegative(field: String, v: Int): Option[String] =
    if v >= 0 then None else Some(s"$field must be ≥ 0.")

  def requirePositiveMoney(field: String, s: String): Option[String] =
    parseDouble(s) match
      case Some(v) if v > 0 => None
      case Some(_)          => Some(s"$field must be > 0.")
      case None             => Some(s"$field must be a number.")

  def requireNonNegativeInt(field: String, s: String): Option[String] =
    parseInt(s) match
      case Some(v) if v >= 0 => None
      case Some(_)           => Some(s"$field must be a whole number (≥ 0).")
      case None              => Some(s"$field must be a whole number.")

  def maxLength(field: String, s: String, n: Int): Option[String] =
    val len = Option(s).map(_.length).getOrElse(0)
    if len <= n then None else Some(s"$field must be ≤ $n characters (was $len).")

  // Collect all error Options into a flat List[String]
  def collect(results: Option[String]*): List[String] =
    results.flatten.toList

  // Convenience bundle for your product form (optional)
  def validateProductFields(name: String, priceText: String, stockText: String, desc: String = ""): List[String] =
    collect(
      requireNonEmpty("Name", name),
      requirePositiveMoney("Price", priceText),
      requireNonNegativeInt("Stock", stockText),
      maxLength("Description", desc, 200)
    )
}
