package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import com.fooddistribution.model._
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{Label, ListView}
import javafx.scene.layout.VBox
import java.net.URL
import java.util.ResourceBundle

class DashboardController extends Initializable {

  // FXML injected components from Dashboard.fxml
  @FXML private var totalFoodLabel: Label = _
  @FXML private var distributedLabel: Label = _
  @FXML private var foodBanksLabel: Label = _
  @FXML private var centersLabel: Label = _
  @FXML private var activityListView: ListView[String] = _
  @FXML private var alertsContainer: VBox = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("DashboardController initialized")
    setupInitialState()
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    updateDashboard()
  }

  private def setupInitialState(): Unit = {
    // Initialize with default values
    if (totalFoodLabel != null) totalFoodLabel.setText("0")
    if (distributedLabel != null) distributedLabel.setText("0")
    if (foodBanksLabel != null) foodBanksLabel.setText("0")
    if (centersLabel != null) centersLabel.setText("0")
  }

  private def updateDashboard(): Unit = {
    if (manager != null) {
      updateOverviewCards()
      updateRecentActivity()
      updateSystemAlerts()
    }
  }

  private def updateOverviewCards(): Unit = {
    try {
      val totalFoodItems = manager.getAllFoods.map(_.quantity).sum
      val totalDistributed = manager.getTotalFoodDistributed
      val foodBanksCount = manager.getAllFoodBanks.size
      val centersCount = manager.getAllDistributionCenters.size

      if (totalFoodLabel != null) {
        totalFoodLabel.setText(totalFoodItems.toString)
      }
      if (distributedLabel != null) {
        distributedLabel.setText(totalDistributed.toString)
      }
      if (foodBanksLabel != null) {
        foodBanksLabel.setText(foodBanksCount.toString)
      }
      if (centersLabel != null) {
        centersLabel.setText(centersCount.toString)
      }

      println("Dashboard overview cards updated")
    } catch {
      case e: Exception =>
        println(s"Error updating overview cards: ${e.getMessage}")
    }
  }

  private def updateRecentActivity(): Unit = {
    if (activityListView != null) {
      try {
        val activities = scala.collection.mutable.ListBuffer[String]()

        // Add food bank activities
        manager.getAllFoodBanks.foreach { bank =>
          val stockCount = bank.getCurrentStock.size
          activities += s"${bank.name}: $stockCount items in stock"
        }

        // Add distribution center activities
        manager.getAllDistributionCenters.foreach { center =>
          val totalItems = center.getInventory.values.map(_._2).sum
          activities += s"${center.name}: $totalItems items available"
        }

        // Add food status activities
        val expiringFoods = manager.getExpiringFoods(7)
        if (expiringFoods.nonEmpty) {
          activities += s"${expiringFoods.size} items expiring within 7 days"
        }

        val expiredFoods = manager.getExpiredFoods
        if (expiredFoods.nonEmpty) {
          activities += s"${expiredFoods.size} items have expired"
        }

        // Limit to recent activities
        val recentActivities = activities.take(10).toList
        activityListView.setItems(ObservableBuffer(recentActivities*).delegate)

        println("Recent activity updated")
      } catch {
        case e: Exception =>
          println(s"Error updating recent activity: ${e.getMessage}")
      }
    }
  }

  private def updateSystemAlerts(): Unit = {
    if (alertsContainer != null) {
      try {
        alertsContainer.getChildren.clear()

        val alerts = scala.collection.mutable.ListBuffer[String]()

        // Check for expiring foods
        val expiringFoods = manager.getExpiringFoods(3)
        if (expiringFoods.nonEmpty) {
          alerts += s"WARNING: ${expiringFoods.size} food items expiring within 3 days"
        }

        // Check for expired foods
        val expiredFoods = manager.getExpiredFoods
        if (expiredFoods.nonEmpty) {
          alerts += s"CRITICAL: ${expiredFoods.size} food items have expired"
        }

        // Check food bank capacity
        manager.getAllFoodBanks.foreach { bank =>
          val availableCapacity = bank.getAvailableCapacity
          val capacityPercentage = ((bank.capacity - availableCapacity).toDouble / bank.capacity) * 100
          if (capacityPercentage > 90) {
            alerts += s"ALERT: ${bank.name} is ${capacityPercentage.toInt}% full"
          }
        }

        // Add alerts to container
        alerts.foreach { alertText =>
          val alertLabel = new Label(alertText)
          alertLabel.setWrapText(true)
          alertLabel.getStyleClass.add("alert-label")
          alertsContainer.getChildren.add(alertLabel)
        }

        if (alerts.isEmpty) {
          val noAlertsLabel = new Label("No system alerts at this time")
          noAlertsLabel.getStyleClass.add("no-alerts-label")
          alertsContainer.getChildren.add(noAlertsLabel)
        }

        println("System alerts updated")
      } catch {
        case e: Exception =>
          println(s"Error updating system alerts: ${e.getMessage}")
      }
    }
  }

  // Method to refresh dashboard data
  def refreshDashboard(): Unit = {
    updateDashboard()
  }
}