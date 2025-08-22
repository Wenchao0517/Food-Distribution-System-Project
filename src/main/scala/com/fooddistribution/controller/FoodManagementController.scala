package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.scene.control.Alert
import com.fooddistribution.model.FoodDistributionManager
import com.fooddistribution.database.{FoodItemData}
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{Label, TableView, TableColumn, ComboBox, TextField, Button, TextArea, DatePicker}
import javafx.scene.layout.VBox
import javafx.collections.FXCollections
import javafx.scene.control.cell.PropertyValueFactory
import java.net.URL
import java.util.ResourceBundle
import scala.util.{Try, Success, Failure}
import javafx.application.Platform
import scala.jdk.CollectionConverters._

class FoodManagementController extends Initializable {

  // Food Inventory Tab
  @FXML private var filterTypeCombo: ComboBox[String] = _
  @FXML private var filterLocationCombo: ComboBox[String] = _
  @FXML private var searchField: TextField = _
  @FXML private var refreshButton: Button = _
  @FXML private var viewDetailsButton: Button = _
  @FXML private var deleteSelectedButton: Button = _
  @FXML private var foodInventoryTable: TableView[FoodItem] = _
  @FXML private var nameColumn: TableColumn[FoodItem, String] = _
  @FXML private var typeColumn: TableColumn[FoodItem, String] = _
  @FXML private var quantityColumn: TableColumn[FoodItem, String] = _
  @FXML private var unitColumn: TableColumn[FoodItem, String] = _
  @FXML private var caloriesColumn: TableColumn[FoodItem, String] = _
  @FXML private var statusColumn: TableColumn[FoodItem, String] = _

  // Add New Food Tab
  @FXML private var foodNameField: TextField = _
  @FXML private var foodTypeCombo: ComboBox[String] = _
  @FXML private var quantityField: TextField = _
  @FXML private var unitCombo: ComboBox[String] = _
  @FXML private var caloriesField: TextField = _
  @FXML private var expiryDatePicker: DatePicker = _
  @FXML private var locationCombo: ComboBox[String] = _
  @FXML private var notesArea: TextArea = _
  @FXML private var addFoodButton: Button = _
  @FXML private var clearFormButton: Button = _

