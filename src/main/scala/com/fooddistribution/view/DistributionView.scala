// File: src/main/scala/com/fooddistribution/view/DistributionView.scala
package com.fooddistribution.view

import scalafx.scene.layout._
import scalafx.scene.control._
import scalafx.geometry.{Insets, Pos}
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, FontWeight}
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.StringProperty
import com.fooddistribution.model._
import java.time.format.DateTimeFormatter

class DistributionView(manager: FoodDistributionManager):

  def getView(): TabPane =
    val tabPane = new TabPane()

    val transferTab = new Tab:
      text = "Food Transfer"
      content = createTransferView()
      closable = false

    val distributionTab = new Tab:
      text = "Distribute to Families"
      content = createDistributionView()
      closable = false

    val historyTab = new Tab:
      text = "Distribution History"
      content = createHistoryView()
      closable = false

    tabPane.tabs = List(transferTab, distributionTab, historyTab)
    tabPane

  private def createTransferView(): VBox =
    val transferContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Transfer Food Between Locations"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val transferForm = createTransferForm()
    val currentInventory = createInventoryDisplay()

    transferContent.children = List(titleLabel, transferForm, new Separator(), currentInventory)
    transferContent

  private def createTransferForm(): GridPane =
    val grid = new GridPane:
      hgap = 15
      vgap = 15
      padding = Insets(20)
      alignment = Pos.TopLeft

    // Source Food Bank selection
    val sourceFoodBankCombo = new ComboBox[String]:
      items = ObservableBuffer(manager.getAllFoodBanks.map(_.name)*)
      prefWidth = 200
      promptText = "Select source food bank"

    // Destination Distribution Center selection
    val destCenterCombo = new ComboBox[String]:
      items = ObservableBuffer(manager.getAllDistributionCenters.map(_.name)*)
      prefWidth = 200
      promptText = "Select destination center"

    // Food item selection (populated based on source selection)
    val foodItemCombo = new ComboBox[String]:
      prefWidth = 200
      promptText = "Select food item"
      disable = true

    // Update food items when source is selected
    sourceFoodBankCombo.onAction = _ =>
      val selectedBankName = sourceFoodBankCombo.value.value
      if selectedBankName != null then
        val selectedBank = manager.getAllFoodBanks.find(_.name == selectedBankName)
        selectedBank match
          case Some(bank) =>
            val availableFoods = bank.getCurrentStock.map(f => s"${f.name} (${f.quantity} ${f.unit})")
            foodItemCombo.items = ObservableBuffer(availableFoods*)
            foodItemCombo.disable = false
          case None =>
            val emptyItems = ObservableBuffer[String]()
            foodItemCombo.items = emptyItems
            foodItemCombo.disable = true

    val transferButton = new Button:
      text = "Transfer Food"
      style = "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px;"
      prefWidth = 150
      onAction = _ => handleTransfer(sourceFoodBankCombo, destCenterCombo, foodItemCombo)

    val refreshButton = new Button:
      text = "Refresh"
      style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px;"
      prefWidth = 100
      onAction = _ => refreshTransferForm(sourceFoodBankCombo, destCenterCombo, foodItemCombo)

    // Add components to grid
    grid.add(new Label("From Food Bank:"), 0, 0)
    grid.add(sourceFoodBankCombo, 1, 0)

    grid.add(new Label("To Distribution Center:"), 0, 1)
    grid.add(destCenterCombo, 1, 1)

    grid.add(new Label("Food Item:"), 0, 2)
    grid.add(foodItemCombo, 1, 2)

    val buttonBox = new HBox(10)
    buttonBox.children = List(transferButton, refreshButton)
    grid.add(buttonBox, 1, 3)

    grid

  private def createInventoryDisplay(): VBox =
    val inventorySection = new VBox:
      spacing = 10
      padding = Insets(10)

    val sectionTitle = new Label:
      text = "Current Inventory Status"
      font = Font.font("Arial", FontWeight.Bold, 16)
      textFill = Color.DarkBlue

    val inventoryTable = new TableView[LocationInventory]:
      prefHeight = 250

    val locationColumn = new TableColumn[LocationInventory, String]:
      text = "Location"
      cellValueFactory = _.value.locationName
      prefWidth = 200

    val typeColumn = new TableColumn[LocationInventory, String]:
      text = "Type"
      cellValueFactory = _.value.locationType
      prefWidth = 120

    val itemsColumn = new TableColumn[LocationInventory, String]:
      text = "Total Items"
      cellValueFactory = _.value.totalItems
      prefWidth = 100

    val capacityColumn = new TableColumn[LocationInventory, String]:
      text = "Capacity Usage"
      cellValueFactory = _.value.capacityUsage
      prefWidth = 120

    inventoryTable.columns ++= List(locationColumn, typeColumn, itemsColumn, capacityColumn)

    updateInventoryTable(inventoryTable)

    inventorySection.children = List(sectionTitle, inventoryTable)
    inventorySection

  private def updateInventoryTable(table: TableView[LocationInventory]): Unit =
    val inventoryItems = scala.collection.mutable.ListBuffer[LocationInventory]()

    // Add Food Banks
    manager.getAllFoodBanks.foreach { fb =>
      val usage = s"${fb.getCurrentStock.size}/${fb.getCapacity}"
      inventoryItems += LocationInventory(
        StringProperty(fb.name),
        StringProperty("Food Bank"),
        StringProperty(fb.getCurrentStock.size.toString),
        StringProperty(usage)
      )
    }

    // Add Distribution Centers
    manager.getAllDistributionCenters.foreach { dc =>
      val totalItems = dc.getInventory.values.map(_._2).sum
      val usage = s"$totalItems/${dc.getCapacity}"
      inventoryItems += LocationInventory(
        StringProperty(dc.name),
        StringProperty("Distribution Center"),
        StringProperty(totalItems.toString),
        StringProperty(usage)
      )
    }

    table.items = ObservableBuffer(inventoryItems.toList*)

  private def createDistributionView(): VBox =
    val distributionContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Distribute Food to Beneficiaries"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val distributionForm = createDistributionForm()
    val beneficiaryList = createBeneficiaryDisplay()

    distributionContent.children = List(titleLabel, distributionForm, new Separator(), beneficiaryList)
    distributionContent

  private def createDistributionForm(): GridPane =
    val grid = new GridPane:
      hgap = 15
      vgap = 15
      padding = Insets(20)
      alignment = Pos.TopLeft

    val centerCombo = new ComboBox[String]:
      items = ObservableBuffer(manager.getAllDistributionCenters.map(_.name)*)
      prefWidth = 200
      promptText = "Select distribution center"

    val beneficiaryCombo = new ComboBox[String]:
      items = ObservableBuffer(manager.getAllBeneficiaries.map(b => s"${b.name} (Family of ${b.householdSize})")*)
      prefWidth = 250
      promptText = "Select beneficiary"

    val availableFoodCombo = new ComboBox[String]:
      prefWidth = 200
      promptText = "Select food item"
      disable = true

    val quantityField = new TextField:
      promptText = "Enter quantity"
      prefWidth = 150

    // Update available foods when center is selected
    centerCombo.onAction = _ =>
      val selectedCenterName = centerCombo.value.value
      if selectedCenterName != null then
        val selectedCenter = manager.getAllDistributionCenters.find(_.name == selectedCenterName)
        selectedCenter match
          case Some(center) =>
            val availableFoods = center.getInventory.map { case (foodId, (food, qty)) =>
              s"${food.name} (${qty} ${food.unit} available)"
            }.toList
            availableFoodCombo.items = ObservableBuffer(availableFoods*)
            availableFoodCombo.disable = false
          case None =>
            val emptyItems = ObservableBuffer[String]()
            availableFoodCombo.items = emptyItems
            availableFoodCombo.disable = true

    val distributeButton = new Button:
      text = "Distribute Food"
      style = "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px;"
      prefWidth = 150
      onAction = _ => handleDistribution(centerCombo, beneficiaryCombo, availableFoodCombo, quantityField)

    // Add components to grid
    grid.add(new Label("Distribution Center:"), 0, 0)
    grid.add(centerCombo, 1, 0)

    grid.add(new Label("Beneficiary:"), 0, 1)
    grid.add(beneficiaryCombo, 1, 1)

    grid.add(new Label("Food Item:"), 0, 2)
    grid.add(availableFoodCombo, 1, 2)

    grid.add(new Label("Quantity:"), 0, 3)
    grid.add(quantityField, 1, 3)

    grid.add(distributeButton, 1, 4)

    grid

  private def createBeneficiaryDisplay(): VBox =
    val beneficiarySection = new VBox:
      spacing = 10
      padding = Insets(10)

    val sectionTitle = new Label:
      text = "Registered Beneficiaries"
      font = Font.font("Arial", FontWeight.Bold, 16)
      textFill = Color.DarkBlue

    val beneficiaryTable = new TableView[BeneficiaryInfo]:
      prefHeight = 250

    val nameColumn = new TableColumn[BeneficiaryInfo, String]:
      text = "Name"
      cellValueFactory = _.value.name
      prefWidth = 150

    val householdColumn = new TableColumn[BeneficiaryInfo, String]:
      text = "Household Size"
      cellValueFactory = _.value.householdSize
      prefWidth = 120

    val specialNeedsColumn = new TableColumn[BeneficiaryInfo, String]:
      text = "Special Needs"
      cellValueFactory = _.value.specialNeeds
      prefWidth = 200

    val itemsReceivedColumn = new TableColumn[BeneficiaryInfo, String]:
      text = "Items Received"
      cellValueFactory = _.value.itemsReceived
      prefWidth = 120

    val contactColumn = new TableColumn[BeneficiaryInfo, String]:
      text = "Contact"
      cellValueFactory = _.value.contact
      prefWidth = 150

    beneficiaryTable.columns ++= List(nameColumn, householdColumn, specialNeedsColumn, itemsReceivedColumn, contactColumn)

    val beneficiaryData = manager.getAllBeneficiaries.map { b =>
      BeneficiaryInfo(
        StringProperty(b.name),
        StringProperty(b.householdSize.toString),
        StringProperty(b.specialNeeds.mkString(", ")),
        StringProperty(b.getTotalItemsReceived.toString),
        StringProperty(b.contactInfo)
      )
    }

    beneficiaryTable.items = ObservableBuffer(beneficiaryData*)

    beneficiarySection.children = List(sectionTitle, beneficiaryTable)
    beneficiarySection

  private def createHistoryView(): VBox =
    val historyContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Distribution History"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val historyTable = createHistoryTable()
    val statsPanel = createDistributionStats()

    historyContent.children = List(titleLabel, statsPanel, historyTable)
    historyContent

  private def createHistoryTable(): TableView[DistributionRecord] =
    val table = new TableView[DistributionRecord]:
      prefHeight = 400

    val dateColumn = new TableColumn[DistributionRecord, String]:
      text = "Date"
      cellValueFactory = _.value.date
      prefWidth = 120

    val foodColumn = new TableColumn[DistributionRecord, String]:
      text = "Food Item"
      cellValueFactory = _.value.foodName
      prefWidth = 150

    val quantityColumn = new TableColumn[DistributionRecord, String]:
      text = "Quantity"
      cellValueFactory = _.value.quantity
      prefWidth = 80

    val recipientColumn = new TableColumn[DistributionRecord, String]:
      text = "Recipient"
      cellValueFactory = _.value.recipient
      prefWidth = 150

    val centerColumn = new TableColumn[DistributionRecord, String]:
      text = "Distribution Center"
      cellValueFactory = _.value.center
      prefWidth = 180

    table.columns ++= List(dateColumn, foodColumn, quantityColumn, recipientColumn, centerColumn)

    val allDistributions = manager.getAllDistributionCenters
      .flatMap(center => center.getDistributionHistory.map(d => (center.name, d)))
      .sortBy(_._2.timestamp.toString).reverse

    val distributionRecords = allDistributions.map { case (centerName, dist) =>
      DistributionRecord(
        StringProperty(dist.timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))),
        StringProperty(dist.foodName),
        StringProperty(dist.quantity.toString),
        StringProperty(dist.recipient),
        StringProperty(centerName)
      )
    }

    table.items = ObservableBuffer(distributionRecords*)
    table

  private def createDistributionStats(): HBox =
    val statsBox = new HBox:
      spacing = 15
      alignment = Pos.Center
      padding = Insets(10)

    val totalDistributed = manager.getTotalFoodDistributed
    val activeCenters = manager.getAllDistributionCenters.length
    val activeBeneficiaries = manager.getAllBeneficiaries.length

    val totalCard = createStatsCard("Total Items Distributed", totalDistributed.toString, "#27ae60")
    val centersCard = createStatsCard("Active Centers", activeCenters.toString, "#3498db")
    val beneficiariesCard = createStatsCard("Registered Families", activeBeneficiaries.toString, "#e74c3c")

    statsBox.children = List(totalCard, centersCard, beneficiariesCard)
    statsBox

  private def createStatsCard(title: String, value: String, color: String): VBox =
    val card = new VBox:
      spacing = 8
      padding = Insets(15)
      alignment = Pos.Center
      prefWidth = 150
      prefHeight = 100
      style = s"-fx-background-color: $color; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);"

    val valueLabel = new Label:
      text = value
      font = Font.font("Arial", FontWeight.Bold, 24)
      textFill = Color.White

    val titleLabel = new Label:
      text = title
      font = Font.font("Arial", FontWeight.Normal, 10)
      textFill = Color.White
      wrapText = true
      alignment = Pos.Center

    card.children = List(valueLabel, titleLabel)
    card

  // Event handlers
  private def handleTransfer(sourceFoodBankCombo: ComboBox[String],
                             destCenterCombo: ComboBox[String],
                             foodItemCombo: ComboBox[String]): Unit =
    val sourceBankName = sourceFoodBankCombo.value.value
    val destCenterName = destCenterCombo.value.value
    val selectedFoodItem = foodItemCombo.value.value

    if sourceBankName != null && destCenterName != null && selectedFoodItem != null then
      val sourceBank = manager.getAllFoodBanks.find(_.name == sourceBankName)
      val destCenter = manager.getAllDistributionCenters.find(_.name == destCenterName)

      (sourceBank, destCenter) match
        case (Some(bank), Some(center)) =>
          // Extract food name from combo box selection
          val foodName = selectedFoodItem.split(" \\(").head
          val foodToTransfer = bank.getCurrentStock.find(_.name == foodName)

          foodToTransfer match
            case Some(food) =>
              if manager.transferFood(bank.id, center.id, food.id) then
                showSuccessAlert("Transfer Successful", s"${food.name} transferred from ${bank.name} to ${center.name}")
                refreshTransferForm(sourceFoodBankCombo, destCenterCombo, foodItemCombo)
              else
                showErrorAlert("Transfer Failed", "Unable to complete the transfer. Please check capacity limits.")
            case None =>
              showErrorAlert("Food Not Found", "Selected food item was not found in the source food bank.")
        case _ =>
          showErrorAlert("Invalid Selection", "Please ensure both source and destination are selected.")
    else
      showErrorAlert("Incomplete Form", "Please fill in all required fields.")

  private def handleDistribution(centerCombo: ComboBox[String],
                                 beneficiaryCombo: ComboBox[String],
                                 foodCombo: ComboBox[String],
                                 quantityField: TextField): Unit =
    try
      val centerName = centerCombo.value.value
      val beneficiarySelection = beneficiaryCombo.value.value
      val foodSelection = foodCombo.value.value
      val quantity = quantityField.text.value.toInt

      if centerName != null && beneficiarySelection != null && foodSelection != null && quantity > 0 then
        val center = manager.getAllDistributionCenters.find(_.name == centerName)
        val beneficiaryName = beneficiarySelection.split(" \\(").head
        val beneficiary = manager.getAllBeneficiaries.find(_.name == beneficiaryName)
        val foodName = foodSelection.split(" \\(").head
        val food = manager.getAllFoods.find(_.name == foodName)

        (center, beneficiary, food) match
          case (Some(c), Some(b), Some(f)) =>
            if manager.distributeToFamily(c.id, b.id, f.id, quantity) then
              showSuccessAlert("Distribution Successful",
                s"$quantity ${f.unit} of ${f.name} distributed to ${b.name}")
              quantityField.text = ""
            else
              showErrorAlert("Distribution Failed", "Insufficient inventory or invalid quantity.")
          case _ =>
            showErrorAlert("Invalid Selection", "Please check your selections.")
      else
        showErrorAlert("Invalid Input", "Please fill in all fields with valid values.")
    catch
      case _: NumberFormatException =>
        showErrorAlert("Invalid Quantity", "Please enter a valid number for quantity.")

  private def refreshTransferForm(sourceFoodBankCombo: ComboBox[String],
                                  destCenterCombo: ComboBox[String],
                                  foodItemCombo: ComboBox[String]): Unit =
    sourceFoodBankCombo.items = ObservableBuffer(manager.getAllFoodBanks.map(_.name)*)
    destCenterCombo.items = ObservableBuffer(manager.getAllDistributionCenters.map(_.name)*)
    val emptyItems = ObservableBuffer[String]()
    foodItemCombo.items = emptyItems
    foodItemCombo.disable = true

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

// Helper case classes for table data (simplified with String properties)
case class LocationInventory(
                              locationName: StringProperty,
                              locationType: StringProperty,
                              totalItems: StringProperty,
                              capacityUsage: StringProperty
                            )

case class BeneficiaryInfo(
                            name: StringProperty,
                            householdSize: StringProperty,
                            specialNeeds: StringProperty,
                            itemsReceived: StringProperty,
                            contact: StringProperty
                          )

case class DistributionRecord(
                               date: StringProperty,
                               foodName: StringProperty,
                               quantity: StringProperty,
                               recipient: StringProperty,
                               center: StringProperty
                             )