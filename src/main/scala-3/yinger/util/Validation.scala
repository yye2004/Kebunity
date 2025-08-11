package yinger.util

object Validation {
  def nonEmpty(s: String): Boolean = s != null && s.trim.nonEmpty
  def priceOK(p: Double): Boolean = p > 0
  def stockOK(q: Int): Boolean = q >= 0
}
