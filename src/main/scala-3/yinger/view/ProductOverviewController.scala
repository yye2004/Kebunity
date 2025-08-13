package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.control.{Label, TableColumn, TableView, Button}
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

import yinger.MainApp
import yinger.model.{Product, Cart, Farmer}
import yinger.model.Role
import yinger.util.Database

@FXML
class ProductOverviewController:

  @FXML private var productTable: TableView[Product] = _
  @FXML private var nameColumn: TableColumn[Product, java.lang.String] = _
  @FXML private var priceColumn: TableColumn[Product, java.lang.Double] = _
  @FXML private var stockColumn: TableColumn[Product, java.lang.Integer] = _

  @FXML private var idLabel: Label = _
  @FXML private var nameLabel: Label = _
  @FXML private var descLabel: Label = _
  @FXML private var priceLabel: Label = _
  @FXML private var stockLabel: Label = _
  @FXML private var farmerLabel: Label = _

  // role-controlled buttons
  @FXML private var newButton: Button = _
  @FXML private var editButton: Button = _
  @FXML private var deleteButton: Button = _
  @FXML private var addToCartButton: Button = _

  private val cart = new Cart

  def initialize(): Unit =
    productTable.items = MainApp.productData
    // if your Product uses DoubleProperty/IntegerProperty, use asObject()
    nameColumn.setCellValueFactory(p => p.getValue.nameProp)
    priceColumn.setCellValueFactory(p => p.getValue.priceProp.asObject())
    stockColumn.setCellValueFactory(p => p.getValue.stockProp.asObject())

    showDetails(None)
    productTable.getSelectionModel.selectedItemProperty.addListener((_,_,p) => showDetails(Option(p)))

    applyRoleUI()   // ← hide/show buttons by role
  end initialize

  private def applyRoleUI(): Unit =
    // collapse space when invisible
    List(newButton, editButton, deleteButton, addToCartButton).foreach { b =>
      if (b != null) b.managedProperty().bind(b.visibleProperty())
    }

    MainApp.currentRole match
      case Some(Role.Customer) =>
        // customers shop only
        if (newButton != null)    newButton.setVisible(false)
        if (editButton != null)   editButton.setVisible(false)
        if (deleteButton != null) deleteButton.setVisible(false)
        if (addToCartButton != null) addToCartButton.setVisible(true)

      case Some(Role.Farmer) =>
        // farmers manage inventory; cart button optional
        if (newButton != null)    newButton.setVisible(true)
        if (editButton != null)   editButton.setVisible(true)
        if (deleteButton != null) deleteButton.setVisible(true)
        if (addToCartButton != null) addToCartButton.setVisible(false)

      case None =>
        // default to customer if role not set
        if (newButton != null)    newButton.setVisible(false)
        if (editButton != null)   editButton.setVisible(false)
        if (deleteButton != null) deleteButton.setVisible(false)
        if (addToCartButton != null) addToCartButton.setVisible(true)
  end applyRoleUI

  private def showDetails(p: Option[Product]): Unit =
    p match
      case Some(prod) =>
        idLabel.text    <== prod.idProp
        nameLabel.text  <== prod.nameProp
        descLabel.text  <== prod.descProp
        priceLabel.text <== prod.priceProp.asString()
        stockLabel.text <== prod.stockProp.asString()
        farmerLabel.text <== prod.farmerNameProp
      case None =>
        idLabel.setText(""); nameLabel.setText(""); descLabel.setText("")
        priceLabel.setText(""); stockLabel.setText(""); farmerLabel.setText("")
  end showDetails

  // handlers unchanged …
  @FXML def handleAddToCart(a: ActionEvent): Unit = { /* as before */ }
  @FXML def handleNew(a: ActionEvent): Unit = { /* as before */ }
  @FXML def handleEdit(a: ActionEvent): Unit = { /* as before */ }
  @FXML def handleDelete(a: ActionEvent): Unit = { /* as before */ }
