package yinger.model
import _root_.yinger.MainApp

final class Farmer(u: String, p: String, val farmName: String)
  extends User(u, p, Role.Farmer){
    override def goHome(): Unit = MainApp.showFarmerDashboard()
  }
