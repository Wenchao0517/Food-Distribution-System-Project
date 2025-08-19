// File: src/main/scala/com/fooddistribution/FoodDistributionApp.scala
package com.fooddistribution

import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control._
import scalafx.scene.layout._
import scalafx.geometry.{Insets, Pos}
import scalafx.stage.Stage
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, FontWeight}
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.StringProperty
import scalafx.Includes._
import com.fooddistribution.model._
import com.fooddistribution.view.{DashboardView, FoodManagementView, DistributionView, ReportsView}
import java.time.LocalDate

object FoodDistributionApp extends JFXApp3:

  // Initialize the manager with sample data
  val manager: FoodDistributionManager = FoodDistributionManager.withSampleData

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage:
      title = "UN Goal 2: Food Distribution Management System"
      width = 1200
      height = 800
      minWidth = 800
      minHeight = 600

      scene = new Scene:
        fill = Color.web("#f4f4f4")
        root = createMainLayout()

  private def createMainLayout(): BorderPane =
    val mainLayout = new BorderPane()

    // Create header
    val header = createHeader()
    mainLayout.top = header

    // Create navigation sidebar with navigation handlers
    val sidebar = createSidebarWithNavigation(mainLayout)
    mainLayout.left = sidebar

    // Create main content area with dashboard as default
    val dashboardView = new DashboardView(manager)
    mainLayout.center = dashboardView.getView()

    mainLayout

  private def createHeader(): VBox =
    val headerBox = new VBox:
      styleClass = List("header")
      alignment = Pos.Center
      padding = Insets(20, 20, 10, 20)
      style = "-fx-background-color: #2c3e50; -fx-text-fill: white;"

    val titleLabel = new Label:
      text = "Food Distribution Management System"
      font = Font.font("Arial", FontWeight.Bold, 28)
      textFill = Color.White

    val subtitleLabel = new Label:
      text = "Supporting UN Sustainable Development Goal 2: Zero Hunger"
      font = Font.font("Arial", FontWeight.Normal, 14)
      textFill = Color.LightGray

    headerBox.children = List(titleLabel, subtitleLabel)
    headerBox

  private def createSidebarWithNavigation(mainLayout: BorderPane): VBox =
    val sidebar = new VBox:
      spacing = 5
      padding = Insets(20, 10, 20, 10)
      prefWidth = 200
      style = "-fx-background-color: #34495e;"

    // Navigation buttons with immediate event handlers
    val dashboardBtn = new Button:
      text = "Dashboard"
      id = "dashboard"
      prefWidth = 180
      prefHeight = 35
      style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseEntered = _ => style = "-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseExited = _ => style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onAction = _ =>
        val dashboardView = new DashboardView(manager)
        mainLayout.center = dashboardView.getView()

    val foodMgmtBtn = new Button:
      text = "Food Management"
      id = "food"
      prefWidth = 180
      prefHeight = 35
      style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseEntered = _ => style = "-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseExited = _ => style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onAction = _ =>
        val foodView = new FoodManagementView(manager)
        mainLayout.center = foodView.getView()

    val distributionBtn = new Button:
      text = "Distribution"
      id = "distribution"
      prefWidth = 180
      prefHeight = 35
      style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseEntered = _ => style = "-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseExited = _ => style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onAction = _ =>
        val distributionView = new DistributionView(manager)
        mainLayout.center = distributionView.getView()

    val reportsBtn = new Button:
      text = "Reports & Analytics"
      id = "reports"
      prefWidth = 180
      prefHeight = 35
      style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseEntered = _ => style = "-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-size: 12px;"
      onMouseExited = _ => style = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;"
      onAction = _ =>
        val reportsView = new ReportsView(manager)
        mainLayout.center = reportsView.getView()

    sidebar.children = List(
      createSectionLabel("NAVIGATION"),
      dashboardBtn,
      foodMgmtBtn,
      distributionBtn,
      reportsBtn,
      new Separator(),
      createSectionLabel("QUICK STATS"),
      createQuickStatsPane()
    )

    sidebar

  private def createSectionLabel(labelText: String): Label =
    new Label:
      text = labelText
      font = Font.font("Arial", FontWeight.Bold, 10)
      textFill = Color.LightGray
      padding = Insets(10, 0, 5, 5)

  private def createQuickStatsPane(): VBox =
    val statsPane = new VBox:
      spacing = 8
      padding = Insets(5)

    val totalFoodBanks = new Label:
      text = s"Food Banks: ${manager.getAllFoodBanks.length}"
      textFill = Color.White
      font = Font.font("Arial", 10)

    val totalCenters = new Label:
      text = s"Distribution Centers: ${manager.getAllDistributionCenters.length}"
      textFill = Color.White
      font = Font.font("Arial", 10)

    val totalVolunteers = new Label:
      text = s"Active Volunteers: ${manager.getAllVolunteers.length}"
      textFill = Color.White
      font = Font.font("Arial", 10)

    val totalBeneficiaries = new Label:
      text = s"Beneficiaries: ${manager.getAllBeneficiaries.length}"
      textFill = Color.White
      font = Font.font("Arial", 10)

    statsPane.children = List(totalFoodBanks, totalCenters, totalVolunteers, totalBeneficiaries)
    statsPane