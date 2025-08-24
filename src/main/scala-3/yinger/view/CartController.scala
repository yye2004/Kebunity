package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TableColumn, TableView, TableCell}
import java.time.Instant
import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}

import yinger.MainApp
import yinger.model.{CartItem, OrderSummary, Product}
import yinger.util.{OrderDAO, ProductDAO, UserDAO}
import javafx.util.Callback

class CartController:

  // === UI bindings (from FXML) ===
  @FXML private var cartTable:       TableView[CartItem[Product]]                        = _
  @FXML private var nameColumn:      TableColumn[CartItem[Product], String]              = _
  @FXML private var qtyColumn:       TableColumn[CartItem[Product], java.lang.Integer]   = _
  @FXML private var priceColumn:     TableColumn[CartItem[Product], java.lang.Double]    = _
  @FXML private var lineTotalColumn: TableColumn[CartItem[Product], java.lang.Double]    = _
  @FXML private var totalLabel:      Label                                               = _

  // === Utility: format currency values in cells (RM 12.34) ===
  private val moneyCellFactory: Callback[TableColumn[CartItem[Product], java.lang.Double], TableCell[CartItem[Product], java.lang.Double]] =
    new Callback[TableColumn[CartItem[Product], java.lang.Double], TableCell[CartItem[Product], java.lang.Double]] {
      override def call(col: TableColumn[CartItem[Product], java.lang.Double]): TableCell[CartItem[Product], java.lang.Double] =
        new TableCell[CartItem[Product], java.lang.Double] {
          override def updateItem(v: java.lang.Double, empty: Boolean): Unit =
            super.updateItem(v, empty)
            setText(if empty || v == null then null else f"RM $v%.2f")
        }
    }

  // === Optional: make quantity column editable with a Spinner ===
  private def bindQtyEditor(): Unit =
    qtyColumn.setCellFactory(_ => new TableCell[CartItem[Product], java.lang.Integer] {
      private val spinner = new javafx.scene.control.Spinner[Int](1, 999, 1)
      override def updateItem(value: java.lang.Integer, empty: Boolean): Unit =
        super.updateItem(value, empty)
        if empty || getTableRow == null || getTableRow.getItem == null then
          setGraphic(null)
        else
          val item = getTableRow.getItem.asInstanceOf[CartItem[Product]]
          spinner.getValueFactory.setValue(item.quantity)
          spinner.valueProperty.addListener((_, _, v: Int) =>
            MainApp.cart.update(item.product.id, v)
            refreshView()
          )
          setGraphic(spinner)
    })

  // === Called after FXML is loaded ===
  def initialize(): Unit =
    // bind model -> table columns
    nameColumn.setCellValueFactory (ci => StringProperty(ci.getValue.product.name).delegate)
    qtyColumn.setCellValueFactory  (ci => IntegerProperty(ci.getValue.quantity).asObject())
    priceColumn.setCellValueFactory(ci => DoubleProperty(ci.getValue.product.price).asObject())

    // line total column (if present in FXML)
    if lineTotalColumn != null then
      lineTotalColumn.setCellValueFactory(ci =>
        DoubleProperty(ci.getValue.product.price * ci.getValue.quantity).asObject()
      )

    // apply currency formatting
    priceColumn.setCellFactory(moneyCellFactory)
    priceColumn.setStyle("-fx-alignment: CENTER-RIGHT;")
    if lineTotalColumn != null then
      lineTotalColumn.setCellFactory(moneyCellFactory)
      lineTotalColumn.setStyle("-fx-alignment: CENTER-RIGHT;")

    // uncomment for inline quantity editing
    // bindQtyEditor()

    refreshView()
  end initialize

  // === Refresh table + total label from current cart state ===
  private def refreshView(): Unit =
    cartTable.items = ObservableBuffer.from(MainApp.cart.all)
    totalLabel.setText(f"RM ${MainApp.cart.total}%.2f")
  end refreshView

  // === Clear the cart ===
  @FXML def handleClear(): Unit =
    MainApp.cart.all.map(_.product.id).foreach(MainApp.cart.remove)
    refreshView()
    new Alert(Alert.AlertType.Information){
      title = "Cart"
      headerText = "Cart cleared"
      contentText = "All items removed from your cart."
    }.showAndWait()
  end handleClear

  // === Checkout flow ===
  @FXML def handleCheckout(): Unit =
    // 0) check empty cart
    if MainApp.cart.all.isEmpty then
      new Alert(Alert.AlertType.Warning){
        title = "Empty Cart"
        headerText = "Nothing to checkout"
        contentText = "Add items to your cart first."
      }.showAndWait()
      return

    // 1) must be logged in
    val username = MainApp.currentUsername.getOrElse {
      new Alert(Alert.AlertType.Warning){
        title = "Login required"
        headerText = "Please log in first."
        contentText = "You must be signed in to place an order."
      }.showAndWait()
      MainApp.showLogin()
      return
    }

    // 2) ensure profile has shipping + payment
    val hasShippingAddr  = UserDAO.getShippingAddress(username).exists(_.trim.nonEmpty)
    val paymentMethodOpt = UserDAO.getPaymentMethod(username).filter(_.trim.nonEmpty)
    if !hasShippingAddr || paymentMethodOpt.isEmpty then
      val missing =
        (if !hasShippingAddr then "Shipping address" else "") +
          (if !hasShippingAddr && paymentMethodOpt.isEmpty then " & " else "") +
          (if paymentMethodOpt.isEmpty then "Payment method" else "")
      new Alert(Alert.AlertType.Warning){
        title = "Profile incomplete"
        headerText = s"$missing required"
        contentText = "Please set these in your Profile first."
      }.showAndWait()
      MainApp.showProfile()
      return

    // 3) confirm checkout
    val confirm = new Alert(Alert.AlertType.Confirmation){
      title = "Confirm Checkout"
      headerText = "Proceed to checkout?"
      contentText = f"Total: RM ${MainApp.cart.total}%.2f"
    }.showAndWait()

    confirm match
      case Some(ButtonType.OK) =>
        // capture items + totals before mutating
        val items       = MainApp.cart.all
        val totalBefore = items.map(ci => ci.product.price * ci.quantity).sum
        val countBefore = items.map(_.quantity).sum

        // reduce stock in DB + in-memory product list
        items.foreach { ci =>
          val id       = ci.product.id
          val newStock = math.max(0, ci.product.stock - ci.quantity)
          ProductDAO.updateStock(id, newStock)
          val tIdx = MainApp.productData.indexWhere(_.id == id)
          if tIdx >= 0 then
            MainApp.productData.update(tIdx, MainApp.productData(tIdx).copy(stock = newStock))
        }

        // persist order
        val orderId = OrderDAO.createOrder(
          customerUsername = username,
          items            = items,
          total            = totalBefore,
          paymentMethod    = paymentMethodOpt,
          shippingMethod   = Some("Delivery")
        )

        // clear cart + refresh view
        items.map(_.product.id).foreach(MainApp.cart.remove)
        refreshView()

        // navigate to order confirmation screen
        val summary = OrderSummary(
          id               = orderId,
          customerUsername = username,
          total            = totalBefore,
          itemCount        = countBefore,
          paymentMethod    = paymentMethodOpt,
          shippingMethod   = Some("Delivery"),
          createdAt        = Instant.now()
        )
        MainApp.showOrderConfirmation(summary)

      case _ => () // cancelled
  end handleCheckout

  // === Back button → return to product overview ===
  @FXML def handleBack(): Unit =
    MainApp.showProductOverview()

end CartController
