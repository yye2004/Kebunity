package yinger

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.Includes.*
import scalafx.scene as sfx
import javafx.scene as jfx
import scalafx.collections.ObservableBuffer
import scalafx.scene.image.Image
import javafx.scene.media.{Media, MediaPlayer}
import yinger.model.{Farmer, Product, Role, Cart, OrderSummary, User}
import yinger.util.{Database, Validation,ProductDAO, UserDAO}
import yinger.view.ProductEditDialogController
import yinger.view.ProductOverviewController
import yinger.view.RootLayoutController
import yinger.view.OrderConfirmationController
import scalafx.scene.control.{Alert}
import scalafx.scene.control.Alert.AlertType

object MainApp extends JFXApp3:

  // Root BorderPane loaded from FXML (use Option like your example)
  var rootPane: Option[jfx.layout.BorderPane] = None

  // Observable list for table binding
  val productData = new ObservableBuffer[Product]()

  // Store which role was chosen at Welcome screen
  var currentRole: Option[Role] = None

  // MainApp.scala (top-level vals/vars)
  val cart = new Cart

  // inside object MainApp:
  var currentUsername: Option[String] = None


  def showWelcome(): Unit =
    val welcomeRes = getClass.getResource("/yinger.view/Welcome.fxml")
    val loader = new FXMLLoader(welcomeRes)
    loader.load()
    val pane = Option(loader.getRoot[jfx.layout.AnchorPane])
    rootPane.get.center = loader.getRoot[jfx.Parent]
  end showWelcome

  private var bgmPlayer: MediaPlayer = _
  private def startBgm(): Unit = {
    // Find the resource on classpath (works from IDE and packaged JAR)
    val url =
      Option(getClass.getResource("/assets/bgm.m4a"))
        .orElse(Option(getClass.getClassLoader.getResource("assets/bgm.m4a")))
        .orNull

    if (url == null) {
      System.err.println("BGM not found on classpath at /assets/bgm.m4a")
      return
    }


    val media = new Media(url.toExternalForm)

    bgmPlayer = new MediaPlayer(media)
    bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE) // loop forever
    bgmPlayer.setMute(false)
    bgmPlayer.setVolume(0.3) // set high first; you can lower later
    bgmPlayer.play()

  }



  override def start(): Unit =
    // Seed minimal data (1 farmer + some products)
    Database.setupDB()

    // Seed a demo farmer & some products only if DB is empty
    if (UserDAO.all().isEmpty) {
      val demoFarmer = new Farmer("farmer1", "hash123", "Cameron Highland Farm")
      UserDAO.insert(demoFarmer)
    }
    if (ProductDAO.all().isEmpty) {
      val f = UserDAO.find("farmer1").get.asInstanceOf[Farmer]
      ProductDAO.upsert(Product("P1001", "Organic Carrot", "Sweet & crunchy", 4.50, 30, f))
      ProductDAO.upsert(Product("P1002", "Brown Rice", "Unpolished long-grain", 8.90, 45, f))
      ProductDAO.upsert(Product("P1003", "Organic Eco Brown Rice", "Unpolished brown long-grain", 10.90, 100, f))
    }

    productData.clear()
    productData ++= ProductDAO.all()

    val rootResource = getClass.getResource("/yinger.view/RootLayout.fxml")
    val loader = new FXMLLoader(rootResource)
    loader.load()
    rootPane = Option(loader.getRoot[jfx.layout.BorderPane])

    stage = new PrimaryStage():
      title = "Kebunity (SDG2)"
      icons += new Image(getClass.getResource("/assets/logo.png").toExternalForm)
      scene = new sfx.Scene() {
        root = rootPane.get
      }
      startBgm()
    stage.scene().getStylesheets.add(
      getClass.getResource("/yinger.view/kebunity.css").toExternalForm
    )
    showWelcome()
  end start



  def showProductOverview(): Unit =
    if (currentRole.isEmpty) {
      showLogin(); return
    } // guard
    val po = getClass.getResource("/yinger.view/ProductOverview.fxml")
    val l = new FXMLLoader(po);
    l.load()
    val pane = Option(l.getRoot[jfx.layout.AnchorPane])
    rootPane.get.center = pane.get
  end showProductOverview

  /** Open the Product Edit dialog in a modal stage and return okClicked */
  def showProductEditDialog(product: Product): Option[Product] = {
    val res    = getClass.getResource("/yinger.view/ProductEditDialog.fxml")
    val loader = new FXMLLoader(res)
    loader.load()
    val dlgRoot = Option(loader.getRoot[jfx.Parent])
    val ctrl    = loader.getController[ProductEditDialogController]

    val dlg = new scalafx.stage.Stage():
      initOwner(stage)
      initModality(scalafx.stage.Modality.ApplicationModal)
      title = "Edit Product"
      icons += new Image(getClass.getResource("/assets/logo.png").toExternalForm)
      scene = new sfx.Scene():
        root = dlgRoot.get
        stylesheets += getClass.getResource("/yinger.view/kebunity.css").toExternalForm

    ctrl.dialogStage = dlg
    ctrl.product = product
    dlg.showAndWait()
    if ctrl.okClicked then Some(ctrl.product) else None
  }

  def showCart(): Unit =
    val res = Option(getClass.getResource("/yinger.view/Cart.fxml"))
      .getOrElse(throw new IllegalStateException("Missing resource: /yinger.view/Cart.fxml"))
    val loader = new FXMLLoader(res)
    loader.load()
    val pane = Option(loader.getRoot[jfx.layout.AnchorPane]).get
    rootPane.get.center = pane

  def showLogin(): Unit = {
    val res = getClass.getResource("/yinger.view/Login.fxml")
    val l = new FXMLLoader(res);
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]
  }

  def showSignup(): Unit = {
    val res = getClass.getResource("/yinger.view/Signup.fxml")
    val l = new FXMLLoader(res);
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]
  }

  def showFarmerDashboard(): Unit = {
    if (currentRole.isEmpty) {
      showLogin();
      return
    } // guard
    val res = getClass.getResource("/yinger.view/FarmerDashboard.fxml")
    val l = new FXMLLoader(res);
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]
  }

  def showOrderConfirmation(os: OrderSummary): Unit =
    try
      val res = getClass.getResource("/yinger.view/OrderConfirmation.fxml")
      require(res != null, "Missing FXML: /yinger.view/OrderConfirmation.fxml (check folder + path)")
      val l = new FXMLLoader(res)
      l.load()
      val ctrl = l.getController[OrderConfirmationController]
      if ctrl == null then
        throw new IllegalStateException("Controller is null. Check fx:controller in FXML.")
      ctrl.setOrderSummary(os)
      rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]
    catch
      case ex: Throwable =>
        new Alert(AlertType.Error) {
          title = "Order Confirmation Error"
          headerText = "Could not open the confirmation page"
          contentText = s"${ex.getClass.getSimpleName}: ${ex.getMessage}"
        }.showAndWait()
        ex.printStackTrace()

  def showAbout(): Unit =
    val res = getClass.getResource("/yinger.view/About.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  def showProfile(): Unit =
    val res = getClass.getResource("/yinger.view/Profile.fxml")
    require(res != null, "Missing FXML: /yinger.view/Profile.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  // in object MainApp
  def showOrderHistory(): Unit = {
    if (currentUsername.isEmpty) {
      showLogin(); return
    }
    val res = getClass.getResource("/yinger.view/OrderHistory.fxml")
    val l = new javafx.fxml.FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[javafx.scene.layout.AnchorPane]
  }

  override def stopApp(): Unit = {
    if (bgmPlayer != null) {
      bgmPlayer.stop()
      bgmPlayer.dispose()
      bgmPlayer = null
    }
  }

  def toggleMute(): Unit =
    if (bgmPlayer != null) bgmPlayer.setMute(!bgmPlayer.isMute)

  def isMuted: Boolean =
    bgmPlayer != null && bgmPlayer.isMute