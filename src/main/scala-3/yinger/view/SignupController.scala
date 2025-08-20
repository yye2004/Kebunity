package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField, ChoiceBox, Label}
import yinger.MainApp
import yinger.model.{Role, Farmer, Customer, User}
import yinger.util.UserDAO

class SignupController:
  @FXML private var usernameField: TextField      = _
  @FXML private var passwordField: PasswordField  = _
  @FXML private var roleChoice: ChoiceBox[String] = _
  @FXML private var farmNameField: TextField      = _   // visible when role = Farmer
  @FXML private var messageLabel: Label           = _

  def initialize(): Unit =
    roleChoice.getItems.addAll("Customer", "Farmer")
    roleChoice.getSelectionModel.select("Customer")
    farmNameField.setVisible(false)
    roleChoice.getSelectionModel.selectedItemProperty.addListener((_,_,v) =>
      farmNameField.setVisible("Farmer" == v)
    )

  @FXML def handleSignup(): Unit =
    val u = usernameField.getText
    val p = passwordField.getText
    val roleSel = roleChoice.getSelectionModel.getSelectedItem

    if UserDAO.find(u).nonEmpty then
      messageLabel.setText("Username already taken")
      return

    val user: User =
      roleSel match
        case "Customer" => new Customer(u, p)
        case "Farmer"   => new Farmer(u, p, Option(farmNameField.getText).getOrElse(""))
        case _          => { messageLabel.setText("Invalid role"); return }

    UserDAO.insert(user)
    MainApp.currentRole = Some(user.role)
    user.role match
      case Role.Customer => MainApp.showProductOverview()
      case Role.Farmer   => MainApp.showFarmerDashboard()

  @FXML def handleBackToLogin(): Unit =
    MainApp.showLogin()
