package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.control.{TextField, Label}
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.stage.Stage
import yinger.model.Product
import yinger.model.Role
import yinger.util.Validation

@FXML
class ProductEditDialogController:

  @FXML private var idField: TextField = null
  @FXML private var nameField: TextField = null
  @FXML private var descField: TextField = null
  @FXML private var priceField: TextField = null
  @FXML private var stockField: TextField = null
  @FXML private var farmLabel: Label = null

  var dialogStage: Stage = null
  private var _product: Product = null
  var okClicked: Boolean = false

  def product: Product = _product
  def product_=(p: Product): Unit =
    _product = p
    idField.setText(p.id)
    nameField.setText(p.name)
    descField.setText(p.description)
    priceField.setText(p.price.toString)
    stockField.setText(p.stock.toString)
    farmLabel.setText(p.farmer.farmName)

  @FXML def handleOk(action: ActionEvent): Unit =
    if isInputValid() then
      val price = priceField.getText.toDouble
      val stock = stockField.getText.toInt
      _product = _product.copy(
        id          = idField.getText,
        name        = nameField.getText,
        description = descField.getText,
        price       = price,
        stock       = stock
      )
      okClicked = true
      dialogStage.close()

  @FXML def handleCancel(action: ActionEvent): Unit =
    dialogStage.close()

  private def isInputValid(): Boolean =
    var msg = ""
    if !Validation.nonEmpty(idField.getText)   then msg += "No valid ID!\n"
    if !Validation.nonEmpty(nameField.getText) then msg += "No valid name!\n"
    if !Validation.nonEmpty(descField.getText) then msg += "No valid description!\n"
    try { if !Validation.priceOK(priceField.getText.toDouble) then msg += "Price must be > 0\n" }
    catch { case _: Throwable => msg += "No valid price (number)!\n" }
    try { if !Validation.stockOK(stockField.getText.toInt)    then msg += "Stock must be >= 0\n" }
    catch { case _: Throwable => msg += "No valid stock (integer)!\n" }

    if msg.isEmpty then true
    else
      new Alert(Alert.AlertType.Error){
        initOwner(dialogStage)
        title = "Invalid Fields"
        headerText = "Please correct invalid fields."
        contentText = msg
      }.showAndWait()
      false
