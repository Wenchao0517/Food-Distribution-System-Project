package com.fooddistribution.controller

import scalafx.Includes._
import scalafx.scene.control.Alert
import scalafx.stage.{FileChooser, Stage}
import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{MenuBar, MenuItem, CheckMenuItem}
import javafx.scene.layout.BorderPane
import java.net.URL
import java.util.ResourceBundle
import scala.util.Try
import com.fooddistribution.model.FoodDistributionManager

/**
 * Simplified Root Layout Controller for File, Edit, and View menus only
 */
class RootLayoutController extends Initializable {

  @FXML private var menuBar: MenuBar = _
  @FXML private var newMenuItem: MenuItem = _
  @FXML private var openMenuItem: MenuItem = _
  @FXML private var saveMenuItem: MenuItem = _
  @FXML private var saveAsMenuItem: MenuItem = _
  @FXML private var exitMenuItem: MenuItem = _

  // View menu items
  @FXML private var dashboardMenuItem: MenuItem = _
  @FXML private var foodManagementMenuItem: MenuItem = _
  @FXML private var distributionMenuItem: MenuItem = _
  @FXML private var reportsMenuItem: MenuItem = _
  @FXML private var sidebarMenuItem: CheckMenuItem = _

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
    println("RootLayoutController linked to MainController")
  }

  def setManager(manager: FoodDistributionManager): Unit = {
    this.manager = manager
  }

  def setRootLayout(rootLayout: BorderPane): Unit = {
    this.rootLayout = rootLayout
  }

  // =============================================
  // FILE MENU ACTIONS
  // =============================================

  @FXML
  private def handleNew(): Unit = {
    Try {
      val result = showConfirmationAlert("New Project", "Create a new project? This will clear all current data.")
      if (result) {
        if (manager != null) {
          showAlert("New Project", "New project created successfully.", Alert.AlertType.Information)
          if (mainController != null) {
            mainController.refreshCurrentView()
          }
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
          new FileChooser.ExtensionFilter("JSON Files", Seq("*.json")),
          new FileChooser.ExtensionFilter("CSV Files", Seq("*.csv")),
          new FileChooser.ExtensionFilter("XML Files", Seq("*.xml")),
          new FileChooser.ExtensionFilter("All Files", Seq("*.*"))
        )
      }

      val selectedFile = fileChooser.showOpenDialog(primaryStage)
      if (selectedFile != null) {
        println(s"Selected file: ${selectedFile.getAbsolutePath}")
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
          new FileChooser.ExtensionFilter("JSON Files", Seq("*.json")),
          new FileChooser.ExtensionFilter("CSV Files", Seq("*.csv")),
          new FileChooser.ExtensionFilter("XML Files", Seq("*.xml")),
          new FileChooser.ExtensionFilter("All Files", Seq("*.*"))
        )
      }

      val selectedFile = fileChooser.showSaveDialog(primaryStage)
      if (selectedFile != null) {
        println(s"Save to file: ${selectedFile.getAbsolutePath}")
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

  // =============================================
  // EDIT MENU ACTIONS
  // =============================================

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
        mainController.refreshCurrentView()
        showAlert("Refresh", "Data refreshed successfully.", Alert.AlertType.Information)
      } else {
        showAlert("Refresh", "Cannot refresh - main controller not available.", Alert.AlertType.Warning)
      }
    }.recover {
      case e => println(s"Error in handleRefresh: ${e.getMessage}")
    }
  }

  // =============================================
  // VIEW MENU ACTIONS
  // =============================================

  @FXML
  private def handleViewDashboard(): Unit = {
    Try {
      if (mainController != null) {
        mainController.handleDashboard()
        println("Navigated to Dashboard via menu")
      } else {
        showAlert("Navigation Error", "Cannot navigate - main controller not available.", Alert.AlertType.Warning)
      }
    }.recover {
      case e => println(s"Error navigating to Dashboard: ${e.getMessage}")
    }
  }

  @FXML
  private def handleViewFoodManagement(): Unit = {
    Try {
      if (mainController != null) {
        mainController.handleFoodManagement()
        println("Navigated to Food Management via menu")
      } else {
        showAlert("Navigation Error", "Cannot navigate - main controller not available.", Alert.AlertType.Warning)
      }
    }.recover {
      case e => println(s"Error navigating to Food Management: ${e.getMessage}")
    }
  }

  @FXML
  private def handleViewDistribution(): Unit = {
    Try {
      if (mainController != null) {
        mainController.handleDistribution()
        println("Navigated to Distribution via menu")
      } else {
        showAlert("Navigation Error", "Cannot navigate - main controller not available.", Alert.AlertType.Warning)
      }
    }.recover {
      case e => println(s"Error navigating to Distribution: ${e.getMessage}")
    }
  }

  @FXML
  private def handleViewReports(): Unit = {
    Try {
      if (mainController != null) {
        mainController.handleReports()
        println("Navigated to Reports via menu")
      } else {
        showAlert("Navigation Error", "Cannot navigate - main controller not available.", Alert.AlertType.Warning)
      }
    }.recover {
      case e => println(s"Error navigating to Reports: ${e.getMessage}")
    }
  }

  @FXML
  private def handleToggleSidebar(): Unit = {
    Try {
      showAlert("Toggle Sidebar", "Sidebar toggle functionality will be implemented.", Alert.AlertType.Information)
    }.recover {
      case e => println(s"Error toggling sidebar: ${e.getMessage}")
    }
  }

  // =============================================
  // UTILITY METHODS
  // =============================================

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