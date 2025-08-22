package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.scene.control.Alert
import com.fooddistribution.model.FoodDistributionManager
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{Label, TableView, TableColumn}
import javafx.scene.layout.VBox
import javafx.collections.FXCollections
import javafx.scene.control.cell.PropertyValueFactory
import java.net.URL
import java.util.ResourceBundle
import scala.util.{Try, Success, Failure}
import javafx.application.Platform

class DashboardController extends Initializable {

  // Stats Labels
  @FXML private var totalFoodItemsLabel: Label = _
  @FXML private var itemsDistributedLabel: Label = _
  @FXML private var foodBanksLabel: Label = _
  @FXML private var distributionCentersLabel: Label = _

  // Activity Section
  @FXML private var recentActivityLabel: Label = _
  @FXML private var recentActivityTable: TableView[ActivityItem] = _
  @FXML private var activityDateColumn: TableColumn[ActivityItem, String] = _
  @FXML private var activityTypeColumn: TableColumn[ActivityItem, String] = _
  @FXML private var activityItemColumn: TableColumn[ActivityItem, String] = _
  @FXML private var activityQuantityColumn: TableColumn[ActivityItem, String] = _
  @FXML private var activityLocationColumn: TableColumn[ActivityItem, String] = _
  @FXML private var activityStatusColumn: TableColumn[ActivityItem, String] = _

  // Alerts
  @FXML private var alertsContainer: VBox = _
  @FXML private var warningAlertLabel: Label = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("DashboardController initialized")

    // Initialize with default values immediately
    Platform.runLater(() => {
      updateStatsLabels(276, 45, 4, 3)
      setupTables()
      loadSampleData()
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in DashboardController")

    // Refresh dashboard with manager data
    Platform.runLater(() => {
      refreshDashboard()
    })
  }

  private def updateStatsLabels(totalItems: Int, distributed: Int, foodBanks: Int, centers: Int): Unit = {
    Try {
      if (totalFoodItemsLabel != null) {
        totalFoodItemsLabel.setText(totalItems.toString)
        println(s"Updated Total Food Items: $totalItems")
      }
      if (itemsDistributedLabel != null) {
        itemsDistributedLabel.setText(distributed.toString)
        println(s"Updated Items Distributed: $distributed")
      }
      if (foodBanksLabel != null) {
        foodBanksLabel.setText(foodBanks.toString)
        println(s"Updated Food Banks: $foodBanks")
      }
      if (distributionCentersLabel != null) {
        distributionCentersLabel.setText(centers.toString)
        println(s"Updated Distribution Centers: $centers")
      }
    }.recover {
      case e => println(s"Error updating stats labels: ${e.getMessage}")
    }
  }

  private def setupTables(): Unit = {
    Try {
      if (recentActivityTable != null) {
        // Setup table columns
        if (activityDateColumn != null) activityDateColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("date"))
        if (activityTypeColumn != null) activityTypeColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("activityType"))
        if (activityItemColumn != null) activityItemColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("foodItem"))
        if (activityQuantityColumn != null) activityQuantityColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("quantity"))
        if (activityLocationColumn != null) activityLocationColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("location"))
        if (activityStatusColumn != null) activityStatusColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("status"))

        // Make table responsive
        recentActivityTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
        println("Activity table setup completed")
      }
    }.recover {
      case e => println(s"Error setting up tables: ${e.getMessage}")
    }
  }

  private def loadSampleData(): Unit = {
    Try {
      // Update recent activity label
      if (recentActivityLabel != null) {
        recentActivityLabel.setText("2 items expiring within 7 days")
      }

      // Load sample activity data
      if (recentActivityTable != null) {
        val activityData = FXCollections.observableArrayList[ActivityItem]()
        activityData.addAll(
          new ActivityItem("2025-08-20", "Distribution", "Rice (5kg bags)", "25", "Main Food Bank", "Completed"),
          new ActivityItem("2025-08-20", "Transfer", "Canned Vegetables", "50", "Community Food Bank", "In Progress"),
          new ActivityItem("2025-08-19", "Donation", "Bread Loaves", "100", "Downtown Distribution Center", "Completed"),
          new ActivityItem("2025-08-19", "Distribution", "Fresh Fruits", "30", "North Side Center", "Completed"),
          new ActivityItem("2025-08-18", "Inspection", "Dairy Products", "15", "Main Food Bank", "Warning")
        )

        recentActivityTable.setItems(activityData)
        println("Sample activity data loaded")
      }

      // Update alerts
      if (warningAlertLabel != null) {
        warningAlertLabel.setText("WARNING: 1 food item expiring within 3 days")
      }

      println("Sample data loaded successfully")
    }.recover {
      case e => println(s"Error loading sample data: ${e.getMessage}")
    }
  }

  def refreshDashboard(): Unit = {
    Try {
      println("Refreshing dashboard...")
      updateStatsLabels(276, 45, 4, 3)
      loadSampleData()
      println("Dashboard refreshed successfully")
    }.recover {
      case e =>
        println(s"Error refreshing dashboard: ${e.getMessage}")
    }
  }
}

// Simple data class for table items
class ActivityItem(
                    private val _date: String,
                    private val _activityType: String,
                    private val _foodItem: String,
                    private val _quantity: String,
                    private val _location: String,
                    private val _status: String
                  ) {
  def getDate: String = _date
  def getActivityType: String = _activityType
  def getFoodItem: String = _foodItem
  def getQuantity: String = _quantity
  def getLocation: String = _location
  def getStatus: String = _status
}