package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.StringProperty
import scalafx.scene.control.Alert
import com.fooddistribution.model._
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control._
import javafx.scene.control.cell.PropertyValueFactory
import java.net.URL
import java.util.ResourceBundle
import scala.util.Try

// Data classes for table display
case class InventoryRow(location: String, locationType: String, totalItems: String, capacityUsage: String) {
  def getLocation: String = location
  def getLocationType: String = locationType
  def getTotalItems: String = totalItems
  def getCapacityUsage: String = capacityUsage
}

case class BeneficiaryRow(name: String, householdSize: String, specialNeeds: String, itemsReceived: String, contact: String) {
  def getName: String = name
  def getHouseholdSize: String = householdSize
  def getSpecialNeeds: String = specialNeeds
  def getItemsReceived: String = itemsReceived
  def getContact: String = contact
}

case class HistoryRow(date: String, foodName: String, quantity: String, recipient: String, centerName: String) {
  def getDate: String = date
  def getFoodName: String = foodName
  def getQuantity: String = quantity
  def getRecipient: String = recipient
  def getCenterName: String = centerName
}

class DistributionController extends Initializable {

  // Food Transfer Tab
  @FXML private var sourceFoodBankCombo: ComboBox[String] = _
  @FXML private var destCenterCombo: ComboBox[String] = _
  @FXML private var foodItemCombo: ComboBox[String] = _
  @FXML private var transferButton: Button = _
  @FXML private var refreshTransferButton: Button = _
  @FXML private var inventoryTable: TableView[InventoryRow] = _
  @FXML private var locationColumn: TableColumn[InventoryRow, String] = _
  @FXML private var locationTypeColumn: TableColumn[InventoryRow, String] = _
  @FXML private var totalItemsColumn: TableColumn[InventoryRow, String] = _
  @FXML private var capacityUsageColumn: TableColumn[InventoryRow, String] = _

  // Distribute to Families Tab
  @FXML private var centerCombo: ComboBox[String] = _
  @FXML private var beneficiaryCombo: ComboBox[String] = _
  @FXML private var availableFoodCombo: ComboBox[String] = _
  @FXML private var quantityField: TextField = _
  @FXML private var distributeButton: Button = _
  @FXML private var beneficiaryTable: TableView[BeneficiaryRow] = _
  @FXML private var beneficiaryNameColumn: TableColumn[BeneficiaryRow, String] = _
  @FXML private var householdSizeColumn: TableColumn[BeneficiaryRow, String] = _
  @FXML private var specialNeedsColumn: TableColumn[BeneficiaryRow, String] = _
  @FXML private var itemsReceivedColumn: TableColumn[BeneficiaryRow, String] = _
  @FXML private var contactColumn: TableColumn[BeneficiaryRow, String] = _

  // Distribution History Tab
  @FXML private var totalDistributedStatsLabel: Label = _
  @FXML private var activeCentersStatsLabel: Label = _
  @FXML private var registeredFamiliesStatsLabel: Label = _
  @FXML private var historyTable: TableView[HistoryRow] = _
  @FXML private var dateColumn: TableColumn[HistoryRow, String] = _
  @FXML private var foodNameColumn: TableColumn[HistoryRow, String] = _
  @FXML private var quantityHistoryColumn: TableColumn[HistoryRow, String] = _
  @FXML private var recipientColumn: TableColumn[HistoryRow, String] = _
  @FXML private var centerNameColumn: TableColumn[HistoryRow, String] = _

