package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TableColumn, TableView}
import java.time.Instant
import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}

import yinger.MainApp
import yinger.model.{CartItem, OrderSummary}
import yinger.util.{OrderDAO, ProductDAO, UserDAO}

class CartController:

  @FXML private var cartTable:  TableView[CartItem]                      = _
  @FXML private var nameColumn: TableColumn[CartItem, String]            = _
  @FXML private var qtyColumn:  TableColumn[CartItem, java.lang.Integer] = _
  @FXML private var priceColumn:TableColumn[CartItem, java.lang.Double]  = _
  @FXML private var totalLabel: Label                                    = _

  private def bindQtyEditor(): Unit =
    qtyColumn.setCellFactory(_ => new javafx.scene.control.TableCell[CartItem, java.lang.Integer] {
      private val spinner = new javafx.scene.control.Spinner[Int](1, 999, 1)
      override def updateItem(value: java.lang.Integer, empty: Boolean): Unit =
        super.updateItem(value, empty)
        if empty || getTableRow == null || getTableRow.getItem == null then
          setGraphic(null)
        else
          val item = getTableRow.getItem.asInstanceOf[CartItem]
          spinner.getValueFactory.setValue(item.quantity)
          spinner.valueProperty.addListener((_, _, v: Int) =>
            MainApp.cart.update(item.product.id, v)
            refreshView()
          )
          setGraphic(spinner)
    })

  def initialize(): Unit =
    nameColumn.setCellValueFactory (ci => StringProperty(ci.getValue.product.name).delegate)
    qtyColumn.setCellValueFactory  (ci => IntegerProperty(ci.getValue.quantity).asObject())
    priceColumn.setCellValueFactory(ci => DoubleProperty(ci.getValue.product.price).asObject())
    refreshView()
  // bindQtyEditor() // enable if you want editable qty cells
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
    // 0) empty cart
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

    // 2) profile completeness (shipping address + payment method)
    val hasShippingAddr = UserDAO.getShippingAddress(username).exists(_.trim.nonEmpty)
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

    // 3) confirm
    val confirm = new Alert(Alert.AlertType.Confirmation){
      title = "Confirm Checkout"
      headerText = "Proceed to checkout?"
      contentText = f"Total: RM ${MainApp.cart.total}%.2f"
    }.showAndWait()

    confirm match
      case Some(ButtonType.OK) =>
        // capture items & totals BEFORE mutations
        val items       = MainApp.cart.all
        val totalBefore = items.map(ci => ci.product.price * ci.quantity).sum
        val countBefore = items.map(_.quantity).sum

        // reduce stock and refresh product list backing data
        items.foreach { ci =>
          val id       = ci.product.id
          val newStock = math.max(0, ci.product.stock - ci.quantity)
          ProductDAO.updateStock(id, newStock)
          val tIdx = MainApp.productData.indexWhere(_.id == id)
          if tIdx >= 0 then
            MainApp.productData.update(tIdx, MainApp.productData(tIdx).copy(stock = newStock))
        }

        // persist order with saved payment/shipping
        val orderId = OrderDAO.createOrder(
          customerUsername = username,
          items            = items,
          total            = totalBefore,
          paymentMethod    = paymentMethodOpt,          // Some("...") from profile
          shippingMethod   = Some("Delivery")           // or store the full address if you add a column
        )

        // clear cart and refresh
        items.map(_.product.id).foreach(MainApp.cart.remove)
        refreshView()

        // show confirmation page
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

  @FXML def handleBack(): Unit =
    MainApp.showProductOverview()

end CartController
