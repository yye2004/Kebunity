package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TableColumn, TableView}
import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}

import yinger.MainApp
import yinger.model.CartItem
import yinger.util.ProductDAO

class CartController:

  @FXML private var cartTable:  TableView[CartItem]                      = _
  @FXML private var nameColumn: TableColumn[CartItem, String]            = _
  @FXML private var qtyColumn:  TableColumn[CartItem, java.lang.Integer] = _
  @FXML private var priceColumn:TableColumn[CartItem, java.lang.Double]  = _
  @FXML private var totalLabel: Label                                    = _

  private def bindQtyEditor(): Unit = {
    qtyColumn.setCellFactory(_ => new javafx.scene.control.TableCell[CartItem, java.lang.Integer] {
      private val spinner = new javafx.scene.control.Spinner[Int](1, 999, 1)

      override def updateItem(value: java.lang.Integer, empty: Boolean): Unit = {
        super.updateItem(value, empty)
        if (empty || getTableRow == null || getTableRow.getItem == null) {
          setGraphic(null); return
        }
        val item = getTableRow.getItem.asInstanceOf[CartItem]
        spinner.getValueFactory.setValue(item.quantity)
        spinner.valueProperty.addListener((_, _, v: Int) => {
          MainApp.cart.update(item.product.id, v)
          refreshView()
        })
        setGraphic(spinner)
      }
    })
  }
  
  def initialize(): Unit =
    nameColumn.setCellValueFactory (ci => StringProperty(ci.getValue.product.name).delegate)
    qtyColumn.setCellValueFactory  (ci => IntegerProperty(ci.getValue.quantity).asObject())
    priceColumn.setCellValueFactory(ci => DoubleProperty(ci.getValue.product.price).asObject())
    refreshView()
  end initialize

  private def refreshView(): Unit =
    cartTable.items = ObservableBuffer.from(MainApp.cart.all)
    totalLabel.setText(f"${MainApp.cart.total}%.2f")
  end refreshView

  @FXML def handleClear(): Unit =
    MainApp.cart.all.map(_.product.id).foreach(MainApp.cart.remove)
    refreshView()
    new Alert(Alert.AlertType.Information){
      title = "Cart"
      headerText = "Cart cleared"
      contentText = "All items removed from your cart."
    }.showAndWait()
  end handleClear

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
        // 1) Reduce stock in DB and refresh table model
        MainApp.cart.all.foreach { ci =>
          val id       = ci.product.id
          val newStock = math.max(0, ci.product.stock - ci.quantity)
          ProductDAO.updateStock(id, newStock)

          val tIdx = MainApp.productData.indexWhere(_.id == id)
          if tIdx >= 0 then
            MainApp.productData.update(tIdx, MainApp.productData(tIdx).copy(stock = newStock))
        }

        // 2) Clear cart and refresh cart view
        MainApp.cart.all.map(_.product.id).foreach(MainApp.cart.remove)
        refreshView()

        // 3) Success message
        new Alert(Alert.AlertType.Information){
          title = "Order Placed"
          headerText = "Checkout Successful"
          contentText = "Thank you! Your order has been placed."
        }.showAndWait()

      case _ => () // cancelled
  end handleCheckout

  @FXML def handleBack(): Unit =
    MainApp.showProductOverview()

end CartController
