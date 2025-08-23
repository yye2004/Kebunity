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
import yinger.util.{Database, Validation, ProductDAO, UserDAO}
import yinger.view.{ProductEditDialogController, ProductOverviewController, RootLayoutController, OrderConfirmationController}
import scalafx.scene.control.{Alert}
import scalafx.scene.control.Alert.AlertType

object MainApp extends JFXApp3:

  var rootPane: Option[jfx.layout.BorderPane] = None
  // keep reference to root controller
  var rootCtrl: Option[RootLayoutController]   = None

  // hold product list in memory
  val productData = new ObservableBuffer[Product]()
  // current user role
  var currentRole: Option[Role] = None
  // shared cart for shopping
  val cart = new Cart.Cart[Product]
  // store current login username
  var currentUsername: Option[String] = None

  // refresh menu after login/logout
  def refreshAccountMenu(): Unit =
    rootCtrl.foreach(_.refreshAccountMenu())

  // show welcome page
  def showWelcome(): Unit =
    val welcomeRes = getClass.getResource("/yinger.view/Welcome.fxml")
    val loader = new FXMLLoader(welcomeRes)
    loader.load()
    rootPane.get.center = loader.getRoot[jfx.Parent]
  end showWelcome

  // background music
  private var bgmPlayer: MediaPlayer = _
  private def startBgm(): Unit =
    val url =
      Option(getClass.getResource("/assets/bgm.m4a"))
        .orElse(Option(getClass.getClassLoader.getResource("assets/bgm.m4a")))
        .orNull
    if url == null then
      System.err.println("BGM not found on classpath at /assets/bgm.m4a"); return
    val media = new Media(url.toExternalForm)
    bgmPlayer = new MediaPlayer(media)
    bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE)
    bgmPlayer.setMute(false)
    bgmPlayer.setVolume(0.5)
    bgmPlayer.play()

  // app start point
  override def start(): Unit =
    // init database
    Database.setupDB()

    // seed demo user
    if (UserDAO.all().isEmpty) {
      val demoFarmer = new Farmer("farmer1", "hash123", "Cameron Highland Farm")
      UserDAO.insert(demoFarmer)
    }

    // seed demo products
    if (ProductDAO.all().isEmpty) {
      val f = UserDAO.find("farmer1").get.asInstanceOf[Farmer]
      ProductDAO.upsert(Product("P1001", "Organic Carrot", "Sweet & crunchy", 4.50, 30, f))
      ProductDAO.upsert(Product("P1002", "Brown Rice", "Unpolished long-grain", 8.90, 45, f))
      ProductDAO.upsert(Product("P1003", "Organic Eco Brown Rice", "Unpolished brown long-grain", 10.90, 100, f))
    }
    // seed demo orders
    yinger.util.OrderDAO.seedDemoOrdersForFarmer("farmer1", minRows = 24)

    // load product list
    productData.clear()
    productData ++= ProductDAO.all()

    // load main layout
    val rootResource = getClass.getResource("/yinger.view/RootLayout.fxml")
    val loader = new FXMLLoader(rootResource)
    loader.load()
    rootPane = Option(loader.getRoot[jfx.layout.BorderPane])
    rootCtrl = Option(loader.getController[RootLayoutController])

    // setup main stage
    stage = new PrimaryStage():
      title = "Kebunity (SDG2)"
      icons += new Image(getClass.getResource("/assets/logo.png").toExternalForm)
      scene = new sfx.Scene() { root = rootPane.get }
      startBgm()

    // apply stylesheet
    stage.scene().getStylesheets.add(
      getClass.getResource("/yinger.view/kebunity.css").toExternalForm
    )

    // open welcome screen
    showWelcome()
  end start

  // show product list
  def showProductOverview(): Unit =
    if (currentRole.isEmpty) { showLogin(); return }
    val po = getClass.getResource("/yinger.view/ProductOverview.fxml")
    val l = new FXMLLoader(po)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]
  end showProductOverview

  // open dialog for editing product
  def showProductEditDialog(product: Product): Option[Product] =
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

  // show shopping cart
  def showCart(): Unit =
    val res = Option(getClass.getResource("/yinger.view/Cart.fxml"))
      .getOrElse(throw new IllegalStateException("Missing resource: /yinger.view/Cart.fxml"))
    val loader = new FXMLLoader(res)
    loader.load()
    rootPane.get.center = loader.getRoot[jfx.layout.AnchorPane]

  // show login page
  def showLogin(): Unit =
    val res = getClass.getResource("/yinger.view/Login.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  // show signup page
  def showSignup(): Unit =
    val res = getClass.getResource("/yinger.view/Signup.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  // show farmer dashboard
  def showFarmerDashboard(): Unit =
    if (currentRole.isEmpty) { showLogin(); return }
    val res = getClass.getResource("/yinger.view/FarmerDashboard.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  // show order confirmation
  def showOrderConfirmation(os: OrderSummary): Unit =
    try
      val res = getClass.getResource("/yinger.view/OrderConfirmation.fxml")
      require(res != null, "Missing FXML: /yinger.view/OrderConfirmation.fxml (check folder + path)")
      val l = new FXMLLoader(res)
      l.load()
      val ctrl = l.getController[OrderConfirmationController]
      if ctrl == null then throw new IllegalStateException("Controller is null. Check fx:controller in FXML.")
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

  // show about page
  def showAbout(): Unit =
    val res = getClass.getResource("/yinger.view/About.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  // show profile page
  def showProfile(): Unit =
    val res = getClass.getResource("/yinger.view/Profile.fxml")
    require(res != null, "Missing FXML: /yinger.view/Profile.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  // show past orders
  def showOrderHistory(): Unit =
    if (currentUsername.isEmpty) { showLogin(); return }
    val res = getClass.getResource("/yinger.view/OrderHistory.fxml")
    val l = new FXMLLoader(res)
    l.load()
    rootPane.get.center = l.getRoot[jfx.layout.AnchorPane]

  // cleanup when app stop
  override def stopApp(): Unit =
    if bgmPlayer != null then
      bgmPlayer.stop()
      bgmPlayer.dispose()
      bgmPlayer = null

  // mute / unmute background music
  def toggleMute(): Unit =
    if bgmPlayer != null then bgmPlayer.setMute(!bgmPlayer.isMute)

  // check if muted
  def isMuted: Boolean =
    bgmPlayer != null && bgmPlayer.isMute
