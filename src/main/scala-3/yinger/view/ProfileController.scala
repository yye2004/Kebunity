package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, PasswordField, TextArea, TextField, ChoiceBox, ToggleButton}
import scalafx.scene.control.{Alert}
import scalafx.scene.control.Alert.AlertType
import yinger.MainApp
import yinger.model.{Farmer, Role}
import yinger.util.UserDAO
import javafx.collections.FXCollections
class ProfileController:

  // header labels
  @FXML private var usernameLabel: Label = _
  @FXML private var roleLabel: Label     = _
  @FXML private var farmLabel: Label     = _

  // left nav toggles
  @FXML private var tabAccount:  ToggleButton = _
  @FXML private var tabShipping: ToggleButton = _
  @FXML private var tabPayment:  ToggleButton = _

  // panes
  @FXML private var accountPane:  javafx.scene.layout.VBox = _
  @FXML private var shippingPane: javafx.scene.layout.VBox = _
  @FXML private var paymentPane:  javafx.scene.layout.VBox = _

  // account fields
  @FXML private var newPasswordField:     PasswordField = _
  @FXML private var confirmPasswordField: PasswordField = _

  // shipping fields
  @FXML private var shippingTextArea: TextArea = _

  // payment fields
  @FXML private var paymentChoice:   ChoiceBox[String] = _
  @FXML private var paymentNoteField: TextField        = _

  @FXML def initialize(): Unit =
    // show who
    MainApp.currentUsername match
      case Some(u) =>
        usernameLabel.setText(u)
        yinger.util.UserDAO.find(u) match
          case Some(f: Farmer) => roleLabel.setText("Farmer"); farmLabel.setText(Option(f.farmName).getOrElse("-"))
          case Some(_)         => roleLabel.setText("Customer"); farmLabel.setText("-")
          case None            => roleLabel.setText("-"); farmLabel.setText("-")
      case None =>
        usernameLabel.setText("Guest"); roleLabel.setText("-"); farmLabel.setText("-")

    // payment options
    paymentChoice.setItems(FXCollections.observableArrayList(
      "Cash on Delivery", "Bank Transfer", "Credit/Debit Card", "E-Wallet"
    ))

    // preload saved data (if any)
    MainApp.currentUsername.foreach { u =>
      UserDAO.getShippingAddress(u).foreach(shippingTextArea.setText)
      UserDAO.getPaymentMethod(u).foreach { m =>
        // select if exists, else leave blank (you can add more logic for note)
        val idx = paymentChoice.getItems.indexOf(m)
        if idx >= 0 then paymentChoice.getSelectionModel.select(idx)
        else paymentChoice.getSelectionModel.clearSelection()
      }
    }
    if (tabAccount != null) tabAccount.setSelected(true)
    showAccount() // default

  private def showOnly(account: Boolean, shipping: Boolean, payment: Boolean): Unit =
    accountPane.setVisible(account); accountPane.setManaged(account)
    shippingPane.setVisible(shipping); shippingPane.setManaged(shipping)
    paymentPane.setVisible(payment);   paymentPane.setManaged(payment)

  // left nav handlers
  @FXML def showAccount(): Unit  = showOnly(account = true,  shipping = false, payment = false)
  @FXML def showShipping(): Unit = showOnly(account = false, shipping = true,  payment = false)
  @FXML def showPayment(): Unit  = showOnly(account = false, shipping = false, payment = true)

  // save actions
  @FXML def handleSavePassword(): Unit =
    val uOpt = MainApp.currentUsername
    if uOpt.isEmpty then
      new Alert(AlertType.Warning){ title = "Not signed in"; headerText = "Please sign in."; }.showAndWait()
      return
    val p1 = Option(newPasswordField.getText).getOrElse("")
    val p2 = Option(confirmPasswordField.getText).getOrElse("")
    if p1.isBlank || p2.isBlank then
      new Alert(AlertType.Warning){ title = "Missing"; headerText = "Enter both password fields."; }.showAndWait()
      return
    if p1 != p2 then
      new Alert(AlertType.Warning){ title = "Mismatch"; headerText = "Passwords do not match."; }.showAndWait()
      return
    UserDAO.updatePassword(uOpt.get, p1)
    newPasswordField.clear(); confirmPasswordField.clear()
    new Alert(AlertType.Information){ title = "Saved"; headerText = "Password updated."; }.showAndWait()

  @FXML def handleSaveShipping(): Unit =
    val uOpt = MainApp.currentUsername
    if uOpt.isEmpty then
      new Alert(AlertType.Warning){ title = "Not signed in"; headerText = "Please sign in."; }.showAndWait()
      return
    val addr = Option(shippingTextArea.getText).getOrElse("").trim
    if addr.isEmpty then
      new Alert(AlertType.Warning){ title = "Missing"; headerText = "Shipping address required."; }.showAndWait()
      return
    UserDAO.setShippingAddress(uOpt.get, addr)
    new Alert(AlertType.Information){ title = "Saved"; headerText = "Shipping address saved."; }.showAndWait()

  @FXML def handleSavePayment(): Unit =
    val uOpt = MainApp.currentUsername
    if uOpt.isEmpty then
      new Alert(AlertType.Warning){ title = "Not signed in"; headerText = "Please sign in."; }.showAndWait()
      return
    val method = Option(paymentChoice.getValue).getOrElse("").trim
    if method.isEmpty then
      new Alert(AlertType.Warning){ title = "Missing"; headerText = "Select a payment method."; }.showAndWait()
      return
    // You could combine note with method if you want to store it; for demo we store only method
    UserDAO.setPaymentMethod(uOpt.get, method)
    new Alert(AlertType.Information){ title = "Saved"; headerText = "Payment method saved."; }.showAndWait()
