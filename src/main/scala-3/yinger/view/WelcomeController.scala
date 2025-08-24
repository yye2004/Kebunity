package yinger.view

import javafx.fxml.FXML
import javafx.scene.layout.StackPane
import javafx.scene.media.{Media, MediaPlayer, MediaView}
import yinger.MainApp
import yinger.model.Role
import javafx.application.Platform

class WelcomeController:

  @FXML private var root: StackPane    = _
  @FXML private var bgVideo: MediaView = _

  // player ref
  private var player: MediaPlayer = _

  // init
  @FXML
  def initialize(): Unit =
    Platform.runLater(() => {
      val url = getClass.getResource("/assets/welcome.mp4")
      if url != null then
        val media  = new Media(url.toExternalForm)
        player     = new MediaPlayer(media)
        player.setCycleCount(MediaPlayer.INDEFINITE) // loop
        player.setAutoPlay(true)
        player.setMute(true)
        bgVideo.setMediaPlayer(player)
        bgVideo.setPreserveRatio(false)
        bgVideo.setMouseTransparent(true)

        // bind size
        if root != null then
          bgVideo.fitWidthProperty.bind(root.widthProperty)
          bgVideo.fitHeightProperty.bind(root.heightProperty)
    })

  // stop video
  @FXML
  private def stopVideo(): Unit =
    if player != null then
      try player.stop() finally player.dispose()

  // go customer
  @FXML
  def handleCustomer(): Unit =
    stopVideo()
    MainApp.currentRole = Some(Role.Customer)
    MainApp.showProductOverview()

  // go farmer
  @FXML
  def handleFarmer(): Unit =
    stopVideo()
    MainApp.currentRole = Some(Role.Farmer)
    MainApp.showProductOverview()

  // go login
  @FXML
  def handleLogin(): Unit =
    stopVideo()
    MainApp.showLogin()

  // go signup
  @FXML
  def handleSignup(): Unit =
    stopVideo()
    MainApp.showSignup()
