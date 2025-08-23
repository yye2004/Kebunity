package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.control.MenuItem
import yinger.MainApp

class RootLayoutController:

  @FXML private var muteItem: MenuItem        = _
  @FXML private var loginLogoutItem: MenuItem = _

  // ------- init -------
  @FXML def initialize(): Unit =
    updateMuteText()
    refreshAccountMenu()

  // Called by MainApp / LoginController after login/logout
  def refreshAccountMenu(): Unit =
    if loginLogoutItem != null then
      loginLogoutItem.setText(if MainApp.currentUsername.isDefined then "Logout" else "Login")

  private def requireLogin(): Boolean =
    if MainApp.currentUsername.isEmpty then
      MainApp.showLogin()
      false
    else true

  private def updateMuteText(): Unit =
    if muteItem != null then
      muteItem.setText(if MainApp.isMuted then "Unmute" else "Mute")

  // ------- File -------
  @FXML def handleExit(a: ActionEvent): Unit =
    System.exit(0)

  // ------- View (gated) -------
  @FXML def handleShop(a: ActionEvent): Unit =
    if !requireLogin() then return
    MainApp.showProductOverview()

  @FXML def handleViewCart(a: ActionEvent): Unit =
    if !requireLogin() then return
    MainApp.showCart()

  @FXML def handleViewOrders(a: ActionEvent): Unit =
    if !requireLogin() then return
    MainApp.showOrderHistory()

  @FXML def handleViewProfile(a: ActionEvent): Unit =
    if !requireLogin() then return
    MainApp.showProfile()

  // ------- Sounds -------
  @FXML def handleToggleMute(): Unit =
    MainApp.toggleMute()
    updateMuteText()

  // ------- Account (single toggle) -------
  @FXML def handleAccountToggle(): Unit =
    if MainApp.currentUsername.isDefined then
      // Logout → go to login
      MainApp.currentUsername = None
      MainApp.currentRole     = None
      MainApp.showLogin()
    else
      // Login
      MainApp.showLogin()

    // flip label
    refreshAccountMenu()

  // ------- Help -------
  @FXML def handleAbout(): Unit =
    MainApp.showAbout()
