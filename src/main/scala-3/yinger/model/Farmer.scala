package yinger.model
import _root_.yinger.MainApp

// farmer user type
final class Farmer(u: String, p: String, val farmName: String)
  extends User(u, p, Role.Farmer) {

  // go home -> farmer dashboard
  override def goHome(): Unit = MainApp.showFarmerDashboard()
}
