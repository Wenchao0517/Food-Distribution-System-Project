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
  @FXML private var exitButton: Button = _
  @FXML private var quickStatsLabel: Label = _
  @FXML private var foodBanksStatsLabel: Label = _
  @FXML private var centersStatsLabel: Label = _
  @FXML private var volunteersStatsLabel: Label = _
  @FXML private var beneficiariesStatsLabel: Label = _

  private var manager: FoodDistributionManager = _

  // Store controller instances to avoid casting issues
  private var dashboardController: Option[DashboardController] = None
  private var foodManagementController: Option[FoodManagementController] = None
  private var distributionController: Option[DistributionController] = None
  private var reportsController: Option[ReportsController] = None

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    try {
      manager = new FoodDistributionManager()
      updateQuickStats()
      updateSidebarStats()
      println("MainController initialized successfully")
    } catch {
      case e: Exception =>
        println(s"Error initializing MainController: ${e.getMessage}")
        e.printStackTrace()
    }
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    updateQuickStats()
    updateSidebarStats()
    println("MainController loaded and manager set successfully")
  }

  private def updateQuickStats(): Unit = {
    Try {
      if (manager != null && quickStatsLabel != null) {
        val totalItems = manager.getAllFoods.length
        val expiringSoon = manager.getAllFoods.count(_.isExpiringSoon)
        quickStatsLabel.setText(s"Items: $totalItems | Expiring Soon: $expiringSoon")
        println("Quick stats updated successfully")
      }
    }.recover {
      case e => println(s"Error updating quick stats: ${e.getMessage}")
    }
  }

  private def updateSidebarStats(): Unit = {
    Try {
      if (manager != null) {
        // Update food banks count
        if (foodBanksStatsLabel != null) {
          val foodBanksCount = 3 // Sample data since we don't have actual food banks yet
          foodBanksStatsLabel.setText(s"Food Banks: $foodBanksCount")
        }

        // Update distribution centers count
        if (centersStatsLabel != null) {
          val centersCount = 3 // Sample data
          centersStatsLabel.setText(s"Distribution Centers: $centersCount")
        }

        // Update volunteers count
        if (volunteersStatsLabel != null) {
          val volunteersCount = 15 // Sample data
          volunteersStatsLabel.setText(s"Active Volunteers: $volunteersCount")
        }

        // Update beneficiaries count
        if (beneficiariesStatsLabel != null) {
          val beneficiariesCount = 4 // Sample data
          beneficiariesStatsLabel.setText(s"Beneficiaries: $beneficiariesCount")
        }

        println("Sidebar stats updated successfully")
      }
    }.recover {
      case e => println(s"Error updating sidebar stats: ${e.getMessage}")
    }
  }

  @FXML
  private def handleDashboard(): Unit = {
    loadDashboardView()
  }

  @FXML
  private def handleFoodManagement(): Unit = {
    loadFoodManagementView()
  }

  @FXML
  private def handleDistribution(): Unit = {
    loadDistributionView()
  }

  @FXML
  private def handleReports(): Unit = {
    loadReportsView()
  }

  @FXML
  private def handleExit(): Unit = {
    javafx.application.Platform.exit()
    println("Application shutdown complete")
  }

  // Specific loading methods for each view type
  private def loadDashboardView(): Unit = {
    Try {
      val loader = new FXMLLoader(getClass.getResource("/fxml/Dashboard.fxml"))
      val view = loader.load[javafx.scene.Node]()

      dashboardController = Option(loader.getController[DashboardController])
      dashboardController.foreach { controller =>
        controller.setManager(manager)
        println("Dashboard controller manager set successfully")
      }

      updateContentArea(view)
      println("Loaded view: Dashboard")
    }.recover {
      case e =>
        println(s"Error loading Dashboard view: ${e.getMessage}")
        showErrorView("Dashboard")
    }
  }

  private def loadFoodManagementView(): Unit = {
    Try {
      val loader = new FXMLLoader(getClass.getResource("/fxml/FoodManagement.fxml"))
      val view = loader.load[javafx.scene.Node]()

      foodManagementController = Option(loader.getController[FoodManagementController])
      foodManagementController.foreach { controller =>
        controller.setManager(manager)
        println("Food Management controller manager set successfully")
      }

      updateContentArea(view)
      println("Loaded view: Food Management")
    }.recover {
      case e =>
        println(s"Error loading Food Management view: ${e.getMessage}")
        showErrorView("Food Management")
    }
  }

  private def loadDistributionView(): Unit = {
    Try {
      val loader = new FXMLLoader(getClass.getResource("/fxml/Distribution.fxml"))
      val view = loader.load[javafx.scene.Node]()

      distributionController = Option(loader.getController[DistributionController])
      distributionController.foreach { controller =>
        controller.setManager(manager)
        println("Distribution controller manager set successfully")
      }

      updateContentArea(view)
      println("Loaded view: Distribution")
    }.recover {
      case e =>
        println(s"Error loading Distribution view: ${e.getMessage}")
        showErrorView("Distribution")
    }
  }

  private def loadReportsView(): Unit = {
    Try {
      val loader = new FXMLLoader(getClass.getResource("/fxml/Reports.fxml"))
      val view = loader.load[javafx.scene.Node]()

      reportsController = Option(loader.getController[ReportsController])
      reportsController.foreach { controller =>
        controller.setManager(manager)
        println("Reports controller manager set successfully")
      }

      updateContentArea(view)
      println("Loaded view: Reports & Analytics")
    }.recover {
      case e =>
        println(s"Error loading Reports view: ${e.getMessage}")
        showErrorView("Reports")
    }
  }

  private def updateContentArea(view: javafx.scene.Node): Unit = {
    Try {
      contentArea.getChildren.clear()
      contentArea.getChildren.add(view)

      // Anchor the view to fill the content area
      AnchorPane.setTopAnchor(view, 0.0)
      AnchorPane.setBottomAnchor(view, 0.0)
      AnchorPane.setLeftAnchor(view, 0.0)
      AnchorPane.setRightAnchor(view, 0.0)
    }.recover {
      case e => println(s"Error updating content area: ${e.getMessage}")
    }
  }

  private def showErrorView(viewName: String): Unit = {
    Try {
      val errorView = new VBox()
      val errorLabel = new Label(s"Error loading $viewName view")
      errorLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: red; -fx-padding: 20px;")
      errorView.getChildren.add(errorLabel)

      contentArea.getChildren.clear()
      contentArea.getChildren.add(errorView)

      AnchorPane.setTopAnchor(errorView, 0.0)
      AnchorPane.setBottomAnchor(errorView, 0.0)
      AnchorPane.setLeftAnchor(errorView, 0.0)
      AnchorPane.setRightAnchor(errorView, 0.0)
    }.recover {
      case e => println(s"Error showing error view: ${e.getMessage}")
    }
  }

  // Utility method to refresh current view
  def refreshCurrentView(): Unit = {
    updateQuickStats()
    updateSidebarStats()
    // Could implement view-specific refresh logic here
  }

  // Method to show alerts/notifications
  private def showAlert(title: String, message: String, alertType: Alert.AlertType = Alert.AlertType.Information): Unit = {
    Try {
      val alert = new Alert(alertType)
      alert.setTitle(title)
      alert.setHeaderText(null)
      alert.setContentText(message)
      alert.showAndWait()
    }.recover {
      case e => println(s"Error showing alert: ${e.getMessage}")
    }
  }

  // Cleanup method
  def cleanup(): Unit = {
    Try {
      dashboardController = None
      foodManagementController = None
      distributionController = None
      reportsController = None
      println("MainController cleanup completed")
    }.recover {
      case e => println(s"Error during cleanup: ${e.getMessage}")
    }
  }
}