package yinger.model
import _root_.yinger.MainApp

// customer user type
final class Customer(u: String, p: String)
  extends User(u, p, Role.Customer) {

  // go home -> product page
  override def goHome(): Unit = MainApp.showProductOverview()
}
