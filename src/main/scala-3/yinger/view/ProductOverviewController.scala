package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.control.{Label, TableColumn, TableView, Button}
import scalafx.Includes._
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

import yinger.MainApp
import yinger.model.{Product, Farmer, Role}
import yinger.util.{ProductDAO, UserDAO}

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

  @FXML private var newButton:       Button = _
  @FXML private var editButton:      Button = _
  @FXML private var deleteButton:    Button = _
  @FXML private var addToCartButton: Button = _
  @FXML private var viewCartButton:  Button = _

  def initialize(): Unit =
    // if no login, go login page
    if (yinger.MainApp.currentRole.isEmpty) {
      yinger.MainApp.showLogin();
      return
    }

    // bind table to product data
    productTable.items = MainApp.productData

    // set column mapping
    nameColumn.setCellValueFactory (cell => cell.getValue.nameProp)
    priceColumn.setCellValueFactory(cell => cell.getValue.priceProp.asObject())
    stockColumn.setCellValueFactory(cell => cell.getValue.stockProp.asObject())

    // show empty details
    showDetails(None)

    // update detail when row selected
    productTable.getSelectionModel.selectedItemProperty.addListener((_, _, selected) =>
      showDetails(Option(selected))
    )

    // apply role ui rules
    applyRoleUI()
  end initialize

  private def applyRoleUI(): Unit =
    // link visible with managed
    List(newButton, editButton, deleteButton, addToCartButton).foreach { b =>
      if b != null then b.managedProperty().bind(b.visibleProperty())
    }

    // toggle buttons based on role
    MainApp.currentRole match
      case Some(Role.Customer) =>
        Option(newButton).foreach(_.setVisible(false))
        Option(editButton).foreach(_.setVisible(false))
        Option(deleteButton).foreach(_.setVisible(false))
        Option(addToCartButton).foreach(_.setVisible(true))
        Option(viewCartButton).foreach(_.setVisible(true))

      case Some(Role.Farmer) =>
        Option(newButton).foreach(_.setVisible(true))
        Option(editButton).foreach(_.setVisible(true))
        Option(deleteButton).foreach(_.setVisible(true))
        Option(addToCartButton).foreach(_.setVisible(false))
        Option(viewCartButton).foreach(_.setVisible(false))

      case None =>
        Option(newButton).foreach(_.setVisible(false))
        Option(editButton).foreach(_.setVisible(false))
        Option(deleteButton).foreach(_.setVisible(false))
        Option(addToCartButton).foreach(_.setVisible(true))
        Option(viewCartButton).foreach(_.setVisible(true))
  end applyRoleUI

  private def unbindAllLabels(): Unit =
    // release previous bindings
    if idLabel != null then idLabel.text.unbind()
    if nameLabel != null then nameLabel.text.unbind()
    if descLabel != null then descLabel.text.unbind()
    if priceLabel != null then priceLabel.text.unbind()
    if stockLabel != null then stockLabel.text.unbind()
    if farmerLabel != null then farmerLabel.text.unbind()

  private def showDetails(p: Option[Product]): Unit =
    // unbind first to avoid conflict
    unbindAllLabels()

    p match
      case Some(prod) =>
        // bind labels with product
        idLabel.text <== prod.idProp
        nameLabel.text <== prod.nameProp
        descLabel.text <== prod.descProp
        priceLabel.text <== prod.priceProp.asString()
        stockLabel.text <== prod.stockProp.asString()
        farmerLabel.text <== prod.farmerNameProp
      case None =>
        // clear if none
        idLabel.setText("")
        nameLabel.setText("")
        descLabel.setText("")
        priceLabel.setText("")
        stockLabel.setText("")
        farmerLabel.setText("")

  // customer add product to cart
  @FXML def handleAddToCart(a: ActionEvent): Unit =
    val p = productTable.getSelectionModel.getSelectedItem
    if p == null then
      // no selection warning
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()
    else if p.stock <= 0 then
      // out of stock warning
      new Alert(AlertType.Warning){
        title = "Out of Stock"
        headerText = "Cannot add to cart"
        contentText = s"${p.name} is out of stock."
      }.showAndWait()
    else
      // add to cart and notify
      MainApp.cart.add(p, 1)
      new Alert(AlertType.Information){
        title = "Cart"
        headerText = "Added to Cart"
        contentText = s"${p.name} (qty 1)"
      }.showAndWait()

  // create new product
  @FXML def handleNew(a: ActionEvent): Unit =
    val farmer = UserDAO.all().collectFirst { case f: Farmer => f }
      .getOrElse {
        // create default farmer if none
        val f = new Farmer("farmer1", "hash123", "Cameron Highland Farm")
        UserDAO.insert(f)
        f
      }

    // create draft product
    val draft = Product("NEW-ID", "New Product", "", 1.0, 0, farmer)

    // open edit dialog
    MainApp.showProductEditDialog(draft).foreach { p =>
      ProductDAO.upsert(p)
      MainApp.productData += p
    }

  // edit product
  @FXML def handleEdit(a: ActionEvent): Unit =
    val p = productTable.getSelectionModel.getSelectedItem
    if p == null then
      // no selection warning
      new Alert(AlertType.Warning){
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()
    else
      // clone product and open edit
      val edited = p.copy()
      MainApp.showProductEditDialog(edited).foreach { updated =>
        // save update
        ProductDAO.upsert(updated)
        // refresh table
        val i = MainApp.productData.indexWhere(_.id == updated.id)
        if i >= 0 then MainApp.productData.update(i, updated)
        // sync cart with latest products
        MainApp.cart.syncWith(ProductDAO.all())
      }

  // farmer delete product
  @FXML def handleDelete(a: ActionEvent): Unit =
    val idx = productTable.getSelectionModel.getSelectedIndex
    val p = productTable.getSelectionModel.getSelectedItem
    if idx < 0 || p == null then
      // no selection warning
      new Alert(AlertType.Warning) {
        title = "No Selection"
        headerText = "No product selected."
        contentText = "Please select a product in the table."
      }.showAndWait()
    else
      // delete product and remove from cart
      ProductDAO.delete(p.id)
      MainApp.productData.remove(idx)
      MainApp.cart.remove(p.id)

  // customer view cart
  @FXML def handleViewCart(a: ActionEvent): Unit =
    MainApp.showCart()
