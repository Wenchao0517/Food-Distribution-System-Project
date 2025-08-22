package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.scene.control.Alert
import com.fooddistribution.model.FoodDistributionManager
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{Label, TableView, TableColumn, ComboBox, TextField, Button, DatePicker}
import javafx.scene.chart.{PieChart, LineChart, BarChart, AreaChart, CategoryAxis, NumberAxis}
import javafx.scene.layout.VBox
import javafx.collections.FXCollections
import javafx.scene.control.cell.PropertyValueFactory
import java.net.URL
import java.util.ResourceBundle
import scala.util.{Try, Success, Failure}
import javafx.application.Platform
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import scala.jdk.CollectionConverters._

class ReportsController extends Initializable {

  // Analytics Dashboard Tab
  @FXML private var reportFromDate: DatePicker = _
  @FXML private var reportToDate: DatePicker = _
  @FXML private var generateReportButton: Button = _
  @FXML private var exportReportButton: Button = _
  @FXML private var totalDistributionsLabel: Label = _
  @FXML private var familiesServedLabel: Label = _
  @FXML private var totalCaloriesLabel: Label = _
  @FXML private var wasteReductionLabel: Label = _
  @FXML private var detailedReportsTable: TableView[ReportItem] = _
  @FXML private var reportDateColumn: TableColumn[ReportItem, String] = _
  @FXML private var reportLocationColumn: TableColumn[ReportItem, String] = _
  @FXML private var reportFoodTypeColumn: TableColumn[ReportItem, String] = _
  @FXML private var reportQuantityColumn: TableColumn[ReportItem, String] = _
  @FXML private var reportFamiliesColumn: TableColumn[ReportItem, String] = _
  @FXML private var reportCaloriesColumn: TableColumn[ReportItem, String] = _
  @FXML private var reportEfficiencyColumn: TableColumn[ReportItem, String] = _

  // Food Bank Reports Tab
  @FXML private var foodBankCombo: ComboBox[String] = _
  @FXML private var reportTypeCombo: ComboBox[String] = _
  @FXML private var generateFoodBankReportButton: Button = _
  @FXML private var foodBankReportsTable: TableView[FoodBankReportItem] = _
  @FXML private var fbReportBankColumn: TableColumn[FoodBankReportItem, String] = _
  @FXML private var fbReportCapacityColumn: TableColumn[FoodBankReportItem, String] = _
  @FXML private var fbReportUtilizationColumn: TableColumn[FoodBankReportItem, String] = _
  @FXML private var fbReportInventoryColumn: TableColumn[FoodBankReportItem, String] = _
  @FXML private var fbReportDistributedColumn: TableColumn[FoodBankReportItem, String] = _
  @FXML private var fbReportEfficiencyColumn: TableColumn[FoodBankReportItem, String] = _

  // Family Reports Tab
  @FXML private var familySearchField: TextField = _
  @FXML private var familyFromDate: DatePicker = _
  @FXML private var familyToDate: DatePicker = _
  @FXML private var searchFamilyReportButton: Button = _
  @FXML private var familyReportsTable: TableView[FamilyReportItem] = _
  @FXML private var familyIdColumn: TableColumn[FamilyReportItem, String] = _
  @FXML private var familyNameColumn: TableColumn[FamilyReportItem, String] = _
  @FXML private var familyMembersColumn: TableColumn[FamilyReportItem, String] = _
  @FXML private var familyLastDistributionColumn: TableColumn[FamilyReportItem, String] = _
  @FXML private var familyTotalReceivedColumn: TableColumn[FamilyReportItem, String] = _
  @FXML private var familyStatusColumn: TableColumn[FamilyReportItem, String] = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("ReportsController initialized")