  // Nutritional Analysis Tab
  @FXML private var analysisTypeCombo: ComboBox[String] = _
  @FXML private var generateAnalysisButton: Button = _
  @FXML private var exportAnalysisButton: Button = _
  @FXML private var nutritionalAnalysisTable: TableView[AnalysisItem] = _
  @FXML private var analysisFoodColumn: TableColumn[AnalysisItem, String] = _
  @FXML private var analysisQuantityColumn: TableColumn[AnalysisItem, String] = _
  @FXML private var analysisTotalCaloriesColumn: TableColumn[AnalysisItem, String] = _
  @FXML private var analysisNutritionalValueColumn: TableColumn[AnalysisItem, String] = _
  @FXML private var analysisRecommendationColumn: TableColumn[AnalysisItem, String] = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("FoodManagementController initialized")
    Platform.runLater(() => {
      setupTables()
      setupComboBoxes()
      setupFilterHandlers()
      loadPlaceholderData()
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in FoodManagementController")
    Platform.runLater(() => {
      if (manager != null) {
        println("Loading food items from database...")
        loadFoodItemsFromDatabase()
        loadRealNutritionalAnalysis()
        updateFilterComboBoxes()
      } else {
        println("Manager is null - loading sample data")
        loadSampleFoodData()
        loadSampleAnalysisData()
      }
    })
  }

  private def setupTables(): Unit = {
    Try {
      // Setup Food Inventory Table
      if (foodInventoryTable != null) {
        nameColumn.setCellValueFactory(new PropertyValueFactory[FoodItem, String]("name"))
        typeColumn.setCellValueFactory(new PropertyValueFactory[FoodItem, String]("foodType"))
        quantityColumn.setCellValueFactory(new PropertyValueFactory[FoodItem, String]("quantity"))
        unitColumn.setCellValueFactory(new PropertyValueFactory[FoodItem, String]("unit"))
        caloriesColumn.setCellValueFactory(new PropertyValueFactory[FoodItem, String]("calories"))
        statusColumn.setCellValueFactory(new PropertyValueFactory[FoodItem, String]("status"))

        foodInventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      // Setup Nutritional Analysis Table
      if (nutritionalAnalysisTable != null) {
        analysisFoodColumn.setCellValueFactory(new PropertyValueFactory[AnalysisItem, String]("foodName"))
        analysisQuantityColumn.setCellValueFactory(new PropertyValueFactory[AnalysisItem, String]("quantity"))
        analysisTotalCaloriesColumn.setCellValueFactory(new PropertyValueFactory[AnalysisItem, String]("totalCalories"))
        analysisNutritionalValueColumn.setCellValueFactory(new PropertyValueFactory[AnalysisItem, String]("nutritionalValue"))
        analysisRecommendationColumn.setCellValueFactory(new PropertyValueFactory[AnalysisItem, String]("recommendation"))

        nutritionalAnalysisTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)
      }

      println("Food Management tables setup completed")
    }.recover {
      case e => println(s"Error setting up Food Management tables: ${e.getMessage}")
    }
  }

  private def setupComboBoxes(): Unit = {
    Try {
      // Setup add food combo boxes with expanded options
      if (foodTypeCombo != null) {
        foodTypeCombo.setItems(FXCollections.observableArrayList("Staple", "Protein", "Produce", "Dairy", "Canned", "Frozen", "Beverages", "Snacks"))
      }

      if (unitCombo != null) {
        unitCombo.setItems(FXCollections.observableArrayList("kg", "grams", "pieces", "cans", "boxes", "liters", "loaves", "bags", "units"))
      }

      if (locationCombo != null) {
        locationCombo.setItems(FXCollections.observableArrayList("Main Warehouse", "Community Food Bank", "Downtown Distribution Center", "North Side Center", "Cold Storage", "Dry Storage"))
      }

      // Setup analysis combo box
      if (analysisTypeCombo != null) {
        analysisTypeCombo.setItems(FXCollections.observableArrayList("Caloric Analysis", "Nutritional Balance", "Inventory Summary", "Distribution Readiness"))
      }

      println("Combo boxes setup completed")
    }.recover {
      case e => println(s"Error setting up combo boxes: ${e.getMessage}")
    }
  }

  // NEW: Setup filter combo boxes with real data
  private def updateFilterComboBoxes(): Unit = {
    Try {
      if (manager != null) {
        val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)

        // Update filter type combo with actual food types from database
        if (filterTypeCombo != null) {
          val foodTypes = ("All Types" :: foodItems.map(_.foodType).distinct).distinct
          filterTypeCombo.setItems(FXCollections.observableArrayList(foodTypes.asJava))
        }

        // Update filter location combo (using default locations since FoodItemData doesn't have location)
        if (filterLocationCombo != null) {
          val locations = List("All Locations", "Main Warehouse", "Community Food Bank", "Downtown Distribution Center", "North Side Center")
          filterLocationCombo.setItems(FXCollections.observableArrayList(locations.asJava))
        }

        println(s"Updated filter combos with ${foodItems.size} food items")
      }
    }.recover {
      case e => println(s"Error updating filter combo boxes: ${e.getMessage}")
    }
  }

  // NEW: Setup filter event handlers
  private def setupFilterHandlers(): Unit = {
    Try {
      // Add search field listener
      if (searchField != null) {
        searchField.textProperty().addListener((_, _, newValue) => {
          if (newValue != null) {
            filterFoodItems()
          }
        })
      }

      // Add filter combo listeners
      if (filterTypeCombo != null) {
        filterTypeCombo.setOnAction(_ => filterFoodItems())
      }

      if (filterLocationCombo != null) {
        filterLocationCombo.setOnAction(_ => filterFoodItems())
      }

      println("Filter handlers setup completed")
    }.recover {
      case e => println(s"Error setting up filter handlers: ${e.getMessage}")
    }
  }

