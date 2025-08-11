package yinger.view

import javafx.fxml.FXML
import yinger.MainApp

class WelcomeController:

  @FXML
  def handleStart(): Unit =
    // Switch to the product overview
    MainApp.showProductOverview()
