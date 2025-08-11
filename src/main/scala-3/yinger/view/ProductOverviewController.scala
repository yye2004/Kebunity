package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.control.{Label, TableColumn, TableView, TextField}
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

import yinger.MainApp
import yinger.model.{Product, Cart, Farmer}
import yinger.util.Database

@FXML
class ProductOverviewController:

  @FXML private var productTable: TableView[Product] = null
  @FXML private var nameColumn: TableColumn[Product, String] = null
  @FXML private var priceColumn: TableColumn[Product, java.lang.Double] = null
  @FXML private var stockColumn: TableColumn[Product, java.lang.Integer] = null

  @FXML private var idLabel: Label = null
  @FXML private var nameLabel: Label = null
  @FXML private var descLabel: Label = null
  @FXML private var priceLabel: Label = null
  @FXML private var stockLabel: Label = null
  @FXML private var farmerLabel: Label = null

  private val cart = new Cart

  def initialize(): Unit =
    productTable.items = MainApp.productData
    nameColumn.setCellValueFactory(p => p.getValue.nameProp)
    priceColumn.setCellValueFactory(p => p.getValue.priceProp.delegate)  // delegate -> java.lang.Double
    stockColumn.setCellValueFactory(p => p.getValue.stockProp.delegate)  // delegate -> java.lang.Integer

    showDetails(None)
    productTable.getSelectionModel.selectedItemProperty.addListener((_,_,p) => showDetails(Option(p)))
  end initialize

  private def showDetails(p: Option[Product]): Unit =
    p match
      case Some(prod) =>
        idLabel.text   <== prod.idProp
        nameLabel.text <== prod.nameProp
        descLabel.text <== prod.descProp
        priceLabel.text <== prod.priceProp.delegate.asString()
        stockLabel.text <== prod.stockProp.delegate.asString()
        farmerLabel.text <== prod.farmerNameProp
      case None =>
        idLabel.setText(""); nameLabel.setText(""); descLabel.setText("")
        priceLabel.setText(""); stockLabel.setText(""); farmerLabel.setText("")
  end showDetails

  // Customer: Add to cart (fixed qty 1 to keep things simple)
  @FXML def handleAddToCart(action: ActionEvent): Unit =
    val p = productTable.getSelectionModel.getSelectedItem
    if p != null then
      if p.stock > 0 then
        cart.add(p, 1)
        new Alert(AlertType.Information){
          title = "Cart"
          headerText = "Added to Cart"
          contentText = s"${p.name} (qty 1)"
        }.showAndWait()
      else
        new Alert(AlertType.Warning){
          title = "Out of Stock"
          headerText = "Cannot add to cart"
          contentText = s"${p.name} is out of stock."
        }.showAndWait()
    else
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()

  // Farmer: New product
  @FXML def handleNew(action: ActionEvent): Unit =
    // In a real app we'd check current user role; keep demo simple with first farmer
    val farmer = DataStore.users.collectFirst { case f: Farmer => f }.getOrElse(new Farmer("f","h","Farm"))
    val tmp = Product("NEW-ID", "New Product", "", 1.0, 0, farmer)
    val ok = MainApp.showProductEditDialog(tmp)
    if ok then
      DataStore.addProduct(tmp)
      MainApp.productData += tmp

  // Farmer: Edit selected product
  @FXML def handleEdit(action: ActionEvent): Unit =
    val p = productTable.getSelectionModel.getSelectedItem
    if p != null then
      val copy = p.copy() // case class copy (properties shown via props; we’ll rebind after save)
      val ok = MainApp.showProductEditDialog(copy)
      if ok then
        // update store and table
        DataStore.updateProduct(copy)
        val idx = MainApp.productData.indexWhere(_.id == copy.id)
        if idx >= 0 then MainApp.productData.update(idx, copy)
    else
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()

  // Farmer: Delete selected product
  @FXML def handleDelete(action: ActionEvent): Unit =
    val idx = productTable.getSelectionModel.getSelectedIndex
    val p   = productTable.getSelectionModel.getSelectedItem
    if idx >= 0 && p != null then
      DataStore.removeProduct(p.id)
      MainApp.productData.remove(idx)
    else
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()