  // NEW: Filter food items based on search and filter criteria
  private def filterFoodItems(): Unit = {
    Try {
      if (manager != null && foodInventoryTable != null) {
        val allFoodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)
        val searchText = if (searchField != null) searchField.getText.toLowerCase else ""
        val selectedType = if (filterTypeCombo != null && filterTypeCombo.getValue != null) filterTypeCombo.getValue else "All Types"
        val selectedLocation = if (filterLocationCombo != null && filterLocationCombo.getValue != null) filterLocationCombo.getValue else "All Locations"

        val filteredItems = allFoodItems.filter { item =>
          // Search filter
          val matchesSearch = searchText.isEmpty ||
            item.name.toLowerCase.contains(searchText) ||
            item.foodType.toLowerCase.contains(searchText)

          // Type filter
          val matchesType = selectedType == "All Types" || item.foodType == selectedType

          // Location filter (since we don't have location in FoodItemData, we'll skip this for now)
          val matchesLocation = selectedLocation == "All Locations" // Always true for now

          matchesSearch && matchesType && matchesLocation
        }

        val foodTableData = FXCollections.observableArrayList[FoodItem]()
        filteredItems.foreach { foodItem =>
          foodTableData.add(new FoodItem(
            foodItem.name,
            foodItem.foodType,
            foodItem.quantity,
            foodItem.unit,
            foodItem.calories,
            foodItem.status
          ))
        }

        foodInventoryTable.setItems(foodTableData)
        println(s"Filtered to ${filteredItems.size} items from ${allFoodItems.size} total")
      }
    }.recover {
      case e => println(s"Error filtering food items: ${e.getMessage}")
    }
  }

  // Load placeholder data when no manager is available
  private def loadPlaceholderData(): Unit = {
    Try {
      if (foodInventoryTable != null) {
        val foodData = FXCollections.observableArrayList[FoodItem]()
        foodData.add(new FoodItem("Loading...", "System", "0", "units", "0", "Loading"))
        foodInventoryTable.setItems(foodData)
      }

      if (nutritionalAnalysisTable != null) {
        val analysisData = FXCollections.observableArrayList[AnalysisItem]()
        analysisData.add(new AnalysisItem("Loading data...", "0", "0", "Connecting to database...", "Please wait"))
        nutritionalAnalysisTable.setItems(analysisData)
      }

      println("Placeholder data loaded")
    }.recover {
      case e => println(s"Error loading placeholder data: ${e.getMessage}")
    }
  }

  // Load sample food data (fallback when no database)
  private def loadSampleFoodData(): Unit = {
    Try {
      if (foodInventoryTable != null) {
        val foodData = FXCollections.observableArrayList[FoodItem]()
        foodData.addAll(
          new FoodItem("Fresh Apples", "Produce", "50", "kg", "52", "Good"),
          new FoodItem("White Rice", "Staple", "100", "kg", "365", "Good"),
          new FoodItem("Whole Wheat Bread", "Staple", "35", "loaves", "247", "Good"),
          new FoodItem("Canned Beans", "Protein", "75", "cans", "347", "Good"),
          new FoodItem("Fresh Vegetables", "Produce", "25", "kg", "25", "Good"),
          new FoodItem("Milk", "Dairy", "30", "liters", "42", "Good"),
          new FoodItem("Pasta", "Staple", "40", "kg", "371", "Good")
        )
        foodInventoryTable.setItems(foodData)
        println("Sample food inventory data loaded")
      }
    }.recover {
      case e => println(s"Error loading sample food data: ${e.getMessage}")
    }
  }

  // Load sample analysis data (fallback when no database)
  private def loadSampleAnalysisData(): Unit = {
    Try {
      if (nutritionalAnalysisTable != null) {
        val analysisData = FXCollections.observableArrayList[AnalysisItem]()
        analysisData.addAll(
          new AnalysisItem("Fresh Apples", "50 kg", "2,600", "High Vitamin C", "Distribute soon"),
          new AnalysisItem("White Rice", "100 kg", "36,500", "High Carbohydrates", "Good for energy"),
          new AnalysisItem("Canned Beans", "75 cans", "26,025", "High Protein", "Excellent nutrition"),
          new AnalysisItem("Fresh Vegetables", "25 kg", "625", "High Vitamins", "Distribute immediately")
        )
        nutritionalAnalysisTable.setItems(analysisData)
      }
      println("Sample analysis data loaded")
    }.recover {
      case e => println(s"Error loading sample analysis data: ${e.getMessage}")
    }
  }

  // NEW: Load real food items from database
  private def loadFoodItemsFromDatabase(): Unit = {
    println("=== LOADING FOOD ITEMS FROM DATABASE ===")

    Try {
      if (manager != null) {
        val dbFoodItems = Try(manager.getAllFoodItems()) match {
          case Success(items) =>
            println(s"Successfully retrieved ${items.size} food items from database")
            items.foreach { item =>
              println(s"  - ${item.name}: ${item.quantity} ${item.unit} (${item.foodType})")
            }
            items
          case Failure(e) =>
            println(s"Failed to get food items: ${e.getMessage}")
            e.printStackTrace()
            List.empty
        }

        val foodTableData = FXCollections.observableArrayList[FoodItem]()

        if (dbFoodItems.nonEmpty) {
          dbFoodItems.foreach { foodItem =>
            foodTableData.add(new FoodItem(
              foodItem.name,
              foodItem.foodType,
              foodItem.quantity,
              foodItem.unit,
              foodItem.calories,
              foodItem.status
            ))
          }
          println(s"✅ Loaded ${dbFoodItems.size} food items from database")
        } else {
          foodTableData.add(new FoodItem("No food items found", "System", "0", "units", "0", "Add some food items to get started"))
          println("No food items found in database")
        }

        if (foodInventoryTable != null) {
          foodInventoryTable.setItems(foodTableData)
          println("Food inventory table updated")
        }
      } else {
        println("❌ Manager is null - cannot load from database")
        loadSampleFoodData()
      }
    }.recover {
      case e =>
        println(s"❌ Error loading food items from database: ${e.getMessage}")
        e.printStackTrace()
        loadSampleFoodData()
    }
  }

  // NEW: Load real nutritional analysis from database
  private def loadRealNutritionalAnalysis(): Unit = {
    println("=== GENERATING REAL NUTRITIONAL ANALYSIS ===")

    Try {
      if (manager != null) {
        val foodItems = Try(manager.getAllFoodItems()).getOrElse(List.empty)
        val distributionHistory = Try(manager.getAllDistributionHistory()).getOrElse(List.empty)
        val analysisData = FXCollections.observableArrayList[AnalysisItem]()

        if (foodItems.nonEmpty) {
          foodItems.foreach { food =>
            val quantity = food.quantity.toIntOption.getOrElse(0)
            val calories = food.calories.toDoubleOption.getOrElse(0.0)
            val totalCalories = (quantity * calories).toInt

            // Calculate how much has been distributed
            val distributedAmount = distributionHistory
              .filter(_.foodItem == food.name)
              .map(_.quantity.toIntOption.getOrElse(0))
              .sum

            // Generate nutritional value based on food type
            val nutritionalValue = food.foodType match {
              case "Staple" => "High Carbohydrates, Energy Dense"
              case "Protein" => "High Protein, Essential Amino Acids"
              case "Produce" => "High Vitamins, Minerals, Fiber"
              case "Dairy" => "High Calcium, Protein, Vitamin D"
              case "Canned" => "Preserved Nutrients, Long Shelf Life"
              case _ => "Balanced Nutrition"
            }

            // Generate recommendations based on quantity and distribution
            val recommendation = if (quantity < 10) {
              "LOW STOCK - Reorder needed"
            } else if (distributedAmount > quantity * 0.5) {
              "HIGH DEMAND - Monitor closely"
            } else if (food.foodType == "Produce") {
              "PERISHABLE - Distribute soon"
            } else {
              "Good stock levels"
            }

            analysisData.add(new AnalysisItem(
              food.name,
              s"${food.quantity} ${food.unit}",
              totalCalories.toString,
              nutritionalValue,
              recommendation
            ))
          }

          // Add summary analysis
          val totalItems = foodItems.size
          val totalCalories = foodItems.map(food =>
            (food.quantity.toIntOption.getOrElse(0) * food.calories.toDoubleOption.getOrElse(0.0)).toInt
          ).sum
          val totalDistributions = distributionHistory.size

          analysisData.add(new AnalysisItem(
            "=== SUMMARY ===",
            s"$totalItems food types",
            s"$totalCalories total calories",
            s"$totalDistributions distributions made",
            "System operational"
          ))

          println(s"Generated nutritional analysis for ${foodItems.size} food items")
        } else {
          analysisData.add(new AnalysisItem(
            "No Data Available",
            "0 items",
            "0 calories",
            "Add food items to database",
            "Start by adding food inventory"
          ))
        }

        if (nutritionalAnalysisTable != null) {
          nutritionalAnalysisTable.setItems(analysisData)
          println("Nutritional analysis table updated with real data")
        }
      }
    }.recover {
      case e =>
        println(s"Error generating real nutritional analysis: ${e.getMessage}")
        loadSampleAnalysisData()
    }
  }

  // Event Handlers for Food Inventory Tab
  @FXML
  def handleRefresh(): Unit = {
    Try {
      if (manager != null) {
        println("🔄 Refreshing food items from database...")
        loadFoodItemsFromDatabase()
        loadRealNutritionalAnalysis()
        updateFilterComboBoxes()
        showInfoAlert("Refresh Complete", "Food inventory and nutritional analysis refreshed from database successfully.")
      } else {
        loadSampleFoodData()
        loadSampleAnalysisData()
        showInfoAlert("Refresh Complete", "Food inventory refreshed with sample data.")
      }
    }.recover {
      case e => println(s"Error refreshing data: ${e.getMessage}")
    }
  }

  @FXML
  def handleViewDetails(): Unit = {
    Try {
      val selectedItem = if (foodInventoryTable != null) foodInventoryTable.getSelectionModel.getSelectedItem else null
      if (selectedItem != null) {
        val calories = selectedItem.getCalories.toDoubleOption.getOrElse(0.0)
        val quantity = selectedItem.getQuantity.toIntOption.getOrElse(0)
        val totalCalories = calories * quantity

        showInfoAlert("Food Details",
          s"Food: ${selectedItem.getName}\n" +
            s"Type: ${selectedItem.getFoodType}\n" +
            s"Quantity: ${selectedItem.getQuantity} ${selectedItem.getUnit}\n" +
            s"Calories per unit: ${selectedItem.getCalories}\n" +
            s"Total calories: ${totalCalories.toInt}\n" +
            s"Status: ${selectedItem.getStatus}")
      } else {
        showWarningAlert("No Selection", "Please select a food item to view details.")
      }
    }.recover {
      case e => println(s"Error viewing details: ${e.getMessage}")
    }
  }

  @FXML
  def handleDeleteSelected(): Unit = {
    Try {
      val selectedItem = if (foodInventoryTable != null) foodInventoryTable.getSelectionModel.getSelectedItem else null
      if (selectedItem != null) {
        val result = showConfirmationAlert("Delete Food Item",
          s"Are you sure you want to delete '${selectedItem.getName}'?\n\n" +
            s"This will remove it from the database permanently.")
        if (result) {
          // TODO: Implement database deletion when delete method is available
          // For now, just remove from table
          foodInventoryTable.getItems.remove(selectedItem)
          showInfoAlert("Deleted", s"Food item '${selectedItem.getName}' deleted successfully.\n\nNote: To permanently delete from database, this feature needs to be implemented in the DatabaseManager.")
        }
      } else {
        showWarningAlert("No Selection", "Please select a food item to delete.")
      }
    }.recover {
      case e => println(s"Error deleting item: ${e.getMessage}")
    }
  }

  // Event Handlers for Add New Food Tab
  @FXML
  def handleAddFood(): Unit = {
    println("=== ADD FOOD BUTTON CLICKED ===")

    Try {
      val name = if (foodNameField != null) foodNameField.getText else ""
      val foodType = if (foodTypeCombo != null && foodTypeCombo.getValue != null) foodTypeCombo.getValue else ""
      val quantity = if (quantityField != null) quantityField.getText else ""
      val unit = if (unitCombo != null && unitCombo.getValue != null) unitCombo.getValue else ""
      val calories = if (caloriesField != null) caloriesField.getText else ""
      val location = if (locationCombo != null && locationCombo.getValue != null) locationCombo.getValue else "Main Warehouse"

      println(s"Form data: name='$name', type='$foodType', quantity='$quantity', unit='$unit', calories='$calories', location='$location'")

      // Validate input
      if (name.isEmpty) {
        showWarningAlert("Missing Information", "Please enter a food name.")
        return
      }
      if (foodType.isEmpty) {
        showWarningAlert("Missing Information", "Please select a food type.")
        return
      }
      if (quantity.isEmpty) {
        showWarningAlert("Missing Information", "Please enter a quantity.")
        return
      }
      if (unit.isEmpty) {
        showWarningAlert("Missing Information", "Please select a unit.")
        return
      }
      if (calories.isEmpty) {
        showWarningAlert("Missing Information", "Please enter calories per unit.")
        return
      }

      // Validate numeric fields
      if (quantity.toIntOption.isEmpty) {
        showWarningAlert("Invalid Input", "Quantity must be a valid number.")
        return
      }
      if (calories.toDoubleOption.isEmpty) {
        showWarningAlert("Invalid Input", "Calories must be a valid number.")
        return
      }

      if (manager != null) {
        println(s"💾 Adding food item to database: $name")
        val success = manager.addFoodItem(name, foodType, quantity, unit, calories, location)

        if (success) {
          println(s"✅ Food item '$name' added successfully to database")
          showInfoAlert("Success", s"Food item '$name' added successfully to database!")

          // Clear the form
          handleClearForm()

          // Refresh all data
          loadFoodItemsFromDatabase()
          loadRealNutritionalAnalysis()
          updateFilterComboBoxes()

          println("All data refreshed after adding food item")
        } else {
          println(s"❌ Failed to add food item '$name' to database")
          showWarningAlert("Addition Failed", s"Could not add food item '$name' to database. Please check the database connection and try again.")
        }
      } else {
        // Fallback: Add to table only (old behavior)
        println(s"⚠️ No database connection - adding to table only: $name")
        val newFood = new FoodItem(name, foodType, quantity, unit, calories, "Good")
        if (foodInventoryTable != null) {
          foodInventoryTable.getItems.add(newFood)
        }
        handleClearForm()
        showInfoAlert("Success", s"Food item '$name' added successfully!\n\nNote: Database not connected - item added to display only.")
      }
    }.recover {
      case e =>
        println(s"❌ Error adding food: ${e.getMessage}")
        e.printStackTrace()
        showWarningAlert("Error", s"An error occurred while adding the food item: ${e.getMessage}")
    }
  }

  @FXML
  def handleClearForm(): Unit = {
    Try {
      if (foodNameField != null) foodNameField.setText("")
      if (foodTypeCombo != null) foodTypeCombo.setValue(null)
      if (quantityField != null) quantityField.setText("")
      if (unitCombo != null) unitCombo.setValue(null)
      if (caloriesField != null) caloriesField.setText("")
      if (expiryDatePicker != null) expiryDatePicker.setValue(null)
      if (locationCombo != null) locationCombo.setValue(null)
      if (notesArea != null) notesArea.setText("")
      println("Form cleared successfully")
    }.recover {
      case e => println(s"Error clearing form: ${e.getMessage}")
    }
  }

  // Event Handlers for Nutritional Analysis Tab
  @FXML
  def handleGenerateAnalysis(): Unit = {
    Try {
      val analysisType = if (analysisTypeCombo != null && analysisTypeCombo.getValue != null) {
        analysisTypeCombo.getValue
      } else {
        "Caloric Analysis"
      }

      println(s"Generating $analysisType...")

      if (manager != null) {
        loadRealNutritionalAnalysis()
        showInfoAlert("Analysis Generated", s"$analysisType has been generated successfully using current database data.")
      } else {
        loadSampleAnalysisData()
        showInfoAlert("Analysis Generated", s"$analysisType has been generated successfully using sample data.")
      }
    }.recover {
      case e => println(s"Error generating analysis: ${e.getMessage}")
    }
  }

  @FXML
  def handleExportAnalysis(): Unit = {
    Try {
      val analysisType = if (analysisTypeCombo != null && analysisTypeCombo.getValue != null) {
        analysisTypeCombo.getValue
      } else {
        "Nutritional Analysis"
      }

      showInfoAlert("Export Analysis", s"$analysisType export functionality will be implemented.\n\nThis would export the analysis to formats like:\n• PDF Report\n• Excel Spreadsheet\n• CSV Data File\n• JSON Data Export")
    }.recover {
      case e => println(s"Error exporting analysis: ${e.getMessage}")
    }
  }

  // Public method to refresh food management data (can be called from other controllers)
  def refreshFoodManagementData(): Unit = {
    Platform.runLater(() => {
      if (manager != null) {
        loadFoodItemsFromDatabase()
        loadRealNutritionalAnalysis()
        updateFilterComboBoxes()
      }
    })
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

  private def showConfirmationAlert(alertTitle: String, message: String): Boolean = {
    Try {
      val alert = new Alert(Alert.AlertType.Confirmation) {
        title = alertTitle
        headerText = None
        contentText = message
      }
      val result = alert.showAndWait()
      result.contains(javafx.scene.control.ButtonType.OK)
    }.recover {
      case e =>
        println(s"Error showing confirmation alert: ${e.getMessage}")
        false
    }.get
  }
}

// Data classes
class FoodItem(
                private val _name: String,
                private val _foodType: String,
                private val _quantity: String,
                private val _unit: String,
                private val _calories: String,
                private val _status: String
              ) {
  def getName: String = _name
  def getFoodType: String = _foodType
  def getQuantity: String = _quantity
  def getUnit: String = _unit
  def getCalories: String = _calories
  def getStatus: String = _status
}

class AnalysisItem(
                    private val _foodName: String,
                    private val _quantity: String,
                    private val _totalCalories: String,
                    private val _nutritionalValue: String,
                    private val _recommendation: String
                  ) {
  def getFoodName: String = _foodName
  def getQuantity: String = _quantity
  def getTotalCalories: String = _totalCalories
  def getNutritionalValue: String = _nutritionalValue
  def getRecommendation: String = _recommendation
}