    Platform.runLater(() => {
      setupTables()
      setupComboBoxes()
      setupDateRangeHandlers()
      loadPlaceholderData()
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in ReportsController")
    Platform.runLater(() => {
      if (manager != null) {
        loadRealDataFromDatabase()
        updateComboBoxesWithRealData()
      }
    })
  }

  private def setupTables(): Unit = {
    Try {
      // Setup Detailed Reports Table
      if (detailedReportsTable != null) {
        reportDateColumn.setCellValueFactory(new PropertyValueFactory[ReportItem, String]("date"))
        reportLocationColumn.setCellValueFactory(new PropertyValueFactory[ReportItem, String]("location"))
        reportFoodTypeColumn.setCellValueFactory(new PropertyValueFactory[ReportItem, String]("foodType"))
        reportQuantityColumn.setCellValueFactory(new PropertyValueFactory[ReportItem, String]("quantity"))
        reportFamiliesColumn.setCellValueFactory(new PropertyValueFactory[ReportItem, String]("families"))
        reportCaloriesColumn.setCellValueFactory(new PropertyValueFactory[ReportItem, String]("calories"))
        reportEfficiencyColumn.setCellValueFactory(new PropertyValueFactory[ReportItem, String]("efficiency"))

        detailedReportsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      // Setup Food Bank Reports Table
      if (foodBankReportsTable != null) {
        fbReportBankColumn.setCellValueFactory(new PropertyValueFactory[FoodBankReportItem, String]("foodBank"))
        fbReportCapacityColumn.setCellValueFactory(new PropertyValueFactory[FoodBankReportItem, String]("capacity"))
        fbReportUtilizationColumn.setCellValueFactory(new PropertyValueFactory[FoodBankReportItem, String]("utilization"))
        fbReportInventoryColumn.setCellValueFactory(new PropertyValueFactory[FoodBankReportItem, String]("currentInventory"))
        fbReportDistributedColumn.setCellValueFactory(new PropertyValueFactory[FoodBankReportItem, String]("itemsDistributed"))
        fbReportEfficiencyColumn.setCellValueFactory(new PropertyValueFactory[FoodBankReportItem, String]("efficiencyRating"))

        foodBankReportsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      // Setup Family Reports Table
      if (familyReportsTable != null) {
        familyIdColumn.setCellValueFactory(new PropertyValueFactory[FamilyReportItem, String]("familyId"))
        familyNameColumn.setCellValueFactory(new PropertyValueFactory[FamilyReportItem, String]("familyName"))
        familyMembersColumn.setCellValueFactory(new PropertyValueFactory[FamilyReportItem, String]("members"))
        familyLastDistributionColumn.setCellValueFactory(new PropertyValueFactory[FamilyReportItem, String]("lastDistribution"))
        familyTotalReceivedColumn.setCellValueFactory(new PropertyValueFactory[FamilyReportItem, String]("totalReceived"))
        familyStatusColumn.setCellValueFactory(new PropertyValueFactory[FamilyReportItem, String]("status"))

        familyReportsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      println("Reports tables setup completed")
    }.recover {
      case e => println(s"Error setting up Reports tables: ${e.getMessage}")
    }
  }

  private def setupComboBoxes(): Unit = {
    Try {
      // Setup with default values initially
      if (reportTypeCombo != null) {
        reportTypeCombo.setItems(FXCollections.observableArrayList("Performance Report", "Capacity Analysis", "Distribution Efficiency", "Impact Assessment", "Nutritional Analysis"))
      }

      println("Reports combo boxes setup completed")
    }.recover {
      case e => println(s"Error setting up combo boxes: ${e.getMessage}")
    }
  }

  // NEW: Setup date range event handlers
  private def setupDateRangeHandlers(): Unit = {
    Try {
      // Set default date range (last 30 days)
      if (reportFromDate != null) {
        reportFromDate.setValue(LocalDate.now().minusDays(30))
      }
      if (reportToDate != null) {
        reportToDate.setValue(LocalDate.now())
      }
      if (familyFromDate != null) {
        familyFromDate.setValue(LocalDate.now().minusDays(30))
      }
      if (familyToDate != null) {
        familyToDate.setValue(LocalDate.now())
      }

      println("Date range handlers setup completed")
    }.recover {
      case e => println(s"Error setting up date range handlers: ${e.getMessage}")
    }
  }

  // NEW: Update combo boxes with real data from database
  private def updateComboBoxesWithRealData(): Unit = {
    Try {
      if (manager != null) {
        // Get real data from database
        val distributionHistory = Try(manager.getAllDistributionHistory()).getOrElse(List.empty)
        val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)

        // Update food bank combo with real locations from distribution history
        if (foodBankCombo != null) {
          val realLocations = distributionHistory.map(_.location).distinct
          val foodTypeStorages = foodItems.map(_.foodType).distinct.map(t => s"$t Storage")
          val allLocations = ("All Food Banks" :: (realLocations ++ foodTypeStorages).distinct).distinct

          foodBankCombo.setItems(FXCollections.observableArrayList(allLocations.asJava))
          println(s"Updated food bank combo with ${allLocations.size} real locations")
        }

        println("Combo boxes updated with real data")
      }
    }.recover {
      case e => println(s"Error updating combo boxes with real data: ${e.getMessage}")
    }
  }

  // Load placeholder data when no manager is available
  private def loadPlaceholderData(): Unit = {
    Try {
      // Update statistics labels with loading messages
      if (totalDistributionsLabel != null) totalDistributionsLabel.setText("0")
      if (familiesServedLabel != null) familiesServedLabel.setText("0")
      if (totalCaloriesLabel != null) totalCaloriesLabel.setText("0K")
      if (wasteReductionLabel != null) wasteReductionLabel.setText("0%")

      // Load placeholder reports data
      if (detailedReportsTable != null) {
        val reportsData = FXCollections.observableArrayList[ReportItem]()
        reportsData.add(new ReportItem("Loading...", "Connecting to database", "Please wait", "0", "0", "0", "0%"))
        detailedReportsTable.setItems(reportsData)
      }

      // Load placeholder food bank data
      if (foodBankReportsTable != null) {
        val foodBankData = FXCollections.observableArrayList[FoodBankReportItem]()
        foodBankData.add(new FoodBankReportItem("Loading data...", "0 units", "0%", "0 items", "0 items", "0%"))
        foodBankReportsTable.setItems(foodBankData)
      }

      // Load placeholder family data
      if (familyReportsTable != null) {
        val familyData = FXCollections.observableArrayList[FamilyReportItem]()
        familyData.add(new FamilyReportItem("Loading...", "Connecting to database", "0", "Never", "0 items", "Loading"))
        familyReportsTable.setItems(familyData)
      }

      println("Placeholder data loaded")
    }.recover {
      case e => println(s"Error loading placeholder data: ${e.getMessage}")
    }
  }

  // ENHANCED: Load real data from database with advanced calculations
  private def loadRealDataFromDatabase(): Unit = {
    println("=== LOADING REAL REPORTS DATA FROM DATABASE ===")

    Try {
      if (manager == null) {
        println("Manager not available - loading placeholder data")
        loadPlaceholderData()
        return
      }

      // Get all data from database
      val families = Try(manager.getAllFamilies()) match {
        case Success(data) =>
          println(s"Successfully retrieved ${data.size} families")
          data
        case Failure(e) =>
          println(s"Failed to get families: ${e.getMessage}")
          List.empty
      }

      val foodItems = Try(manager.getAllFoodItems()) match {
        case Success(data) =>
          println(s"Successfully retrieved ${data.size} food items")
          data
        case Failure(e) =>
          println(s"Failed to get food items: ${e.getMessage}")
          List.empty
      }

      val distributionHistory = Try(manager.getAllDistributionHistory()) match {
        case Success(data) =>
          println(s"Successfully retrieved ${data.size} distribution records")
          data
        case Failure(e) =>
          println(s"Failed to get distribution history: ${e.getMessage}")
          List.empty
      }

      // Calculate advanced statistics
      val totalDistributions = distributionHistory.size
      val uniqueFamiliesServed = distributionHistory.map(_.familyId).distinct.size
      val totalCaloriesDistributed = calculateTotalCaloriesDistributed(distributionHistory, foodItems)
      val wasteReduction = calculateWasteReduction(foodItems, distributionHistory)

      // Update statistics labels with real calculated data
      if (totalDistributionsLabel != null) totalDistributionsLabel.setText(totalDistributions.toString)
      if (familiesServedLabel != null) familiesServedLabel.setText(uniqueFamiliesServed.toString)
      if (totalCaloriesLabel != null) totalCaloriesLabel.setText(f"${totalCaloriesDistributed/1000}%.1fK")
      if (wasteReductionLabel != null) wasteReductionLabel.setText(f"$wasteReduction%.0f%%")

      // Load detailed reports with enhanced calculations
      loadDetailedReportsWithRealData(distributionHistory, foodItems)

      // Load food bank reports with real performance data
      loadFoodBankReportsWithRealData(foodItems, distributionHistory)

      // Load family reports with comprehensive analysis
      loadFamilyReportsWithRealData(families, distributionHistory)

      println(s"✅ Real reports data loaded: $totalDistributions distributions, $uniqueFamiliesServed families served, ${totalCaloriesDistributed.toInt} calories distributed")
    }.recover {
      case e =>
        println(s"❌ Error loading real data from database: ${e.getMessage}")
        e.printStackTrace()
        loadSampleDataAsFallback()
    }
  }

  // NEW: Calculate total calories distributed
  private def calculateTotalCaloriesDistributed(distributionHistory: List[com.fooddistribution.database.DistributionHistoryData],
                                                foodItems: List[com.fooddistribution.database.FoodItemData]): Double = {
    distributionHistory.map { dist =>
      val quantity = dist.quantity.toDoubleOption.getOrElse(0.0)
      val foodCalories = foodItems.find(_.name == dist.foodItem)
        .flatMap(_.calories.toDoubleOption)
        .getOrElse(50.0) // Default calories if not found
      quantity * foodCalories
    }.sum
  }

  // NEW: Calculate waste reduction percentage
  private def calculateWasteReduction(foodItems: List[com.fooddistribution.database.FoodItemData],
                                      distributionHistory: List[com.fooddistribution.database.DistributionHistoryData]): Double = {
    if (foodItems.isEmpty) return 0.0

    val totalFoodQuantity = foodItems.map(_.quantity.toDoubleOption.getOrElse(0.0)).sum
    val totalDistributed = distributionHistory.map(_.quantity.toDoubleOption.getOrElse(0.0)).sum

    if (totalFoodQuantity > 0) {
      math.min(95.0, (totalDistributed / totalFoodQuantity) * 100)
    } else {
      0.0
    }
  }

  // NEW: Load detailed reports with real calculations
  private def loadDetailedReportsWithRealData(distributionHistory: List[com.fooddistribution.database.DistributionHistoryData],
                                              foodItems: List[com.fooddistribution.database.FoodItemData]): Unit = {
    if (detailedReportsTable != null) {
      val reportsData = FXCollections.observableArrayList[ReportItem]()

      if (distributionHistory.nonEmpty) {
        // Apply date filtering if dates are set
        val fromDate = if (reportFromDate != null && reportFromDate.getValue != null) {
          Some(reportFromDate.getValue)
        } else None

        val toDate = if (reportToDate != null && reportToDate.getValue != null) {
          Some(reportToDate.getValue)
        } else None

        val filteredHistory = distributionHistory.filter { dist =>
          val distDate = Try(LocalDate.parse(dist.date)).toOption
          distDate match {
            case Some(date) =>
              val afterFrom = fromDate.forall(from => !date.isBefore(from))
              val beforeTo = toDate.forall(to => !date.isAfter(to))
              afterFrom && beforeTo
            case None => true // Include if we can't parse the date
          }
        }

        filteredHistory.foreach { dist =>
          // Find food item to get calories
          val foodItem = foodItems.find(_.name == dist.foodItem)
          val calories = foodItem match {
            case Some(food) =>
              val quantity = dist.quantity.toDoubleOption.getOrElse(0.0)
              val caloriesPerUnit = food.calories.toDoubleOption.getOrElse(0.0)
              (quantity * caloriesPerUnit).toInt.toString
            case None => "Unknown"
          }

          // Calculate efficiency based on multiple factors
          val efficiency = calculateDistributionEfficiency(dist, foodItem)

          reportsData.add(new ReportItem(
            dist.date,
            dist.location,
            dist.foodItem,
            dist.quantity,
            "1", // One family per distribution
            calories,
            f"$efficiency%.0f%%"
          ))
        }

        // Add summary row
        if (filteredHistory.nonEmpty) {
          val totalQuantity = filteredHistory.map(_.quantity.toIntOption.getOrElse(0)).sum
          val totalCalories = filteredHistory.map { dist =>
            val foodItem = foodItems.find(_.name == dist.foodItem)
            val quantity = dist.quantity.toDoubleOption.getOrElse(0.0)
            val caloriesPerUnit = foodItem.flatMap(_.calories.toDoubleOption).getOrElse(0.0)
            quantity * caloriesPerUnit
          }.sum

          reportsData.add(new ReportItem(
            "=== SUMMARY ===",
            s"${filteredHistory.map(_.location).distinct.size} locations",
            s"${filteredHistory.map(_.foodItem).distinct.size} food types",
            totalQuantity.toString,
            filteredHistory.map(_.familyId).distinct.size.toString,
            totalCalories.toInt.toString,
            "100%"
          ))
        }
      } else {
        reportsData.add(new ReportItem("No distribution data", "Add food items and distribute to families", "to see reports here", "0", "0", "0", "0%"))
      }

      detailedReportsTable.setItems(reportsData)
      println(s"Loaded detailed reports with ${reportsData.size()} items")
    }
  }

  // NEW: Calculate distribution efficiency
  private def calculateDistributionEfficiency(dist: com.fooddistribution.database.DistributionHistoryData,
                                              foodItem: Option[com.fooddistribution.database.FoodItemData]): Double = {
    var efficiency = 80.0 // Base efficiency

    // Higher efficiency for larger quantities
    val quantity = dist.quantity.toIntOption.getOrElse(0)
    if (quantity > 10) efficiency += 10.0
    if (quantity > 20) efficiency += 5.0

    // Higher efficiency for high-calorie foods
    foodItem.flatMap(_.calories.toDoubleOption) match {
      case Some(calories) if calories > 200 => efficiency += 5.0
      case Some(calories) if calories > 100 => efficiency += 2.0
      case _ => // No bonus
    }

    // Status-based efficiency
    if (dist.status == "Completed") efficiency += 5.0

    math.min(99.0, efficiency)
  }

  // NEW: Load food bank reports with real performance metrics
  private def loadFoodBankReportsWithRealData(foodItems: List[com.fooddistribution.database.FoodItemData],
                                              distributionHistory: List[com.fooddistribution.database.DistributionHistoryData]): Unit = {
    if (foodBankReportsTable != null) {
      val foodBankData = FXCollections.observableArrayList[FoodBankReportItem]()

      if (foodItems.nonEmpty || distributionHistory.nonEmpty) {
        // Group by food type (storage areas)
        val typeGroups = foodItems.groupBy(_.foodType)

        typeGroups.foreach { case (foodType, items) =>
          val totalItems = items.size
          val totalQuantity = items.map(_.quantity.toIntOption.getOrElse(0)).sum
          val distributedItems = distributionHistory
            .filter(d => items.exists(_.name == d.foodItem))
            .map(_.quantity.toIntOption.getOrElse(0)).sum

          val utilization = if (totalQuantity > 0) {
            math.min(100.0, (distributedItems.toDouble / totalQuantity) * 100)
          } else 0.0

          val efficiency = calculateStorageEfficiency(totalItems, totalQuantity, distributedItems)

          foodBankData.add(new FoodBankReportItem(
            s"$foodType Storage",
            s"${totalQuantity * 2} units capacity", // Estimated capacity
            f"$utilization%.0f%%",
            s"$totalItems items ($totalQuantity units)",
            s"$distributedItems units distributed",
            f"$efficiency%.0f%%"
          ))
        }

        // Add distribution centers
        val locationGroups = distributionHistory.groupBy(_.location)
        locationGroups.foreach { case (location, distributions) =>
          val totalDistributed = distributions.map(_.quantity.toIntOption.getOrElse(0)).sum
          val uniqueFamilies = distributions.map(_.familyId).distinct.size
          val avgDistribution = if (distributions.nonEmpty) totalDistributed.toDouble / distributions.size else 0.0

          val efficiency = if (avgDistribution > 5) 90.0 else if (avgDistribution > 3) 85.0 else 75.0

          foodBankData.add(new FoodBankReportItem(
            location,
            s"${distributions.size} distributions",
            f"${math.min(100.0, (totalDistributed.toDouble / 500) * 100)}%.0f%%", // Utilization based on target
            s"$uniqueFamilies families served",
            s"$totalDistributed total units",
            f"$efficiency%.0f%%"
          ))
        }

        // Add overall summary
        val totalInventory = foodItems.map(_.quantity.toIntOption.getOrElse(0)).sum
        val totalDistributed = distributionHistory.map(_.quantity.toIntOption.getOrElse(0)).sum
        val overallEfficiency = if (totalInventory > 0) {
          math.min(95.0, (totalDistributed.toDouble / totalInventory) * 100)
        } else 0.0

        foodBankData.add(new FoodBankReportItem(
          "=== SYSTEM TOTAL ===",
          s"${foodItems.size} food types",
          f"${if (totalInventory > 0) (totalDistributed.toDouble / totalInventory) * 100 else 0.0}%.0f%%",
          s"$totalInventory total units",
          s"$totalDistributed distributed",
          f"$overallEfficiency%.0f%%"
        ))
      } else {
        foodBankData.add(new FoodBankReportItem("No data available", "Add food inventory to see reports", "0%", "0 items", "0 items", "0%"))
      }

      foodBankReportsTable.setItems(foodBankData)
      println(s"Loaded food bank reports with ${foodBankData.size()} items")
    }
  }

  // NEW: Calculate storage efficiency
  private def calculateStorageEfficiency(items: Int, quantity: Int, distributed: Int): Double = {
    var efficiency = 70.0 // Base efficiency

    // More items variety bonus
    if (items > 5) efficiency += 10.0
    if (items > 10) efficiency += 5.0

    // Good distribution ratio bonus
    if (quantity > 0) {
      val distributionRatio = distributed.toDouble / quantity
      if (distributionRatio > 0.5) efficiency += 15.0
      else if (distributionRatio > 0.3) efficiency += 10.0
      else if (distributionRatio > 0.1) efficiency += 5.0
    }

    math.min(95.0, efficiency)
  }

  // NEW: Load family reports with comprehensive analysis
  private def loadFamilyReportsWithRealData(families: List[com.fooddistribution.database.FamilyData],
                                            distributionHistory: List[com.fooddistribution.database.DistributionHistoryData]): Unit = {
    if (familyReportsTable != null) {
      val familyData = FXCollections.observableArrayList[FamilyReportItem]()

      if (families.nonEmpty) {
        families.foreach { family =>
          // Calculate comprehensive family statistics
          val familyDistributions = distributionHistory.filter(_.familyId == family.familyId)
          val totalReceived = familyDistributions.map(_.quantity.toIntOption.getOrElse(0)).sum
          val lastDistributionDate = if (familyDistributions.nonEmpty) {
            familyDistributions.maxBy(_.date).date
          } else {
            family.lastDistribution
          }

          // Determine family priority based on members and last distribution
          val memberCount = family.members.toIntOption.getOrElse(1)
          val daysSinceLastDistribution = Try {
            if (lastDistributionDate != "Never" && lastDistributionDate.nonEmpty) {
              val lastDate = LocalDate.parse(lastDistributionDate)
              java.time.temporal.ChronoUnit.DAYS.between(lastDate, LocalDate.now())
            } else {
              999 // High number for families that never received
            }
          }.getOrElse(999L)

          val status = if (daysSinceLastDistribution > 30) {
            "High Priority"
          } else if (daysSinceLastDistribution > 14) {
            "Medium Priority"
          } else {
            "Recently Served"
          }

          familyData.add(new FamilyReportItem(
            family.familyId,
            s"${family.familyName} (${memberCount} members)",
            family.members,
            lastDistributionDate,
            s"$totalReceived items (${familyDistributions.size} visits)",
            status
          ))
        }

        // Sort by priority (high priority first)
        val sortedData = familyData.asScala.toList.sortBy { item =>
          item.getStatus match {
            case "High Priority" => 1
            case "Medium Priority" => 2
            case "Recently Served" => 3
            case _ => 4
          }
        }

        familyData.clear()
        sortedData.foreach(familyData.add)

        // Add summary
        val totalFamilies = families.size
        val activeFamilies = families.count(_.status == "Active")
        val totalDistributions = distributionHistory.size
        val avgDistributionsPerFamily = if (totalFamilies > 0) totalDistributions.toDouble / totalFamilies else 0.0

        familyData.add(new FamilyReportItem(
          "=== SUMMARY ===",
          s"$totalFamilies total families",
          s"$activeFamilies active",
          s"Latest: ${if (distributionHistory.nonEmpty) distributionHistory.maxBy(_.date).date else "None"}",
          s"${totalDistributions} total distributions",
          f"Avg: $avgDistributionsPerFamily%.1f per family"
        ))
      } else {
        familyData.add(new FamilyReportItem("No families registered", "Register families to see reports", "0", "Never", "0 items", "Inactive"))
      }

      familyReportsTable.setItems(familyData)
      println(s"Loaded family reports with ${familyData.size()} items")
    }
  }

  // Keep as fallback when database is not available
  private def loadSampleDataAsFallback(): Unit = {
    Try {
      // Update statistics labels
      if (totalDistributionsLabel != null) totalDistributionsLabel.setText("Loading...")
      if (familiesServedLabel != null) familiesServedLabel.setText("Loading...")
      if (totalCaloriesLabel != null) totalCaloriesLabel.setText("Loading...")
      if (wasteReductionLabel != null) wasteReductionLabel.setText("Loading...")

      println("Sample data loaded as fallback")
    }.recover {
      case e => println(s"Error loading sample data: ${e.getMessage}")
    }
  }

  // Method to refresh data (call this when data changes in other parts of the app)
  def refreshReports(): Unit = {
    Platform.runLater(() => {
      if (manager != null) {
        loadRealDataFromDatabase()
        updateComboBoxesWithRealData()
      } else {
        loadPlaceholderData()
      }
    })
  }

  // Event Handlers for Analytics Dashboard Tab
  @FXML
  def handleGenerateReport(): Unit = {
    Try {
      println("Generating analytics report with current database data...")
      loadRealDataFromDatabase()

      val fromDate = if (reportFromDate != null && reportFromDate.getValue != null) reportFromDate.getValue.toString else "All time"
      val toDate = if (reportToDate != null && reportToDate.getValue != null) reportToDate.getValue.toString else "All time"

      showInfoAlert("Report Generated", s"Analytics report has been generated with current database data.\n\nDate range: $fromDate to $toDate")
    }.recover {
      case e => println(s"Error generating report: ${e.getMessage}")
    }
  }

  @FXML
  def handleExportReport(): Unit = {
    Try {
      val reportType = "Analytics Report"
      val timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

      showInfoAlert("Export Report",
        s"$reportType export functionality will be implemented.\n\n" +
          s"Export options:\n" +
          s"• PDF Report (analytics-report-$timestamp.pdf)\n" +
          s"• Excel Spreadsheet (analytics-data-$timestamp.xlsx)\n" +
          s"• CSV Data (distribution-data-$timestamp.csv)\n" +
          s"• JSON Data (report-data-$timestamp.json)")
    }.recover {
      case e => println(s"Error exporting report: ${e.getMessage}")
    }
  }

  // Event Handlers for Food Bank Reports Tab
  @FXML
  def handleGenerateFoodBankReport(): Unit = {
    Try {
      val selectedBank = if (foodBankCombo != null && foodBankCombo.getValue != null) foodBankCombo.getValue else "All Food Banks"
      val reportType = if (reportTypeCombo != null && reportTypeCombo.getValue != null) reportTypeCombo.getValue else "Performance Report"

      println(s"Generating $reportType for $selectedBank...")
      loadRealDataFromDatabase()

      showInfoAlert("Food Bank Report", s"$reportType generated for $selectedBank with current database data.\n\nReport includes real performance metrics, utilization rates, and efficiency analysis.")
    }.recover {
      case e => println(s"Error generating food bank report: ${e.getMessage}")
    }
  }

  // Event Handlers for Family Reports Tab
  @FXML
  def handleSearchFamilyReport(): Unit = {
    Try {
      val familyId = if (familySearchField != null) familySearchField.getText else ""
      if (familyId.nonEmpty && manager != null) {
        // Filter family reports based on ID or name
        val families = Try(manager.getAllFamilies().filter { family =>
          family.familyId.toLowerCase.contains(familyId.toLowerCase) ||
            family.familyName.toLowerCase.contains(familyId.toLowerCase)
        }).getOrElse(List.empty)

        val distributionHistory = Try(manager.getAllDistributionHistory()).getOrElse(List.empty)

        loadFamilyReportsWithRealData(families, distributionHistory)

        showInfoAlert("Family Report", s"Found ${families.size} families matching '$familyId'")
      } else {
        // Show all families
        loadRealDataFromDatabase()
        showInfoAlert("Family Reports", "Displaying all family distribution reports from database.")
      }
    }.recover {
      case e => println(s"Error searching family report: ${e.getMessage}")
    }
  }

  // Utility Methods
  private def showInfoAlert(alertTitle: String, message: String): Unit = {
    Try {
      val alert = new Alert(Alert.AlertType.Information) {
        title = alertTitle
        headerText = None
        contentText = message
      }
      alert.showAndWait()
    }.recover {
      case e => println(s"Error showing info alert: ${e.getMessage}")
    }
  }
}

// Data classes remain the same
class ReportItem(
                  private val _date: String,
                  private val _location: String,
                  private val _foodType: String,
                  private val _quantity: String,
                  private val _families: String,
                  private val _calories: String,
                  private val _efficiency: String
                ) {
  def getDate: String = _date
  def getLocation: String = _location
  def getFoodType: String = _foodType
  def getQuantity: String = _quantity
  def getFamilies: String = _families
  def getCalories: String = _calories
  def getEfficiency: String = _efficiency
}

class FoodBankReportItem(
                          private val _foodBank: String,
                          private val _capacity: String,
                          private val _utilization: String,
                          private val _currentInventory: String,
                          private val _itemsDistributed: String,
                          private val _efficiencyRating: String
                        ) {
  def getFoodBank: String = _foodBank
  def getCapacity: String = _capacity
  def getUtilization: String = _utilization
  def getCurrentInventory: String = _currentInventory
  def getItemsDistributed: String = _itemsDistributed
  def getEfficiencyRating: String = _efficiencyRating
}

class FamilyReportItem(
                        private val _familyId: String,
                        private val _familyName: String,
                        private val _members: String,
                        private val _lastDistribution: String,
                        private val _totalReceived: String,
                        private val _status: String
                      ) {
  def getFamilyId: String = _familyId
  def getFamilyName: String = _familyName
  def getMembers: String = _members
  def getLastDistribution: String = _lastDistribution
  def getTotalReceived: String = _totalReceived
  def getStatus: String = _status
}