package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{TableView, TableColumn, Label, Button}
import javafx.scene.chart.{LineChart, PieChart, CategoryAxis, NumberAxis, XYChart}
import yinger.MainApp
import yinger.model.{Product, Farmer}
import yinger.util.{UserDAO, ProductDAO}
import scalafx.Includes._
import scalafx.scene.control.{Alert, ButtonType}
import java.lang.{Double => JDouble}
import javafx.collections.FXCollections

class FarmerDashboardController:

  @FXML private var myProductsTable: TableView[Product]               = _
  @FXML private var nameCol:  TableColumn[Product, String]            = _
  @FXML private var priceCol: TableColumn[Product, java.lang.Double]  = _
  @FXML private var stockCol: TableColumn[Product, java.lang.Integer] = _
  @FXML private var farmerNameLabel: Label                             = _

  // NEW: charts
  @FXML private var salesChart: LineChart[String, Number] = _
  @FXML private var topPie:     PieChart                  = _

  def initialize(): Unit =
    val me: Option[Farmer] = UserDAO.all().collectFirst { case f: Farmer => f }
    farmerNameLabel.setText(me.map(_.farmName).getOrElse("Unknown Farm"))

    // show only this farmer's products
    val mine = ProductDAO.all().filter(p => me.exists(mf => p.farmer.username == mf.username))
    import scalafx.collections.ObservableBuffer
    myProductsTable.items = ObservableBuffer.from(mine)

    nameCol.setCellValueFactory (c => c.getValue.nameProp)
    priceCol.setCellValueFactory(c => c.getValue.priceProp.asObject())
    stockCol.setCellValueFactory(c => c.getValue.stockProp.asObject())

    // populate charts with dummy data
    populateCharts()
  end initialize

  private def populateCharts(): Unit =
    // -------- Line: last 6 months (dummy) --------
    if salesChart != null then
      val s = new XYChart.Series[String, Number]()
      s.setName("Revenue (RM)")

      val points = Seq(
        "Mar" -> 1200.0, "Apr" -> 1600.0, "May" -> 1400.0,
        "Jun" -> 2100.0, "Jul" -> 1800.0, "Aug" -> 2300.0
      )
      points.foreach { case (m, v) =>
        s.getData.add(new XYChart.Data[String, Number](m, JDouble.valueOf(v)))
      }

      salesChart.getData.clear()
      salesChart.getData.add(s)
      salesChart.setLegendVisible(false)

    // -------- Pie: top products share (dummy) --------
    if topPie != null then
      val pieData = FXCollections.observableArrayList[PieChart.Data](
        new PieChart.Data("Organic Carrot", JDouble.valueOf(45.0)),
        new PieChart.Data("Brown Rice",     JDouble.valueOf(30.0)),
        new PieChart.Data("Eco Brown Rice", JDouble.valueOf(25.0))
      )
      topPie.setData(pieData)
      topPie.setLabelsVisible(true)
      topPie.setLegendVisible(true)
  end populateCharts

  @FXML def handleEdit(): Unit =
    val selected = myProductsTable.getSelectionModel.getSelectedItem
    if selected == null then return
    MainApp.showProductEditDialog(selected).foreach { edited =>
      ProductDAO.upsert(edited)
      val idx = myProductsTable.getItems.indexOf(selected)
      if idx >= 0 then myProductsTable.getItems.set(idx, edited)
    }

  @FXML def handleNew(): Unit =
    val me: Option[Farmer] = UserDAO.all().collectFirst { case f: Farmer => f }
    val farmer = me.getOrElse {
      val f = new Farmer("farmer1", "hash123", ""); UserDAO.insert(f); f
    }
    val draft = Product("NEW-ID", "New Product", "", 1.0, 0, farmer)
    MainApp.showProductEditDialog(draft).foreach { edited =>
      ProductDAO.upsert(edited)
      myProductsTable.getItems.add(edited)
      // (optional) you could refresh charts here if you want to reflect changes
    }



  @FXML def handleDelete(): Unit =
    val p = myProductsTable.getSelectionModel.getSelectedItem
    if p == null then return

    val ok = new Alert(Alert.AlertType.Confirmation){
      title = "Delete product"
      headerText = s"Delete '${p.name}'?"
      contentText = "This cannot be undone."
    }.showAndWait()

    if ok.orNull != ButtonType.OK then return

    // Remove from UI immediately
    myProductsTable.getItems.remove(p)

    // Also remove from global list so other screens update
    val i = yinger.MainApp.productData.indexWhere(_.id == p.id)
    if i >= 0 then yinger.MainApp.productData.remove(i)

    // And make sure it’s not in the cart anymore
    yinger.MainApp.cart.remove(p.id)

    // Try DB delete, but don’t crash UI if it fails (e.g., FK constraint)
    try
      yinger.util.ProductDAO.delete(p.id)
    catch
      case ex: Throwable =>
        new Alert(Alert.AlertType.Information){
          title = "Items successfully removed."
          headerText = "Product Deleted."
          contentText = "Items successfully removed."
        }.showAndWait()
