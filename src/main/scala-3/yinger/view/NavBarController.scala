// yinger/view/NavBarController.scala
package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, MenuButton, MenuItem}

import scalafx.scene.control.Alert
import yinger.MainApp
import yinger.model.Role

class NavBarController {

  @FXML private var homeBtn: Button = _
  @FXML private var shopBtn: Button = _
  @FXML private var dashboardBtn: Button = _
  @FXML private var cartBtn: Button = _
  @FXML private var ordersBtn: Button = _
  @FXML private var profileMenu: MenuButton = _
  @FXML private var loginItem: MenuItem = _
  @FXML private var logoutItem: MenuItem = _

  @FXML def initialize(): Unit = {
    // For Nodes (Buttons), bind managed <-> visible to collapse space when hidden
    List(homeBtn, shopBtn, dashboardBtn, cartBtn, ordersBtn).foreach { b =>
      if (b != null) b.managedProperty().bind(b.visibleProperty())
    }
    refresh()
  }

  def refresh(): Unit = {
    val isLoggedIn = MainApp.currentUsername.nonEmpty
    val roleOpt    = MainApp.currentRole

    if (profileMenu != null) profileMenu.setText(MainApp.currentUsername.getOrElse("Guest"))

    // MenuItem is NOT a Node: it has visibleProperty() but NO managedProperty().
    if (loginItem  != null) loginItem.setVisible(!isLoggedIn)
    if (logoutItem != null) logoutItem.setVisible(isLoggedIn)

    roleOpt match {
      case Some(Role.Customer) =>
        if (shopBtn != null)      shopBtn.setVisible(true)
        if (cartBtn != null)      cartBtn.setVisible(true)
        if (dashboardBtn != null) dashboardBtn.setVisible(false)
        if (ordersBtn != null)    ordersBtn.setVisible(true)

      case Some(Role.Farmer) =>
        if (shopBtn != null)      shopBtn.setVisible(false)   // set true if farmers can also shop
        if (cartBtn != null)      cartBtn.setVisible(false)
        if (dashboardBtn != null) dashboardBtn.setVisible(true)
        if (ordersBtn != null)    ordersBtn.setVisible(true)

      case None =>
        if (shopBtn != null)      shopBtn.setVisible(true)
        if (cartBtn != null)      cartBtn.setVisible(false)
        if (dashboardBtn != null) dashboardBtn.setVisible(false)
        if (ordersBtn != null)    ordersBtn.setVisible(false)
    }
  }

  @FXML def handleHome(): Unit      = MainApp.showWelcome()
  @FXML def handleShop(): Unit      = MainApp.showProductOverview()
  @FXML def handleDashboard(): Unit = MainApp.showFarmerDashboard()
  @FXML def handleCart(): Unit      = MainApp.showCart()

  // Ensure your FXML uses onAction="#handleOrderHistory" for the Orders button
  @FXML def handleOrderHistory(): Unit = MainApp.showOrderHistory()

  @FXML def handleProfile(): Unit   = MainApp.showProfile()
  @FXML def handleLogin(): Unit     = MainApp.showLogin()
  @FXML def handleLogout(): Unit = {
    MainApp.currentUsername = None
    MainApp.currentRole = None
    refresh()
    new Alert(Alert.AlertType.Information) {
      title = "Successfully Logout"
      headerText = "You have been logged out."
      contentText = "Byebye."
    }.showAndWait()
    MainApp.showWelcome()
  }
}
