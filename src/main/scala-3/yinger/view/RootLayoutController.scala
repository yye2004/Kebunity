package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import yinger.MainApp
import javafx.scene.control.MenuItem

@FXML
class RootLayoutController:

  @FXML def handleExit(action: ActionEvent): Unit =
    System.exit(0)

  @FXML def handleHome(action: ActionEvent): Unit =
    MainApp.showProductOverview()

  @FXML def handleAbout(): Unit =
    MainApp.showAbout()

  @FXML private var muteItem: MenuItem = _

  @FXML def initialize(): Unit = {
    // set correct label at startup
    updateMuteText()
  }

  @FXML def handleToggleMute(): Unit = {
    MainApp.toggleMute()
    updateMuteText()
  }

  private def updateMuteText(): Unit = {
    if (muteItem != null) muteItem.setText(if (MainApp.isMuted) "Unmute" else "Mute")
  }