package com.fooddistribution.model

import com.fooddistribution.database.{DatabaseManager, FamilyData, FoodItemData, DistributionHistoryData}
import scala.collection.mutable.ListBuffer
import scala.util.{Try, Success, Failure}

/**
 * Enhanced Food Distribution Manager with Database Integration
 */
class FoodDistributionManager {

  private val databaseManager = new DatabaseManager()
  private var isConnected = false

  // Initialize database connection
  def initialize(): Boolean = {
    isConnected = databaseManager.connect()
    if (isConnected) {
      println("FoodDistributionManager initialized with database connection")
    } else {
      println("Warning: FoodDistributionManager running without database connection")
    }
    isConnected
  }

  // Cleanup database connection
  def cleanup(): Unit = {
    databaseManager.disconnect()
    isConnected = false
    println("FoodDistributionManager cleanup completed")
  }

  // =============================================
  // FAMILY MANAGEMENT
  // =============================================

  def registerFamily(familyId: String, familyName: String, members: String, phone: String, address: String): Boolean = {
    Try {
      if (isConnected) {
        // Check if family already exists
        if (databaseManager.familyExists(familyId)) {
          println(s"Family with ID $familyId already exists")
          false
        } else {
          databaseManager.insertFamily(familyId, familyName, members, phone, address)
        }
      } else {
        println(s"Database not connected - cannot register family $familyId")
        false
      }
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error registering family: ${e.getMessage}")
        false
    }
  }

  def getAllFamilies(): List[FamilyData] = {
    if (isConnected) {
      databaseManager.getAllFamilies()
    } else {
      println("Database not connected - returning empty family list")
      List.empty
    }
  }

  def findFamilyById(familyId: String): Option[FamilyData] = {
    getAllFamilies().find(_.familyId == familyId)
  }

  def updateFamilyLastDistribution(familyId: String, date: String): Boolean = {
    if (isConnected) {
      databaseManager.updateFamilyLastDistribution(familyId, date)
    } else {
      println("Database not connected - cannot update family distribution date")
      false
    }
  }

  // =============================================
  // FOOD ITEM MANAGEMENT
  // =============================================

  def addFoodItem(name: String, foodType: String, quantity: String, unit: String, calories: String, location: String = "Main Warehouse"): Boolean = {
    Try {
      if (isConnected) {
        databaseManager.insertFoodItem(name, foodType, quantity, unit, calories, location)
      } else {
        println(s"Database not connected - cannot add food item $name")
        false
      }
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error adding food item: ${e.getMessage}")
        false
    }
  }

  def getAllFoodItems(): List[FoodItemData] = {
    if (isConnected) {
      databaseManager.getAllFoodItems()
    } else {
      println("Database not connected - returning empty food items list")
      List.empty
    }
  }

  // =============================================
  // DISTRIBUTION MANAGEMENT
  // =============================================

  def recordDistribution(date: String, time: String, foodItem: String, quantity: String,
                         familyId: String, familyName: String, location: String = "Distribution Center"): Boolean = {
    println(s"=== RECORDING DISTRIBUTION IN MANAGER ===")
    println(s"Date: $date, Time: $time")
    println(s"Food Item: $foodItem, Quantity: $quantity")
    println(s"Family: $familyName ($familyId)")
    println(s"Location: $location")
    println(s"Database connected: $isConnected")

    Try {
      if (isConnected) {
        println("Database is connected, attempting to record distribution...")

        // Record the distribution
        val distributionRecorded = databaseManager.insertDistributionHistory(date, time, foodItem, quantity, familyId, familyName, location)
        println(s"Distribution record result: $distributionRecorded")

        if (distributionRecorded) {
          println("Distribution recorded successfully, updating family last distribution...")
          // Update family's last distribution date
          val updateResult = databaseManager.updateFamilyLastDistribution(familyId, date)
          println(s"Family last distribution update result: $updateResult")

          // Verify the record was actually inserted
          println("Verifying distribution was recorded...")
          val allHistory = databaseManager.getAllDistributionHistory()
          println(s"Total distribution records after insert: ${allHistory.size}")

          // Look for the specific record we just added
          val ourRecord = allHistory.find(h => h.familyId == familyId && h.date == date && h.foodItem == foodItem)
          if (ourRecord.isDefined) {
            println(s"SUCCESS: Found our new distribution record in database!")
          } else {
            println(s"WARNING: Could not find our new distribution record in database")
          }

          distributionRecorded
        } else {
          println("Failed to record distribution in database")
          false
        }
      } else {
        println("Database not connected - cannot record distribution")
        false
      }
    } match {
      case Success(result) =>
        println(s"recordDistribution completed with result: $result")
        result
      case Failure(e) =>
        println(s"Error in recordDistribution: ${e.getMessage}")
        e.printStackTrace()
        false
    }
  }

