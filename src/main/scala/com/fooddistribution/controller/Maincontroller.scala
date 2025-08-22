package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.scene.control.Alert
import com.fooddistribution.model.FoodDistributionManager
import javafx.fxml.{FXML, FXMLLoader, Initializable}
import javafx.scene.control.{Button, Label}
import javafx.scene.layout.{AnchorPane, VBox}
import java.net.URL
import java.util.ResourceBundle
import scala.util.{Try, Success, Failure}

class MainController extends Initializable {

  @FXML private var contentArea: AnchorPane = _
  @FXML private var dashboardButton: Button = _
  @FXML private var foodManagementButton: Button = _
  @FXML private var distributionButton: Button = _
  @FXML private var reportsButton: Button = _

  private var manager: FoodDistributionManager = _
  private var currentView: String = "Dashboard" // Track current view for refresh

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("MainController initialized")
    // Load dashboard by default
    handleDashboard()
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in MainController")
  }

  // Make these methods public so RootLayoutController can call them
  @FXML
  def handleDashboard(): Unit = {
    try {
      currentView = "Dashboard"
      updateButtonStyles("dashboard")
      loadView("/fxml/Dashboard.fxml")
      println("Dashboard loaded successfully")
    } catch {
      case e: Exception =>
        println(s"Error loading Dashboard: ${e.getMessage}")
        showErrorAlert("Navigation Error", s"Could not load Dashboard: ${e.getMessage}")
    }
  }

  @FXML
  def handleFoodManagement(): Unit = {
    try {
      currentView = "FoodManagement"
      updateButtonStyles("foodManagement")
      loadView("/fxml/FoodManagement.fxml")
      println("Food Management loaded successfully")
    } catch {
      case e: Exception =>
        println(s"Error loading Food Management: ${e.getMessage}")
        showErrorAlert("Navigation Error", s"Could not load Food Management: ${e.getMessage}")
    }
  }

  @FXML
  def handleDistribution(): Unit = {
    try {
      currentView = "Distribution"
      updateButtonStyles("distribution")
      loadView("/fxml/Distribution.fxml")
      println("Distribution loaded successfully")
    } catch {
      case e: Exception =>
        println(s"Error loading Distribution: ${e.getMessage}")
        showErrorAlert("Navigation Error", s"Could not load Distribution: ${e.getMessage}")
    }
  }

  @FXML
  def handleReports(): Unit = {
    try {
      currentView = "Reports"
      updateButtonStyles("reports")
      loadView("/fxml/Reports.fxml")
      println("Reports loaded successfully")
    } catch {
      case e: Exception =>
        println(s"Error loading Reports: ${e.getMessage}")
        showErrorAlert("Navigation Error", s"Could not load Reports: ${e.getMessage}")
    }
  }

  // Method to refresh the current view (called from RootLayoutController)
  def refreshCurrentView(): Unit = {
    currentView match {
      case "Dashboard" => handleDashboard()
      case "FoodManagement" => handleFoodManagement()
      case "Distribution" => handleDistribution()
      case "Reports" => handleReports()
      case _ => handleDashboard() // Default fallback
    }
    println(s"Refreshed current view: $currentView")
  }

  private def loadView(fxmlPath: String): Unit = {
    Try {
      val loader = new FXMLLoader(getClass.getResource(fxmlPath))
      val view = loader.load[javafx.scene.Node]()  // Load as generic Node instead of AnchorPane

      // Pass the manager to the view controller if it exists
      Option(loader.getController[Any]) match {
        case Some(controller) =>
          // Try to set manager using reflection or specific methods
          controller match {
            case dashboardController: DashboardController =>
              dashboardController.setManager(manager)
            case foodController: FoodManagementController =>
              foodController.setManager(manager)
            case distributionController: DistributionController =>
              distributionController.setManager(manager)
            case reportsController: ReportsController =>
              reportsController.setManager(manager)
            case _ =>
              println(s"Unknown controller type: ${controller.getClass.getSimpleName}")
          }
        case None =>
          println("No controller found for view")
      }

      // Clear and add the new view
      contentArea.getChildren.clear()
      contentArea.getChildren.add(view)

      // Make the view fill the content area - handle different node types
      view match {
        case anchorPane: javafx.scene.layout.AnchorPane =>
          javafx.scene.layout.AnchorPane.setTopAnchor(anchorPane, 0.0)
          javafx.scene.layout.AnchorPane.setBottomAnchor(anchorPane, 0.0)
          javafx.scene.layout.AnchorPane.setLeftAnchor(anchorPane, 0.0)
          javafx.scene.layout.AnchorPane.setRightAnchor(anchorPane, 0.0)
        case scrollPane: javafx.scene.control.ScrollPane =>
          javafx.scene.layout.AnchorPane.setTopAnchor(scrollPane, 0.0)
          javafx.scene.layout.AnchorPane.setBottomAnchor(scrollPane, 0.0)
          javafx.scene.layout.AnchorPane.setLeftAnchor(scrollPane, 0.0)
          javafx.scene.layout.AnchorPane.setRightAnchor(scrollPane, 0.0)
        case tabPane: javafx.scene.control.TabPane =>
          javafx.scene.layout.AnchorPane.setTopAnchor(tabPane, 0.0)
          javafx.scene.layout.AnchorPane.setBottomAnchor(tabPane, 0.0)
          javafx.scene.layout.AnchorPane.setLeftAnchor(tabPane, 0.0)
          javafx.scene.layout.AnchorPane.setRightAnchor(tabPane, 0.0)
        case borderPane: javafx.scene.layout.BorderPane =>
          javafx.scene.layout.AnchorPane.setTopAnchor(borderPane, 0.0)
          javafx.scene.layout.AnchorPane.setBottomAnchor(borderPane, 0.0)
          javafx.scene.layout.AnchorPane.setLeftAnchor(borderPane, 0.0)
          javafx.scene.layout.AnchorPane.setRightAnchor(borderPane, 0.0)
        case vbox: javafx.scene.layout.VBox =>
          javafx.scene.layout.AnchorPane.setTopAnchor(vbox, 0.0)
          javafx.scene.layout.AnchorPane.setBottomAnchor(vbox, 0.0)
          javafx.scene.layout.AnchorPane.setLeftAnchor(vbox, 0.0)
          javafx.scene.layout.AnchorPane.setRightAnchor(vbox, 0.0)
        case _ =>
          // For any other node type, just anchor it
          javafx.scene.layout.AnchorPane.setTopAnchor(view, 0.0)
          javafx.scene.layout.AnchorPane.setBottomAnchor(view, 0.0)
          javafx.scene.layout.AnchorPane.setLeftAnchor(view, 0.0)
          javafx.scene.layout.AnchorPane.setRightAnchor(view, 0.0)
          println(s"Loaded view with root type: ${view.getClass.getSimpleName}")
      }

    } match {
      case Success(_) =>
        println(s"Successfully loaded view: $fxmlPath")
      case Failure(exception) =>
        println(s"Failed to load view $fxmlPath: ${exception.getMessage}")
        showFallbackView(fxmlPath)
    }
  }

  private def showFallbackView(failedPath: String): Unit = {
    try {
      contentArea.getChildren.clear()

      val errorLabel = new javafx.scene.control.Label(s"Could not load view: $failedPath")
      errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #d32f2f; -fx-alignment: center;")

      val errorPane = new javafx.scene.layout.VBox(errorLabel)
      errorPane.setStyle("-fx-alignment: center; -fx-spacing: 20px; -fx-padding: 50px;")

      contentArea.getChildren.add(errorPane)

      // Make the error pane fill the content area
      javafx.scene.layout.AnchorPane.setTopAnchor(errorPane, 0.0)
      javafx.scene.layout.AnchorPane.setBottomAnchor(errorPane, 0.0)
      javafx.scene.layout.AnchorPane.setLeftAnchor(errorPane, 0.0)
      javafx.scene.layout.AnchorPane.setRightAnchor(errorPane, 0.0)

    } catch {
      case e: Exception =>
        println(s"Error creating fallback view: ${e.getMessage}")
    }
  }

  private def updateButtonStyles(activeButton: String): Unit = {
    try {
      // Remove active style from all buttons
      Seq(dashboardButton, foodManagementButton, distributionButton, reportsButton)
        .filter(_ != null)
        .foreach { button =>
          button.getStyleClass.removeAll("nav-button-active")
          button.getStyleClass.add("nav-button")
        }

      // Add active style to the clicked button
      val buttonToActivate = activeButton match {
        case "dashboard" => dashboardButton
        case "foodManagement" => foodManagementButton
        case "distribution" => distributionButton
        case "reports" => reportsButton
        case _ => dashboardButton
      }

      if (buttonToActivate != null) {
        buttonToActivate.getStyleClass.removeAll("nav-button")
        buttonToActivate.getStyleClass.add("nav-button-active")
      }

    } catch {
      case e: Exception =>
        println(s"Error updating button styles: ${e.getMessage}")
    }
  }

  private def showErrorAlert(alertTitle: String, message: String): Unit = {
    Try {
      val alert = new Alert(Alert.AlertType.Error) {
        title = alertTitle
        headerText = None
        contentText = message
      }
      alert.showAndWait()
    }.recover {
      case e => println(s"Error showing alert: ${e.getMessage}")
    }
  }

  // Method to handle exit from MainWindow if needed (delegates to root layout)
  @FXML
  def handleExit(): Unit = {
    // This should not be called from MainWindow, but included for compatibility
    println("handleExit called from MainController - this should use the menu bar instead")
    javafx.application.Platform.exit()
  }

  // Cleanup method for application shutdown
  def cleanup(): Unit = {
    println("MainController cleanup completed")
    // Add any cleanup code here if needed
  }
}