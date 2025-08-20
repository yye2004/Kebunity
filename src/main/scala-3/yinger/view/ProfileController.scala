package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.Label
import yinger.MainApp
import yinger.model.{Farmer, Role}
import yinger.util.UserDAO

class ProfileController:
  @FXML private var usernameLabel: Label = _
  @FXML private var roleLabel: Label     = _
  @FXML private var farmLabel: Label     = _

  @FXML def initialize(): Unit =
    MainApp.currentUsername match
      case Some(u) =>
        usernameLabel.setText(u)
        UserDAO.find(u) match
          case Some(f: Farmer) => roleLabel.setText("Farmer");   farmLabel.setText(Option(f.farmName).getOrElse("-"))
          case Some(_)         => roleLabel.setText("Customer"); farmLabel.setText("-")
          case None            => roleLabel.setText("-");        farmLabel.setText("-")
      case None =>
        usernameLabel.setText("Guest"); roleLabel.setText("-"); farmLabel.setText("-")

  @FXML def handleBack(): Unit =
    MainApp.currentRole match
      case Some(Role.Farmer)   => MainApp.showFarmerDashboard()
      case Some(Role.Customer) => MainApp.showProductOverview()
      case _                   => MainApp.showWelcome()