  def getAllDistributionHistory(): List[DistributionHistoryData] = {
    println("=== GETTING ALL DISTRIBUTION HISTORY FROM MANAGER ===")
    if (isConnected) {
      println("Database is connected, fetching distribution history...")
      val history = databaseManager.getAllDistributionHistory()
      println(s"Retrieved ${history.size} distribution records from database")
      history.foreach { record =>
        println(s"  - ${record.date} ${record.time}: ${record.foodItem} to ${record.familyName} (${record.familyId})")
      }
      history
    } else {
      println("Database not connected - returning empty distribution history")
      List.empty
    }
  }

  def getDistributionHistoryByFamily(familyId: String): List[DistributionHistoryData] = {
    getAllDistributionHistory().filter(_.familyId == familyId)
  }

  def getDistributionHistoryByDateRange(fromDate: String, toDate: String): List[DistributionHistoryData] = {
    getAllDistributionHistory().filter { history =>
      history.date >= fromDate && history.date <= toDate
    }
  }

  // =============================================
  // STATISTICS AND REPORTS
  // =============================================

  def getTotalFamiliesCount(): Int = {
    getAllFamilies().size
  }

  def getTotalFoodItemsCount(): Int = {
    getAllFoodItems().map(_.quantity.toIntOption.getOrElse(0)).sum
  }

  def getTotalDistributionsCount(): Int = {
    getAllDistributionHistory().size
  }

  def getFamiliesServedCount(): Int = {
    getAllDistributionHistory().map(_.familyId).distinct.size
  }

  def getTotalCaloriesDistributed(): Int = {
    // This would need to be calculated based on food items and their calories
    // For now, return a placeholder value
    getAllDistributionHistory().size * 100 // Rough estimate
  }

  // =============================================
  // UTILITY METHODS
  // =============================================

  def isConnectedToDatabase(): Boolean = isConnected

  def getDatabaseStatus(): String = {
    if (isConnected) "Connected" else "Disconnected"
  }

  def refreshData(): Unit = {
    if (isConnected) {
      println("Data refreshed from database")
    } else {
      println("Cannot refresh data - database not connected")
    }
  }

  // =============================================
  // SAMPLE DATA INITIALIZATION (for testing)
  // =============================================

  def initializeSampleData(): Unit = {
    if (isConnected) {
      println("Initializing sample data...")

      // Add sample families if none exist
      val existingFamilies = getAllFamilies()
      if (existingFamilies.isEmpty) {
        registerFamily("FAM001", "Johnson", "4", "555-0101", "123 Main St, Downtown")
        registerFamily("FAM002", "Martinez", "3", "555-0102", "456 Oak Ave, North Side")
        registerFamily("FAM003", "Chen", "5", "555-0103", "789 Pine Rd, East District")
        registerFamily("FAM004", "Williams", "2", "555-0104", "321 Elm St, South Area")
        registerFamily("FAM005", "Brown", "6", "555-0105", "654 Maple Dr, West Side")
        println("Sample families added to database")
      }

      // Add sample food items if none exist
      val existingFoodItems = getAllFoodItems()
      if (existingFoodItems.isEmpty) {
        addFoodItem("Rice", "Staple", "100", "kg", "365", "Main Warehouse")
        addFoodItem("Canned Beans", "Protein", "50", "cans", "347", "Main Warehouse")
        addFoodItem("Bread", "Carbs", "30", "loaves", "247", "Main Warehouse")
        addFoodItem("Fresh Vegetables", "Produce", "25", "kg", "25", "Main Warehouse")
        addFoodItem("Pasta", "Staple", "40", "kg", "371", "Main Warehouse")
        addFoodItem("Milk", "Dairy", "20", "liters", "42", "Main Warehouse")
        println("Sample food items added to database")
      }

      println("Sample data initialization completed")
    } else {
      println("Cannot initialize sample data - database not connected")
    }
  }
}