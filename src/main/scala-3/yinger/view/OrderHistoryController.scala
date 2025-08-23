// yinger/view/OrderHistoryController.scala
package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{TableView, TableColumn, Label}
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty, LongProperty}
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import yinger.MainApp
import yinger.model.OrderSummary
import yinger.model.Role
import yinger.util.OrderDAO

case class OrderLineView(name: String, quantity: Int, price: Double, lineTotal: Double)

private var demoLines: Map[Long, Seq[OrderLineView]] = Map.empty

class OrderHistoryController {

  // top list
  @FXML private var ordersTable:  TableView[OrderSummary]                     = _
  @FXML private var idCol:        TableColumn[OrderSummary, java.lang.Long]   = _
  @FXML private var itemsCol:     TableColumn[OrderSummary, java.lang.Integer]= _
  @FXML private var totalCol:     TableColumn[OrderSummary, java.lang.Double] = _
  @FXML private var dateCol:      TableColumn[OrderSummary, String]           = _
  @FXML private var payCol:       TableColumn[OrderSummary, String]           = _
  @FXML private var shipCol:      TableColumn[OrderSummary, String]           = _

  // details
  @FXML private var linesTable:   TableView[OrderLineView]                    = _
  @FXML private var lineNameCol:  TableColumn[OrderLineView, String]          = _
  @FXML private var lineQtyCol:   TableColumn[OrderLineView, java.lang.Integer]= _
  @FXML private var linePriceCol: TableColumn[OrderLineView, java.lang.Double] = _
  @FXML private var lineTotalCol: TableColumn[OrderLineView, java.lang.Double] = _

  private val dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

  def initialize(): Unit = {
    // Orders columns
    idCol.setCellValueFactory    (c => LongProperty(c.getValue.id).asObject())
    itemsCol.setCellValueFactory (c => IntegerProperty(c.getValue.itemCount).asObject())
    totalCol.setCellValueFactory (c => DoubleProperty(c.getValue.total).asObject())
    dateCol.setCellValueFactory  (c => {
      val zdt = c.getValue.createdAt.atZone(ZoneId.systemDefault())
      StringProperty(zdt.format(dateFmt)).delegate
    })
    payCol.setCellValueFactory   (c => StringProperty(c.getValue.paymentMethod.getOrElse("-")).delegate)
    shipCol.setCellValueFactory  (c => StringProperty(c.getValue.shippingMethod.getOrElse("-")).delegate)

    // Lines columns
    lineNameCol.setCellValueFactory (c => StringProperty(c.getValue.name).delegate)
    lineQtyCol.setCellValueFactory  (c => IntegerProperty(c.getValue.quantity).asObject())
    linePriceCol.setCellValueFactory(c => DoubleProperty(c.getValue.price).asObject())
    lineTotalCol.setCellValueFactory(c => DoubleProperty(c.getValue.lineTotal).asObject())

    loadOrders()

    ordersTable.getSelectionModel.selectedItemProperty.addListener((_, _, sel) => {
      if (sel != null) loadLines(sel.id) else linesTable.setItems(ObservableBuffer.empty)
    })
  }

  private def loadOrders(): Unit = {
    val u = MainApp.currentUsername.getOrElse { MainApp.showLogin(); return }
    val data =
      MainApp.currentRole match
        case Some(Role.Farmer)   => scalafx.collections.ObservableBuffer.from(OrderDAO.summariesForFarmer(u))
        case _ /* customers */   => scalafx.collections.ObservableBuffer.from(OrderDAO.summariesForUser(u))

    if (data.isEmpty && MainApp.currentRole.contains(Role.Farmer)) {
      val now = java.time.Instant.now()
      val demoOrders = Seq(
        OrderSummary(9001L, "koo98", 45.50, 4, Some("Card"), Some("Delivery"), now.minusSeconds(86400L * 2)),
        OrderSummary(9002L, "briankang", 12.00, 1, Some("Cash"), Some("Pickup"), now.minusSeconds(86400L * 5)),
        OrderSummary(9003L, "honjo", 29.00, 3, Some("Card"), Some("Delivery"), now.minusSeconds(86400L * 7))
      )
      demoLines = Map(
        9001L -> Seq(
          OrderLineView("Baby Spinach", 2, 10.00, 20.00),
          OrderLineView("Free-range Eggs", 1, 12.00, 12.00),
          OrderLineView("Local Honey", 1, 13.50, 13.50)
        ),
        9002L -> Seq(
          OrderLineView("Kale", 1, 12.00, 12.00)
        ),
        9003L -> Seq(
          OrderLineView("Cherry Tomatoes", 2, 8.00, 16.00),
          OrderLineView("Cucumber", 1, 13.00, 13.00)
        )
      )
      ordersTable.setItems(scalafx.collections.ObservableBuffer.from(demoOrders))
      ordersTable.getSelectionModel.select(0)
      return
    }

    ordersTable.setItems(data)
    if (data.nonEmpty) ordersTable.getSelectionModel.select(0)
    else linesTable.setItems(scalafx.collections.ObservableBuffer.empty)
  }

  private def loadLines(orderId: Long): Unit = {
    demoLines.get(orderId) match {
      case Some(lines) =>
        linesTable.setItems(scalafx.collections.ObservableBuffer.from(lines))
      case None =>
        val rows = OrderDAO.linesForOrder(orderId).map { li =>
          OrderLineView(li.productName, li.quantity, li.price, li.lineTotal)
        }
        linesTable.setItems(scalafx.collections.ObservableBuffer.from(rows))
    }
  }

}
