package yinger.view

import javafx.fxml.FXML
import javafx.event.ActionEvent
import yinger.MainApp

@FXML
class RootLayoutController:

  @FXML def handleExit(action: ActionEvent): Unit =
    System.exit(0)

  @FXML def handleHome(action: ActionEvent): Unit =
    MainApp.showProductOverview()

  @FXML def handleAbout(): Unit =
    MainApp.showAbout()