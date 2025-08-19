// File: src/main/scala/com/fooddistribution/view/DashboardView.scala
package com.fooddistribution.view

import scalafx.scene.layout._
import scalafx.scene.control._
import scalafx.geometry.{Insets, Pos}
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, FontWeight}
import scalafx.collections.ObservableBuffer
import com.fooddistribution.model._

class DashboardView(manager: FoodDistributionManager):

  def getView(): ScrollPane =
    val scrollPane = new ScrollPane:
      content = createDashboardContent()
      fitToWidth = true
      style = "-fx-background-color: #f4f4f4;"

    scrollPane

  private def createDashboardContent(): VBox =
    val mainContent = new VBox:
      spacing = 20
      padding = Insets(20)
      alignment = Pos.TopCenter
      style = "-fx-background-color: #f4f4f4;"

    val titleLabel = new Label:
      text = "System Dashboard"
      font = Font.font("Arial", FontWeight.Bold, 24)
      textFill = Color.DarkBlue

    // Create overview cards
    val overviewCards = createOverviewCards()

    // Create recent activity section
    val recentActivity = createRecentActivitySection()

    // Create alerts section
    val alertsSection = createAlertsSection()

    mainContent.children = List(
      titleLabel,
      overviewCards,
      new Separator(),
      recentActivity,
      new Separator(),
      alertsSection
    )

    mainContent

  private def createOverviewCards(): HBox =
    val cardsContainer = new HBox:
      spacing = 15
      alignment = Pos.Center
      padding = Insets(10)

    val totalFoodCard = createInfoCard("Total Food Items",
      manager.getAllFoods.length.toString,
      "#3498db")

    val totalDistributedCard = createInfoCard("Items Distributed",
      manager.getTotalFoodDistributed.toString,
      "#27ae60")

    val foodBanksCard = createInfoCard("Food Banks",
      manager.getAllFoodBanks.length.toString,
      "#e74c3c")

    val centersCard = createInfoCard("Distribution Centers",
      manager.getAllDistributionCenters.length.toString,
      "#f39c12")

    cardsContainer.children = List(totalFoodCard, totalDistributedCard, foodBanksCard, centersCard)
    cardsContainer

  private def createInfoCard(title: String, value: String, color: String): VBox =
    val card = new VBox:
      spacing = 10
      padding = Insets(20)
      alignment = Pos.Center
      prefWidth = 180
      prefHeight = 120
      style = s"-fx-background-color: $color; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"

    val valueLabel = new Label:
      text = value
      font = Font.font("Arial", FontWeight.Bold, 32)
      textFill = Color.White

    val titleLabel = new Label:
      text = title
      font = Font.font("Arial", FontWeight.Normal, 12)
      textFill = Color.White
      wrapText = true
      alignment = Pos.Center

    card.children = List(valueLabel, titleLabel)
    card

  private def createRecentActivitySection(): VBox =
    val section = new VBox:
      spacing = 10
      padding = Insets(10)
      alignment = Pos.TopLeft

    val sectionTitle = new Label:
      text = "Recent Distribution Activity"
      font = Font.font("Arial", FontWeight.Bold, 18)
      textFill = Color.DarkBlue

    val activityList = new ListView[String]:
      prefHeight = 200
      items = ObservableBuffer[String]()

    // Get recent distributions from all centers
    val recentDistributions = manager.getAllDistributionCenters
      .flatMap(_.getDistributionHistory)
      .sortBy(_.timestamp.toString).reverse
      .take(10)

    val activityItems = ObservableBuffer[String]()
    recentDistributions.foreach { dist =>
      activityItems += s"${dist.quantity} ${dist.foodName} distributed to ${dist.recipient} on ${dist.timestamp.toLocalDate}"
    }

    if activityItems.isEmpty then
      activityItems += "No recent distribution activity"

    activityList.items = activityItems

    section.children = List(sectionTitle, activityList)
    section

  private def createAlertsSection(): VBox =
    val section = new VBox:
      spacing = 10
      padding = Insets(10)
      alignment = Pos.TopLeft

    val sectionTitle = new Label:
      text = "System Alerts"
      font = Font.font("Arial", FontWeight.Bold, 18)
      textFill = Color.DarkRed

    val alertsList = new VBox:
      spacing = 5

    // Check for expiring foods
    val expiringFoods = manager.getExpiringFoods(7)
    expiringFoods.foreach { food =>
      val alert = createAlert(s"⚠️ ${food.name} expires soon!",
        s"${food.name} will expire in ${food.asInstanceOf[PerishableFood].daysUntilExpiry} days",
        "#f39c12")
      alertsList.children.add(alert)
    }

    // Check for expired foods
    val expiredFoods = manager.getExpiredFoods
    expiredFoods.foreach { food =>
      val alert = createAlert("❌ Expired food detected!",
        s"${food.name} has expired and should be removed",
        "#e74c3c")
      alertsList.children.add(alert)
    }

    // Check food bank capacity
    manager.getAllFoodBanks.foreach { fb =>
      val capacityUsed = (fb.getCurrentStock.size.toDouble / fb.getCapacity) * 100
      if capacityUsed > 90 then
        val alert = createAlert("📦 Food Bank nearly full!",
          s"${fb.name} is ${capacityUsed.toInt}% full",
          "#e67e22")
        alertsList.children.add(alert)
    }

    if alertsList.children.isEmpty then
      val noAlerts = createAlert("✅ All systems normal",
        "No alerts at this time",
        "#27ae60")
      alertsList.children.add(noAlerts)

    section.children = List(sectionTitle, alertsList)
    section

  private def createAlert(title: String, message: String, color: String): HBox =
    val alertBox = new HBox:
      spacing = 10
      padding = Insets(10)
      alignment = Pos.CenterLeft
      style = s"-fx-background-color: $color; -fx-background-radius: 5px; -fx-opacity: 0.9;"

    val alertContent = new VBox:
      spacing = 2

    val titleLabel = new Label:
      text = title
      font = Font.font("Arial", FontWeight.Bold, 12)
      textFill = Color.White

    val messageLabel = new Label:
      text = message
      font = Font.font("Arial", FontWeight.Normal, 10)
      textFill = Color.White
      wrapText = true

    alertContent.children = List(titleLabel, messageLabel)
    alertBox.children = List(alertContent)
    alertBox