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

  @FXML def handleEdit(): Unit = {
    val selected = myProductsTable.getSelectionModel.getSelectedItem
    if selected == null then return
    MainApp.showProductEditDialog(selected).foreach { edited =>
      ProductDAO.upsert(edited)
      val idx = myProductsTable.getItems.indexOf(selected)
      if idx >= 0 then myProductsTable.getItems.set(idx, edited)
    }
  }

  @FXML def handleNew(): Unit = {
    val me: Option[Farmer] = UserDAO.all().collectFirst { case f: Farmer => f }
    val farmer = me.getOrElse {
      val f = new Farmer("farmer1", "hash123", ""); UserDAO.insert(f); f
    }
    val draft = Product("NEW-ID", "New Product", "", 1.0, 0, farmer)
    MainApp.showProductEditDialog(draft).foreach { edited =>
      ProductDAO.upsert(edited)
      myProductsTable.getItems.add(edited)
    }
  }

  @FXML def handleDelete(): Unit = {
    val selected = myProductsTable.getSelectionModel.getSelectedItem
    if selected == null then return
    ProductDAO.delete(selected.id)
    myProductsTable.getItems.remove(selected)
  }
