package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField, Label}
import yinger.MainApp
import yinger.model.{Role}
import yinger.util.UserDAO

class LoginController:
  @FXML private var usernameField: TextField     = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var messageLabel: Label          = _

  @FXML def handleLogin(): Unit =
    val u = usernameField.getText
    val p = passwordField.getText

    UserDAO.find(u) match
      case Some(user) if user.passwordHash == p =>
        MainApp.currentRole = Some(user.role)
        user.role match
          case Role.Customer => MainApp.showProductOverview()
          case Role.Farmer   => MainApp.showFarmerDashboard()
      case _ =>
        messageLabel.setText("Invalid username or password")

  @FXML def handleGoSignup(): Unit =
    MainApp.showSignup()
