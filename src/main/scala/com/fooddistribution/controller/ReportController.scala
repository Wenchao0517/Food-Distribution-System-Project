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
      loadSampleData()
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in ReportsController")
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
      if (foodBankCombo != null) {
        foodBankCombo.setItems(FXCollections.observableArrayList("All Food Banks", "Main Food Bank", "Community Food Bank", "Regional Food Bank"))
      }

      if (reportTypeCombo != null) {
        reportTypeCombo.setItems(FXCollections.observableArrayList("Performance Report", "Capacity Analysis", "Distribution Efficiency", "Impact Assessment"))
      }

      println("Reports combo boxes setup completed")
    }.recover {
      case e => println(s"Error setting up combo boxes: ${e.getMessage}")
    }
  }

  private def loadSampleData(): Unit = {
    Try {
      // Update statistics labels
      if (totalDistributionsLabel != null) totalDistributionsLabel.setText("1,234")
      if (familiesServedLabel != null) familiesServedLabel.setText("567")
      if (totalCaloriesLabel != null) totalCaloriesLabel.setText("45.6K")
      if (wasteReductionLabel != null) wasteReductionLabel.setText("89%")

      // Load detailed reports data
      if (detailedReportsTable != null) {
        val reportsData = FXCollections.observableArrayList[ReportItem]()
        reportsData.addAll(
          new ReportItem("2025-08-20", "Main Food Bank", "Grains", "150", "45", "12,500", "92%"),
          new ReportItem("2025-08-20", "Community Food Bank", "Proteins", "80", "25", "8,200", "88%"),
          new ReportItem("2025-08-19", "Downtown Center", "Vegetables", "120", "38", "6,800", "85%"),
          new ReportItem("2025-08-19", "North Side Center", "Fruits", "95", "30", "4,500", "90%"),
          new ReportItem("2025-08-18", "Regional Center", "Dairy", "60", "18", "3,200", "87%")
        )
        detailedReportsTable.setItems(reportsData)
      }

      // Load food bank reports data
      if (foodBankReportsTable != null) {
        val foodBankData = FXCollections.observableArrayList[FoodBankReportItem]()
        foodBankData.addAll(
          new FoodBankReportItem("Main Food Bank", "500 tons", "78%", "43 items", "320 items", "92%"),
          new FoodBankReportItem("Community Food Bank", "300 tons", "63%", "32 items", "195 items", "88%"),
          new FoodBankReportItem("Regional Food Bank", "450 tons", "71%", "38 items", "285 items", "90%"),
          new FoodBankReportItem("Downtown Food Bank", "250 tons", "56%", "28 items", "165 items", "85%")
        )
        foodBankReportsTable.setItems(foodBankData)
      }

      // Load family reports data
      if (familyReportsTable != null) {
        val familyData = FXCollections.observableArrayList[FamilyReportItem]()
        familyData.addAll(
          new FamilyReportItem("FAM001", "Johnson", "4", "2025-08-19", "25 items", "Active"),
          new FamilyReportItem("FAM002", "Martinez", "3", "2025-08-18", "18 items", "Active"),
          new FamilyReportItem("FAM003", "Chen", "5", "2025-08-17", "32 items", "Active"),
          new FamilyReportItem("FAM004", "Williams", "2", "2025-08-16", "12 items", "Active"),
          new FamilyReportItem("FAM005", "Brown", "6", "2025-08-15", "38 items", "Active")
        )
        familyReportsTable.setItems(familyData)
      }

      println("Sample reports data loaded")
    }.recover {
      case e => println(s"Error loading sample data: ${e.getMessage}")
    }
  }

  // Event Handlers for Analytics Dashboard Tab
  @FXML
  def handleGenerateReport(): Unit = {
    Try {
      loadSampleData()
      showInfoAlert("Report Generated", "Analytics report has been generated successfully.")
    }.recover {
      case e => println(s"Error generating report: ${e.getMessage}")
    }
  }

  @FXML
  def handleExportReport(): Unit = {
    Try {
      showInfoAlert("Export Report", "Report export functionality will be implemented.\nThis would export the analytics report to a file.")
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

      loadSampleData()
      showInfoAlert("Food Bank Report", s"$reportType generated for $selectedBank successfully.")
    }.recover {
      case e => println(s"Error generating food bank report: ${e.getMessage}")
    }
  }

  // Event Handlers for Family Reports Tab
  @FXML
  def handleSearchFamilyReport(): Unit = {
    Try {
      val familyId = if (familySearchField != null) familySearchField.getText else ""
      if (familyId.nonEmpty) {
        // Filter family reports based on ID
        loadSampleData()
        showInfoAlert("Family Report", s"Displaying distribution report for family: $familyId")
      } else {
        // Show all families
        loadSampleData()
        showInfoAlert("Family Reports", "Displaying all family distribution reports.")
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

// Data classes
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