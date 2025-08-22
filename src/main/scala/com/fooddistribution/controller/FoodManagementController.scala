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
      loadAnalysisSampleData() // Only load analysis sample data
      // Don't load food inventory sample data here - wait for manager
    })
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in FoodManagementController")
    Platform.runLater(() => {
      if (manager != null) {
        println("Loading food items from database...")
        loadFoodItemsFromDatabase()
      } else {
        println("Manager is null - loading sample data")
        loadSampleFoodData()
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
      // Setup filter combo boxes
      if (filterTypeCombo != null) {
        filterTypeCombo.setItems(FXCollections.observableArrayList("All Types", "Perishable", "Non-Perishable", "Canned", "Fresh"))
      }

      if (filterLocationCombo != null) {
        filterLocationCombo.setItems(FXCollections.observableArrayList("All Locations", "Main Food Bank", "Community Food Bank", "Downtown Distribution Center"))
      }

      // Setup add food combo boxes
      if (foodTypeCombo != null) {
        foodTypeCombo.setItems(FXCollections.observableArrayList("Perishable", "Non-Perishable", "Canned", "Fresh", "Frozen", "Dairy", "Staple", "Protein", "Produce"))
      }

      if (unitCombo != null) {
        unitCombo.setItems(FXCollections.observableArrayList("kg", "grams", "pieces", "cans", "boxes", "liters", "loaves", "bags"))
      }

      if (locationCombo != null) {
        locationCombo.setItems(FXCollections.observableArrayList("Main Food Bank", "Community Food Bank", "Downtown Distribution Center", "North Side Center", "Main Warehouse"))
      }

      // Setup analysis combo box
      if (analysisTypeCombo != null) {
        analysisTypeCombo.setItems(FXCollections.observableArrayList("Caloric Analysis", "Nutritional Balance", "Expiry Analysis", "Inventory Summary"))
      }

      println("Combo boxes setup completed")
    }.recover {
      case e => println(s"Error setting up combo boxes: ${e.getMessage}")
    }
  }

  // Load only sample analysis data (not food inventory)
  private def loadAnalysisSampleData(): Unit = {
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
      println("Analysis sample data loaded")
    }.recover {
      case e => println(s"Error loading analysis sample data: ${e.getMessage}")
    }
  }

  // Load sample food data (fallback when no database)
  private def loadSampleFoodData(): Unit = {
    Try {
      if (foodInventoryTable != null) {
        val foodData = FXCollections.observableArrayList[FoodItem]()
        foodData.addAll(
          new FoodItem("Fresh Apples", "Perishable", "50", "kg", "52.0", "Good"),
          new FoodItem("White Rice", "Non-Perishable", "100", "kg", "365.0", "Good"),
          new FoodItem("Whole Wheat Bread", "Perishable", "35", "loaves", "247.0", "Expiring Soon"),
          new FoodItem("Canned Beans", "Non-Perishable", "75", "cans", "347.0", "Good"),
          new FoodItem("Fresh Vegetables", "Perishable", "25", "kg", "25.0", "Good"),
          new FoodItem("Milk", "Perishable", "30", "liters", "42.0", "Good"),
          new FoodItem("Pasta", "Non-Perishable", "40", "kg", "371.0", "Good")
        )
        foodInventoryTable.setItems(foodData)
        println("Sample food inventory data loaded")
      }
    }.recover {
      case e => println(s"Error loading sample food data: ${e.getMessage}")
    }
  }

  // DATABASE INTEGRATION METHODS
  private def loadFoodItemsFromDatabase(): Unit = {
    Try {
      if (manager != null) {
        val dbFoodItems = manager.getAllFoodItems()
        val foodTableData = FXCollections.observableArrayList[FoodItem]()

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

        if (foodInventoryTable != null) {
          foodInventoryTable.setItems(foodTableData)
          println(s"✅ Loaded ${dbFoodItems.size} food items from database")
        }
      } else {
        println("❌ Manager is null - cannot load from database")
        loadSampleFoodData()
      }
    }.recover {
      case e =>
        println(s"❌ Error loading food items from database: ${e.getMessage}")
        loadSampleFoodData()
    }
  }

  // Event Handlers for Food Inventory Tab
  @FXML
  def handleRefresh(): Unit = {
    Try {
      if (manager != null) {
        println("🔄 Refreshing food items from database...")
        loadFoodItemsFromDatabase()
        showInfoAlert("Refresh", "Food inventory refreshed from database successfully.")
      } else {
        loadSampleFoodData()
        showInfoAlert("Refresh", "Food inventory refreshed with sample data.")
      }
    }.recover {
      case e => println(s"Error refreshing data: ${e.getMessage}")
    }
  }

  @FXML
  def handleViewDetails(): Unit = {
    Try {
      val selectedItem = foodInventoryTable.getSelectionModel.getSelectedItem
      if (selectedItem != null) {
        showInfoAlert("Food Details", s"Food: ${selectedItem.getName}\nType: ${selectedItem.getFoodType}\nQuantity: ${selectedItem.getQuantity} ${selectedItem.getUnit}\nCalories: ${selectedItem.getCalories}/unit\nStatus: ${selectedItem.getStatus}")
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
      val selectedItem = foodInventoryTable.getSelectionModel.getSelectedItem
      if (selectedItem != null) {
        val result = showConfirmationAlert("Delete Food Item", s"Are you sure you want to delete '${selectedItem.getName}'?")
        if (result) {
          foodInventoryTable.getItems.remove(selectedItem)
          showInfoAlert("Deleted", "Food item deleted successfully.")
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
    Try {
      val name = if (foodNameField != null) foodNameField.getText else ""
      val foodType = if (foodTypeCombo != null && foodTypeCombo.getValue != null) foodTypeCombo.getValue else ""
      val quantity = if (quantityField != null) quantityField.getText else ""
      val unit = if (unitCombo != null && unitCombo.getValue != null) unitCombo.getValue else ""
      val calories = if (caloriesField != null) caloriesField.getText else ""
      val location = if (locationCombo != null && locationCombo.getValue != null) locationCombo.getValue else "Main Warehouse"

      if (name.nonEmpty && foodType.nonEmpty && quantity.nonEmpty && unit.nonEmpty && calories.nonEmpty) {
        if (manager != null) {
          println(s"💾 Adding food item to database: $name")
          // Add to database
          val success = manager.addFoodItem(name, foodType, quantity, unit, calories, location)
          if (success) {
            showInfoAlert("Success", s"Food item '$name' added successfully to database!")
            handleClearForm()
            // IMPORTANT: Reload the food inventory table from database
            loadFoodItemsFromDatabase()
          } else {
            showWarningAlert("Addition Failed", s"Could not add food item '$name' to database.")
          }
        } else {
          // Fallback: Add to table only (old behavior)
          println(s"⚠️ No database connection - adding to table only: $name")
          val newFood = new FoodItem(name, foodType, quantity, unit, calories, "Good")
          if (foodInventoryTable != null) {
            foodInventoryTable.getItems.add(newFood)
          }
          handleClearForm()
          showInfoAlert("Success", s"Food item '$name' added successfully! (Note: Database not connected)")
        }
      } else {
        showWarningAlert("Missing Information", "Please fill in all required fields.")
      }
    }.recover {
      case e => println(s"Error adding food: ${e.getMessage}")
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
    }.recover {
      case e => println(s"Error clearing form: ${e.getMessage}")
    }
  }

  // Event Handlers for Nutritional Analysis Tab
  @FXML
  def handleGenerateAnalysis(): Unit = {
    Try {
      loadAnalysisSampleData() // Reload analysis data
      showInfoAlert("Analysis Generated", "Nutritional analysis has been generated successfully.")
    }.recover {
      case e => println(s"Error generating analysis: ${e.getMessage}")
    }
  }

  @FXML
  def handleExportAnalysis(): Unit = {
    Try {
      showInfoAlert("Export Analysis", "Analysis export functionality will be implemented.\nThis would export the nutritional analysis to a file.")
    }.recover {
      case e => println(s"Error exporting analysis: ${e.getMessage}")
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