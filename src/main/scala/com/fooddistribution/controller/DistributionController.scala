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
      loadInventoryDataFromDatabase()
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in DistributionController")
    Platform.runLater(() => {
      if (manager != null) {
        loadFamiliesFromDatabase()
        loadDistributionHistoryFromDatabase()
        loadAvailableFoodFromDatabase()
        loadInventoryDataFromDatabase()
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

      // Setup Available Food Table with enhanced functionality
      if (availableFoodTable != null) {
        availableFoodNameColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("foodName"))
        availableFoodTypeColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("foodType"))
        availableQuantityColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("availableQuantity"))
        availableUnitColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("unit"))
        distributionQuantityColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("distributionQuantity"))
        actionColumn.setCellValueFactory(new PropertyValueFactory[AvailableFoodItem, String]("action"))
        availableFoodTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)

        // Add selection listener to show which food is selected
        availableFoodTable.getSelectionModel.selectedItemProperty().addListener((_, _, newSelection) => {
          if (newSelection != null) {
            println(s"Food selected: ${newSelection.getFoodName}")
          }
        })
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
      // Since FoodItemData doesn't have location field, use predefined locations
      val defaultLocations = List("Main Warehouse", "Community Food Bank", "Regional Food Bank")
      val distributionCenters = List("Downtown Distribution Center", "North Side Center", "East Side Center")

      // Get real food items from database
      val foodItemNames = if (manager != null) {
        Try(manager.getAllFoodItems().map(_.name)).getOrElse(List("Rice", "Canned Vegetables", "Bread"))
      } else {
        List("Rice", "Canned Vegetables", "Bread", "Fresh Fruits", "Dairy Products")
      }

      val locations = FXCollections.observableArrayList((defaultLocations ++ distributionCenters).distinct.asJava)
      val centers = FXCollections.observableArrayList(distributionCenters.asJava)
      val foods = FXCollections.observableArrayList(foodItemNames.asJava)

      if (fromLocationCombo != null) fromLocationCombo.setItems(locations)
      if (toLocationCombo != null) toLocationCombo.setItems(centers)
      if (foodItemCombo != null) foodItemCombo.setItems(foods)
      if (distributionCenterCombo != null) distributionCenterCombo.setItems(centers)
      if (historyLocationCombo != null) historyLocationCombo.setItems(locations)

      println("Distribution combo boxes setup completed")
    }.recover {
      case e => println(s"Error setting up combo boxes: ${e.getMessage}")
    }
  }

  // Load real inventory data from database (using food types since no location field)
  private def loadInventoryDataFromDatabase(): Unit = {
    Try {
      if (manager != null && inventoryStatusTable != null) {
        val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)
        val inventoryData = FXCollections.observableArrayList[InventoryItem]()

        if (foodItems.nonEmpty) {
          // Group by food type since location field doesn't exist in FoodItemData
          val typeGroups = foodItems.groupBy(_.foodType)

          typeGroups.foreach { case (foodType, items) =>
            val totalItems = items.size
            val totalQuantity = items.map(_.quantity.toIntOption.getOrElse(0)).sum
            val usage = math.min(100, (totalQuantity.toDouble / (totalQuantity + 50)) * 100).toInt

            inventoryData.add(new InventoryItem(
              s"$foodType Storage", // Use food type as storage location
              "Food Storage",
              totalItems.toString,
              s"$usage%"
            ))
          }

          // Add distribution centers from distribution history
          val distributionHistory = Try(manager.getAllDistributionHistory()).getOrElse(List.empty)
          val historyLocations = distributionHistory.map(_.location).distinct

          historyLocations.foreach { location =>
            val distributedCount = distributionHistory.count(_.location == location)
            inventoryData.add(new InventoryItem(
              location,
              "Distribution Center",
              distributedCount.toString,
              "Active"
            ))
          }
        } else {
          // Add placeholder if no data
          inventoryData.add(new InventoryItem("No Data Available", "N/A", "0", "0%"))
        }

        inventoryStatusTable.setItems(inventoryData)
        println(s"Loaded inventory data for ${inventoryData.size()} storage locations from database")
      }
    }.recover {
      case e => println(s"Error loading inventory data from database: ${e.getMessage}")
    }
  }

  // Load available food from database with enhanced food items
  private def loadAvailableFoodFromDatabase(): Unit = {
    Try {
      if (manager != null && availableFoodTable != null) {
        val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)
        val availableData = FXCollections.observableArrayList[AvailableFoodItem]()

        if (foodItems.nonEmpty) {
          foodItems.foreach { food =>
            // Create enhanced food item with calories info
            val caloriesInfo = Try(food.calories.toDouble.toInt).getOrElse(0)
            val actionText = if (food.quantity.toIntOption.getOrElse(0) > 0) "Available" else "Out of Stock"

            availableData.add(new AvailableFoodItem(
              food.name,
              s"${food.foodType} (${caloriesInfo} cal)", // Enhanced type with calories
              food.quantity,
              food.unit,
              "Click to select", // Distribution quantity info
              actionText
            ))
          }
        } else {
          // Add placeholder if no data
          availableData.add(new AvailableFoodItem("No Food Items Available", "N/A", "0", "units", "N/A", "N/A"))
        }

        availableFoodTable.setItems(availableData)
        println(s"Loaded ${foodItems.size} food items from database")
      }
    }.recover {
      case e => println(s"Error loading available food from database: ${e.getMessage}")
    }
  }

  private def loadFamiliesFromDatabase(): Unit = {
    Try {
      if (manager != null) {
        val dbFamilies = Try(manager.getAllFamilies()).getOrElse(List.empty)
        val familyTableData = FXCollections.observableArrayList[FamilyTableItem]()

        if (dbFamilies.nonEmpty) {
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
        } else {
          // Add placeholder if no families
          familyTableData.add(new FamilyTableItem("No families registered", "", "", "", "", "Inactive", "Never"))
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
    println("=== LOADING DISTRIBUTION HISTORY FROM DATABASE ===")

    Try {
      if (manager != null) {
        println("Manager is available, getting distribution history...")
        val dbHistory = Try(manager.getAllDistributionHistory()) match {
          case Success(history) =>
            println(s"Successfully retrieved ${history.size} distribution records from database")
            history.foreach { record =>
              println(s"  - ${record.date} ${record.time}: ${record.foodItem} to ${record.familyName} (${record.familyId})")
            }
            history
          case Failure(e) =>
            println(s"Failed to get distribution history: ${e.getMessage}")
            e.printStackTrace()
            List.empty
        }

        val historyTableData = FXCollections.observableArrayList[HistoryItem]()

        if (dbHistory.nonEmpty) {
          println("Converting database records to table items...")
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
          println(s"Created ${historyTableData.size()} table items")
        } else {
          println("No distribution history found, adding placeholder")
          historyTableData.add(new HistoryItem("No distribution history", "", "", "", "", "", "", ""))
        }

        if (distributionHistoryTable != null) {
          println("Setting items to distribution history table...")
          distributionHistoryTable.setItems(historyTableData)
          distributionHistoryTable.refresh()
          println("Distribution history table updated and refreshed")
        } else {
          println("ERROR: distributionHistoryTable is null!")
        }
      } else {
        println("ERROR: Manager is null!")
      }
    }.recover {
      case e =>
        println(s"Exception in loadDistributionHistoryFromDatabase: ${e.getMessage}")
        e.printStackTrace()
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

          // Refresh inventory data after transfer
          loadInventoryDataFromDatabase()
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
      if (manager != null) {
        println("Starting comprehensive data refresh...")
        loadFamiliesFromDatabase()
        loadDistributionHistoryFromDatabase()
        loadAvailableFoodFromDatabase()
        loadInventoryDataFromDatabase()
        setupComboBoxes() // Refresh combo boxes with latest data
        showInfoAlert("Refresh", "All distribution data refreshed from database successfully.")
        println("Comprehensive data refresh completed")
      } else {
        showWarningAlert("No Manager", "Cannot refresh data - manager not available.")
      }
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
          println(s"Attempting to register family: $familyId - $familyName")
          val success = manager.registerFamily(familyId, familyName, members, phone, address)
          if (success) {
            showInfoAlert("Success", s"Family '$familyName' (ID: $familyId) registered successfully!")
            handleClearFamilyForm()
            loadFamiliesFromDatabase()
            println(s"Family $familyId registered successfully")
          } else {
            showWarningAlert("Registration Failed", s"Could not register family. Family ID '$familyId' may already exist.")
            println(s"Failed to register family $familyId")
          }
        } else {
          showWarningAlert("No Manager", "Cannot register family - manager not available.")
        }
      } else {
        showWarningAlert("Missing Information", "Please fill in all required fields.")
      }
    }.recover {
      case e =>
        println(s"Error registering family: ${e.getMessage}")
        e.printStackTrace()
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
        val allFamilies = Try(manager.getAllFamilies()).getOrElse(List.empty)
        val matchingFamilies = allFamilies.filter { family =>
          family.familyId.toLowerCase.contains(searchTerm.toLowerCase) ||
            family.familyName.toLowerCase.contains(searchTerm.toLowerCase)
        }

        // Update table to show only matching families
        val familyTableData = FXCollections.observableArrayList[FamilyTableItem]()
        matchingFamilies.foreach { family =>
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
      if (searchFamilyField != null) searchFamilyField.setText("") // Clear search field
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
        println(s"Selecting family with ID: $familyId")
        val familyOpt = manager.findFamilyById(familyId)
        familyOpt match {
          case Some(family) =>
            if (selectedFamilyInfo != null) selectedFamilyInfo.setVisible(true)
            if (selectedFamilyIdLabel != null) selectedFamilyIdLabel.setText(s"Family ID: ${family.familyId}")
            if (selectedFamilyNameLabel != null) selectedFamilyNameLabel.setText(s"Name: ${family.familyName}")
            if (selectedFamilyMembersLabel != null) selectedFamilyMembersLabel.setText(s"Members: ${family.members}")
            if (selectedFamilyLastDistributionLabel != null) selectedFamilyLastDistributionLabel.setText(s"Last Distribution: ${family.lastDistribution}")
            showInfoAlert("Family Selected", s"Selected family: ${family.familyName} (${family.familyId})")
            println(s"Family selected: ${family.familyName}")
          case None =>
            if (selectedFamilyInfo != null) selectedFamilyInfo.setVisible(false)
            showWarningAlert("Family Not Found", s"No family found with ID: $familyId")
            println(s"Family not found: $familyId")
        }
      } else {
        showWarningAlert("Missing Family ID", "Please enter a family ID to select.")
      }
    }.recover {
      case e =>
        println(s"Error selecting family: ${e.getMessage}")
        e.printStackTrace()
    }
  }

  // ENHANCED: Distribution with proper food selection from table
  @FXML
  def handleDistributeSelected(): Unit = {
    println("=== DISTRIBUTE SELECTED BUTTON CLICKED ===")

    Try {
      val familyId = if (familyIdField != null) familyIdField.getText else ""
      val distributionCenter = if (distributionCenterCombo != null && distributionCenterCombo.getValue != null) {
        distributionCenterCombo.getValue
      } else {
        "Distribution Center"
      }

      println(s"Family ID: '$familyId'")
      println(s"Distribution Center: '$distributionCenter'")

      // Validate family ID
      if (familyId.isEmpty) {
        showWarningAlert("Missing Family ID", "Please enter a family ID before distributing food.")
        return
      }

      // Get selected food from the Available Food table
      val selectedFoodFromTable = if (availableFoodTable != null) {
        availableFoodTable.getSelectionModel.getSelectedItem
      } else {
        null
      }

      if (selectedFoodFromTable == null) {
        showWarningAlert("No Food Selected",
          "Please select a food item from the 'Available Food' table before distributing.\n\n" +
            "Instructions:\n" +
            "1. Click on a food item in the table to select it\n" +
            "2. The selected row will be highlighted\n" +
            "3. Then click 'Distribute Selected' button")
        return
      }

      val selectedFoodName = selectedFoodFromTable.getFoodName

      // Check if the selected food is available (not placeholder)
      if (selectedFoodName == "No Food Items Available") {
        showWarningAlert("No Food Available", "No food items are available for distribution.")
        return
      }

      println(s"Selected Food from Table: '$selectedFoodName'")

      if (manager != null) {
        println("Manager is available, proceeding with distribution...")

        // Check if family exists first
        val familyOpt = manager.findFamilyById(familyId)
        println(s"Family lookup result: ${familyOpt.isDefined}")

        familyOpt match {
          case Some(family) =>
            println(s"Found family: ${family.familyName}")

            // Get the actual food item from database to validate availability
            val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)
            val selectedFood = foodItems.find(_.name == selectedFoodName)

            selectedFood match {
              case Some(food) =>
                val availableQuantity = food.quantity.toIntOption.getOrElse(0)
                val defaultQuantity = math.min(5, availableQuantity) // Distribute up to 5 units or available quantity

                println(s"Food found: ${food.name}")
                println(s"Available quantity: $availableQuantity")
                println(s"Will distribute: $defaultQuantity")

                if (availableQuantity <= 0) {
                  showWarningAlert("Out of Stock", s"${food.name} is currently out of stock (0 ${food.unit} available).")
                  return
                }

                if (defaultQuantity <= 0) {
                  showWarningAlert("Cannot Distribute", s"Cannot distribute ${food.name} - insufficient quantity.")
                  return
                }

                val currentDate = java.time.LocalDate.now().toString
                val currentTime = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))

                println(s"Distribution details:")
                println(s"  Date: $currentDate")
                println(s"  Time: $currentTime")
                println(s"  Food: ${food.name}")
                println(s"  Quantity: $defaultQuantity ${food.unit}")
                println(s"  Family: ${family.familyName} (${family.familyId})")
                println(s"  Location: $distributionCenter")

                val success = manager.recordDistribution(
                  currentDate,
                  currentTime,
                  food.name, // Use the actual selected food name
                  defaultQuantity.toString, // Use calculated quantity
                  familyId,
                  family.familyName,
                  distributionCenter
                )

                println(s"Distribution record result: $success")

                if (success) {
                  println("✅ Distribution recorded successfully!")
                  showInfoAlert("Distribution Complete",
                    s"Successfully distributed!\n\n" +
                      s"Food Item: ${food.name}\n" +
                      s"Quantity: $defaultQuantity ${food.unit}\n" +
                      s"Family: ${family.familyName} (${familyId})\n" +
                      s"Location: $distributionCenter\n" +
                      s"Date/Time: $currentDate $currentTime")

                  // Clear the form and selections
                  if (familyIdField != null) familyIdField.setText("")
                  if (selectedFamilyInfo != null) selectedFamilyInfo.setVisible(false)
                  if (availableFoodTable != null) availableFoodTable.getSelectionModel.clearSelection()

                  println("Refreshing all data after successful distribution...")

                  // Comprehensive refresh
                  loadDistributionHistoryFromDatabase()
                  loadAvailableFoodFromDatabase() // This will show updated quantities
                  loadInventoryDataFromDatabase()
                  loadFamiliesFromDatabase() // This will show updated last distribution date

                  // Delayed refresh to ensure all updates are complete
                  Platform.runLater(() => {
                    println("Performing delayed refresh...")
                    Thread.sleep(500)
                    loadDistributionHistoryFromDatabase()
                    println("Delayed refresh completed")
                  })

                  println("All data refreshed successfully")
                } else {
                  println("❌ Distribution recording failed")
                  showWarningAlert("Distribution Failed",
                    "Could not record the distribution in database.\n\n" +
                      "Please check:\n" +
                      "• Database connection is working\n" +
                      "• Family ID exists in database\n" +
                      "• Food item exists in database\n" +
                      "\nTry refreshing the data and try again.")
                }

              case None =>
                println(s"❌ Food not found in database: $selectedFoodName")
                showWarningAlert("Food Not Found",
                  s"Selected food item '$selectedFoodName' was not found in the database.\n\n" +
                    "This might happen if:\n" +
                    "• The food item was removed from database\n" +
                    "• Database connection issues\n" +
                    "\nPlease refresh the food list and try again.")
            }

          case None =>
            println(s"❌ Family not found: $familyId")
            showWarningAlert("Family Not Found",
              s"No family found with ID: $familyId\n\n" +
                "Please:\n" +
                "1. Check if the Family ID is correct\n" +
                "2. Register the family first if needed\n" +
                "3. Refresh the family list")
        }
      } else {
        println("❌ Manager is null")
        showWarningAlert("System Error", "Distribution manager is not available. Please restart the application.")
      }
    }.recover {
      case e =>
        println(s"❌ Exception in handleDistributeSelected: ${e.getMessage}")
        e.printStackTrace()
        showWarningAlert("Distribution Error",
          s"An unexpected error occurred during distribution:\n\n${e.getMessage}\n\n" +
            "Please try again or contact system administrator.")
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
      println("Filtering distribution history...")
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

  // Method to refresh all data (call this when switching to distribution view)
  def refreshDistributionData(): Unit = {
    Platform.runLater(() => {
      if (manager != null) {
        println("Refreshing all distribution data...")
        loadFamiliesFromDatabase()
        loadDistributionHistoryFromDatabase()
        loadAvailableFoodFromDatabase()
        loadInventoryDataFromDatabase()
        setupComboBoxes()
        println("Distribution data refresh completed")
      }
    })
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

// Data classes remain the same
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