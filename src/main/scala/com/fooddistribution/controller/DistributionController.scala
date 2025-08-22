package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.scene.control.Alert
import com.fooddistribution.model.FoodDistributionManager
import com.fooddistribution.database.{FamilyData, DistributionHistoryData}
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{Label, TableView, TableColumn, ComboBox, TextField, Button, TextArea}
import javafx.scene.layout.VBox
import javafx.collections.FXCollections
import javafx.scene.control.cell.PropertyValueFactory
import java.net.URL
import java.util.ResourceBundle
import scala.util.{Try, Success, Failure}
import javafx.application.Platform
import scala.jdk.CollectionConverters._

class DistributionController extends Initializable {

  // Food Transfer Tab
  @FXML private var fromLocationCombo: ComboBox[String] = _
  @FXML private var toLocationCombo: ComboBox[String] = _
  @FXML private var foodItemCombo: ComboBox[String] = _
  @FXML private var transferFoodButton: Button = _
  @FXML private var refreshButton: Button = _
  @FXML private var inventoryStatusTable: TableView[InventoryItem] = _
  @FXML private var locationColumn: TableColumn[InventoryItem, String] = _
  @FXML private var typeColumn: TableColumn[InventoryItem, String] = _
  @FXML private var totalItemsColumn: TableColumn[InventoryItem, String] = _
  @FXML private var capacityUsageColumn: TableColumn[InventoryItem, String] = _

  // Family Management Tab
  @FXML private var newFamilyIdField: TextField = _
  @FXML private var newFamilyNameField: TextField = _
  @FXML private var familyMembersField: TextField = _
  @FXML private var familyPhoneField: TextField = _
  @FXML private var familyAddressArea: TextArea = _
  @FXML private var registerFamilyButton: Button = _
  @FXML private var clearFamilyFormButton: Button = _
  @FXML private var searchFamilyField: TextField = _
  @FXML private var searchFamilyButton: Button = _
  @FXML private var refreshFamiliesButton: Button = _
  @FXML private var familiesTable: TableView[FamilyTableItem] = _
  @FXML private var familyIdColumn: TableColumn[FamilyTableItem, String] = _
  @FXML private var familyNameColumn: TableColumn[FamilyTableItem, String] = _
  @FXML private var familyMembersColumn: TableColumn[FamilyTableItem, String] = _
  @FXML private var familyPhoneColumn: TableColumn[FamilyTableItem, String] = _
  @FXML private var familyAddressColumn: TableColumn[FamilyTableItem, String] = _
  @FXML private var familyStatusColumn: TableColumn[FamilyTableItem, String] = _
  @FXML private var familyLastDistributionColumn: TableColumn[FamilyTableItem, String] = _

  // Distribute to Families Tab
  @FXML private var distributionCenterCombo: ComboBox[String] = _
  @FXML private var familyIdField: TextField = _
  @FXML private var selectFamilyButton: Button = _
  @FXML private var selectedFamilyInfo: VBox = _
  @FXML private var selectedFamilyIdLabel: Label = _
  @FXML private var selectedFamilyNameLabel: Label = _
  @FXML private var selectedFamilyMembersLabel: Label = _
  @FXML private var selectedFamilyLastDistributionLabel: Label = _
  @FXML private var availableFoodTable: TableView[AvailableFoodItem] = _
  @FXML private var availableFoodNameColumn: TableColumn[AvailableFoodItem, String] = _
  @FXML private var availableFoodTypeColumn: TableColumn[AvailableFoodItem, String] = _
  @FXML private var availableQuantityColumn: TableColumn[AvailableFoodItem, String] = _
  @FXML private var availableUnitColumn: TableColumn[AvailableFoodItem, String] = _
  @FXML private var distributionQuantityColumn: TableColumn[AvailableFoodItem, String] = _
  @FXML private var actionColumn: TableColumn[AvailableFoodItem, String] = _
  @FXML private var distributeSelectedButton: Button = _
  @FXML private var clearSelectionButton: Button = _

