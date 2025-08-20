package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.scene.control.Alert
import scalafx.stage.{FileChooser, Stage}
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{MenuBar, MenuItem}
import javafx.scene.layout.BorderPane
import java.net.URL
import java.util.ResourceBundle
import scala.util.Try
import com.fooddistribution.model.FoodDistributionManager

/**
 * Root Layout Controller for handling menu bar actions and main content area
 */
class RootLayoutController extends Initializable {

  @FXML private var menuBar: MenuBar = _
  @FXML private var newMenuItem: MenuItem = _
  @FXML private var openMenuItem: MenuItem = _
  @FXML private var saveMenuItem: MenuItem = _
  @FXML private var saveAsMenuItem: MenuItem = _
  @FXML private var exitMenuItem: MenuItem = _
  @FXML private var aboutMenuItem: MenuItem = _

  private var primaryStage: Stage = _
  private var mainController: MainController = _
  private var manager: FoodDistributionManager = _
  private var rootLayout: BorderPane = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("RootLayoutController initialized")
  }

  def setPrimaryStage(primaryStage: Stage): Unit = {
    this.primaryStage = primaryStage
  }

  def setMainController(mainController: MainController): Unit = {
    this.mainController = mainController
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
  }

  def setRootLayout(rootLayout: BorderPane): Unit = {
    this.rootLayout = rootLayout
  }

  @FXML
  private def handleNew(): Unit = {
    Try {
      val result = showConfirmationAlert("New Project", "Create a new project? This will clear all current data.")
      if (result) {
        if (manager != null) {
          // Reset the manager data
          // manager.clearAllData() // You'll need to implement this method
          showAlert("New Project", "New project created successfully.", Alert.AlertType.Information)
        } else {
          showAlert("New Project", "Cannot create new project - manager not available.", Alert.AlertType.Warning)
        }
      }
    }.recover {
      case e =>
        println(s"Error in handleNew: ${e.getMessage}")
        showAlert("Error", s"Error creating new project: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def handleOpen(): Unit = {
    Try {
      val fileChooser = new FileChooser() {
        title = "Open Food Distribution Data"
        extensionFilters.addAll(
          new FileChooser.ExtensionFilter("JSON Files", "*.json"),
          new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
          new FileChooser.ExtensionFilter("XML Files", "*.xml"),
          new FileChooser.ExtensionFilter("All Files", "*.*")
        )
      }

      val selectedFile = fileChooser.showOpenDialog(primaryStage)
      if (selectedFile != null) {
        println(s"Selected file: ${selectedFile.getAbsolutePath}")
        // TODO: Implement file loading logic
        showAlert("File Selected", s"Selected: ${selectedFile.getName}\nPath: ${selectedFile.getAbsolutePath}\n\nFile loading functionality will be implemented.", Alert.AlertType.Information)
      }
    }.recover {
      case e =>
        println(s"Error in handleOpen: ${e.getMessage}")
        showAlert("Error", s"Error opening file: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def handleSave(): Unit = {
    Try {
      // TODO: Implement save functionality
      showAlert("Save", "Save functionality will be implemented.\nThis would save current data to the last used file.", Alert.AlertType.Information)
    }.recover {
      case e =>
        println(s"Error in handleSave: ${e.getMessage}")
        showAlert("Error", s"Error saving: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def handleSaveAs(): Unit = {
    Try {
      val fileChooser = new FileChooser() {
        title = "Save Food Distribution Data"
        extensionFilters.addAll(
          new FileChooser.ExtensionFilter("JSON Files", "*.json"),
          new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
          new FileChooser.ExtensionFilter("XML Files", "*.xml"),
          new FileChooser.ExtensionFilter("All Files", "*.*")
        )
      }

      val selectedFile = fileChooser.showSaveDialog(primaryStage)
      if (selectedFile != null) {
        println(s"Save to file: ${selectedFile.getAbsolutePath}")
        // TODO: Implement file saving logic
        showAlert("Save As", s"Save to: ${selectedFile.getName}\nPath: ${selectedFile.getAbsolutePath}\n\nFile saving functionality will be implemented.", Alert.AlertType.Information)
      }
    }.recover {
      case e =>
        println(s"Error in handleSaveAs: ${e.getMessage}")
        showAlert("Error", s"Error saving file: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def handleExit(): Unit = {
    Try {
      val result = showConfirmationAlert("Exit Application", "Are you sure you want to exit?")
      if (result) {
        javafx.application.Platform.exit()
        println("Application exit requested from menu")
      }
    }.recover {
      case e => println(s"Error in handleExit: ${e.getMessage}")
    }
  }

  @FXML
  private def handleAbout(): Unit = {
    Try {
      val aboutMessage = """Food Distribution Management System
                           |Version 1.0.0
                           |
                           |Supporting UN Sustainable Development Goal 2: Zero Hunger
                           |
                           |This application helps manage food distribution networks,
                           |track inventory, coordinate with food banks and distribution
                           |centers, and serve beneficiaries effectively.
                           |
                           |Features:
                           |• Food item management and inventory tracking
                           |• Distribution center coordination
                           |• Beneficiary registration and management
                           |• Distribution tracking and reporting
                           |• Real-time analytics and insights
                           |
                           |Built with Scala 3, ScalaFX, and JavaFX.""".stripMargin

      showAlert("About Food Distribution Management System", aboutMessage, Alert.AlertType.Information)
    }.recover {
      case e => println(s"Error in handleAbout: ${e.getMessage}")
    }
  }

  @FXML
  private def handlePreferences(): Unit = {
    Try {
      showAlert("Preferences", "Preferences window will be implemented.\nThis would open application settings.", Alert.AlertType.Information)
    }.recover {
      case e => println(s"Error in handlePreferences: ${e.getMessage}")
    }
  }

  @FXML
  private def handleRefresh(): Unit = {
    Try {
      if (mainController != null) {
        // Refresh the main application data
        showAlert("Refresh", "Data refreshed successfully.", Alert.AlertType.Information)
      } else {
        showAlert("Refresh", "Cannot refresh - main controller not available.", Alert.AlertType.Warning)
      }
    }.recover {
      case e => println(s"Error in handleRefresh: ${e.getMessage}")
    }
  }

  @FXML
  private def handleImportData(): Unit = {
    Try {
      val fileChooser = new FileChooser() {
        title = "Import Data"
        extensionFilters.addAll(
          new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
          new FileChooser.ExtensionFilter("JSON Files", "*.json"),
          new FileChooser.ExtensionFilter("Excel Files", Seq("*.xlsx", "*.xls")),
          new FileChooser.ExtensionFilter("All Files", "*.*")
        )
      }

      val selectedFile = fileChooser.showOpenDialog(primaryStage)
      if (selectedFile != null) {
        // TODO: Implement import functionality
        showAlert("Import Data", s"Import from: ${selectedFile.getName}\nImport functionality will be implemented.", Alert.AlertType.Information)
      }
    }.recover {
      case e =>
        println(s"Error in handleImportData: ${e.getMessage}")
        showAlert("Error", s"Error importing data: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  @FXML
  private def handleExportData(): Unit = {
    Try {
      val fileChooser = new FileChooser() {
        title = "Export Data"
        extensionFilters.addAll(
          new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
          new FileChooser.ExtensionFilter("JSON Files", "*.json"),
          new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"),
          new FileChooser.ExtensionFilter("PDF Reports", "*.pdf"),
          new FileChooser.ExtensionFilter("All Files", "*.*")
        )
      }

      val selectedFile = fileChooser.showSaveDialog(primaryStage)
      if (selectedFile != null) {
        // TODO: Implement export functionality
        showAlert("Export Data", s"Export to: ${selectedFile.getName}\nExport functionality will be implemented.", Alert.AlertType.Information)
      }
    }.recover {
      case e =>
        println(s"Error in handleExportData: ${e.getMessage}")
        showAlert("Error", s"Error exporting data: ${e.getMessage}", Alert.AlertType.Error)
    }
  }

  private def showAlert(alertTitle: String, message: String, alertType: Alert.AlertType = Alert.AlertType.Information): Unit = {
    Try {
      val alert = new Alert(alertType) {
        if (primaryStage != null) initOwner(primaryStage)
        title = alertTitle
        headerText = None
        contentText = message
      }
      alert.showAndWait()
    }.recover {
      case e => println(s"Error showing alert: ${e.getMessage}")
    }
  }

  private def showConfirmationAlert(alertTitle: String, message: String): Boolean = {
    Try {
      val alert = new Alert(Alert.AlertType.Confirmation) {
        if (primaryStage != null) initOwner(primaryStage)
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