package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, MenuButton, MenuItem}
import scalafx.scene.control.{Alert}
import scalafx.scene.control.Alert.AlertType
import yinger.MainApp
import yinger.model.Role

class NavBarController:

  @FXML private var homeBtn: Button         = _
  @FXML private var shopBtn: Button         = _
  @FXML private var dashboardBtn: Button    = _
  @FXML private var cartBtn: Button         = _
  @FXML private var ordersBtn: Button       = _
  @FXML private var profileMenu: MenuButton = _
  @FXML private var loginItem: MenuItem     = _
  @FXML private var logoutItem: MenuItem    = _

  @FXML def initialize(): Unit =
    // collapse gaps when hiding (Nodes only)
    List(homeBtn, shopBtn, dashboardBtn, cartBtn, ordersBtn).foreach { b =>
      if b != null then b.managedProperty().bind(b.visibleProperty())
    }
    refresh()

  /** Refresh visibility/text based on current user/role. */
  def refresh(): Unit =
    val isLoggedIn = MainApp.currentUsername.nonEmpty
    val roleOpt    = MainApp.currentRole

    if profileMenu != null then profileMenu.setText(MainApp.currentUsername.getOrElse("Guest"))

    // Toggle login/logout for MenuItems (no managedProperty on MenuItem)
    if loginItem  != null then loginItem.setVisible(!isLoggedIn)
    if logoutItem != null then logoutItem.setVisible(isLoggedIn)

    // Defaults for guests
    def showForGuest(): Unit =
      if shopBtn != null      then shopBtn.setVisible(true)
      if cartBtn != null      then cartBtn.setVisible(false)
      if dashboardBtn != null then dashboardBtn.setVisible(false)
      if ordersBtn != null    then ordersBtn.setVisible(false)

    roleOpt match
      case Some(Role.Customer) =>
        if shopBtn != null      then shopBtn.setVisible(true)
        if cartBtn != null      then cartBtn.setVisible(true)
        if dashboardBtn != null then dashboardBtn.setVisible(false)
        if ordersBtn != null    then ordersBtn.setVisible(true)

      case Some(Role.Farmer) =>
        if shopBtn != null      then shopBtn.setVisible(false)  // set true if farmers can also shop
        if cartBtn != null      then cartBtn.setVisible(false)
        if dashboardBtn != null then dashboardBtn.setVisible(true)
        if ordersBtn != null    then ordersBtn.setVisible(true)

      case None => showForGuest()

  // Handlers (just call MainApp helpers)
  @FXML def handleHome(): Unit       = MainApp.showWelcome()
  @FXML def handleShop(): Unit       = MainApp.showProductOverview()
  @FXML def handleDashboard(): Unit  = MainApp.showFarmerDashboard()
  @FXML def handleCart(): Unit       = MainApp.showCart()
  @FXML def handleOrders(): Unit =
    new Alert(AlertType.Information){
      title = "Orders"
      headerText = "Order History"
      contentText = "Order history screen not implemented yet."
    }.showAndWait()

  @FXML def handleProfile(): Unit    = MainApp.showProfile()
  @FXML def handleLogin(): Unit      = MainApp.showLogin()
  @FXML def handleLogout(): Unit =
    MainApp.currentUsername = None
    MainApp.currentRole     = None
    refresh()
    MainApp.showWelcome()
