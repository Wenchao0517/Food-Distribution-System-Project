// File: src/main/scala/com/fooddistribution/controller/FoodManagementController.scala
package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.StringProperty
import scalafx.scene.control.Alert
import com.fooddistribution.model._
import java.time.LocalDate
import java.util.UUID
import javafx.fxml.FXML

// Helper case class for table data
case class FoodItem(
                     name: StringProperty,
                     foodType: StringProperty,
                     quantity: StringProperty,
                     unit: StringProperty,
                     calories: StringProperty,
                     protein: StringProperty,
                     carbs: StringProperty,
                     fat: StringProperty,
                     status: StringProperty,
                     totalCalories: StringProperty
                   )

object FoodItem {
  def fromFood(food: Food): FoodItem = {
    val foodType = food match {
      case _: PerishableFood => "Perishable"
      case _: NonPerishableFood => "Non-Perishable"
      case _ => "Unknown"
    }

    val status = food match {
      case p: PerishableFood if p.isExpired => "Expired"
      case p: PerishableFood if p.daysUntilExpiry <= 3 => "Expiring Soon"
      case _ => "Good"
    }

    val totalCalories = f"${food.getTotalCalories}%.0f"

    FoodItem(
      StringProperty(food.name),
      StringProperty(foodType),
      StringProperty(food.quantity.toString),
      StringProperty(food.unit),
      StringProperty(f"${food.calories}%.1f"),
      StringProperty(f"${food.protein}%.1f g"),
      StringProperty(f"${food.carbs}%.1f g"),
      StringProperty(f"${food.fat}%.1f g"),
      StringProperty(status),
      StringProperty(totalCalories)
    )
  }
}

class FoodManagementController {

  // Food Inventory Tab - Use JavaFX types for FXML injection
  @FXML private var typeFilterCombo: javafx.scene.control.ComboBox[String] = _
  @FXML private var expiryFilterCombo: javafx.scene.control.ComboBox[String] = _
  @FXML private var searchField: javafx.scene.control.TextField = _
  @FXML private var refreshBtn: javafx.scene.control.Button = _
  @FXML private var detailsBtn: javafx.scene.control.Button = _
  @FXML private var deleteBtn: javafx.scene.control.Button = _
  @FXML private var foodTable: javafx.scene.control.TableView[FoodItem] = _
  @FXML private var nameColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var typeColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var quantityColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var unitColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var caloriesColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var statusColumn: javafx.scene.control.TableColumn[FoodItem, String] = _

  // Add Food Tab
  @FXML private var nameField: javafx.scene.control.TextField = _
  @FXML private var quantityField: javafx.scene.control.TextField = _
  @FXML private var unitCombo: javafx.scene.control.ComboBox[String] = _
  @FXML private var caloriesField: javafx.scene.control.TextField = _
  @FXML private var proteinField: javafx.scene.control.TextField = _
  @FXML private var carbsField: javafx.scene.control.TextField = _
  @FXML private var fatField: javafx.scene.control.TextField = _
  @FXML private var perishableRadio: javafx.scene.control.RadioButton = _
  @FXML private var nonPerishableRadio: javafx.scene.control.RadioButton = _
  @FXML private var foodTypeGroup: javafx.scene.control.ToggleGroup = _
  @FXML private var expiryDatePicker: javafx.scene.control.DatePicker = _
  @FXML private var shelfLifeField: javafx.scene.control.TextField = _
  @FXML private var storageField: javafx.scene.control.TextField = _
  @FXML private var addButton: javafx.scene.control.Button = _
  @FXML private var clearButton: javafx.scene.control.Button = _

  // Nutrition Tab
  @FXML private var totalCaloriesLabel: javafx.scene.control.Label = _
  @FXML private var totalProteinLabel: javafx.scene.control.Label = _
  @FXML private var totalCarbsLabel: javafx.scene.control.Label = _
  @FXML private var totalFatLabel: javafx.scene.control.Label = _
  @FXML private var nutritionTable: javafx.scene.control.TableView[FoodItem] = _
  @FXML private var nutritionNameColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var nutritionQuantityColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var nutritionTotalCaloriesColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var nutritionProteinColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var nutritionCarbsColumn: javafx.scene.control.TableColumn[FoodItem, String] = _
  @FXML private var nutritionFatColumn: javafx.scene.control.TableColumn[FoodItem, String] = _

