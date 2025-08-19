// File: src/main/scala/com/fooddistribution/view/FoodManagementView.scala
package com.fooddistribution.view

import scalafx.scene.layout._
import scalafx.scene.control._
import scalafx.geometry.{Insets, Pos}
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, FontWeight}
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.StringProperty
import com.fooddistribution.model._
import java.time.LocalDate
import java.util.UUID

class FoodManagementView(manager: FoodDistributionManager):

  def getView(): TabPane =
    val tabPane = new TabPane()

    // Create tabs
    val inventoryTab = new Tab:
      text = "Food Inventory"
      content = createInventoryView()
      closable = false

    val addFoodTab = new Tab:
      text = "Add New Food"
      content = createAddFoodView()
      closable = false

    val nutritionTab = new Tab:
      text = "Nutritional Analysis"
      content = createNutritionView()
      closable = false

    tabPane.tabs = List(inventoryTab, addFoodTab, nutritionTab)
    tabPane

  private def createInventoryView(): VBox =
    val inventoryContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Food Inventory Management"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    // Filter controls
    val filterBox = createFilterControls()

    // Food table
    val foodTable = createFoodTable()

    inventoryContent.children = List(titleLabel, filterBox, foodTable)
    inventoryContent

  private def createFilterControls(): HBox =
    val filterBox = new HBox:
      spacing = 10
      padding = Insets(10)
      alignment = Pos.CenterLeft

    val filterLabel = new Label("Filter by:")
    val typeFilter = new ComboBox[String]:
      items = ObservableBuffer("All Foods", "Perishable", "Non-Perishable")
      value = "All Foods"

    val expiryFilter = new ComboBox[String]:
      items = ObservableBuffer("All Items", "Expiring Soon", "Expired")
      value = "All Items"

    val searchField = new TextField:
      promptText = "Search by name..."
      prefWidth = 200

    val refreshBtn = new Button:
      text = "Refresh"
      style = "-fx-background-color: #3498db; -fx-text-fill: white;"
      onAction = _ => {
        // Refresh the table
        val foodTable = createFoodTable()
        // Note: In a real implementation, you would update the existing table
      }

    val detailsBtn = new Button:
      text = "View Selected Details"
      style = "-fx-background-color: #27ae60; -fx-text-fill: white;"
      onAction = _ => {
        // Show details for first food item as example
        if manager.getAllFoods.nonEmpty then
          val firstFood = manager.getAllFoods.head
          val foodItem = FoodItem.fromFood(firstFood)
          showFoodDetails(foodItem)
      }

    filterBox.children = List(filterLabel, typeFilter, expiryFilter, searchField, refreshBtn, detailsBtn)
    filterBox

  private def createFoodTable(): TableView[FoodItem] =
    val table = new TableView[FoodItem]:
      prefHeight = 400

    // Define columns
    val nameColumn = new TableColumn[FoodItem, String]:
      text = "Name"
      cellValueFactory = _.value.name
      prefWidth = 150

    val typeColumn = new TableColumn[FoodItem, String]:
      text = "Type"
      cellValueFactory = _.value.foodType
      prefWidth = 100

    val quantityColumn = new TableColumn[FoodItem, String]:
      text = "Quantity"
      cellValueFactory = _.value.quantity
      prefWidth = 80

    val unitColumn = new TableColumn[FoodItem, String]:
      text = "Unit"
      cellValueFactory = _.value.unit
      prefWidth = 60

    val caloriesColumn = new TableColumn[FoodItem, String]:
      text = "Calories/Unit"
      cellValueFactory = _.value.calories
      prefWidth = 100

    val statusColumn = new TableColumn[FoodItem, String]:
      text = "Status"
      cellValueFactory = _.value.status
      prefWidth = 120

    table.columns ++= List(nameColumn, typeColumn, quantityColumn, unitColumn, caloriesColumn, statusColumn)

    // Populate table
    updateFoodTable(table)

    table

  private def updateFoodTable(table: TableView[FoodItem]): Unit =
    val foodItems = manager.getAllFoods.map(food => FoodItem.fromFood(food))
    table.items = ObservableBuffer(foodItems*)

  private def createAddFoodView(): VBox =
    val addFoodContent = new VBox:
      spacing = 15
      padding = Insets(20)
      alignment = Pos.TopCenter

    val titleLabel = new Label:
      text = "Add New Food Item"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val formGrid = createAddFoodForm()

    addFoodContent.children = List(titleLabel, formGrid)
    addFoodContent

  private def createAddFoodForm(): GridPane =
    val grid = new GridPane:
      hgap = 10
      vgap = 15
      padding = Insets(20)
      alignment = Pos.TopLeft

    // Form fields
    val nameField = new TextField:
      promptText = "Enter food name"
      prefWidth = 200

    val quantityField = new TextField:
      promptText = "Enter quantity"
      prefWidth = 200

    val unitField = new ComboBox[String]:
      items = ObservableBuffer("kg", "g", "lbs", "pieces", "cans", "bottles", "loaves")
      value = "kg"
      prefWidth = 200

    val caloriesField = new TextField:
      promptText = "Calories per unit"
      prefWidth = 200

    val proteinField = new TextField:
      promptText = "Protein (g)"
      prefWidth = 200

    val carbsField = new TextField:
      promptText = "Carbs (g)"
      prefWidth = 200

    val fatField = new TextField:
      promptText = "Fat (g)"
      prefWidth = 200

    val typeToggle = new ToggleGroup()
    val perishableRadio = new RadioButton:
      text = "Perishable"
      toggleGroup = typeToggle
      selected = true

    val nonPerishableRadio = new RadioButton:
      text = "Non-Perishable"
      toggleGroup = typeToggle

    val expiryDatePicker = new DatePicker:
      value = LocalDate.now().plusDays(7)
      prefWidth = 200

    val shelfLifeField = new TextField:
      promptText = "e.g., 2 years, 6 months"
      prefWidth = 200
      disable = true

    val storageField = new TextField:
      promptText = "Storage requirements"
      prefWidth = 200
      text = "Refrigerated"

    // Toggle between perishable and non-perishable fields
    perishableRadio.selected.onChange { (_, _, isSelected) =>
      expiryDatePicker.disable = !isSelected
      shelfLifeField.disable = isSelected
      if isSelected then
        storageField.text = "Refrigerated"
      else
        storageField.text = "Room Temperature"
    }

    val addButton = new Button:
      text = "Add Food Item"
      style = "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px;"
      prefWidth = 150
      onAction = _ => handleAddFood(nameField, quantityField, unitField, caloriesField,
        proteinField, carbsField, fatField, perishableRadio, expiryDatePicker, shelfLifeField, storageField)

    val clearButton = new Button:
      text = "Clear Form"
      style = "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px;"
      prefWidth = 150
      onAction = _ => clearForm(nameField, quantityField, caloriesField, proteinField, carbsField, fatField, expiryDatePicker, shelfLifeField, storageField)

    // Add components to grid
    grid.add(new Label("Food Name:"), 0, 0)
    grid.add(nameField, 1, 0)

    grid.add(new Label("Quantity:"), 0, 1)
    grid.add(quantityField, 1, 1)

    grid.add(new Label("Unit:"), 0, 2)
    grid.add(unitField, 1, 2)

    grid.add(new Label("Calories per Unit:"), 0, 3)
    grid.add(caloriesField, 1, 3)

    grid.add(new Label("Protein (g):"), 0, 4)
    grid.add(proteinField, 1, 4)

    grid.add(new Label("Carbohydrates (g):"), 0, 5)
    grid.add(carbsField, 1, 5)

    grid.add(new Label("Fat (g):"), 0, 6)
    grid.add(fatField, 1, 6)

    grid.add(new Label("Food Type:"), 0, 7)
    val typeBox = new HBox(10)
    typeBox.children = List(perishableRadio, nonPerishableRadio)
    grid.add(typeBox, 1, 7)

    grid.add(new Label("Expiry Date:"), 0, 8)
    grid.add(expiryDatePicker, 1, 8)

    grid.add(new Label("Shelf Life:"), 0, 9)
    grid.add(shelfLifeField, 1, 9)

    grid.add(new Label("Storage Requirements:"), 0, 10)
    grid.add(storageField, 1, 10)

    val buttonBox = new HBox(10)
    buttonBox.children = List(addButton, clearButton)
    grid.add(buttonBox, 1, 11)

    grid

  private def handleAddFood(nameField: TextField, quantityField: TextField, unitField: ComboBox[String],
                            caloriesField: TextField, proteinField: TextField, carbsField: TextField,
                            fatField: TextField, perishableRadio: RadioButton, expiryDatePicker: DatePicker,
                            shelfLifeField: TextField, storageField: TextField): Unit =
    try
      val id = UUID.randomUUID().toString.take(8).toUpperCase()
      val name = nameField.text.value
      val quantity = quantityField.text.value.toInt
      val unit = unitField.value.value
      val calories = caloriesField.text.value.toDouble
      val protein = proteinField.text.value.toDouble
      val carbs = carbsField.text.value.toDouble
      val fat = fatField.text.value.toDouble

      val food = if perishableRadio.selected.value then
        Food.createPerishable(id, name, quantity, unit, calories, protein, carbs, fat,
          expiryDatePicker.value.value, storageField.text.value)
      else
        Food.createNonPerishable(id, name, quantity, unit, calories, protein, carbs, fat,
          shelfLifeField.text.value, storageField.text.value)

      if manager.addFood(food) then
        showSuccessAlert("Food Added", s"$name has been successfully added to the inventory.")
        clearForm(nameField, quantityField, caloriesField, proteinField, carbsField, fatField, expiryDatePicker, shelfLifeField, storageField)
      else
        showErrorAlert("Error", "Failed to add food item. Please check if the item already exists.")

    catch
      case _: NumberFormatException =>
        showErrorAlert("Invalid Input", "Please enter valid numbers for quantity, calories, protein, carbs, and fat.")
      case e: Exception =>
        showErrorAlert("Error", s"An error occurred: ${e.getMessage}")

  private def clearForm(nameField: TextField, quantityField: TextField, caloriesField: TextField,
                        proteinField: TextField, carbsField: TextField, fatField: TextField,
                        expiryDatePicker: DatePicker, shelfLifeField: TextField, storageField: TextField): Unit =
    nameField.text = ""
    quantityField.text = ""
    caloriesField.text = ""
    proteinField.text = ""
    carbsField.text = ""
    fatField.text = ""
    expiryDatePicker.value = LocalDate.now().plusDays(7)
    shelfLifeField.text = ""
    storageField.text = "Refrigerated"

  private def createNutritionView(): VBox =
    val nutritionContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Nutritional Analysis"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val summaryCards = createNutritionSummary()
    val detailsTable = createNutritionTable()

    nutritionContent.children = List(titleLabel, summaryCards, detailsTable)
    nutritionContent

  private def createNutritionSummary(): HBox =
    val summaryBox = new HBox:
      spacing = 15
      alignment = Pos.Center
      padding = Insets(10)

    val allFoods = manager.getAllFoods
    val totalCalories = allFoods.map(_.getTotalCalories).sum
    val totalProtein = allFoods.map(f => f.protein * f.quantity).sum
    val totalCarbs = allFoods.map(f => f.carbs * f.quantity).sum
    val totalFat = allFoods.map(f => f.fat * f.quantity).sum

    val caloriesCard = createNutritionCard("Total Calories", f"${totalCalories}%.0f", "#e74c3c")
    val proteinCard = createNutritionCard("Total Protein", f"${totalProtein}%.1f g", "#3498db")
    val carbsCard = createNutritionCard("Total Carbs", f"${totalCarbs}%.1f g", "#f39c12")
    val fatCard = createNutritionCard("Total Fat", f"${totalFat}%.1f g", "#9b59b6")

    summaryBox.children = List(caloriesCard, proteinCard, carbsCard, fatCard)
    summaryBox

  private def createNutritionCard(title: String, value: String, color: String): VBox =
    val card = new VBox:
      spacing = 8
      padding = Insets(15)
      alignment = Pos.Center
      prefWidth = 150
      prefHeight = 100
      style = s"-fx-background-color: $color; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);"

    val valueLabel = new Label:
      text = value
      font = Font.font("Arial", FontWeight.Bold, 18)
      textFill = Color.White

    val titleLabel = new Label:
      text = title
      font = Font.font("Arial", FontWeight.Normal, 10)
      textFill = Color.White
      wrapText = true
      alignment = Pos.Center

    card.children = List(valueLabel, titleLabel)
    card

  private def createNutritionTable(): TableView[FoodItem] =
    val table = new TableView[FoodItem]:
      prefHeight = 300

    val nameColumn = new TableColumn[FoodItem, String]:
      text = "Food Name"
      cellValueFactory = _.value.name
      prefWidth = 150

    val quantityColumn = new TableColumn[FoodItem, String]:
      text = "Quantity"
      cellValueFactory = _.value.quantity
      prefWidth = 80

    val totalCaloriesColumn = new TableColumn[FoodItem, String]:
      text = "Total Calories"
      cellValueFactory = _.value.totalCalories
      prefWidth = 100

    val proteinColumn = new TableColumn[FoodItem, String]:
      text = "Protein (per unit)"
      cellValueFactory = _.value.protein
      prefWidth = 120

    val carbsColumn = new TableColumn[FoodItem, String]:
      text = "Carbs (per unit)"
      cellValueFactory = _.value.carbs
      prefWidth = 120

    val fatColumn = new TableColumn[FoodItem, String]:
      text = "Fat (per unit)"
      cellValueFactory = _.value.fat
      prefWidth = 120

    table.columns ++= List(nameColumn, quantityColumn, totalCaloriesColumn, proteinColumn, carbsColumn, fatColumn)

    val foodItems = manager.getAllFoods.map(food => FoodItem.fromFood(food))
    table.items = ObservableBuffer(foodItems*)

    table

  private def showFoodDetails(foodItem: FoodItem): Unit =
    val alert = new Alert(Alert.AlertType.Information):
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
    alert.showAndWait()

  private def showSuccessAlert(alertTitle: String, message: String): Unit =
    val alert = new Alert(Alert.AlertType.Information):
      title = alertTitle
      headerText = None
      contentText = message
    alert.showAndWait()

  private def showErrorAlert(alertTitle: String, message: String): Unit =
    val alert = new Alert(Alert.AlertType.Error):
      title = alertTitle
      headerText = None
      contentText = message
    alert.showAndWait()

// Helper class for table data (simplified with String properties)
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

object FoodItem:
  def fromFood(food: Food): FoodItem =
    val foodType = food match
      case _: PerishableFood => "Perishable"
      case _: NonPerishableFood => "Non-Perishable"
      case _ => "Unknown"

    val status = food match
      case p: PerishableFood if p.isExpired => "Expired"
      case p: PerishableFood if p.daysUntilExpiry <= 3 => "Expiring Soon"
      case _ => "Good"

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