  // Distribution History Tab
  @FXML private var fromDatePicker: javafx.scene.control.DatePicker = _
  @FXML private var toDatePicker: javafx.scene.control.DatePicker = _
  @FXML private var historyLocationCombo: ComboBox[String] = _
  @FXML private var historyFamilyIdField: TextField = _
  @FXML private var filterHistoryButton: Button = _
  @FXML private var exportHistoryButton: Button = _
  @FXML private var distributionHistoryTable: TableView[HistoryItem] = _
  @FXML private var historyDateColumn: TableColumn[HistoryItem, String] = _
  @FXML private var historyTimeColumn: TableColumn[HistoryItem, String] = _
  @FXML private var historyFoodItemColumn: TableColumn[HistoryItem, String] = _
  @FXML private var historyQuantityColumn: TableColumn[HistoryItem, String] = _
  @FXML private var historyFamilyIdColumn: TableColumn[HistoryItem, String] = _
  @FXML private var historyFamilyNameColumn: TableColumn[HistoryItem, String] = _
  @FXML private var historyLocationColumn: TableColumn[HistoryItem, String] = _
  @FXML private var historyStatusColumn: TableColumn[HistoryItem, String] = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("DistributionController initialized")
    Platform.runLater(() => {
      setupTables()
      setupComboBoxes()
      loadSampleData()
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in DistributionController")
    Platform.runLater(() => {
      if (manager != null) {
        loadFamiliesFromDatabase()
        loadDistributionHistoryFromDatabase()
      }
    })
  }

  private def setupTables(): Unit = {
    Try {
      // Setup Inventory Status Table
      if (inventoryStatusTable != null) {
        locationColumn.setCellValueFactory(new PropertyValueFactory[InventoryItem, String]("location"))
        typeColumn.setCellValueFactory(new PropertyValueFactory[InventoryItem, String]("locationType"))
        totalItemsColumn.setCellValueFactory(new PropertyValueFactory[InventoryItem, String]("totalItems"))
        capacityUsageColumn.setCellValueFactory(new PropertyValueFactory[InventoryItem, String]("capacityUsage"))
        inventoryStatusTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      // Setup Families Table
      if (familiesTable != null) {
        familyIdColumn.setCellValueFactory(new PropertyValueFactory[FamilyTableItem, String]("familyId"))
        familyNameColumn.setCellValueFactory(new PropertyValueFactory[FamilyTableItem, String]("familyName"))
        familyMembersColumn.setCellValueFactory(new PropertyValueFactory[FamilyTableItem, String]("members"))
        familyPhoneColumn.setCellValueFactory(new PropertyValueFactory[FamilyTableItem, String]("phone"))
        familyAddressColumn.setCellValueFactory(new PropertyValueFactory[FamilyTableItem, String]("address"))
        familyStatusColumn.setCellValueFactory(new PropertyValueFactory[FamilyTableItem, String]("status"))
        familyLastDistributionColumn.setCellValueFactory(new PropertyValueFactory[FamilyTableItem, String]("lastDistribution"))
        familiesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      // Setup Available Food Table
      if (availableFoodTable != null) {
        availableFoodNameColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("foodName"))
        availableFoodTypeColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("foodType"))
        availableQuantityColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("availableQuantity"))
        availableUnitColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("unit"))
        distributionQuantityColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("distributionQuantity"))
        actionColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("action"))
        availableFoodTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      // Setup Distribution History Table
      if (distributionHistoryTable != null) {
        historyDateColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("date"))
        historyTimeColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("time"))
        historyFoodItemColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("foodItem"))
        historyQuantityColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("quantity"))
        historyFamilyIdColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("familyId"))
        historyFamilyNameColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("familyName"))
        historyLocationColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("location"))
        historyStatusColumn.setCellValueFactory(new PropertyValueFactory[HistoryItem, String]("status"))
        distributionHistoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      println("Distribution tables setup completed")
    }.recover {
      case e => println(s"Error setting up Distribution tables: ${e.getMessage}")
    }
  }

  private def setupComboBoxes(): Unit = {
    Try {
      val locations = FXCollections.observableArrayList("Main Food Bank", "Community Food Bank", "Downtown Distribution Center", "North Side Center")
      val distributionCenters = FXCollections.observableArrayList("Downtown Distribution Center", "North Side Center", "East Side Center")
      val foodItems = FXCollections.observableArrayList("Rice (5kg bags)", "Canned Vegetables", "Bread Loaves", "Fresh Fruits", "Dairy Products")

      if (fromLocationCombo != null) fromLocationCombo.setItems(locations)
      if (toLocationCombo != null) toLocationCombo.setItems(distributionCenters)
      if (foodItemCombo != null) foodItemCombo.setItems(foodItems)
      if (distributionCenterCombo != null) distributionCenterCombo.setItems(distributionCenters)
      if (historyLocationCombo != null) historyLocationCombo.setItems(locations)

      println("Distribution combo boxes setup completed")
    }.recover {
      case e => println(s"Error setting up combo boxes: ${e.getMessage}")
    }
  }

  private def loadSampleData(): Unit = {
    Try {
      // Load inventory status data
      if (inventoryStatusTable != null) {
        val inventoryData = FXCollections.observableArrayList[InventoryItem]()
        inventoryData.addAll(
          new InventoryItem("Main Food Bank", "Food Bank", "43", "78%"),
          new InventoryItem("Community Food Bank", "Food Bank", "32", "63%"),
          new InventoryItem("Downtown Distribution Center", "Distribution Center", "28", "56%"),
          new InventoryItem("North Side Center", "Distribution Center", "19", "38%")
        )
        inventoryStatusTable.setItems(inventoryData)
      }

      // Load available food data
      if (availableFoodTable != null) {
        val availableData = FXCollections.observableArrayList[AvailableFoodItem]()
        availableData.addAll(
          new AvailableFoodItem("Rice", "Staple", "50", "kg", "0", "Select"),
          new AvailableFoodItem("Canned Beans", "Protein", "30", "cans", "0", "Select"),
          new AvailableFoodItem("Bread", "Carbs", "20", "loaves", "0", "Select"),
          new AvailableFoodItem("Fresh Vegetables", "Produce", "15", "kg", "0", "Select")
        )
        availableFoodTable.setItems(availableData)
      }

      println("Sample distribution data loaded")
    }.recover {
      case e => println(s"Error loading sample data: ${e.getMessage}")
    }
  }

  private def loadFamiliesFromDatabase(): Unit = {
    Try {
      if (manager != null) {
        val dbFamilies = manager.getAllFamilies()
        val familyTableData = FXCollections.observableArrayList[FamilyTableItem]()

        dbFamilies.foreach { family =>
          familyTableData.add(new FamilyTableItem(
            family.familyId,
            family.familyName,
            family.members,
            family.phone,
            family.address,
            family.status,
            family.lastDistribution
          ))
        }

        if (familiesTable != null) {
          familiesTable.setItems(familyTableData)
          println(s"Loaded ${dbFamilies.size} families from database")
        }
      }
    }.recover {
      case e => println(s"Error loading families from database: ${e.getMessage}")
    }
  }

  private def loadDistributionHistoryFromDatabase(): Unit = {
    Try {
      if (manager != null) {
        val dbHistory = manager.getAllDistributionHistory()
        val historyTableData = FXCollections.observableArrayList[HistoryItem]()

        dbHistory.foreach { history =>
          historyTableData.add(new HistoryItem(
            history.date,
            history.time,
            history.foodItem,
            history.quantity,
            history.familyId,
            history.familyName,
            history.location,
            history.status
          ))
        }

        if (distributionHistoryTable != null) {
          distributionHistoryTable.setItems(historyTableData)
          println(s"Loaded ${dbHistory.size} distribution history records from database")
        }
      }
    }.recover {
      case e => println(s"Error loading distribution history from database: ${e.getMessage}")
    }
  }

  @FXML
  def handleTransferFood(): Unit = {
    Try {
      val fromLocation = if (fromLocationCombo != null && fromLocationCombo.getValue != null) fromLocationCombo.getValue else ""
      val toLocation = if (toLocationCombo != null && toLocationCombo.getValue != null) toLocationCombo.getValue else ""
      val foodItem = if (foodItemCombo != null && foodItemCombo.getValue != null) foodItemCombo.getValue else ""

      if (fromLocation.nonEmpty && toLocation.nonEmpty && foodItem.nonEmpty) {
        if (fromLocation != toLocation) {
          showInfoAlert("Transfer Successful", s"Transferred $foodItem from $fromLocation to $toLocation successfully!")
          if (fromLocationCombo != null) fromLocationCombo.setValue(null)
          if (toLocationCombo != null) toLocationCombo.setValue(null)
          if (foodItemCombo != null) foodItemCombo.setValue(null)
        } else {
          showWarningAlert("Invalid Transfer", "Source and destination locations cannot be the same.")
        }
      } else {
        showWarningAlert("Missing Information", "Please select all required fields for the transfer.")
      }
    }.recover {
      case e => println(s"Error transferring food: ${e.getMessage}")
    }
  }

  @FXML
  def handleRefresh(): Unit = {
    Try {
      loadSampleData()
      if (manager != null) {
        loadFamiliesFromDatabase()
        loadDistributionHistoryFromDatabase()
      }
      showInfoAlert("Refresh", "Distribution data refreshed successfully.")
    }.recover {
      case e => println(s"Error refreshing data: ${e.getMessage}")
    }
  }

  @FXML
  def handleRegisterFamily(): Unit = {
    Try {
      val familyId = if (newFamilyIdField != null) newFamilyIdField.getText else ""
      val familyName = if (newFamilyNameField != null) newFamilyNameField.getText else ""
      val members = if (familyMembersField != null) familyMembersField.getText else ""
      val phone = if (familyPhoneField != null) familyPhoneField.getText else ""
      val address = if (familyAddressArea != null) familyAddressArea.getText else ""

      if (familyId.nonEmpty && familyName.nonEmpty && members.nonEmpty && phone.nonEmpty && address.nonEmpty) {
        if (manager != null) {
          val success = manager.registerFamily(familyId, familyName, members, phone, address)
          if (success) {
            showInfoAlert("Success", s"Family '$familyName' (ID: $familyId) registered successfully!")
            handleClearFamilyForm()
            loadFamiliesFromDatabase()
          } else {
            showWarningAlert("Registration Failed", s"Could not register family. Family ID '$familyId' may already exist.")
          }
        } else {
          showWarningAlert("No Manager", "Cannot register family - manager not available.")
        }
      } else {
        showWarningAlert("Missing Information", "Please fill in all required fields.")
      }
    }.recover {
      case e => println(s"Error registering family: ${e.getMessage}")
    }
  }

  @FXML
  def handleClearFamilyForm(): Unit = {
    Try {
      if (newFamilyIdField != null) newFamilyIdField.setText("")
      if (newFamilyNameField != null) newFamilyNameField.setText("")
      if (familyMembersField != null) familyMembersField.setText("")
      if (familyPhoneField != null) familyPhoneField.setText("")
      if (familyAddressArea != null) familyAddressArea.setText("")
    }.recover {
      case e => println(s"Error clearing family form: ${e.getMessage}")
    }
  }

  @FXML
  def handleSearchFamily(): Unit = {
    Try {
      val searchTerm = if (searchFamilyField != null) searchFamilyField.getText else ""
      if (searchTerm.nonEmpty && manager != null) {
        val allFamilies = manager.getAllFamilies()
        val matchingFamilies = allFamilies.filter { family =>
          family.familyId.toLowerCase.contains(searchTerm.toLowerCase) ||
            family.familyName.toLowerCase.contains(searchTerm.toLowerCase)
        }
        showInfoAlert("Search Results", s"Found ${matchingFamilies.size} families matching '$searchTerm'")
      } else {
        showWarningAlert("Missing Search Term", "Please enter a family ID or name to search.")
      }
    }.recover {
      case e => println(s"Error searching families: ${e.getMessage}")
    }
  }

  @FXML
  def handleRefreshFamilies(): Unit = {
    Try {
      loadFamiliesFromDatabase()
      showInfoAlert("Refresh", "Families list refreshed successfully.")
    }.recover {
      case e => println(s"Error refreshing families: ${e.getMessage}")
    }
  }

  @FXML
  def handleSelectFamily(): Unit = {
    Try {
      val familyId = if (familyIdField != null) familyIdField.getText else ""
      if (familyId.nonEmpty && manager != null) {
        val familyOpt = manager.findFamilyById(familyId)
        familyOpt match {
          case Some(family) =>
            if (selectedFamilyInfo != null) selectedFamilyInfo.setVisible(true)
            if (selectedFamilyIdLabel != null) selectedFamilyIdLabel.setText(s"Family ID: ${family.familyId}")
            if (selectedFamilyNameLabel != null) selectedFamilyNameLabel.setText(s"Name: ${family.familyName}")
            if (selectedFamilyMembersLabel != null) selectedFamilyMembersLabel.setText(s"Members: ${family.members}")
            if (selectedFamilyLastDistributionLabel != null) selectedFamilyLastDistributionLabel.setText(s"Last Distribution: ${family.lastDistribution}")
            showInfoAlert("Family Selected", s"Selected family: ${family.familyName} (${family.familyId})")
          case None =>
            if (selectedFamilyInfo != null) selectedFamilyInfo.setVisible(false)
            showWarningAlert("Family Not Found", s"No family found with ID: $familyId")
        }
      } else {
        showWarningAlert("Missing Family ID", "Please enter a family ID to select.")
      }
    }.recover {
      case e => println(s"Error selecting family: ${e.getMessage}")
    }
  }

  @FXML
  def handleDistributeSelected(): Unit = {
    Try {
      val familyId = if (familyIdField != null) familyIdField.getText else ""
      if (familyId.nonEmpty) {
        if (manager != null) {
          val currentDate = java.time.LocalDate.now().toString
          val currentTime = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))

          val familyOpt = manager.findFamilyById(familyId)
          val familyName = familyOpt.map(_.familyName).getOrElse("Unknown")

          val success = manager.recordDistribution(
            currentDate,
            currentTime,
            "Rice Package",
            "5",
            familyId,
            familyName,
            "Distribution Center"
          )

          if (success) {
            showInfoAlert("Distribution Complete", s"Food items distributed to family $familyId ($familyName) successfully!")
            if (familyIdField != null) familyIdField.setText("")
            if (selectedFamilyInfo != null) selectedFamilyInfo.setVisible(false)
            loadDistributionHistoryFromDatabase()
          } else {
            showWarningAlert("Distribution Failed", "Could not record the distribution.")
          }
        } else {
          showWarningAlert("No Manager", "Cannot record distribution - manager not available.")
        }
      } else {
        showWarningAlert("Missing Family ID", "Please enter a family ID before distributing food.")
      }
    }.recover {
      case e => println(s"Error distributing food: ${e.getMessage}")
    }
  }

  @FXML
  def handleClearSelection(): Unit = {
    Try {
      if (availableFoodTable != null) {
        availableFoodTable.getSelectionModel.clearSelection()
      }
      if (familyIdField != null) familyIdField.setText("")
      if (selectedFamilyInfo != null) selectedFamilyInfo.setVisible(false)
      showInfoAlert("Selection Cleared", "All selections have been cleared.")
    }.recover {
      case e => println(s"Error clearing selection: ${e.getMessage}")
    }
  }

  @FXML
  def handleFilterHistory(): Unit = {
    Try {
      loadDistributionHistoryFromDatabase()
      showInfoAlert("Filter Applied", "Distribution history has been filtered successfully.")
    }.recover {
      case e => println(s"Error filtering history: ${e.getMessage}")
    }
  }

  @FXML
  def handleExportHistory(): Unit = {
    Try {
      showInfoAlert("Export History", "History export functionality will be implemented.\nThis would export the distribution history to a file.")
    }.recover {
      case e => println(s"Error exporting history: ${e.getMessage}")
    }
  }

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

  private def showWarningAlert(alertTitle: String, message: String): Unit = {
    Try {
      val alert = new Alert(Alert.AlertType.Warning) {
        title = alertTitle
        headerText = None
        contentText = message
      }
      alert.showAndWait()
    }.recover {
      case e => println(s"Error showing warning alert: ${e.getMessage}")
    }
  }
}