  private var manager: FoodDistributionManager = _

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("Manager set in FoodManagementController")
    updateAllTabs()
  }

  @FXML
  private def initialize(): Unit = {
    setupTableColumns()
    setupComboBoxes()
    setupFormDefaults()
  }

  private def setupTableColumns(): Unit = {
    // Food inventory table columns
    if (nameColumn != null) {
      nameColumn.setCellValueFactory(_.getValue.name)
      typeColumn.setCellValueFactory(_.getValue.foodType)
      quantityColumn.setCellValueFactory(_.getValue.quantity)
      unitColumn.setCellValueFactory(_.getValue.unit)
      caloriesColumn.setCellValueFactory(_.getValue.calories)
      statusColumn.setCellValueFactory(_.getValue.status)
    }

    // Nutrition table columns
    if (nutritionNameColumn != null) {
      nutritionNameColumn.setCellValueFactory(_.getValue.name)
      nutritionQuantityColumn.setCellValueFactory(_.getValue.quantity)
      nutritionTotalCaloriesColumn.setCellValueFactory(_.getValue.totalCalories)
      nutritionProteinColumn.setCellValueFactory(_.getValue.protein)
      nutritionCarbsColumn.setCellValueFactory(_.getValue.carbs)
      nutritionFatColumn.setCellValueFactory(_.getValue.fat)
    }
  }

  private def setupComboBoxes(): Unit = {
    // Setup filter combos
    if (typeFilterCombo != null) {
      typeFilterCombo.setItems(ObservableBuffer("All Foods", "Perishable", "Non-Perishable").delegate)
      typeFilterCombo.setValue("All Foods")
    }

    if (expiryFilterCombo != null) {
      expiryFilterCombo.setItems(ObservableBuffer("All Items", "Expiring Soon", "Expired").delegate)
      expiryFilterCombo.setValue("All Items")
    }

    // Setup unit combo
    if (unitCombo != null) {
      unitCombo.setItems(ObservableBuffer("kg", "g", "lbs", "pieces", "cans", "bottles", "loaves").delegate)
      unitCombo.setValue("kg")
    }
  }

  private def setupFormDefaults(): Unit = {
    if (expiryDatePicker != null) {
      expiryDatePicker.setValue(LocalDate.now().plusDays(7))
    }
  }

  @FXML
  private def filterTable(): Unit = {
    updateFoodTable()
  }

  @FXML
  private def searchTable(): Unit = {
    updateFoodTable()
  }

  @FXML
  private def refreshTable(): Unit = {
    updateAllTabs()
  }

  @FXML
  private def showDetails(): Unit = {
    val selectedItem = foodTable.getSelectionModel.getSelectedItem
    if (selectedItem != null) {
      showFoodDetails(selectedItem)
    } else {
      showAlert("No Selection", "Please select a food item to view details.", Alert.AlertType.Information)
    }
  }

  @FXML
  private def deleteSelected(): Unit = {
    val selectedItem = foodTable.getSelectionModel.getSelectedItem
    if (selectedItem != null) {
      val confirmAlert = new Alert(Alert.AlertType.Confirmation) {
        title = "Confirm Deletion"
        headerText = s"Delete ${selectedItem.name.value}?"
        contentText = "Are you sure you want to delete this food item? This action cannot be undone."
      }

      val result = confirmAlert.showAndWait()
      if (result.isDefined && result.get == javafx.scene.control.ButtonType.OK) {
        // Find the food ID by name
        val foodId = manager.getAllFoods.find(_.name == selectedItem.name.value) match {
          case Some(food) => food.id
          case None => ""
        }

        if (foodId.nonEmpty) {
          if (manager.deleteFood(foodId)) {
            showAlert("Success", s"${selectedItem.name.value} has been deleted successfully.", Alert.AlertType.Information)
            updateAllTabs()
          } else {
            showAlert("Error", "Failed to delete the food item.", Alert.AlertType.Error)
          }
        } else {
          showAlert("Error", "Could not find the food item to delete.", Alert.AlertType.Error)
        }
      }
    } else {
      showAlert("No Selection", "Please select a food item to delete.", Alert.AlertType.Warning)
    }
  }

  @FXML
  private def toggleFoodType(): Unit = {
    val isPerishable = perishableRadio.isSelected
    expiryDatePicker.setDisable(!isPerishable)
    shelfLifeField.setDisable(isPerishable)

    if (isPerishable) {
      storageField.setText("Refrigerated")
    } else {
      storageField.setText("Room Temperature")
    }
  }

  @FXML
  private def addFood(): Unit = {
    println(s"addFood called, manager is: ${if (manager == null) "NULL" else "NOT NULL"}")

    if (manager == null) {
      showAlert("System Error", "Food management system is not properly initialized. Please restart the application.", Alert.AlertType.Error)
      return
    }

    try {
      val id = UUID.randomUUID().toString.take(8).toUpperCase()
      val name = nameField.getText
      val quantity = quantityField.getText.toInt
      val unit = unitCombo.getValue
      val calories = caloriesField.getText.toDouble
      val protein = proteinField.getText.toDouble
      val carbs = carbsField.getText.toDouble
      val fat = fatField.getText.toDouble

      if (name.isEmpty) {
        showAlert("Invalid Input", "Please enter a food name.", Alert.AlertType.Error)
        return
      }

      val food = if (perishableRadio.isSelected) {
        Food.createPerishable(id, name, quantity, unit, calories, protein, carbs, fat,
          expiryDatePicker.getValue, storageField.getText)
      } else {
        Food.createNonPerishable(id, name, quantity, unit, calories, protein, carbs, fat,
          shelfLifeField.getText, storageField.getText)
      }

      if (manager.addFood(food)) {
        showAlert("Success", s"$name has been successfully added to the inventory.", Alert.AlertType.Information)
        clearForm()
        updateAllTabs()
      } else {
        showAlert("Error", "Failed to add food item. Please check if the item already exists.", Alert.AlertType.Error)
      }

    } catch {
      case _: NumberFormatException =>
        showAlert("Invalid Input", "Please enter valid numbers for quantity, calories, protein, carbs, and fat.", Alert.AlertType.Error)
      case e: Exception =>
        showAlert("Error", s"An error occurred: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def clearForm(): Unit = {
    nameField.setText("")
    quantityField.setText("")
    caloriesField.setText("")
    proteinField.setText("")
    carbsField.setText("")
    fatField.setText("")
    expiryDatePicker.setValue(LocalDate.now().plusDays(7))
    shelfLifeField.setText("")
    storageField.setText("Refrigerated")
    perishableRadio.setSelected(true)
    toggleFoodType()
  }

  private def updateAllTabs(): Unit = {
    if (manager != null) {
      updateFoodTable()
      updateNutritionSummary()
      updateNutritionTable()
    }
  }

  private def updateFoodTable(): Unit = {
    if (foodTable != null) {
      val allFoods = manager.getAllFoods
      var filteredFoods = allFoods

      // Apply type filter
      val typeFilter = if (typeFilterCombo != null) typeFilterCombo.getValue else "All Foods"
      if (typeFilter != null && typeFilter != "All Foods") {
        filteredFoods = filteredFoods.filter { food =>
          typeFilter match {
            case "Perishable" => food.isInstanceOf[PerishableFood]
            case "Non-Perishable" => food.isInstanceOf[NonPerishableFood]
            case _ => true
          }
        }
      }

      // Apply expiry filter
      val expiryFilter = if (expiryFilterCombo != null) expiryFilterCombo.getValue else "All Items"
      if (expiryFilter != null && expiryFilter != "All Items") {
        filteredFoods = filteredFoods.filter { food =>
          food match {
            case p: PerishableFood =>
              expiryFilter match {
                case "Expiring Soon" => p.daysUntilExpiry <= 7 && !p.isExpired
                case "Expired" => p.isExpired
                case _ => true
              }
            case _ => expiryFilter == "All Items"
          }
        }
      }

      // Apply search filter
      val searchText = if (searchField != null) searchField.getText.toLowerCase else ""
      if (searchText.nonEmpty) {
        filteredFoods = filteredFoods.filter(_.name.toLowerCase.contains(searchText))
      }

      val foodItems = filteredFoods.map(food => FoodItem.fromFood(food))
      foodTable.setItems(ObservableBuffer(foodItems*).delegate)
    }
  }

  private def updateNutritionSummary(): Unit = {
    if (totalCaloriesLabel != null) {
      val allFoods = manager.getAllFoods
      val totalCalories = allFoods.map(_.getTotalCalories).sum
      val totalProtein = allFoods.map(f => f.protein * f.quantity).sum
      val totalCarbs = allFoods.map(f => f.carbs * f.quantity).sum
      val totalFat = allFoods.map(f => f.fat * f.quantity).sum

      totalCaloriesLabel.setText(f"$totalCalories%.0f")
      totalProteinLabel.setText(f"$totalProtein%.1f g")
      totalCarbsLabel.setText(f"$totalCarbs%.1f g")
      totalFatLabel.setText(f"$totalFat%.1f g")
    }
  }

  private def updateNutritionTable(): Unit = {
    if (nutritionTable != null) {
      val foodItems = manager.getAllFoods.map(food => FoodItem.fromFood(food))
      nutritionTable.setItems(ObservableBuffer(foodItems*).delegate)
    }
  }

  private def showFoodDetails(foodItem: FoodItem): Unit = {
    val alert = new Alert(Alert.AlertType.Information) {
      title = "Food Details"
      headerText = foodItem.name.value
      contentText = s"""
                       |Type: ${foodItem.foodType.value}
                       |Quantity: ${foodItem.quantity.value} ${foodItem.unit.value}
                       |Calories per unit: ${foodItem.calories.value}
                       |Protein: ${foodItem.protein.value}
                       |Carbs: ${foodItem.carbs.value}
                       |Fat: ${foodItem.fat.value}
                       |Status: ${foodItem.status.value}
      """.stripMargin
    }
    alert.showAndWait()
  }

  private def showAlert(alertTitle: String, message: String, alertType: Alert.AlertType): Unit = {
    val alert = new Alert(alertType) {
      title = alertTitle
      headerText = None
      contentText = message
    }
    alert.showAndWait()
  }
}