// File: src/main/scala/com/fooddistribution/view/ReportsView.scala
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
import scalafx.scene.chart.{PieChart, BarChart, CategoryAxis, NumberAxis, XYChart}

class ReportsView(manager: FoodDistributionManager):

  def getView(): TabPane =
    val tabPane = new TabPane()

    val overviewTab = new Tab:
      text = "System Overview"
      content = createOverviewReport()
      closable = false

    val inventoryTab = new Tab:
      text = "Inventory Report"
      content = createInventoryReport()
      closable = false

    val distributionTab = new Tab:
      text = "Distribution Analytics"
      content = createDistributionReport()
      closable = false

    val beneficiaryTab = new Tab:
      text = "Beneficiary Report"
      content = createBeneficiaryReport()
      closable = false

    tabPane.tabs = List(overviewTab, inventoryTab, distributionTab, beneficiaryTab)
    tabPane

  private def createOverviewReport(): ScrollPane =
    val reportContent = new VBox:
      spacing = 20
      padding = Insets(20)

    val titleLabel = new Label:
      text = "System Overview Report"
      font = Font.font("Arial", FontWeight.Bold, 24)
      textFill = Color.DarkBlue

    val summaryCards = createSummaryCards()
    val systemHealth = createSystemHealthIndicators()
    val recentActivity = createRecentActivitySummary()

    reportContent.children = List(titleLabel, summaryCards, new Separator(), systemHealth, new Separator(), recentActivity)

    new ScrollPane:
      content = reportContent
      fitToWidth = true

  private def createSummaryCards(): GridPane =
    val grid = new GridPane:
      hgap = 15
      vgap = 15
      padding = Insets(10)
      alignment = Pos.Center

    // Calculate summary statistics
    val totalFoodItems = manager.getAllFoods.length
    val totalFoodBanks = manager.getAllFoodBanks.length
    val totalDistributionCenters = manager.getAllDistributionCenters.length
    val totalVolunteers = manager.getAllVolunteers.length
    val totalBeneficiaries = manager.getAllBeneficiaries.length
    val totalItemsDistributed = manager.getTotalFoodDistributed
    val expiringItems = manager.getExpiringFoods(7).length
    val expiredItems = manager.getExpiredFoods.length

    // Create summary cards
    val cards = List(
      ("Total Food Items", totalFoodItems.toString, "#3498db"),
      ("Food Banks", totalFoodBanks.toString, "#27ae60"),
      ("Distribution Centers", totalDistributionCenters.toString, "#e74c3c"),
      ("Active Volunteers", totalVolunteers.toString, "#f39c12"),
      ("Registered Families", totalBeneficiaries.toString, "#9b59b6"),
      ("Items Distributed", totalItemsDistributed.toString, "#1abc9c"),
      ("Expiring Soon", expiringItems.toString, "#e67e22"),
      ("Expired Items", expiredItems.toString, "#c0392b")
    )

    cards.zipWithIndex.foreach { case ((title, value, color), index) =>
      val card = createSummaryCard(title, value, color)
      grid.add(card, index % 4, index / 4)
    }

    grid

  private def createSummaryCard(title: String, value: String, color: String): VBox =
    val card = new VBox:
      spacing = 8
      padding = Insets(15)
      alignment = Pos.Center
      prefWidth = 140
      prefHeight = 100
      style = s"-fx-background-color: $color; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);"

    val valueLabel = new Label:
      text = value
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.White

    val titleLabel = new Label:
      text = title
      font = Font.font("Arial", FontWeight.Normal, 10)
      textFill = Color.White
      wrapText = true
      alignment = Pos.Center

    card.children = List(valueLabel, titleLabel)
    card

  private def createSystemHealthIndicators(): VBox =
    val healthSection = new VBox:
      spacing = 15
      padding = Insets(10)

    val sectionTitle = new Label:
      text = "System Health Indicators"
      font = Font.font("Arial", FontWeight.Bold, 18)
      textFill = Color.DarkBlue

    val healthGrid = new GridPane:
      hgap = 20
      vgap = 15
      padding = Insets(10)
      alignment = Pos.TopLeft

    // Food Bank Capacity Usage
    val fbCapacityChart = createCapacityChart()

    // Distribution Center Inventory
    val dcInventoryChart = createInventoryChart()

    val capacitySection = new VBox(5)
    capacitySection.children = List(
      new Label("Food Bank Capacity Usage") {
        font = Font.font("Arial", FontWeight.Bold, 14)
      },
      fbCapacityChart
    )

    val inventorySection = new VBox(5)
    inventorySection.children = List(
      new Label("Distribution Center Inventory") {
        font = Font.font("Arial", FontWeight.Bold, 14)
      },
      dcInventoryChart
    )

    healthGrid.add(capacitySection, 0, 0)
    healthGrid.add(inventorySection, 1, 0)

    healthSection.children = List(sectionTitle, healthGrid)
    healthSection

  private def createCapacityChart(): PieChart =
    val chart = new PieChart()
    chart.prefWidth = 300
    chart.prefHeight = 200

    val capacityData = manager.getAllFoodBanks.map { fb =>
      val used = fb.getCurrentStock.size
      val available = fb.getAvailableCapacity
      (fb.name, used, available)
    }

    val totalUsed = capacityData.map(_._2).sum
    val totalAvailable = capacityData.map(_._3).sum

    if totalUsed > 0 || totalAvailable > 0 then
      chart.data = ObservableBuffer(
        PieChart.Data("Used Capacity", totalUsed),
        PieChart.Data("Available Capacity", totalAvailable)
      )
    else
      chart.data = ObservableBuffer(
        PieChart.Data("No Data", 1)
      )

    chart

  private def createInventoryChart(): BarChart[String, Number] =
    val xAxis = new CategoryAxis()
    val yAxis = new NumberAxis()
    val chart = new BarChart(xAxis, yAxis)
    chart.prefWidth = 300
    chart.prefHeight = 200
    chart.title = "Inventory by Distribution Center"

    val series = new XYChart.Series[String, Number]()
    series.name = "Items in Stock"

    manager.getAllDistributionCenters.foreach { dc =>
      val totalItems = dc.getInventory.values.map(_._2).sum
      val dataPoint = XYChart.Data[String, Number](dc.name, totalItems)
      series.data.value.add(dataPoint)
    }

    chart.data.value.add(series)
    chart

  private def createRecentActivitySummary(): VBox =
    val activitySection = new VBox:
      spacing = 10
      padding = Insets(10)

    val sectionTitle = new Label:
      text = "Recent System Activity"
      font = Font.font("Arial", FontWeight.Bold, 18)
      textFill = Color.DarkBlue

    val activityList = new ListView[String]:
      prefHeight = 150

    val recentDistributions = manager.getAllDistributionCenters
      .flatMap(_.getDistributionHistory)
      .sortBy(_.timestamp.toString).reverse
      .take(10)

    val activityItems = ObservableBuffer[String]()
    recentDistributions.foreach { dist =>
      activityItems += s"${dist.timestamp.format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))}: ${dist.quantity} ${dist.foodName} → ${dist.recipient}"
    }

    if activityItems.isEmpty then
      activityItems += "No recent activity"

    activityList.items = activityItems

    activitySection.children = List(sectionTitle, activityList)
    activitySection

  private def createInventoryReport(): VBox =
    val inventoryContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Inventory Report"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val inventoryTable = createInventoryTable()
    val nutritionSummary = createNutritionSummary()

    inventoryContent.children = List(titleLabel, inventoryTable, new Separator(), nutritionSummary)
    inventoryContent

  private def createInventoryTable(): TableView[InventoryItem] =
    val table = new TableView[InventoryItem]:
      prefHeight = 300

    val locationColumn = new TableColumn[InventoryItem, String]:
      text = "Location"
      cellValueFactory = _.value.location
      prefWidth = 150

    val foodColumn = new TableColumn[InventoryItem, String]:
      text = "Food Item"
      cellValueFactory = _.value.foodName
      prefWidth = 150

    val quantityColumn = new TableColumn[InventoryItem, String]:
      text = "Quantity"
      cellValueFactory = _.value.quantity
      prefWidth = 80

    val unitColumn = new TableColumn[InventoryItem, String]:
      text = "Unit"
      cellValueFactory = _.value.unit
      prefWidth = 60

    val statusColumn = new TableColumn[InventoryItem, String]:
      text = "Status"
      cellValueFactory = _.value.status
      prefWidth = 100

    val expiryColumn = new TableColumn[InventoryItem, String]:
      text = "Expiry/Shelf Life"
      cellValueFactory = _.value.expiry
      prefWidth = 120

    table.columns ++= List(locationColumn, foodColumn, quantityColumn, unitColumn, statusColumn, expiryColumn)

    val inventoryItems = scala.collection.mutable.ListBuffer[InventoryItem]()

    // Add food bank inventory
    manager.getAllFoodBanks.foreach { fb =>
      fb.getCurrentStock.foreach { food =>
        val status = food match
          case p: PerishableFood if p.isExpired => "Expired"
          case p: PerishableFood if p.daysUntilExpiry <= 3 => "Expiring Soon"
          case _ => "Good"

        val expiry = food match
          case p: PerishableFood => p.expiryDate.toString
          case np: NonPerishableFood => s"Shelf Life: ${np.shelfLife}"
          case _ => "N/A"

        inventoryItems += InventoryItem(
          StringProperty(fb.name),
          StringProperty(food.name),
          StringProperty(food.quantity.toString),
          StringProperty(food.unit),
          StringProperty(status),
          StringProperty(expiry)
        )
      }
    }

    // Add distribution center inventory
    manager.getAllDistributionCenters.foreach { dc =>
      dc.getInventory.foreach { case (foodId, (food, quantity)) =>
        val status = food match
          case p: PerishableFood if p.isExpired => "Expired"
          case p: PerishableFood if p.daysUntilExpiry <= 3 => "Expiring Soon"
          case _ => "Good"

        val expiry = food match
          case p: PerishableFood => p.expiryDate.toString
          case np: NonPerishableFood => s"Shelf Life: ${np.shelfLife}"
          case _ => "N/A"

        inventoryItems += InventoryItem(
          StringProperty(dc.name),
          StringProperty(food.name),
          StringProperty(quantity.toString),
          StringProperty(food.unit),
          StringProperty(status),
          StringProperty(expiry)
        )
      }
    }

    table.items = ObservableBuffer(inventoryItems.toList*)
    table

  private def createNutritionSummary(): VBox =
    val nutritionSection = new VBox:
      spacing = 10
      padding = Insets(10)

    val sectionTitle = new Label:
      text = "Nutritional Summary"
      font = Font.font("Arial", FontWeight.Bold, 18)
      textFill = Color.DarkBlue

    val nutritionCards = new HBox:
      spacing = 15
      alignment = Pos.Center

    val allFoods = manager.getAllFoods
    val totalCalories = allFoods.map(_.getTotalCalories).sum
    val totalProtein = allFoods.map(f => f.protein * f.quantity).sum
    val totalCarbs = allFoods.map(f => f.carbs * f.quantity).sum
    val totalFat = allFoods.map(f => f.fat * f.quantity).sum

    val caloriesCard = createNutritionCard("Total Calories", f"${totalCalories}%.0f", "#e74c3c")
    val proteinCard = createNutritionCard("Total Protein", f"${totalProtein}%.1f g", "#3498db")
    val carbsCard = createNutritionCard("Total Carbs", f"${totalCarbs}%.1f g", "#f39c12")
    val fatCard = createNutritionCard("Total Fat", f"${totalFat}%.1f g", "#9b59b6")

    nutritionCards.children = List(caloriesCard, proteinCard, carbsCard, fatCard)

    nutritionSection.children = List(sectionTitle, nutritionCards)
    nutritionSection

  private def createNutritionCard(title: String, value: String, color: String): VBox =
    val card = new VBox:
      spacing = 8
      padding = Insets(15)
      alignment = Pos.Center
      prefWidth = 130
      prefHeight = 80
      style = s"-fx-background-color: $color; -fx-background-radius: 8px;"

    val valueLabel = new Label:
      text = value
      font = Font.font("Arial", FontWeight.Bold, 14)
      textFill = Color.White

    val titleLabel = new Label:
      text = title
      font = Font.font("Arial", FontWeight.Normal, 9)
      textFill = Color.White
      wrapText = true
      alignment = Pos.Center

    card.children = List(valueLabel, titleLabel)
    card

  private def createDistributionReport(): VBox =
    val distributionContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Distribution Analytics"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val distributionChart = createDistributionChart()
    val distributionTable = createDistributionTable()

    distributionContent.children = List(titleLabel, distributionChart, distributionTable)
    distributionContent

  private def createDistributionChart(): PieChart =
    val chart = new PieChart()
    chart.prefWidth = 400
    chart.prefHeight = 300
    chart.title = "Food Distribution by Type"

    val perishableDistributed = manager.getAllDistributionCenters
      .flatMap(_.getDistributionHistory)
      .count(dist => manager.getFood(dist.foodId).exists(_.isInstanceOf[PerishableFood]))

    val nonPerishableDistributed = manager.getAllDistributionCenters
      .flatMap(_.getDistributionHistory)
      .count(dist => manager.getFood(dist.foodId).exists(_.isInstanceOf[NonPerishableFood]))

    if perishableDistributed > 0 || nonPerishableDistributed > 0 then
      chart.data = ObservableBuffer(
        PieChart.Data("Perishable Foods", perishableDistributed),
        PieChart.Data("Non-Perishable Foods", nonPerishableDistributed)
      )
    else
      chart.data = ObservableBuffer(
        PieChart.Data("No Distributions Yet", 1)
      )

    chart

  private def createDistributionTable(): TableView[DistributionSummary] =
    val table = new TableView[DistributionSummary]:
      prefHeight = 250

    val centerColumn = new TableColumn[DistributionSummary, String]:
      text = "Distribution Center"
      cellValueFactory = _.value.center
      prefWidth = 200

    val totalItemsColumn = new TableColumn[DistributionSummary, String]:
      text = "Total Items Distributed"
      cellValueFactory = _.value.totalItems
      prefWidth = 150

    val uniqueFoodsColumn = new TableColumn[DistributionSummary, String]:
      text = "Unique Food Types"
      cellValueFactory = _.value.uniqueFoods
      prefWidth = 130

    val beneficiariesColumn = new TableColumn[DistributionSummary, String]:
      text = "Beneficiaries Served"
      cellValueFactory = _.value.beneficiaries
      prefWidth = 150

    table.columns ++= List(centerColumn, totalItemsColumn, uniqueFoodsColumn, beneficiariesColumn)

    val summaryData = manager.getAllDistributionCenters.map { center =>
      val distributions = center.getDistributionHistory
      val totalItems = distributions.map(_.quantity).sum
      val uniqueFoods = distributions.map(_.foodId).distinct.length
      val uniqueBeneficiaries = distributions.map(_.recipient).distinct.length

      DistributionSummary(
        StringProperty(center.name),
        StringProperty(totalItems.toString),
        StringProperty(uniqueFoods.toString),
        StringProperty(uniqueBeneficiaries.toString)
      )
    }

    table.items = ObservableBuffer(summaryData*)
    table

  private def createBeneficiaryReport(): VBox =
    val beneficiaryContent = new VBox:
      spacing = 15
      padding = Insets(20)

    val titleLabel = new Label:
      text = "Beneficiary Report"
      font = Font.font("Arial", FontWeight.Bold, 20)
      textFill = Color.DarkBlue

    val beneficiaryTable = createBeneficiaryTable()
    val beneficiaryStats = createBeneficiaryStats()

    beneficiaryContent.children = List(titleLabel, beneficiaryStats, beneficiaryTable)
    beneficiaryContent

  private def createBeneficiaryTable(): TableView[BeneficiaryReport] =
    val table = new TableView[BeneficiaryReport]:
      prefHeight = 350

    val nameColumn = new TableColumn[BeneficiaryReport, String]:
      text = "Name"
      cellValueFactory = _.value.name
      prefWidth = 150

    val householdColumn = new TableColumn[BeneficiaryReport, String]:
      text = "Household Size"
      cellValueFactory = _.value.householdSize
      prefWidth = 100

    val itemsColumn = new TableColumn[BeneficiaryReport, String]:
      text = "Items Received"
      cellValueFactory = _.value.itemsReceived
      prefWidth = 120

    val specialNeedsColumn = new TableColumn[BeneficiaryReport, String]:
      text = "Special Needs"
      cellValueFactory = _.value.specialNeeds
      prefWidth = 200

    val registrationColumn = new TableColumn[BeneficiaryReport, String]:
      text = "Registration Date"
      cellValueFactory = _.value.registrationDate
      prefWidth = 150

    val statusColumn = new TableColumn[BeneficiaryReport, String]:
      text = "Status"
      cellValueFactory = _.value.status
      prefWidth = 100

    table.columns ++= List(nameColumn, householdColumn, itemsColumn, specialNeedsColumn, registrationColumn, statusColumn)

    val beneficiaryData = manager.getAllBeneficiaries.map { b =>
      val status = if b.getTotalItemsReceived > 0 then "Active" else "Registered"

      BeneficiaryReport(
        StringProperty(b.name),
        StringProperty(b.householdSize.toString),
        StringProperty(b.getTotalItemsReceived.toString),
        StringProperty(b.specialNeeds.mkString(", ")),
        StringProperty(b.registrationDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))),
        StringProperty(status)
      )
    }

    table.items = ObservableBuffer(beneficiaryData*)
    table

  private def createBeneficiaryStats(): HBox =
    val statsBox = new HBox:
      spacing = 15
      alignment = Pos.Center
      padding = Insets(10)

    val totalBeneficiaries = manager.getAllBeneficiaries.length
    val activeBeneficiaries = manager.getAllBeneficiaries.count(_.getTotalItemsReceived > 0)
    val totalHouseholdMembers = manager.getAllBeneficiaries.map(_.householdSize).sum
    val avgHouseholdSize = if totalBeneficiaries > 0 then totalHouseholdMembers.toDouble / totalBeneficiaries else 0.0

    val totalCard = createStatsCard("Total Beneficiaries", totalBeneficiaries.toString, "#3498db")
    val activeCard = createStatsCard("Active Beneficiaries", activeBeneficiaries.toString, "#27ae60")
    val householdCard = createStatsCard("Total People Served", totalHouseholdMembers.toString, "#e74c3c")
    val avgCard = createStatsCard("Avg Household Size", f"$avgHouseholdSize%.1f", "#f39c12")

    statsBox.children = List(totalCard, activeCard, householdCard, avgCard)
    statsBox

  private def createStatsCard(title: String, value: String, color: String): VBox =
    val card = new VBox:
      spacing = 8
      padding = Insets(15)
      alignment = Pos.Center
      prefWidth = 140
      prefHeight = 90
      style = s"-fx-background-color: $color; -fx-background-radius: 8px;"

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

// Helper case classes for table data (simplified with String properties)
case class InventoryItem(
                          location: StringProperty,
                          foodName: StringProperty,
                          quantity: StringProperty,
                          unit: StringProperty,
                          status: StringProperty,
                          expiry: StringProperty
                        )

case class DistributionSummary(
                                center: StringProperty,
                                totalItems: StringProperty,
                                uniqueFoods: StringProperty,
                                beneficiaries: StringProperty
                              )

case class BeneficiaryReport(
                              name: StringProperty,
                              householdSize: StringProperty,
                              itemsReceived: StringProperty,
                              specialNeeds: StringProperty,
                              registrationDate: StringProperty,
                              status: StringProperty
                            )