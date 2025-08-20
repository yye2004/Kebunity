package yinger.view

import javafx.fxml.FXML
import yinger.MainApp
import yinger.model.Role

class WelcomeController:

  @FXML
  def handleCustomer(): Unit =
    MainApp.currentRole = Some(Role.Customer)
    MainApp.showProductOverview()

  @FXML
  def handleFarmer(): Unit =
    MainApp.currentRole = Some(Role.Farmer)
    MainApp.showProductOverview()

  @FXML
  def handleLogin(): Unit =
    MainApp.showLogin()

  @FXML
  def handleSignup(): Unit =
    MainApp.showSignup()