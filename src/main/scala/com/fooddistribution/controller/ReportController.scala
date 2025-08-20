package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import com.fooddistribution.model._
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control._
import javafx.scene.control.cell.PropertyValueFactory
import javafx.scene.chart._
import java.net.URL
import java.util.ResourceBundle
import scala.util.Try

// Data classes for table display
case class InventoryReportRow(location: String, foodName: String, quantity: String, unit: String, status: String, expiry: String) {
  def getLocation: String = location
  def getFoodName: String = foodName
  def getQuantity: String = quantity
  def getUnit: String = unit
  def getStatus: String = status
  def getExpiry: String = expiry
}

case class DistributionSummaryRow(center: String, totalItems: String, uniqueFoods: String, beneficiaries: String) {
  def getCenter: String = center
  def getTotalItems: String = totalItems
  def getUniqueFoods: String = uniqueFoods
  def getBeneficiaries: String = beneficiaries
}

case class BeneficiaryReportRow(name: String, householdSize: String, itemsReceived: String, specialNeeds: String, registrationDate: String, status: String) {
  def getName: String = name
  def getHouseholdSize: String = householdSize
  def getItemsReceived: String = itemsReceived
  def getSpecialNeeds: String = specialNeeds
  def getRegistrationDate: String = registrationDate
  def getStatus: String = status
}

class ReportsController extends Initializable {

  // System Overview Tab
  @FXML private var totalFoodItemsLabel: Label = _
  @FXML private var totalFoodBanksLabel: Label = _
  @FXML private var totalDistributionCentersLabel: Label = _
  @FXML private var totalVolunteersLabel: Label = _
  @FXML private var totalBeneficiariesLabel: Label = _
  @FXML private var totalItemsDistributedLabel: Label = _
  @FXML private var expiringItemsLabel: Label = _
  @FXML private var expiredItemsLabel: Label = _
  @FXML private var capacityChart: PieChart = _
  @FXML private var inventoryChart: BarChart[String, Number] = _
  @FXML private var inventoryXAxis: CategoryAxis = _
  @FXML private var inventoryYAxis: NumberAxis = _
  @FXML private var recentActivityList: ListView[String] = _

  // Inventory Report Tab
  @FXML private var inventoryReportTable: TableView[InventoryReportRow] = _
  @FXML private var inventoryLocationColumn: TableColumn[InventoryReportRow, String] = _
  @FXML private var inventoryFoodNameColumn: TableColumn[InventoryReportRow, String] = _
  @FXML private var inventoryQuantityColumn: TableColumn[InventoryReportRow, String] = _
  @FXML private var inventoryUnitColumn: TableColumn[InventoryReportRow, String] = _
  @FXML private var inventoryStatusColumn: TableColumn[InventoryReportRow, String] = _
  @FXML private var inventoryExpiryColumn: TableColumn[InventoryReportRow, String] = _
  @FXML private var inventoryTotalCaloriesLabel: Label = _
  @FXML private var inventoryTotalProteinLabel: Label = _
  @FXML private var inventoryTotalCarbsLabel: Label = _
  @FXML private var inventoryTotalFatLabel: Label = _

  // Distribution Analytics Tab
  @FXML private var distributionChart: PieChart = _
  @FXML private var distributionSummaryTable: TableView[DistributionSummaryRow] = _
  @FXML private var distributionCenterColumn: TableColumn[DistributionSummaryRow, String] = _
  @FXML private var distributionTotalItemsColumn: TableColumn[DistributionSummaryRow, String] = _
  @FXML private var distributionUniqueFoodsColumn: TableColumn[DistributionSummaryRow, String] = _
  @FXML private var distributionBeneficiariesColumn: TableColumn[DistributionSummaryRow, String] = _

