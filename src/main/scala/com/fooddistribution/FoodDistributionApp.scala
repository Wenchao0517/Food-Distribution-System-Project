package com.fooddistribution

import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.scene.Parent
import scalafx.Includes._
import javafx.fxml.FXMLLoader
import javafx.scene.layout.BorderPane
import com.fooddistribution.controller.{MainController, RootLayoutController}
import com.fooddistribution.model.FoodDistributionManager

object FoodDistributionApp extends JFXApp3 {

  private var manager: FoodDistributionManager = _
  private var rootLayoutController: RootLayoutController = _
  private var mainController: MainController = _

  override def start(): Unit = {
    try {
      // Initialize the food distribution manager with database
      manager = new FoodDistributionManager()

      // Connect to database and initialize
      val dbConnected = manager.initialize()
      if (dbConnected) {
        println("Database connection established successfully")
        // Initialize sample data if needed
        manager.initializeSampleData()
      } else {
        println("Warning: Running without database connection")
      }

      // Load the root layout (with menu bar)
      val rootLayout = loadRootLayout()

      // Set up the primary stage
      stage = new PrimaryStage {
        title = "Food Distribution Management System"
        scene = new Scene {
          root = rootLayout
        }
        width = 1200
        height = 800
        resizable = true
        minWidth = 1000
        minHeight = 700
      }

      // Set the primary stage in root layout controller
      if (rootLayoutController != null) {
        rootLayoutController.setPrimaryStage(stage)
        rootLayoutController.setManager(manager)
      }

      // Load the main window content into the center of the root layout
      loadMainWindowIntoRootLayout()

      // Handle application shutdown
      stage.onCloseRequest = _ => {
        println("Application shutdown initiated...")
        cleanup()
        println("Application shutdown complete")
        System.exit(0)
      }

      // Center the window on screen
      stage.centerOnScreen()

      println("Food Distribution Management System started successfully with database integration")

    } catch {
      case e: Exception =>
        println(s"Error starting application: ${e.getMessage}")
        e.printStackTrace()
        cleanup()
        System.exit(1)
    }
  }

  private def loadRootLayout(): Parent = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/fxml/RootLayout.fxml"))

      // Load as JavaFX Parent first
      val javaFXRoot = loader.load[javafx.scene.Parent]()

      // Convert to ScalaFX Parent using implicit conversion
      val root: Parent = javaFXRoot

      // Get the root layout controller
      rootLayoutController = loader.getController[RootLayoutController]
      if (rootLayoutController != null) {
        println("RootLayoutController loaded successfully")
      } else {
        println("Warning: RootLayoutController is null")
      }

      root
    } catch {
      case e: Exception =>
        println(s"Error loading RootLayout: ${e.getMessage}")
        e.printStackTrace()
        throw e
    }
  }

  private def loadMainWindowIntoRootLayout(): Unit = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/fxml/MainWindow.fxml"))

      // Load the main window content
      val mainWindowContent = loader.load[javafx.scene.Parent]()

      // Get the main controller
      mainController = loader.getController[MainController]
      if (mainController != null) {
        mainController.setManager(manager)
        println("MainController loaded and manager set successfully")
      } else {
        println("Warning: MainController is null")
      }

      // Link the controllers so they can communicate
      if (rootLayoutController != null && mainController != null) {
        rootLayoutController.setMainController(mainController)
        println("Controllers linked successfully")
      }

      // Get the root BorderPane and set the main content in the center
      val scene = stage.scene.value
      val rootNode = scene.root.value.delegate

      if (rootNode.isInstanceOf[javafx.scene.layout.BorderPane]) {
        val borderPane = rootNode.asInstanceOf[javafx.scene.layout.BorderPane]
        borderPane.setCenter(mainWindowContent)

        // Set the BorderPane reference in the controller
        if (rootLayoutController != null) {
          rootLayoutController.setRootLayout(borderPane)
        }

        println("Main window content loaded into root layout center")
      } else {
        println("Warning: Root node is not a BorderPane")
      }

    } catch {
      case e: Exception =>
        println(s"Error loading MainWindow into root layout: ${e.getMessage}")
        e.printStackTrace()
    }
  }

  // Enhanced cleanup method with database cleanup
  override def stopApp(): Unit = {
    cleanup()
  }

  private def cleanup(): Unit = {
    try {
      println("Cleaning up application resources...")

      // Cleanup main controller
      if (mainController != null) {
        mainController.cleanup()
      }

      // Cleanup database connections
      if (manager != null) {
        manager.cleanup()
      }

      println("Application cleanup completed successfully")
    } catch {
      case e: Exception =>
        println(s"Error during cleanup: ${e.getMessage}")
        e.printStackTrace()
    }
  }
}