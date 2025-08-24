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

  @FXML private var usernameField: TextField     = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var roleChoice: ChoiceBox[String]= _
  @FXML private var farmNameField: TextField     = _
  @FXML private var messageLabel: Label          = _

  // init
  @FXML def initialize(): Unit =
    // set choices
    roleChoice.setItems(ObservableBuffer("Customer", "Farmer"))
    roleChoice.getSelectionModel.selectFirst()

    // toggle farm name field
    roleChoice.getSelectionModel.selectedItemProperty.addListener((_,_,role) =>
      val show = role == "Farmer"
      if farmNameField != null then
        farmNameField.setDisable(!show)
        farmNameField.setVisible(show)
    )

  // signup handler
  @FXML def handleSignup(): Unit =
    val u    = Option(usernameField.getText).getOrElse("").trim
    val p    = Option(passwordField.getText).getOrElse("")
    val role = Option(roleChoice.getSelectionModel.getSelectedItem).getOrElse("Customer")
    val farm = Option(farmNameField).map(_.getText).getOrElse("").trim

    // check empty
    if u.isEmpty || p.isEmpty then
      messageLabel.setText("Username and password required.")
      return

    // check duplicate
    if UserDAO.find(u).nonEmpty then
      messageLabel.setText("Username already taken.")
      return

    // create user
    val user =
      if role == "Farmer" then new Farmer(u, p, farm)
      else new Customer(u, p)

    // insert into db
    UserDAO.insert(user)

    // auto login and route
    MainApp.currentUsername = Some(u)
    MainApp.currentRole     = Some(user.role)
    user.role match
      case Role.Customer => MainApp.showProductOverview()
      case Role.Farmer   => MainApp.showFarmerDashboard()

  // back to login
  @FXML def handleBackToLogin(): Unit =
    MainApp.showLogin()