  // Beneficiary Report Tab
  @FXML private var beneficiariesTotalLabel: Label = _
  @FXML private var beneficiariesActiveLabel: Label = _
  @FXML private var totalPeopleServedLabel: Label = _
  @FXML private var avgHouseholdSizeLabel: Label = _
  @FXML private var beneficiaryReportTable: TableView[BeneficiaryReportRow] = _
  @FXML private var beneficiaryReportNameColumn: TableColumn[BeneficiaryReportRow, String] = _
  @FXML private var beneficiaryReportHouseholdColumn: TableColumn[BeneficiaryReportRow, String] = _
  @FXML private var beneficiaryReportItemsColumn: TableColumn[BeneficiaryReportRow, String] = _
  @FXML private var beneficiaryReportSpecialNeedsColumn: TableColumn[BeneficiaryReportRow, String] = _
  @FXML private var beneficiaryReportRegistrationColumn: TableColumn[BeneficiaryReportRow, String] = _
  @FXML private var beneficiaryReportStatusColumn: TableColumn[BeneficiaryReportRow, String] = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("ReportsController initialized")
    setupTables()
    setupCharts()
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("ReportsController manager set")
    updateAllReports()
  }

  private def setupTables(): Unit = {
    // Setup inventory report table
    if (inventoryReportTable != null) {
      inventoryLocationColumn.setCellValueFactory(new PropertyValueFactory[InventoryReportRow, String]("location"))
      inventoryFoodNameColumn.setCellValueFactory(new PropertyValueFactory[InventoryReportRow, String]("foodName"))
      inventoryQuantityColumn.setCellValueFactory(new PropertyValueFactory[InventoryReportRow, String]("quantity"))
      inventoryUnitColumn.setCellValueFactory(new PropertyValueFactory[InventoryReportRow, String]("unit"))
      inventoryStatusColumn.setCellValueFactory(new PropertyValueFactory[InventoryReportRow, String]("status"))
      inventoryExpiryColumn.setCellValueFactory(new PropertyValueFactory[InventoryReportRow, String]("expiry"))
    }

    // Setup distribution summary table
    if (distributionSummaryTable != null) {
      distributionCenterColumn.setCellValueFactory(new PropertyValueFactory[DistributionSummaryRow, String]("center"))
      distributionTotalItemsColumn.setCellValueFactory(new PropertyValueFactory[DistributionSummaryRow, String]("totalItems"))
      distributionUniqueFoodsColumn.setCellValueFactory(new PropertyValueFactory[DistributionSummaryRow, String]("uniqueFoods"))
      distributionBeneficiariesColumn.setCellValueFactory(new PropertyValueFactory[DistributionSummaryRow, String]("beneficiaries"))
    }

    // Setup beneficiary report table
    if (beneficiaryReportTable != null) {
      beneficiaryReportNameColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryReportRow, String]("name"))
      beneficiaryReportHouseholdColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryReportRow, String]("householdSize"))
      beneficiaryReportItemsColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryReportRow, String]("itemsReceived"))
      beneficiaryReportSpecialNeedsColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryReportRow, String]("specialNeeds"))
      beneficiaryReportRegistrationColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryReportRow, String]("registrationDate"))
      beneficiaryReportStatusColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryReportRow, String]("status"))
    }
  }

  private def setupCharts(): Unit = {
    // Initialize charts with default settings
    if (capacityChart != null) {
      capacityChart.setTitle("Food Bank Capacity Usage")
    }
    if (inventoryChart != null) {
      inventoryChart.setTitle("Distribution Center Inventory")
      if (inventoryXAxis != null) inventoryXAxis.setLabel("Distribution Centers")
      if (inventoryYAxis != null) inventoryYAxis.setLabel("Items")
    }
    if (distributionChart != null) {
      distributionChart.setTitle("Food Distribution by Type")
    }
  }

  private def updateAllReports(): Unit = {
    if (manager != null) {
      updateSystemOverview()
      updateInventoryReport()
      updateDistributionAnalytics()
      updateBeneficiaryReport()
      updateInventoryReportTable()
      updateDistributionSummaryTable()
      updateBeneficiaryReportTable()
    }
  }

  private def updateSystemOverview(): Unit = {
    try {
      // Get data from manager, with fallbacks to sample data
      val totalFoodItems = Try(manager.getAllFoods.size).getOrElse(4)
      val totalFoodBanks = 3  // Sample data
      val totalDistributionCenters = 3  // Sample data
      val totalVolunteers = 15  // Sample data
      val totalBeneficiaries = 4  // Sample data
      val totalItemsDistributed = 28  // Sample data
      val expiringItems = Try(manager.getAllFoods.count(_.isExpiringSoon)).getOrElse(2)
      val expiredItems = 0  // Sample data

      // Update summary labels
      if (totalFoodItemsLabel != null) totalFoodItemsLabel.setText(totalFoodItems.toString)
      if (totalFoodBanksLabel != null) totalFoodBanksLabel.setText(totalFoodBanks.toString)
      if (totalDistributionCentersLabel != null) totalDistributionCentersLabel.setText(totalDistributionCenters.toString)
      if (totalVolunteersLabel != null) totalVolunteersLabel.setText(totalVolunteers.toString)
      if (totalBeneficiariesLabel != null) totalBeneficiariesLabel.setText(totalBeneficiaries.toString)
      if (totalItemsDistributedLabel != null) totalItemsDistributedLabel.setText(totalItemsDistributed.toString)
      if (expiringItemsLabel != null) expiringItemsLabel.setText(expiringItems.toString)
      if (expiredItemsLabel != null) expiredItemsLabel.setText(expiredItems.toString)

      // Update charts
      updateCapacityChart()
      updateInventoryChart()
      updateRecentActivity()

      println("System overview updated")
    } catch {
      case e: Exception =>
        println(s"Error updating system overview: ${e.getMessage}")
    }
  }

  private def updateInventoryReport(): Unit = {
    try {
      // Calculate nutritional totals with sample data or from manager
      val totalCalories = Try {
        manager.getAllFoods.map(_.getTotalCalories).sum
      }.getOrElse(8500.0)

      val totalProtein = Try {
        manager.getAllFoods.map(food => food.protein * food.quantity).sum
      }.getOrElse(245.5)

      val totalCarbs = Try {
        manager.getAllFoods.map(food => food.carbs * food.quantity).sum
      }.getOrElse(1250.8)

      val totalFat = Try {
        manager.getAllFoods.map(food => food.fat * food.quantity).sum
      }.getOrElse(98.2)

      // Update nutrition summary
      if (inventoryTotalCaloriesLabel != null) {
        inventoryTotalCaloriesLabel.setText(f"$totalCalories%.0f")
        if (inventoryTotalProteinLabel != null) inventoryTotalProteinLabel.setText(f"$totalProtein%.1f g")
        if (inventoryTotalCarbsLabel != null) inventoryTotalCarbsLabel.setText(f"$totalCarbs%.1f g")
        if (inventoryTotalFatLabel != null) inventoryTotalFatLabel.setText(f"$totalFat%.1f g")
      }

      println("Inventory report updated")
    } catch {
      case e: Exception =>
        println(s"Error updating inventory report: ${e.getMessage}")
    }
  }

  private def updateDistributionAnalytics(): Unit = {
    try {
      updateDistributionChart()
      println("Distribution analytics updated")
    } catch {
      case e: Exception =>
        println(s"Error updating distribution analytics: ${e.getMessage}")
    }
  }

  private def updateBeneficiaryReport(): Unit = {
    try {
      // Sample beneficiary statistics
      val totalBeneficiaries = 4
      val activeBeneficiaries = 4
      val totalPeopleServed = 18
      val avgHouseholdSize = 4.5

      // Update stats
      if (beneficiariesTotalLabel != null) {
        beneficiariesTotalLabel.setText(totalBeneficiaries.toString)
        if (beneficiariesActiveLabel != null) beneficiariesActiveLabel.setText(activeBeneficiaries.toString)
        if (totalPeopleServedLabel != null) totalPeopleServedLabel.setText(totalPeopleServed.toString)
        if (avgHouseholdSizeLabel != null) avgHouseholdSizeLabel.setText(f"$avgHouseholdSize%.1f")
      }

      println("Beneficiary report updated")
    } catch {
      case e: Exception =>
        println(s"Error updating beneficiary report: ${e.getMessage}")
    }
  }

  private def updateCapacityChart(): Unit = {
    if (capacityChart != null) {
      try {
        val data = ObservableBuffer[PieChart.Data]()

        // Sample capacity data
        data += PieChart.Data("Main Food Bank - Used", 78)
        data += PieChart.Data("Main Food Bank - Available", 22)
        data += PieChart.Data("Community Bank - Used", 65)
        data += PieChart.Data("Community Bank - Available", 35)
        data += PieChart.Data("Regional Bank - Used", 42)
        data += PieChart.Data("Regional Bank - Available", 58)

        capacityChart.setData(data.delegate)
        println("Capacity chart updated")
      } catch {
        case e: Exception =>
          println(s"Error updating capacity chart: ${e.getMessage}")
      }
    }
  }

  private def updateInventoryChart(): Unit = {
    if (inventoryChart != null && inventoryXAxis != null && inventoryYAxis != null) {
      try {
        val series = new XYChart.Series[String, Number]()
        series.setName("Inventory Levels")

        // Sample inventory data
        series.getData.add(XYChart.Data("Downtown Center", 28))
        series.getData.add(XYChart.Data("North Side Center", 19))
        series.getData.add(XYChart.Data("Community Center", 32))

        inventoryChart.getData.clear()
        inventoryChart.getData.add(series)
        println("Inventory chart updated")
      } catch {
        case e: Exception =>
          println(s"Error updating inventory chart: ${e.getMessage}")
      }
    }
  }

  private def updateDistributionChart(): Unit = {
    if (distributionChart != null) {
      try {
        val data = ObservableBuffer[PieChart.Data]()

        // Sample distribution data by food type
        data += PieChart.Data("Perishable Foods", 65)
        data += PieChart.Data("Non-Perishable Foods", 35)
        data += PieChart.Data("Dairy Products", 18)
        data += PieChart.Data("Canned Goods", 25)
        data += PieChart.Data("Fresh Produce", 22)

        distributionChart.setData(data.delegate)
        println("Distribution chart updated")
      } catch {
        case e: Exception =>
          println(s"Error updating distribution chart: ${e.getMessage}")
      }
    }
  }

  private def updateRecentActivity(): Unit = {
    if (recentActivityList != null) {
      try {
        val activities = List(
          "Downtown Center: Distributed 5 kg Rice to Johnson Family",
          "North Side Center: Distributed 10 cans Beans to Martinez Family",
          "Community Center: Distributed 3 loaves Bread to Smith Family",
          "Downtown Center: Distributed 2 gallons Milk to Garcia Family",
          "Alert: 2 items expiring within 7 days",
          "Main Food Bank: Received 50 kg donation of Rice",
          "Regional Bank: Transferred 20 cans to Downtown Center",
          "System: 4 beneficiaries registered this week"
        )

        recentActivityList.setItems(ObservableBuffer(activities: _*).delegate)
        println("Recent activity updated")
      } catch {
        case e: Exception =>
          println(s"Error updating recent activity: ${e.getMessage}")
      }
    }
  }

  private def updateInventoryReportTable(): Unit = {
    if (inventoryReportTable != null) {
      try {
        val inventoryData = ObservableBuffer(
          InventoryReportRow("Main Food Bank", "Rice", "50", "kg", "Good", "2025-12-15"),
          InventoryReportRow("Main Food Bank", "Canned Beans", "30", "cans", "Good", "2026-06-20"),
          InventoryReportRow("Community Bank", "Bread", "15", "loaves", "Expiring Soon", "2025-08-25"),
          InventoryReportRow("Downtown Center", "Milk", "12", "gallons", "Expiring Soon", "2025-08-23"),
          InventoryReportRow("North Side Center", "Pasta", "25", "boxes", "Good", "2026-03-10"),
          InventoryReportRow("Community Center", "Apples", "40", "kg", "Good", "2025-08-30"),
          InventoryReportRow("Regional Bank", "Chicken", "20", "kg", "Frozen", "2025-11-15"),
          InventoryReportRow("Downtown Center", "Vegetables", "35", "kg", "Fresh", "2025-08-28")
        )
        inventoryReportTable.setItems(inventoryData.delegate)
        println("Inventory report table updated")
      } catch {
        case e: Exception =>
          println(s"Error updating inventory report table: ${e.getMessage}")
      }
    }
  }

  private def updateDistributionSummaryTable(): Unit = {
    if (distributionSummaryTable != null) {
      try {
        val distributionData = ObservableBuffer(
          DistributionSummaryRow("Downtown Distribution Center", "45", "12", "8"),
          DistributionSummaryRow("North Side Center", "32", "9", "6"),
          DistributionSummaryRow("Community Center", "28", "8", "5")
        )
        distributionSummaryTable.setItems(distributionData.delegate)
        println("Distribution summary table updated")
      } catch {
        case e: Exception =>
          println(s"Error updating distribution summary table: ${e.getMessage}")
      }
    }
  }

  private def updateBeneficiaryReportTable(): Unit = {
    if (beneficiaryReportTable != null) {
      try {
        val beneficiaryData = ObservableBuffer(
          BeneficiaryReportRow("Johnson Family", "4", "12", "None", "2025-07-15", "Active"),
          BeneficiaryReportRow("Martinez Family", "6", "8", "Diabetic child", "2025-06-20", "Active"),
          BeneficiaryReportRow("Smith Family", "3", "15", "Elderly member", "2025-08-01", "Active"),
          BeneficiaryReportRow("Garcia Family", "5", "10", "Food allergies", "2025-07-28", "Active")
        )
        beneficiaryReportTable.setItems(beneficiaryData.delegate)
        println("Beneficiary report table updated")
      } catch {
        case e: Exception =>
          println(s"Error updating beneficiary report table: ${e.getMessage}")
      }
    }
  }
}