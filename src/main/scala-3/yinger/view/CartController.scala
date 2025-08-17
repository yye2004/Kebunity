package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TableColumn, TableView}
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.{Alert, ButtonType}

import yinger.MainApp
import yinger.model.CartItem
import yinger.util.Database
import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}

class CartController:

  @FXML private var cartTable:  TableView[CartItem]                      = _
  @FXML private var nameColumn: TableColumn[CartItem, String]            = _
  @FXML private var qtyColumn:  TableColumn[CartItem, java.lang.Integer] = _
  @FXML private var priceColumn:TableColumn[CartItem, java.lang.Double]  = _
  @FXML private var totalLabel: Label                                    = _

  def initialize(): Unit =
    // columns
    nameColumn.setCellValueFactory (ci => StringProperty(ci.getValue.product.name).delegate)
    qtyColumn.setCellValueFactory  (ci => IntegerProperty(ci.getValue.quantity).asObject())
    priceColumn.setCellValueFactory(ci => DoubleProperty(ci.getValue.product.price).asObject())

    refreshView()
  end initialize

  /** Refresh table items and total label */
  private def refreshView(): Unit =
    cartTable.items = ObservableBuffer.from(MainApp.cart.all)
    totalLabel.setText(f"${MainApp.cart.total}%.2f")
  end refreshView

  /** Clear the cart (no stock changes) */
  @FXML def handleClear(): Unit =
    // remove every item by id
    MainApp.cart.all.map(_.product.id).foreach(MainApp.cart.remove)
    refreshView()
    new Alert(Alert.AlertType.Information){
      title = "Cart"
      headerText = "Cart cleared"
      contentText = "All items removed from your cart."
    }.showAndWait()
  end handleClear

  /** Proceed to checkout:
   *  - confirm
   *  - reduce stock
   *  - refresh product list
   *  - clear cart
   */
  @FXML def handleCheckout(): Unit =
    if MainApp.cart.all.isEmpty then
      new Alert(Alert.AlertType.Warning){
        title = "Empty Cart"
        headerText = "Nothing to checkout"
        contentText = "Add items to your cart first."
      }.showAndWait()
      return

    val confirm = new Alert(Alert.AlertType.Confirmation){
      title = "Confirm Checkout"
      headerText = "Proceed to checkout?"
      contentText = f"Total: RM ${MainApp.cart.total}%.2f"
    }.showAndWait()

    confirm match
      case Some(ButtonType.OK) =>
        // 1) reduce stock in Database.products and update table model
        MainApp.cart.all.foreach { ci =>
          val id = ci.product.id
          val idx = Database.products.indexWhere(_.id == id)
          if idx >= 0 then
            val current  = Database.products(idx)
            val newStock = math.max(0, current.stock - ci.quantity)
            val updated  = current.copy(stock = newStock)
            Database.products.update(idx, updated)

            val tIdx = MainApp.productData.indexWhere(_.id == id)
            if tIdx >= 0 then MainApp.productData.update(tIdx, updated)
        }
        // 2) clear cart and refresh cart view
        MainApp.cart.all.map(_.product.id).foreach(MainApp.cart.remove)
        refreshView()

        // 3) success message
        new Alert(Alert.AlertType.Information){
          title = "Order Placed"
          headerText = "Checkout Successful"
          contentText = "Thank you! Your order has been placed."
        }.showAndWait()

      case _ => () // cancelled
  end handleCheckout

  @FXML
  def handleBack(): Unit =
    MainApp.showProductOverview()

end CartController
