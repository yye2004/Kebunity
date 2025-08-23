package yinger.model
import _root_.yinger.MainApp

final class Customer(u: String, p: String)
  extends User(u, p, Role.Customer) {
  override def goHome(): Unit = MainApp.showProductOverview()
}