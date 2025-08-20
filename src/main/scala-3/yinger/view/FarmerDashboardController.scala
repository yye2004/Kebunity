package yinger.view

import javafx.fxml.FXML
import javafx.scene.control.{TableView, TableColumn, Label, Button}
import yinger.MainApp
import yinger.model.{Product, Farmer}
import yinger.util.{UserDAO, ProductDAO}
import scalafx.Includes._

class FarmerDashboardController:

  @FXML private var myProductsTable: TableView[Product]                  = _
  @FXML private var nameCol:  TableColumn[Product, String]               = _
  @FXML private var priceCol: TableColumn[Product, java.lang.Double]     = _
  @FXML private var stockCol: TableColumn[Product, java.lang.Integer]    = _
  @FXML private var farmerNameLabel: Label                                = _

  def initialize(): Unit =
    val me: Option[Farmer] =
      UserDAO.all().collectFirst { case f: Farmer => f }

    farmerNameLabel.setText(me.map(_.farmName).getOrElse("Unknown Farm"))

    // Filter products by this farmer (username match)
    val mine = ProductDAO.all().filter(p => me.exists(mf => p.farmer.username == mf.username))

    import scalafx.collections.ObservableBuffer
    myProductsTable.items = ObservableBuffer.from(mine)

    nameCol.setCellValueFactory (c => c.getValue.nameProp)
    priceCol.setCellValueFactory(c => c.getValue.priceProp.asObject())
    stockCol.setCellValueFactory(c => c.getValue.stockProp.asObject())

  @FXML def handleNew(): Unit    = MainApp.showProductOverview() // reuse overview dialogs
  @FXML def handleEdit(): Unit   = MainApp.showProductOverview()
  @FXML def handleDelete(): Unit = MainApp.showProductOverview()
