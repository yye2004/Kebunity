package yinger

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.Includes.*
import scalafx.scene as sfx
import javafx.scene as jfx
import scalafx.collections.ObservableBuffer
import scalafx.scene.image.Image
import yinger.model.{Farmer, Product, Role, Cart}
import yinger.util.{Database, Validation}
import yinger.view.ProductEditDialogController
import yinger.view.ProductOverviewController
import yinger.view.RootLayoutController

object MainApp extends JFXApp3:

  // Root BorderPane loaded from FXML (use Option like your example)
  var rootPane: Option[jfx.layout.BorderPane] = None

  // Observable list for table binding
  val productData = new ObservableBuffer[Product]()

  // Store which role was chosen at Welcome screen
  var currentRole: Option[Role] = None

  // MainApp.scala (top-level vals/vars)
  val cart = new Cart

  override def start(): Unit =
    // Seed minimal data (1 farmer + some products)
    if (Database.users.isEmpty) {
      val demoFarmer = new Farmer("farmer1", "hash123", "Cameron Highland Farm")
      Database.addUser(demoFarmer)
      Database.products ++= Seq(
        Product("P1001", "Organic Carrot", "Sweet & crunchy", 4.50, 30, demoFarmer),
        Product("P1002", "Brown Rice", "Unpolished long-grain", 8.90, 45, demoFarmer),
        Product("P1003", "Organic Eco Brown Rice", "Unpolished brown long-grain", 10.90, 100, demoFarmer)
      )
    }

    productData.clear()
    productData ++= Database.products

    val rootResource = getClass.getResource("/yinger.view/RootLayout.fxml")
    val loader = new FXMLLoader(rootResource)
    loader.load()
    rootPane = Option(loader.getRoot[jfx.layout.BorderPane])

    stage = new PrimaryStage():
      title = "Kebunity (SDG2)"
      icons += new Image(getClass.getResource("/assets/logo.png").toExternalForm)
      scene = new sfx.Scene():
        root = rootPane.get
    // (optional icon) icons += new Image(getClass.getResource("/images/book.png").toExternalForm)
    showWelcome()
  end start

  def showWelcome(): Unit =
    val welcomeRes = getClass.getResource("/yinger.view/Welcome.fxml")
    val loader = new FXMLLoader(welcomeRes)
    loader.load()
    val pane = Option(loader.getRoot[jfx.layout.AnchorPane])
    rootPane.get.center = pane.get
  end showWelcome

  def showProductOverview(): Unit =
    val po = getClass.getResource("/yinger.view/ProductOverview.fxml")
    val l  = new FXMLLoader(po)
    l.load()
    val pane = Option(l.getRoot[jfx.layout.AnchorPane])
    rootPane.get.center = pane.get
  end showProductOverview

  /** Open the Product Edit dialog in a modal stage and return okClicked */
  def showProductEditDialog(product: Product): Boolean =
    val res    = getClass.getResource("/yinger.view/ProductEditDialog.fxml")
    val loader = new FXMLLoader(res)
    loader.load()
    val dlgRoot = Option(loader.getRoot[jfx.Parent])
    val ctrl    = loader.getController[ProductEditDialogController]

    val dlg = new scalafx.stage.Stage():
      initOwner(stage)
      initModality(scalafx.stage.Modality.ApplicationModal)
      title = "Edit Product"
      scene = new sfx.Scene():
        root = dlgRoot.get   // set the Scene's root Node

    ctrl.dialogStage = dlg
    ctrl.product = product
    dlg.showAndWait()
    ctrl.okClicked
  end showProductEditDialog

  def showCart(): Unit =
    val res = Option(getClass.getResource("/yinger.view/Cart.fxml"))
      .getOrElse(throw new IllegalStateException("Missing resource: /yinger/view/Cart.fxml"))
    val loader = new FXMLLoader(res)
    loader.load()
    val pane = Option(loader.getRoot[jfx.layout.AnchorPane]).get
    rootPane.get.center = pane