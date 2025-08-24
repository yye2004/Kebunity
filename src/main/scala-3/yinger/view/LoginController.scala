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
    // get username and password from input
    val u = Option(usernameField.getText).getOrElse("").trim
    val p = Option(passwordField.getText).getOrElse("")

    // check empty field
    if u.isEmpty || p.isEmpty then
      messageLabel.setText("Please enter username and password.")
      return

    // try find user by username
    UserDAO.find(u) match
      // user exist and password match
      case Some(user) if user.passwordHash == p =>
        // save current login info
        MainApp.currentUsername = Some(u)
        MainApp.currentRole     = Some(user.role)
        MainApp.refreshAccountMenu()

        // show info alert
        new Alert(Alert.AlertType.Information) {
          title = "Successfully Login."
          headerText = "Welcome Back."
          contentText = "You have been successfully login."
        }.showAndWait()

        // go to page based on role
        user.role match
          case Role.Customer => MainApp.showProductOverview()
          case Role.Farmer   => MainApp.showFarmerDashboard()

        // also call user goHome() method
        user.goHome()

      // user not exist or password wrong
      case _ =>
        messageLabel.setText("Invalid username or password.")

  @FXML def handleGoSignup(): Unit =
    // open signup page
    MainApp.showSignup()
