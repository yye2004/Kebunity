package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.Label
import yinger.MainApp
import yinger.model.OrderSummary
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class OrderConfirmationController:

  @FXML private var orderIdLabel:   Label = _
  @FXML private var customerLabel:  Label = _
  @FXML private var itemsLabel:     Label = _
  @FXML private var totalLabel:     Label = _
  @FXML private var paymentLabel:   Label = _
  @FXML private var shippingLabel:  Label = _
  @FXML private var createdAtLabel: Label = _

  private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

  /** Called by MainApp right after loading this FXML. */
  def setOrderSummary(os: OrderSummary): Unit =
    orderIdLabel.setText(os.id.toString)
    customerLabel.setText(os.customerUsername)
    itemsLabel.setText(os.itemCount.toString)
    totalLabel.setText(f"${os.total}%.2f")
    paymentLabel.setText(os.paymentMethod.getOrElse("-"))
    shippingLabel.setText(os.shippingMethod.getOrElse("-"))
    val localTime = os.createdAt.atZone(ZoneId.systemDefault()).toLocalDateTime
    createdAtLabel.setText(localTime.format(fmt))

  @FXML def handleBackToShop(): Unit =
    MainApp.showProductOverview()

  @FXML def handleHome(): Unit =
    MainApp.showWelcome()