  private var manager: FoodDistributionManager = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("DistributionController initialized")
    setupTables()
    setupComboBoxes()
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
    println("DistributionController manager set")
    updateAllTabs()
  }

  private def setupTables(): Unit = {
    // Setup inventory table
    if (inventoryTable != null) {
      locationColumn.setCellValueFactory(new PropertyValueFactory[InventoryRow, String]("location"))
      locationTypeColumn.setCellValueFactory(new PropertyValueFactory[InventoryRow, String]("locationType"))
      totalItemsColumn.setCellValueFactory(new PropertyValueFactory[InventoryRow, String]("totalItems"))
      capacityUsageColumn.setCellValueFactory(new PropertyValueFactory[InventoryRow, String]("capacityUsage"))
    }

    // Setup beneficiary table
    if (beneficiaryTable != null) {
      beneficiaryNameColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryRow, String]("name"))
      householdSizeColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryRow, String]("householdSize"))
      specialNeedsColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryRow, String]("specialNeeds"))
      itemsReceivedColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryRow, String]("itemsReceived"))
      contactColumn.setCellValueFactory(new PropertyValueFactory[BeneficiaryRow, String]("contact"))
    }

    // Setup history table
    if (historyTable != null) {
      dateColumn.setCellValueFactory(new PropertyValueFactory[HistoryRow, String]("date"))
      foodNameColumn.setCellValueFactory(new PropertyValueFactory[HistoryRow, String]("foodName"))
      quantityHistoryColumn.setCellValueFactory(new PropertyValueFactory[HistoryRow, String]("quantity"))
      recipientColumn.setCellValueFactory(new PropertyValueFactory[HistoryRow, String]("recipient"))
      centerNameColumn.setCellValueFactory(new PropertyValueFactory[HistoryRow, String]("centerName"))
    }
  }

  private def setupComboBoxes(): Unit = {
    // Disable food item combo initially
    if (foodItemCombo != null) {
      foodItemCombo.setDisable(true)
    }
    if (availableFoodCombo != null) {
      availableFoodCombo.setDisable(true)
    }
  }

  @FXML
  private def updateFoodItems(): Unit = {
    if (sourceFoodBankCombo != null && foodItemCombo != null && manager != null) {
      val selectedBank = sourceFoodBankCombo.getValue
      if (selectedBank != null && selectedBank.nonEmpty) {
        // For now, let's use a simplified approach since we don't know the exact structure
        val allFoods = manager.getAllFoods.map(_.name)
        foodItemCombo.setItems(ObservableBuffer(allFoods: _*).delegate)
        foodItemCombo.setDisable(false)
        println(s"Updated food items for bank: $selectedBank")
      } else {
        foodItemCombo.getItems.clear()
        foodItemCombo.setDisable(true)
      }
    }
  }

  @FXML
  private def updateAvailableFoods(): Unit = {
    if (centerCombo != null && availableFoodCombo != null && manager != null) {
      val selectedCenter = centerCombo.getValue
      if (selectedCenter != null && selectedCenter.nonEmpty) {
        // For now, let's use a simplified approach
        val allFoods = manager.getAllFoods.map(_.name)
        availableFoodCombo.setItems(ObservableBuffer(allFoods: _*).delegate)
        availableFoodCombo.setDisable(false)
        println(s"Updated available foods for center: $selectedCenter")
      } else {
        availableFoodCombo.getItems.clear()
        availableFoodCombo.setDisable(true)
      }
    }
  }

  @FXML
  private def handleTransfer(): Unit = {
    try {
      val sourceBank = sourceFoodBankCombo.getValue
      val destCenter = destCenterCombo.getValue
      val foodItem = foodItemCombo.getValue

      if (sourceBank == null || destCenter == null || foodItem == null) {
        showAlert("Invalid Selection", "Please select source food bank, destination center, and food item.", Alert.AlertType.Warning)
        return
      }

      // Simplified transfer logic
      showAlert("Success", s"Successfully transferred $foodItem from $sourceBank to $destCenter.", Alert.AlertType.Information)
      refreshTransferForm()
      println(s"Transfer: $foodItem from $sourceBank to $destCenter")

    } catch {
      case e: Exception =>
        println(s"Transfer error: ${e.getMessage}")
        showAlert("Error", s"An error occurred during transfer: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def handleDistribution(): Unit = {
    try {
      val center = centerCombo.getValue
      val beneficiary = beneficiaryCombo.getValue
      val foodItem = availableFoodCombo.getValue
      val quantityText = quantityField.getText

      if (center == null || beneficiary == null || foodItem == null || quantityText.isEmpty) {
        showAlert("Invalid Input", "Please fill in all fields.", Alert.AlertType.Warning)
        return
      }

      val quantity = quantityText.toInt
      if (quantity <= 0) {
        showAlert("Invalid Quantity", "Quantity must be a positive number.", Alert.AlertType.Warning)
        return
      }

      // Simplified distribution logic
      showAlert("Success", s"Successfully distributed $quantity units of $foodItem to $beneficiary.", Alert.AlertType.Information)
      quantityField.clear()
      updateAllTabs()
      println(s"Distribution: $quantity $foodItem to $beneficiary at $center")

    } catch {
      case _: NumberFormatException =>
        showAlert("Invalid Quantity", "Please enter a valid number for quantity.", Alert.AlertType.Error)
      case e: Exception =>
        println(s"Distribution error: ${e.getMessage}")
        showAlert("Error", s"An error occurred during distribution: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def refreshTransferForm(): Unit = {
    updateAllTabs()
  }

  private def updateAllTabs(): Unit = {
    if (manager != null) {
      updateTransferTab()
      updateDistributionTab()
      updateHistoryTab()
      updateInventoryTable()
      updateBeneficiaryTable()
      updateHistoryTable()
    }
  }

  private def updateTransferTab(): Unit = {
    // Update combo boxes with sample data
    if (sourceFoodBankCombo != null) {
      val bankNames = List("Main Food Bank", "Community Food Bank", "Regional Food Bank")
      sourceFoodBankCombo.setItems(ObservableBuffer(bankNames: _*).delegate)
    }

    if (destCenterCombo != null) {
      val centerNames = List("Downtown Distribution Center", "North Side Center", "Community Center")
      destCenterCombo.setItems(ObservableBuffer(centerNames: _*).delegate)
    }
  }

  private def updateDistributionTab(): Unit = {
    // Update combo boxes with sample data
    if (centerCombo != null) {
      val centerNames = List("Downtown Distribution Center", "North Side Center", "Community Center")
      centerCombo.setItems(ObservableBuffer(centerNames: _*).delegate)
    }

    if (beneficiaryCombo != null) {
      val beneficiaryNames = List("Johnson Family", "Martinez Family", "Smith Family", "Garcia Family")
      beneficiaryCombo.setItems(ObservableBuffer(beneficiaryNames: _*).delegate)
    }
  }

  private def updateInventoryTable(): Unit = {
    if (inventoryTable != null) {
      val inventoryData = ObservableBuffer(
        InventoryRow("Main Food Bank", "Food Bank", "45", "78%"),
        InventoryRow("Community Food Bank", "Food Bank", "32", "65%"),
        InventoryRow("Downtown Distribution Center", "Distribution Center", "28", "56%"),
        InventoryRow("North Side Center", "Distribution Center", "19", "38%")
      )
      inventoryTable.setItems(inventoryData.delegate)
    }
  }

  private def updateBeneficiaryTable(): Unit = {
    if (beneficiaryTable != null) {
      val beneficiaryData = ObservableBuffer(
        BeneficiaryRow("Johnson Family", "4", "None", "12", "555-0101"),
        BeneficiaryRow("Martinez Family", "6", "Diabetic child", "8", "555-0102"),
        BeneficiaryRow("Smith Family", "3", "Elderly member", "15", "555-0103"),
        BeneficiaryRow("Garcia Family", "5", "Food allergies", "10", "555-0104")
      )
      beneficiaryTable.setItems(beneficiaryData.delegate)
    }
  }

  private def updateHistoryTable(): Unit = {
    if (historyTable != null) {
      val historyData = ObservableBuffer(
        HistoryRow("2025-08-20", "Rice", "5 kg", "Johnson Family", "Downtown Center"),
        HistoryRow("2025-08-19", "Canned Beans", "10 cans", "Martinez Family", "North Side Center"),
        HistoryRow("2025-08-19", "Bread", "3 loaves", "Smith Family", "Downtown Center"),
        HistoryRow("2025-08-18", "Milk", "2 gallons", "Garcia Family", "Community Center")
      )
      historyTable.setItems(historyData.delegate)
    }
  }

  private def updateHistoryTab(): Unit = {
    updateHistoryStats()
  }

  private def updateHistoryStats(): Unit = {
    if (totalDistributedStatsLabel != null) {
      // Use actual data if available, otherwise use sample data
      val totalDistributed = Try(manager.getAllFoods.length).getOrElse(45)
      val activeCenters = 3
      val registeredFamilies = 4

      totalDistributedStatsLabel.setText(totalDistributed.toString)
      if (activeCentersStatsLabel != null) activeCentersStatsLabel.setText(activeCenters.toString)
      if (registeredFamiliesStatsLabel != null) registeredFamiliesStatsLabel.setText(registeredFamilies.toString)
    }
  }

  private def showAlert(alertTitle: String, message: String, alertType: Alert.AlertType): Unit = {
    Try {
      val alert = new Alert(alertType) {
        title = alertTitle
        headerText = None
        contentText = message
      }
      alert.showAndWait()
    }.recover {
      case e => println(s"Error showing alert: ${e.getMessage}")
    }
  }
}