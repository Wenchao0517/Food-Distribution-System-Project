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
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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

  // Inventory Status Section
  @FXML private var inventoryStatusTable: TableView[InventoryStatusItem] = _
  @FXML private var locationColumn: TableColumn[InventoryStatusItem, String] = _
  @FXML private var typeColumn: TableColumn[InventoryStatusItem, String] = _
  @FXML private var totalItemsColumn: TableColumn[InventoryStatusItem, String] = _
  @FXML private var capacityColumn: TableColumn[InventoryStatusItem, String] = _
  @FXML private var capacityBarColumn: TableColumn[InventoryStatusItem, String] = _

  // Alerts
  @FXML private var alertsContainer: VBox = _
  @FXML private var warningAlertLabel: Label = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("DashboardController initialized")

    Platform.runLater(() => {
      setupTables()
      // Load placeholder data initially
      updateStatsLabels(0, 0, 0, 0)
      loadPlaceholderData()
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in DashboardController")

    Platform.runLater(() => {
      if (manager != null) {
        refreshDashboardWithRealData()
      }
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
      // Setup Recent Activity Table
      if (recentActivityTable != null) {
        if (activityDateColumn != null) activityDateColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("date"))
        if (activityTypeColumn != null) activityTypeColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("activityType"))
        if (activityItemColumn != null) activityItemColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("foodItem"))
        if (activityQuantityColumn != null) activityQuantityColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("quantity"))
        if (activityLocationColumn != null) activityLocationColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("location"))
        if (activityStatusColumn != null) activityStatusColumn.setCellValueFactory(new PropertyValueFactory[ActivityItem, String]("status"))

        recentActivityTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
        println("Activity table setup completed")
      }

      // Setup Inventory Status Table
      if (inventoryStatusTable != null) {
        if (locationColumn != null) locationColumn.setCellValueFactory(new PropertyValueFactory[InventoryStatusItem, String]("location"))
        if (typeColumn != null) typeColumn.setCellValueFactory(new PropertyValueFactory[InventoryStatusItem, String]("locationType"))
        if (totalItemsColumn != null) totalItemsColumn.setCellValueFactory(new PropertyValueFactory[InventoryStatusItem, String]("totalItems"))
        if (capacityColumn != null) capacityColumn.setCellValueFactory(new PropertyValueFactory[InventoryStatusItem, String]("capacityUsage"))
        if (capacityBarColumn != null) capacityBarColumn.setCellValueFactory(new PropertyValueFactory[InventoryStatusItem, String]("usagePercentage"))

        inventoryStatusTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
        println("Inventory status table setup completed")
      }
    }.recover {
      case e => println(s"Error setting up tables: ${e.getMessage}")
    }
  }

  // NEW: Load real data from database
  private def refreshDashboardWithRealData(): Unit = {
    println("=== REFRESHING DASHBOARD WITH REAL DATABASE DATA ===")

    Try {
      if (manager != null) {
        // Get real data from database
        val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)
        val families = Try(manager.getAllFamilies()).getOrElse(List.empty)
        val distributionHistory = Try(manager.getAllDistributionHistory()).getOrElse(List.empty)

        println(s"Retrieved: ${foodItems.size} food items, ${families.size} families, ${distributionHistory.size} distributions")

        // Calculate real statistics
        val totalFoodItems = foodItems.map(_.quantity.toIntOption.getOrElse(0)).sum
        val totalDistributions = distributionHistory.size
        val uniqueLocations = (foodItems.flatMap(item => Try(Some("Main Warehouse")).getOrElse(None)) ++
          distributionHistory.map(_.location)).distinct.size
        val distributionCenters = distributionHistory.map(_.location).distinct.size

        println(s"Calculated stats: $totalFoodItems total items, $totalDistributions distributions, $uniqueLocations locations, $distributionCenters centers")

        // Update stats with real data
        updateStatsLabels(totalFoodItems, totalDistributions, math.max(1, uniqueLocations - distributionCenters), distributionCenters)

        // Load real activity data
        loadRealActivityData(distributionHistory, foodItems)

        // Load real inventory data
        loadRealInventoryData(foodItems, distributionHistory)

        // Update alerts with real data
        updateRealAlerts(foodItems, distributionHistory)

        println("Dashboard refreshed with real database data successfully")
      } else {
        println("Manager is null, cannot load real data")
        loadPlaceholderData()
      }
    }.recover {
      case e =>
        println(s"Error refreshing dashboard with real data: ${e.getMessage}")
        e.printStackTrace()
        loadPlaceholderData() // Fallback to placeholder data
    }
  }

  // NEW: Load real activity data from distribution history
  private def loadRealActivityData(distributionHistory: List[com.fooddistribution.database.DistributionHistoryData],
                                   foodItems: List[com.fooddistribution.database.FoodItemData]): Unit = {
    Try {
      if (recentActivityTable != null) {
        val activityData = FXCollections.observableArrayList[ActivityItem]()

        if (distributionHistory.nonEmpty) {
          // Get the most recent 10 distributions
          val recentDistributions = distributionHistory.take(10)

          recentDistributions.foreach { dist =>
            // Find food item details for this distribution
            val foodItem = foodItems.find(_.name == dist.foodItem)
            val foodDescription = foodItem match {
              case Some(food) => s"${food.name} (${food.foodType})"
              case None => dist.foodItem
            }

            activityData.add(new ActivityItem(
              dist.date,
              "Distribution",
              foodDescription,
              s"${dist.quantity} units",
              dist.location,
              dist.status
            ))
          }

          // Add food addition activities (recent food items)
          val recentFoodItems = foodItems.take(5) // Show last 5 food items added
          recentFoodItems.foreach { food =>
            activityData.add(new ActivityItem(
              LocalDate.now().minusDays(scala.util.Random.nextInt(7)).toString, // Random recent date
              "Food Added",
              s"${food.name} (${food.foodType})",
              s"${food.quantity} ${food.unit}",
              "Main Warehouse",
              "Completed"
            ))
          }

          println(s"Loaded ${activityData.size()} real activity items")
        } else {
          // No distribution history, show food inventory as activity
          foodItems.take(5).foreach { food =>
            activityData.add(new ActivityItem(
              LocalDate.now().toString,
              "Inventory",
              s"${food.name} (${food.foodType})",
              s"${food.quantity} ${food.unit}",
              "Main Warehouse",
              "Available"
            ))
          }
          println(s"No distribution history, showing ${activityData.size()} inventory items as activity")
        }

        if (activityData.isEmpty) {
          activityData.add(new ActivityItem(
            LocalDate.now().toString,
            "System",
            "No recent activity",
            "0",
            "System",
            "Ready"
          ))
        }

        recentActivityTable.setItems(activityData)

        // Update activity summary label
        if (recentActivityLabel != null) {
          val distributionCount = distributionHistory.size
          val recentCount = distributionHistory.count(d =>
            Try(LocalDate.parse(d.date).isAfter(LocalDate.now().minusDays(7))).getOrElse(false)
          )
          recentActivityLabel.setText(s"$distributionCount total distributions • $recentCount in last 7 days")
        }
      }
    }.recover {
      case e => println(s"Error loading real activity data: ${e.getMessage}")
    }
  }

  // NEW: Load real inventory data
  private def loadRealInventoryData(foodItems: List[com.fooddistribution.database.FoodItemData],
                                    distributionHistory: List[com.fooddistribution.database.DistributionHistoryData]): Unit = {
    Try {
      if (inventoryStatusTable != null) {
        val inventoryData = FXCollections.observableArrayList[InventoryStatusItem]()

        if (foodItems.nonEmpty) {
          // Group food items by type (since we don't have location field)
          val typeGroups = foodItems.groupBy(_.foodType)

          typeGroups.foreach { case (foodType, items) =>
            val totalItems = items.size
            val totalQuantity = items.map(_.quantity.toIntOption.getOrElse(0)).sum
            val totalCapacity = totalQuantity + 50 // Assume some buffer capacity
            val usagePercentage = if (totalCapacity > 0) ((totalQuantity.toDouble / totalCapacity) * 100).toInt else 0

            inventoryData.add(new InventoryStatusItem(
              s"$foodType Storage",
              "Food Storage",
              s"$totalItems items ($totalQuantity units)",
              s"$usagePercentage% used",
              s"$usagePercentage%"
            ))
          }

          // Add distribution centers based on distribution history
          val locationGroups = distributionHistory.groupBy(_.location)
          locationGroups.foreach { case (location, distributions) =>
            val distributedCount = distributions.map(_.quantity.toIntOption.getOrElse(0)).sum
            val activityLevel = if (distributedCount > 20) "High" else if (distributedCount > 10) "Medium" else "Low"

            inventoryData.add(new InventoryStatusItem(
              location,
              "Distribution Center",
              s"${distributions.size} distributions",
              s"$distributedCount units distributed",
              s"$activityLevel Activity"
            ))
          }

          println(s"Loaded inventory data for ${inventoryData.size()} locations")
        } else {
          inventoryData.add(new InventoryStatusItem(
            "No Inventory Data",
            "System",
            "0 items",
            "0% used",
            "0%"
          ))
        }

        inventoryStatusTable.setItems(inventoryData)
      }
    }.recover {
      case e => println(s"Error loading real inventory data: ${e.getMessage}")
    }
  }

  // NEW: Update alerts with real data
  private def updateRealAlerts(foodItems: List[com.fooddistribution.database.FoodItemData],
                               distributionHistory: List[com.fooddistribution.database.DistributionHistoryData]): Unit = {
    Try {
      if (warningAlertLabel != null) {
        // Calculate low stock items (quantity < 10)
        val lowStockItems = foodItems.filter(_.quantity.toIntOption.getOrElse(0) < 10)

        // Calculate high activity (more than 5 distributions in recent period)
        val recentDistributions = distributionHistory.filter(d =>
          Try(LocalDate.parse(d.date).isAfter(LocalDate.now().minusDays(7))).getOrElse(false)
        )

        val alertMessages = scala.collection.mutable.ListBuffer[String]()

        if (lowStockItems.nonEmpty) {
          alertMessages += s"LOW STOCK: ${lowStockItems.size} items running low"
        }

        if (recentDistributions.size > 10) {
          alertMessages += s"HIGH ACTIVITY: ${recentDistributions.size} distributions this week"
        }

        if (foodItems.isEmpty) {
          alertMessages += "SETUP NEEDED: No food items in inventory"
        }

        if (distributionHistory.isEmpty) {
          alertMessages += "INFO: No distributions recorded yet"
        }

        val alertText = if (alertMessages.nonEmpty) {
          alertMessages.mkString(" • ")
        } else {
          "All systems operating normally"
        }

        warningAlertLabel.setText(alertText)

        // Change style based on alert type
        if (alertMessages.exists(_.startsWith("LOW STOCK")) || alertMessages.exists(_.startsWith("SETUP NEEDED"))) {
          warningAlertLabel.setStyle("-fx-text-fill: #dc3545;") // Red for warnings
        } else if (alertMessages.exists(_.startsWith("HIGH ACTIVITY"))) {
          warningAlertLabel.setStyle("-fx-text-fill: #ffc107;") // Yellow for info
        } else {
          warningAlertLabel.setStyle("-fx-text-fill: #28a745;") // Green for normal
        }

        println(s"Updated alerts: $alertText")
      }
    }.recover {
      case e => println(s"Error updating real alerts: ${e.getMessage}")
    }
  }

  // Fallback method for when database is not available
  private def loadPlaceholderData(): Unit = {
    Try {
      // Update recent activity label
      if (recentActivityLabel != null) {
        recentActivityLabel.setText("Loading real data from database...")
      }

      // Load minimal placeholder activity data
      if (recentActivityTable != null) {
        val activityData = FXCollections.observableArrayList[ActivityItem]()
        activityData.add(new ActivityItem(
          LocalDate.now().toString,
          "System",
          "Dashboard loading...",
          "0",
          "System",
          "Loading"
        ))
        recentActivityTable.setItems(activityData)
      }

      // Load placeholder inventory data
      if (inventoryStatusTable != null) {
        val inventoryData = FXCollections.observableArrayList[InventoryStatusItem]()
        inventoryData.add(new InventoryStatusItem(
          "System Loading",
          "System",
          "Loading data...",
          "0%",
          "0%"
        ))
        inventoryStatusTable.setItems(inventoryData)
      }

      // Update alerts
      if (warningAlertLabel != null) {
        warningAlertLabel.setText("System initializing - connecting to database...")
        warningAlertLabel.setStyle("-fx-text-fill: #007bff;") // Blue for loading
      }

      println("Placeholder data loaded")
    }.recover {
      case e => println(s"Error loading placeholder data: ${e.getMessage}")
    }
  }

  // Public method to refresh dashboard (can be called from other controllers)
  def refreshDashboard(): Unit = {
    Platform.runLater(() => {
      if (manager != null) {
        refreshDashboardWithRealData()
      } else {
        loadPlaceholderData()
      }
    })
  }
}

// Data class for recent activity items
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

// Data class for inventory status items
class InventoryStatusItem(
                           private val _location: String,
                           private val _locationType: String,
                           private val _totalItems: String,
                           private val _capacityUsage: String,
                           private val _usagePercentage: String
                         ) {
  def getLocation: String = _location
  def getLocationType: String = _locationType
  def getTotalItems: String = _totalItems
  def getCapacityUsage: String = _capacityUsage
  def getUsagePercentage: String = _usagePercentage
}