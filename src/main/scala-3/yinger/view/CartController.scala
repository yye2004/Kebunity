package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TableColumn, TableView}
import scalafx.Includes.*
import yinger.MainApp
import yinger.model.CartItem
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}

class CartController:

  @FXML private var cartTable: TableView[CartItem] = _
  @FXML private var nameColumn:  TableColumn[CartItem, String]           = _
  @FXML private var qtyColumn:   TableColumn[CartItem, java.lang.Integer] = _
  @FXML private var priceColumn: TableColumn[CartItem, java.lang.Double]  = _
  @FXML private var totalLabel: Label = _

  def initialize(): Unit =
    // columns
    nameColumn.setCellValueFactory(ci => StringProperty(ci.getValue.product.name).delegate)
    qtyColumn.setCellValueFactory (ci => IntegerProperty(ci.getValue.quantity).asObject())
    priceColumn.setCellValueFactory(ci => DoubleProperty(ci.getValue.product.price).asObject())

    // table data
    cartTable.items = ObservableBuffer.from(MainApp.cart.all)

    // total
    totalLabel.setText(f"${MainApp.cart.total}%.2f")
