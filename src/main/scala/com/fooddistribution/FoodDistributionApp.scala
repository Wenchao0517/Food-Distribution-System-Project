package com.fooddistribution

import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes._
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import com.fooddistribution.controller.MainController
import com.fooddistribution.model.FoodDistributionManager

object FoodDistributionApp extends JFXApp3 {

  private var manager: FoodDistributionManager = _

  override def start(): Unit = {
    // Initialize the food distribution manager
    manager = new FoodDistributionManager()

    // TODO: Add sample data later
    // MalaysianFoodData.setupSampleData(manager)

    // Set up the primary stage
    stage = new PrimaryStage {
      title = "Food Distribution Management System"
      scene = new Scene {
        root = loadMainWindow()
      }
      width = 1200
      height = 800
      resizable = true
    }

    // Handle application shutdown
    stage.onCloseRequest = _ => {
      println("Application shutdown complete")
      System.exit(0)
    }
  }

  private def loadMainWindow(): Parent = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/fxml/MainWindow.fxml"))
      val root: Parent = loader.load()

      // Get the controller and set the manager
      val controller = loader.getController[MainController]
      if (controller != null) {
        controller.setManager(manager)
        println("MainController loaded and manager set successfully")
      } else {
        println("Warning: MainController is null")
      }

      root
    } catch {
      case e: Exception =>
        println(s"Error loading MainWindow: ${e.getMessage}")
        e.printStackTrace()
        throw e
    }
  }
}