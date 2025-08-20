package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField, ChoiceBox, Label}
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.{Alert}
import scalafx.scene.control.Alert.AlertType
import yinger.MainApp
import yinger.model.{Customer, Farmer, Role, User}
import yinger.util.UserDAO

class SignupController:

  @FXML private var usernameField: TextField    = _
  @FXML private var passwordField: PasswordField= _
  @FXML private var roleChoice: ChoiceBox[String]= _
  @FXML private var farmNameField: TextField    = _
  @FXML private var messageLabel: Label         = _

  @FXML def initialize(): Unit =
    // choices: Customer or Farmer
    roleChoice.setItems(ObservableBuffer("Customer", "Farmer"))
    roleChoice.getSelectionModel.selectFirst()
    // show/hide farm name based on role
    roleChoice.getSelectionModel.selectedItemProperty.addListener((_,_,role) =>
      val show = role == "Farmer"
      if farmNameField != null then
        farmNameField.setDisable(!show)
        farmNameField.setVisible(show)
    )

  @FXML def handleSignup(): Unit =
    val u    = Option(usernameField.getText).getOrElse("").trim
    val p    = Option(passwordField.getText).getOrElse("")
    val role = Option(roleChoice.getSelectionModel.getSelectedItem).getOrElse("Customer")
    val farm = Option(farmNameField).map(_.getText).getOrElse("").trim

    if u.isEmpty || p.isEmpty then
      messageLabel.setText("Username and password required.")
      return

    if UserDAO.find(u).nonEmpty then
      messageLabel.setText("Username already taken.")
      return

    val user =
      if role == "Farmer" then new Farmer(u, p, farm)
      else new Customer(u, p)

    // persist in DB
    UserDAO.insert(user)

    // auto-login and route
    MainApp.currentUsername = Some(u)
    MainApp.currentRole     = Some(user.role)
    user.role match
      case Role.Customer => MainApp.showProductOverview()
      case Role.Farmer   => MainApp.showFarmerDashboard()

  @FXML def handleBackToLogin(): Unit =
    MainApp.showLogin()