class InventoryItem(
                     private val _location: String,
                     private val _locationType: String,
                     private val _totalItems: String,
                     private val _capacityUsage: String
                   ) {
  def getLocation: String = _location
  def getLocationType: String = _locationType
  def getTotalItems: String = _totalItems
  def getCapacityUsage: String = _capacityUsage
}

class FamilyTableItem(
                       private val _familyId: String,
                       private val _familyName: String,
                       private val _members: String,
                       private val _phone: String,
                       private val _address: String,
                       private val _status: String,
                       private val _lastDistribution: String
                     ) {
  def getFamilyId: String = _familyId
  def getFamilyName: String = _familyName
  def getMembers: String = _members
  def getPhone: String = _phone
  def getAddress: String = _address
  def getStatus: String = _status
  def getLastDistribution: String = _lastDistribution
}

class AvailableFoodItem(
                         private val _foodName: String,
                         private val _foodType: String,
                         private val _availableQuantity: String,
                         private val _unit: String,
                         private val _distributionQuantity: String,
                         private val _action: String
                       ) {
  def getFoodName: String = _foodName
  def getFoodType: String = _foodType
  def getAvailableQuantity: String = _availableQuantity
  def getUnit: String = _unit
  def getDistributionQuantity: String = _distributionQuantity
  def getAction: String = _action
}

class HistoryItem(
                   private val _date: String,
                   private val _time: String,
                   private val _foodItem: String,
                   private val _quantity: String,
                   private val _familyId: String,
                   private val _familyName: String,
                   private val _location: String,
                   private val _status: String
                 ) {
  def getDate: String = _date
  def getTime: String = _time
  def getFoodItem: String = _foodItem
  def getQuantity: String = _quantity
  def getFamilyId: String = _familyId
  def getFamilyName: String = _familyName
  def getLocation: String = _location
  def getStatus: String = _status
}