package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.control.MenuItem
import yinger.MainApp

class RootLayoutController:

  @FXML private var muteItem: MenuItem        = _
  @FXML private var loginLogoutItem: MenuItem = _

  // init
  @FXML def initialize(): Unit =
    updateMuteText()
    refreshAccountMenu()

  // update login/logout menu text
  def refreshAccountMenu(): Unit =
    if loginLogoutItem != null then
      loginLogoutItem.setText(if MainApp.currentUsername.isDefined then "Logout" else "Login")

  // check login requirement
  private def requireLogin(): Boolean =
    if MainApp.currentUsername.isEmpty then
      MainApp.showLogin()
      false
    else true

  // update mute text
  private def updateMuteText(): Unit =
    if muteItem != null then
      muteItem.setText(if MainApp.isMuted then "Unmute" else "Mute")

  // file
  @FXML def handleExit(a: ActionEvent): Unit =
    System.exit(0)

  // view gated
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

  // sounds
  @FXML def handleToggleMute(): Unit =
    MainApp.toggleMute()
    updateMuteText()

  // account toggle
  @FXML def handleAccountToggle(): Unit =
    if MainApp.currentUsername.isDefined then
      // logout then go to login
      MainApp.currentUsername = None
      MainApp.currentRole     = None
      MainApp.showLogin()
    else
      // login
      MainApp.showLogin()

    // flip label
    refreshAccountMenu()

  // help
  @FXML def handleAbout(): Unit =
    MainApp.showAbout()
