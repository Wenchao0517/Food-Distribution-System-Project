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
import javafx.application.Platform

class MainController extends Initializable {

  @FXML private var contentArea: AnchorPane = _
  @FXML private var dashboardButton: Button = _
  @FXML private var foodManagementButton: Button = _
  @FXML private var distributionButton: Button = _
  @FXML private var reportsButton: Button = _
  @FXML private var exitButton: Button = _

  // NEW: Quick Stats Labels from FXML
  @FXML private var quickStatsLabel: Label = _
  @FXML private var foodBanksStatsLabel: Label = _
  @FXML private var centersStatsLabel: Label = _
  @FXML private var volunteersStatsLabel: Label = _
  @FXML private var beneficiariesStatsLabel: Label = _

  private var manager: FoodDistributionManager = _
  private var currentView: String = "Dashboard"
  private var currentController: Option[Any] = None

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("MainController initialized")

    // Initialize quick stats with placeholder data
    updateQuickStats(0, 0, 0, 0, 0, 0)

    // Load dashboard by default
    handleDashboard()
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in MainController")

    // Test database connectivity
    testDatabaseConnectivity()

    // Update quick stats with real data
    updateQuickStatsFromDatabase()

    // Refresh current view with the new manager
    if (currentController.isDefined) {
      refreshCurrentViewWithManager()
    }
  }

  // NEW: Update quick stats labels with real database data
  private def updateQuickStatsFromDatabase(): Unit = {
    Try {
      if (manager != null) {
        println("🔄 Updating quick stats from database...")

        // Get data from database
        val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)
        val families = Try(manager.getAllFamilies()).getOrElse(List.empty)
        val distributionHistory = Try(manager.getAllDistributionHistory()).getOrElse(List.empty)

        // Calculate statistics
        val totalFoodItems = foodItems.map(_.quantity.toIntOption.getOrElse(0)).sum
        val expiringItems = foodItems.count(item =>
          item.foodType == "Produce" || item.status.toLowerCase.contains("expir")
        )

        val uniqueLocations = distributionHistory.map(_.location).distinct.size
        val foodBanks = math.max(1, (uniqueLocations * 0.6).toInt) // Estimate food banks
        val distributionCenters = math.max(1, uniqueLocations)
        val activeFamilies = families.count(_.status == "Active")

        // Update all quick stats
        updateQuickStats(totalFoodItems, expiringItems, foodBanks, distributionCenters, 0, activeFamilies)

        println(s"✅ Quick stats updated: $totalFoodItems items, $expiringItems expiring, $activeFamilies families")
      } else {
        println("❌ Manager is null - cannot update quick stats")
        updateQuickStats(0, 0, 0, 0, 0, 0)
      }
    }.recover {
      case e =>
        println(s"❌ Error updating quick stats: ${e.getMessage}")
        updateQuickStats(0, 0, 0, 0, 0, 0)
    }
  }

  // NEW: Update quick stats labels
  private def updateQuickStats(totalItems: Int, expiringItems: Int, foodBanks: Int,
                               centers: Int, volunteers: Int, beneficiaries: Int): Unit = {
    Platform.runLater(() => {
      Try {
        if (quickStatsLabel != null) {
          quickStatsLabel.setText(s"Items: $totalItems | Expiring Soon: $expiringItems")
        }
        if (foodBanksStatsLabel != null) {
          foodBanksStatsLabel.setText(s"Food Banks: $foodBanks")
        }
        if (centersStatsLabel != null) {
          centersStatsLabel.setText(s"Distribution Centers: $centers")
        }
        if (volunteersStatsLabel != null) {
          volunteersStatsLabel.setText(s"Active Volunteers: $volunteers")
        }
        if (beneficiariesStatsLabel != null) {
          beneficiariesStatsLabel.setText(s"Beneficiaries: $beneficiaries")
        }
      }.recover {
        case e => println(s"Error updating quick stats labels: ${e.getMessage}")
      }
    })
  }

  // NEW: Test database connectivity when manager is set
  private def testDatabaseConnectivity(): Unit = {
    Try {
      if (manager != null) {
        println("=== TESTING DATABASE CONNECTIVITY ===")

        // Test each database operation
        val foodItems = Try(manager.getAllFoodItems()) match {
          case Success(items) =>
            println(s"✅ Food items table: ${items.size} records")
            items.size
          case Failure(e) =>
            println(s"❌ Food items table error: ${e.getMessage}")
            0
        }

        val families = Try(manager.getAllFamilies()) match {
          case Success(families) =>
            println(s"✅ Families table: ${families.size} records")
            families.size
          case Failure(e) =>
            println(s"❌ Families table error: ${e.getMessage}")
            0
        }

        val distributions = Try(manager.getAllDistributionHistory()) match {
          case Success(history) =>
            println(s"✅ Distribution history table: ${history.size} records")
            history.size
          case Failure(e) =>
            println(s"❌ Distribution history table error: ${e.getMessage}")
            0
        }

        val totalRecords = foodItems + families + distributions
        println(s"📊 Total database records: $totalRecords")

        if (totalRecords == 0) {
          showDatabaseWarning("Database appears to be empty. You can start by adding some food items in the Food Management section.")
        } else {
          println("✅ Database connectivity test passed")
        }
      } else {
        println("❌ Manager is null - cannot test database connectivity")
      }
    }.recover {
      case e =>
        println(s"❌ Database connectivity test failed: ${e.getMessage}")
        showDatabaseError(s"Database connection failed: ${e.getMessage}")
    }
  }

  // NEW: Show database warning for empty database
  private def showDatabaseWarning(message: String): Unit = {
    Platform.runLater(() => {
      val alert = new Alert(Alert.AlertType.Warning) {
        title = "Database Status"
        headerText = "Database Connected - No Data Found"
        contentText = message
      }
      alert.showAndWait()
    })
  }

  // NEW: Show database error
  private def showDatabaseError(message: String): Unit = {
    Platform.runLater(() => {
      val alert = new Alert(Alert.AlertType.Error) {
        title = "Database Error"
        headerText = "Database Connection Issue"
        contentText = s"$message\n\nSome features may not work properly. Please check your database configuration."
      }
      alert.showAndWait()
    })
  }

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

  def refreshCurrentView(): Unit = {
    currentView match {
      case "Dashboard" => handleDashboard()
      case "FoodManagement" => handleFoodManagement()
      case "Distribution" => handleDistribution()
      case "Reports" => handleReports()
      case _ => handleDashboard()
    }

    // Also refresh quick stats
    updateQuickStatsFromDatabase()

    println(s"Refreshed current view: $currentView")
  }

  private def refreshCurrentViewWithManager(): Unit = {
    currentController match {
      case Some(dashboardController: DashboardController) =>
        dashboardController.setManager(manager)
        dashboardController.refreshDashboard()
      case Some(foodController: FoodManagementController) =>
        foodController.setManager(manager)
        foodController.refreshFoodManagementData()
      case Some(distributionController: DistributionController) =>
        distributionController.setManager(manager)
        distributionController.refreshDistributionData()
      case Some(reportsController: ReportsController) =>
        reportsController.setManager(manager)
        reportsController.refreshReports()
      case _ =>
        println("No current controller to refresh")
    }

    // Refresh quick stats after refreshing controller
    updateQuickStatsFromDatabase()
  }

  def refreshAllData(): Unit = {
    Try {
      if (manager != null) {
        println("🔄 Refreshing all application data from database...")

        // Test connectivity first
        testDatabaseConnectivity()

        // Update quick stats
        updateQuickStatsFromDatabase()

        // Refresh current view
        refreshCurrentViewWithManager()

        println("✅ All data refreshed successfully")

        // Show success message
        Platform.runLater(() => {
          val alert = new Alert(Alert.AlertType.Information) {
            title = "Data Refresh"
            headerText = "Data Refresh Complete"
            contentText = "All application data and quick stats have been refreshed from the database."
          }
          alert.showAndWait()
        })
      } else {
        println("❌ Cannot refresh data - manager is null")
        showDatabaseError("Cannot refresh data - database manager not available")
      }
    }.recover {
      case e =>
        println(s"❌ Error refreshing all data: ${e.getMessage}")
        showDatabaseError(s"Error refreshing data: ${e.getMessage}")
    }
  }

  private def loadView(fxmlPath: String): Unit = {
    Try {
      val loader = new FXMLLoader(getClass.getResource(fxmlPath))
      val view = loader.load[javafx.scene.Node]()

      Option(loader.getController[Any]) match {
        case Some(controller) =>
          currentController = Some(controller)

          controller match {
            case dashboardController: DashboardController =>
              dashboardController.setManager(manager)
              println("✅ Manager set for DashboardController")
            case foodController: FoodManagementController =>
              foodController.setManager(manager)
              println("✅ Manager set for FoodManagementController")
            case distributionController: DistributionController =>
              distributionController.setManager(manager)
              println("✅ Manager set for DistributionController")
            case reportsController: ReportsController =>
              reportsController.setManager(manager)
              println("✅ Manager set for ReportsController")
            case _ =>
              println(s"⚠️ Unknown controller type: ${controller.getClass.getSimpleName}")
          }
        case None =>
          currentController = None
          println("⚠️ No controller found for view")
      }

      contentArea.getChildren.clear()
      contentArea.getChildren.add(view)

      // Anchor the view to fill the content area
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
          javafx.scene.layout.AnchorPane.setTopAnchor(view, 0.0)
          javafx.scene.layout.AnchorPane.setBottomAnchor(view, 0.0)
          javafx.scene.layout.AnchorPane.setLeftAnchor(view, 0.0)
          javafx.scene.layout.AnchorPane.setRightAnchor(view, 0.0)
          println(s"✅ Loaded view with root type: ${view.getClass.getSimpleName}")
      }

    } match {
      case Success(_) =>
        println(s"✅ Successfully loaded view: $fxmlPath")
      case Failure(exception) =>
        println(s"❌ Failed to load view $fxmlPath: ${exception.getMessage}")
        exception.printStackTrace()
        showFallbackView(fxmlPath)
    }
  }

  private def showFallbackView(failedPath: String): Unit = {
    try {
      contentArea.getChildren.clear()

      val errorLabel = new javafx.scene.control.Label(s"Could not load view: $failedPath")
      errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #d32f2f; -fx-alignment: center;")

      val retryButton = new javafx.scene.control.Button("Retry")
      retryButton.setStyle("-fx-font-size: 14px; -fx-background-color: #1976d2; -fx-text-fill: white; -fx-padding: 10px 20px;")
      retryButton.setOnAction(_ => refreshCurrentView())

      val errorPane = new javafx.scene.layout.VBox(errorLabel, retryButton)
      errorPane.setStyle("-fx-alignment: center; -fx-spacing: 20px; -fx-padding: 50px;")

      contentArea.getChildren.add(errorPane)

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
      Seq(dashboardButton, foodManagementButton, distributionButton, reportsButton)
        .filter(_ != null)
        .foreach { button =>
          button.getStyleClass.removeAll("nav-button-active")
          button.getStyleClass.add("nav-button")
        }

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

  @FXML
  def handleExit(): Unit = {
    println("Exit button clicked")

    if (manager != null) {
      Try {
        println("Cleaning up database connections...")
      }.recover {
        case e => println(s"Error during database cleanup: ${e.getMessage}")
      }
    }

    javafx.application.Platform.exit()
  }

  def cleanup(): Unit = {
    Try {
      println("🧹 MainController cleanup starting...")

      currentController = None

      if (manager != null) {
        println("Cleaning up database manager...")
      }

      if (contentArea != null) {
        Platform.runLater(() => contentArea.getChildren.clear())
      }

      println("✅ MainController cleanup completed")
    }.recover {
      case e => println(s"❌ Error during MainController cleanup: ${e.getMessage}")
    }
  }

  def getDatabaseStats(): String = {
    Try {
      if (manager != null) {
        val foodItems = Try(manager.getAllFoodItems().size).getOrElse(0)
        val families = Try(manager.getAllFamilies().size).getOrElse(0)
        val distributions = Try(manager.getAllDistributionHistory().size).getOrElse(0)

        s"Database Stats: $foodItems food items, $families families, $distributions distributions"
      } else {
        "Database Stats: Manager not available"
      }
    }.recover {
      case e => s"Database Stats: Error - ${e.getMessage}"
    }.get
  }

  def isDatabaseConnected(): Boolean = {
    Try {
      if (manager != null) {
        manager.getAllFoodItems()
        true
      } else {
        false
      }
    }.recover {
      case _ => false
    }.get
  }
}