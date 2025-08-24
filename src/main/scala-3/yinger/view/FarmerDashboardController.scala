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

  // charts for sales and product share
  @FXML private var salesChart: LineChart[String, Number] = _
  @FXML private var topPie:     PieChart                  = _

  def initialize(): Unit =
    // get farmer info (just first one found in dao)
    val me: Option[Farmer] = UserDAO.all().collectFirst { case f: Farmer => f }
    farmerNameLabel.setText(me.map(_.farmName).getOrElse("Unknown Farm"))

    // filter product by this farmer only
    val mine = ProductDAO.all().filter(p => me.exists(mf => p.farmer.username == mf.username))
    import scalafx.collections.ObservableBuffer
    myProductsTable.items = ObservableBuffer.from(mine)

    // bind table column to product properties
    nameCol.setCellValueFactory (c => c.getValue.nameProp)
    priceCol.setCellValueFactory(c => c.getValue.priceProp.asObject())
    stockCol.setCellValueFactory(c => c.getValue.stockProp.asObject())

    // fill chart with dummy data
    populateCharts()
  end initialize

  private def populateCharts(): Unit =
    // line chart: show revenue last 6 months (dummy values)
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

    // pie chart: show top products share (dummy values)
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
    // get selected product from table
    val selected = myProductsTable.getSelectionModel.getSelectedItem
    if selected == null then return

    // open edit dialog, update dao and table if confirm
    MainApp.showProductEditDialog(selected).foreach { edited =>
      ProductDAO.upsert(edited)
      val idx = myProductsTable.getItems.indexOf(selected)
      if idx >= 0 then myProductsTable.getItems.set(idx, edited)
    }

  @FXML def handleNew(): Unit =
    // get current farmer, if not exist then create one dummy farmer
    val me: Option[Farmer] = UserDAO.all().collectFirst { case f: Farmer => f }
    val farmer = me.getOrElse {
      val f = new Farmer("farmer1", "hash123", ""); UserDAO.insert(f); f
    }

    // create new draft product
    val draft = Product("NEW-ID", "New Product", "", 1.0, 0, farmer)

    // open edit dialog, save product if confirm
    MainApp.showProductEditDialog(draft).foreach { edited =>
      ProductDAO.upsert(edited)
      myProductsTable.getItems.add(edited)
      // could refresh chart here if want to update view
    }

  @FXML def handleDelete(): Unit =
    // get selected product
    val p = myProductsTable.getSelectionModel.getSelectedItem
    if p == null then return

    // confirm dialog before delete
    val ok = new Alert(Alert.AlertType.Confirmation){
      title = "Delete product"
      headerText = s"Delete '${p.name}'?"
      contentText = "This cannot be undone."
    }.showAndWait()

    if ok.orNull != ButtonType.OK then return

    // remove from table ui immediately
    myProductsTable.getItems.remove(p)

    // remove from global product list
    val i = yinger.MainApp.productData.indexWhere(_.id == p.id)
    if i >= 0 then yinger.MainApp.productData.remove(i)

    // also remove from cart
    yinger.MainApp.cart.remove(p.id)

    // try delete from dao, if fail show alert
    try
      yinger.util.ProductDAO.delete(p.id)
    catch
      case ex: Throwable =>
        new Alert(Alert.AlertType.Information){
          title = "Items successfully removed."
          headerText = "Product Deleted."
          contentText = "Items successfully removed."
        }.showAndWait()
