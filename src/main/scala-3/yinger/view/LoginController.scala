package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField, Label}
import scalafx.scene.control.{Alert}
import scalafx.scene.control.Alert.AlertType
import yinger.MainApp
import yinger.model.{Role}
import yinger.util.UserDAO

class LoginController:

  @FXML private var usernameField: TextField     = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var messageLabel: Label          = _

  @FXML def handleLogin(): Unit =
    val u = Option(usernameField.getText).getOrElse("").trim
    val p = Option(passwordField.getText).getOrElse("")

    if u.isEmpty || p.isEmpty then
      messageLabel.setText("Please enter username and password.")
      return

    UserDAO.find(u) match
      case Some(user) if user.passwordHash == p =>
        // remember who is logged in (used by CartController → OrderDAO)
        MainApp.currentUsername = Some(u)
        MainApp.currentRole     = Some(user.role)
        MainApp.refreshAccountMenu()
        new Alert(Alert.AlertType.Information) {
          title = "Successfully Login."
          headerText = "Welcome Back."
          contentText = "You have been successfully login."
        }.showAndWait()

        user.role match
          case Role.Customer => MainApp.showProductOverview()
          case Role.Farmer   => MainApp.showFarmerDashboard()
        user.goHome()
      case _ =>
        messageLabel.setText("Invalid username or password.")

  @FXML def handleGoSignup(): Unit =
    MainApp.showSignup()
