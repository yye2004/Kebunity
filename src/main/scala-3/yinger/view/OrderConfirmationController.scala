package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.Label
import java.time.ZoneId
import java.time.format.DateTimeFormatter

import yinger.model.OrderSummary
import yinger.MainApp
import yinger.util.UserDAO  // ← add this

class OrderConfirmationController:

  @FXML private var orderIdLabel:   Label = _
  @FXML private var customerLabel:  Label = _
  @FXML private var itemsLabel:     Label = _
  @FXML private var totalLabel:     Label = _
  @FXML private var paymentLabel:   Label = _
  @FXML private var shippingLabel:  Label = _
  @FXML private var createdAtLabel: Label = _

  private val dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

  def setOrderSummary(os: OrderSummary): Unit =
    orderIdLabel.setText(os.id.toString)
    customerLabel.setText(os.customerUsername)
    itemsLabel.setText(os.itemCount.toString)
    totalLabel.setText(f"${os.total}%.2f")

    // payment: prefer summary value, otherwise user's saved method
    val pay = os.paymentMethod
      .orElse(UserDAO.getPaymentMethod(os.customerUsername))
      .getOrElse("-")
    paymentLabel.setText(pay)

    // SHIPPING ADDRESS: pull from user profile
    val addr = UserDAO.getShippingAddress(os.customerUsername).getOrElse("-")
    shippingLabel.setText(addr)

    val localTs = os.createdAt.atZone(ZoneId.systemDefault())
    createdAtLabel.setText(dtf.format(localTs))

  @FXML def handleBackToShop(): Unit = MainApp.showProductOverview()
  @FXML def handleHome(): Unit       = MainApp.showWelcome()
end OrderConfirmationController
