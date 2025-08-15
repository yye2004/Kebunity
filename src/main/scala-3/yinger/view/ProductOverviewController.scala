package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.control.{Label, TableColumn, TableView, Button}
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

import yinger.MainApp
import yinger.model.{Product, Cart, Farmer, Role}
import yinger.util.Database

@FXML
class ProductOverviewController:

  @FXML private var productTable: TableView[Product] = _
  @FXML private var nameColumn:  TableColumn[Product, java.lang.String]  = _
  @FXML private var priceColumn: TableColumn[Product, java.lang.Double]  = _
  @FXML private var stockColumn: TableColumn[Product, java.lang.Integer] = _

  @FXML private var idLabel:     Label = _
  @FXML private var nameLabel:   Label = _
  @FXML private var descLabel:   Label = _
  @FXML private var priceLabel:  Label = _
  @FXML private var stockLabel:  Label = _
  @FXML private var farmerLabel: Label = _

  // role-controlled buttons
  @FXML private var newButton:       Button = _
  @FXML private var editButton:      Button = _
  @FXML private var deleteButton:    Button = _
  @FXML private var addToCartButton: Button = _
  @FXML private var viewCartButton:  Button = _

  def initialize(): Unit =
    productTable.items = MainApp.productData

    // Bind table columns to Product properties
    nameColumn.setCellValueFactory (cell => cell.getValue.nameProp)
    priceColumn.setCellValueFactory(cell => cell.getValue.priceProp.asObject())
    stockColumn.setCellValueFactory(cell => cell.getValue.stockProp.asObject())

    // Clear details initially, then update when selection changes
    showDetails(None)
    productTable.getSelectionModel.selectedItemProperty.addListener((_, _, selected) =>
      showDetails(Option(selected))
    )

    applyRoleUI()
  end initialize

  private def applyRoleUI(): Unit =
    // Collapse layout space when buttons are hidden
    List(newButton, editButton, deleteButton, addToCartButton).foreach { b =>
      if b != null then b.managedProperty().bind(b.visibleProperty())
    }

    MainApp.currentRole match
      case Some(Role.Customer) =>
        if newButton != null       then newButton.setVisible(false)
        if editButton != null      then editButton.setVisible(false)
        if deleteButton != null    then deleteButton.setVisible(false)
        if addToCartButton != null then addToCartButton.setVisible(true)
        if viewCartButton  != null then viewCartButton.setVisible(true)

      case Some(Role.Farmer) =>
        if newButton != null       then newButton.setVisible(true)
        if editButton != null      then editButton.setVisible(true)
        if deleteButton != null    then deleteButton.setVisible(true)
        if addToCartButton != null then addToCartButton.setVisible(false)
        if viewCartButton  != null then viewCartButton.setVisible(false)

      case None => // default to customer
        if newButton != null       then newButton.setVisible(false)
        if editButton != null      then editButton.setVisible(false)
        if deleteButton != null    then deleteButton.setVisible(false)
        if addToCartButton != null then addToCartButton.setVisible(true)
        if viewCartButton  != null then viewCartButton.setVisible(true)
  end applyRoleUI

  private def showDetails(p: Option[Product]): Unit =
    p match
      case Some(prod) =>
        idLabel.text      <== prod.idProp
        nameLabel.text    <== prod.nameProp
        descLabel.text    <== prod.descProp
        priceLabel.text   <== prod.priceProp.asString()
        stockLabel.text   <== prod.stockProp.asString()
        farmerLabel.text  <== prod.farmerNameProp
      case None =>
        idLabel.setText("");   nameLabel.setText(""); descLabel.setText("")
        priceLabel.setText(""); stockLabel.setText(""); farmerLabel.setText("")
  end showDetails

  // Button handlers
  /** Customer: add selected product (qty 1) to cart */
  @FXML def handleAddToCart(a: ActionEvent): Unit =
    val p = productTable.getSelectionModel.getSelectedItem
    if p == null then
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()
    else if p.stock <= 0 then
      new Alert(AlertType.Warning){
        title = "Out of Stock"
        headerText = "Cannot add to cart"
        contentText = s"${p.name} is out of stock."
      }.showAndWait()
    else
      MainApp.cart.add(p, 1)
      new Alert(AlertType.Information){
        title = "Cart"
        headerText = "Added to Cart"
        contentText = s"${p.name} (qty 1)"
      }.showAndWait()

  /** Farmer: create a new product */
  @FXML def handleNew(a: ActionEvent): Unit =
    // Pick the first known farmer; create one if missing (demo seed)
    val farmer = Database.users.collectFirst { case f: Farmer => f }
      .getOrElse {
        val f = new Farmer("farmer1", "hash123", "Green Valley Farm")
        Database.addUser(f); f
      }

    val tmp = Product("NEW-ID", "New Product", "", 1.0, 0, farmer)
    val ok  = MainApp.showProductEditDialog(tmp)
    if ok then
      Database.addProduct(tmp)
      MainApp.productData += tmp
  // If cart view existed, no sync needed here (new product isn't in cart yet)

  /** Farmer: edit the selected product and sync cart */
  @FXML def handleEdit(a: ActionEvent): Unit =
    val p = productTable.getSelectionModel.getSelectedItem
    if p == null then
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()
    else
      val edited = p.copy() // case-class copy for dialog editing
      val ok = MainApp.showProductEditDialog(edited)
      if ok then
        // Update storage
        Database.updateProduct(edited)
        // Update table model
        val idx = MainApp.productData.indexWhere(_.id == edited.id)
        if idx >= 0 then MainApp.productData.update(idx, edited)
        // Keep cart pointing at latest product instances
        MainApp.cart.syncWith(Database.products)

  /** Farmer: delete selected product and remove from cart */
  @FXML def handleDelete(a: ActionEvent): Unit =
    val idx = productTable.getSelectionModel.getSelectedIndex
    val p   = productTable.getSelectionModel.getSelectedItem
    if idx < 0 || p == null then
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()
    else
      Database.removeProduct(p.id)
      MainApp.productData.remove(idx)
      // Also drop it from the cart
      MainApp.cart.remove(p.id)

  @FXML def handleViewCart(a: ActionEvent): Unit =
    MainApp.showCart()
