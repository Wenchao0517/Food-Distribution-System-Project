package com.fooddistribution.database

import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet, SQLException}
import scala.util.{Try, Success, Failure}
import scala.collection.mutable.ListBuffer

/**
 * Database Manager for Food Distribution System using SQLite
 */
class DatabaseManager {

  private val databaseUrl = "jdbc:sqlite:food_distribution.db"
  private var connection: Connection = _

  def connect(): Boolean = {
    Try {
      Class.forName("org.sqlite.JDBC")
      connection = DriverManager.getConnection(databaseUrl)
      println("Connected to SQLite database successfully")
      createTables()
      true
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error connecting to database: ${e.getMessage}")
        false
    }
  }

  // Connection maintenance
  private def ensureConnection(): Boolean = {
    try {
      if (connection == null || connection.isClosed) {
        println("Database connection lost, reconnecting...")
        connect()
      } else {
        true
      }
    } catch {
      case _: SQLException =>
        println("Database connection invalid, reconnecting...")
        connect()
    }
  }

  def disconnect(): Unit = {
    Try {
      if (connection != null && !connection.isClosed) {
        connection.close()
        println("Database connection closed")
      }
    }.recover {
      case e => println(s"Error closing database connection: ${e.getMessage}")
    }
  }

  private def createTables(): Unit = {
    Try {
      val statement = connection.createStatement()

      // Create Families table
      val createFamiliesTable =
        """
        CREATE TABLE IF NOT EXISTS families (
          family_id TEXT PRIMARY KEY,
          family_name TEXT NOT NULL,
          members INTEGER NOT NULL,
          phone TEXT,
          address TEXT,
          status TEXT DEFAULT 'Active',
          last_distribution TEXT DEFAULT 'Never',
          registration_date TEXT DEFAULT CURRENT_TIMESTAMP
        )
        """

      // Create Food Items table
      val createFoodItemsTable =
        """
        CREATE TABLE IF NOT EXISTS food_items (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          name TEXT NOT NULL,
          food_type TEXT NOT NULL,
          quantity TEXT NOT NULL,
          unit TEXT NOT NULL,
          calories TEXT,
          status TEXT DEFAULT 'Good',
          expiry_date TEXT,
          location TEXT,
          created_date TEXT DEFAULT CURRENT_TIMESTAMP
        )
        """

      // Create Distribution History table
      val createDistributionHistoryTable =
        """
        CREATE TABLE IF NOT EXISTS distribution_history (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          distribution_date TEXT NOT NULL,
          distribution_time TEXT NOT NULL,
          food_item TEXT NOT NULL,
          quantity TEXT NOT NULL,
          family_id TEXT NOT NULL,
          family_name TEXT NOT NULL,
          location TEXT NOT NULL,
          status TEXT DEFAULT 'Completed',
          created_date TEXT DEFAULT CURRENT_TIMESTAMP,
          FOREIGN KEY (family_id) REFERENCES families (family_id)
        )
        """

      statement.execute(createFamiliesTable)
      statement.execute(createFoodItemsTable)
      statement.execute(createDistributionHistoryTable)

      statement.close()
      println("Database tables created successfully")

    }.recover {
      case e => println(s"Error creating tables: ${e.getMessage}")
    }
  }

  // =============================================
  // FAMILY OPERATIONS
  // =============================================

  def insertFamily(familyId: String, familyName: String, members: String, phone: String, address: String): Boolean = {
    println(s"=== INSERTING FAMILY ===")
    println(s"Family ID: $familyId, Name: $familyName, Members: $members")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for insertFamily")
        return false
      }

      val sql = "INSERT INTO families (family_id, family_name, members, phone, address) VALUES (?, ?, ?, ?, ?)"
      println(s"SQL: $sql")

      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, familyId)
      preparedStatement.setString(2, familyName)
      preparedStatement.setInt(3, members.toInt)
      preparedStatement.setString(4, phone)
      preparedStatement.setString(5, address)

      val rowsAffected = preparedStatement.executeUpdate()
      println(s"Family insert rows affected: $rowsAffected")

      preparedStatement.close()

      val result = rowsAffected > 0
      if (result) println(s"Family $familyId inserted successfully")
      result
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error inserting family: ${e.getMessage}")
        e.printStackTrace()
        false
    }
  }

  def getAllFamilies(): List[FamilyData] = {
    println("=== GETTING ALL FAMILIES ===")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for getAllFamilies")
        return List.empty
      }

      val sql = "SELECT * FROM families ORDER BY family_name"
      println(s"SQL: $sql")

      val statement = connection.createStatement()
      val resultSet = statement.executeQuery(sql)

      val families = ListBuffer[FamilyData]()
      while (resultSet.next()) {
        families += FamilyData(
          resultSet.getString("family_id"),
          resultSet.getString("family_name"),
          resultSet.getString("members"),
          resultSet.getString("phone"),
          resultSet.getString("address"),
          resultSet.getString("status"),
          resultSet.getString("last_distribution")
        )
      }

      resultSet.close()
      statement.close()

      println(s"Retrieved ${families.size} families from database")
      families.toList
    } match {
      case Success(families) => families
      case Failure(e) =>
        println(s"Error getting families: ${e.getMessage}")
        e.printStackTrace()
        List.empty
    }
  }

  def updateFamilyLastDistribution(familyId: String, date: String): Boolean = {
    println(s"=== UPDATING FAMILY LAST DISTRIBUTION ===")
    println(s"Family ID: $familyId, Date: $date")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for updateFamilyLastDistribution")
        return false
      }

      val sql = "UPDATE families SET last_distribution = ? WHERE family_id = ?"
      println(s"SQL: $sql")

      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, date)
      preparedStatement.setString(2, familyId)

      val rowsAffected = preparedStatement.executeUpdate()
      println(s"Family update rows affected: $rowsAffected")

      preparedStatement.close()

      val result = rowsAffected > 0
      if (result) {
        println(s"Family $familyId last distribution updated to $date")
      } else {
        println(s"No family found with ID $familyId to update")
      }
      result
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error updating family last distribution: ${e.getMessage}")
        e.printStackTrace()
        false
    }
  }

  // =============================================
  // FOOD ITEMS OPERATIONS
  // =============================================

  def insertFoodItem(name: String, foodType: String, quantity: String, unit: String, calories: String, location: String): Boolean = {
    println(s"=== INSERTING FOOD ITEM ===")
    println(s"Name: $name, Type: $foodType, Quantity: $quantity, Unit: $unit")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for insertFoodItem")
        return false
      }

      val sql = "INSERT INTO food_items (name, food_type, quantity, unit, calories, location) VALUES (?, ?, ?, ?, ?, ?)"
      println(s"SQL: $sql")

      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, name)
      preparedStatement.setString(2, foodType)
      preparedStatement.setString(3, quantity)
      preparedStatement.setString(4, unit)
      preparedStatement.setString(5, calories)
      preparedStatement.setString(6, location)

      val rowsAffected = preparedStatement.executeUpdate()
      println(s"Food item insert rows affected: $rowsAffected")

      preparedStatement.close()

      val result = rowsAffected > 0
      if (result) println(s"Food item $name inserted successfully")
      result
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error inserting food item: ${e.getMessage}")
        e.printStackTrace()
        false
    }
  }

  def getAllFoodItems(): List[FoodItemData] = {
    println("=== GETTING ALL FOOD ITEMS ===")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for getAllFoodItems")
        return List.empty
      }

      val sql = "SELECT * FROM food_items ORDER BY name"
      println(s"SQL: $sql")

      val statement = connection.createStatement()
      val resultSet = statement.executeQuery(sql)

      val foodItems = ListBuffer[FoodItemData]()
      while (resultSet.next()) {
        foodItems += FoodItemData(
          resultSet.getInt("id"),
          resultSet.getString("name"),
          resultSet.getString("food_type"),
          resultSet.getString("quantity"),
          resultSet.getString("unit"),
          resultSet.getString("calories"),
          resultSet.getString("status")
        )
      }

      resultSet.close()
      statement.close()

      println(s"Retrieved ${foodItems.size} food items from database")
      foodItems.toList
    } match {
      case Success(items) => items
      case Failure(e) =>
        println(s"Error getting food items: ${e.getMessage}")
        e.printStackTrace()
        List.empty
    }
  }

  // =============================================
  // DISTRIBUTION HISTORY OPERATIONS
  // =============================================

  def insertDistributionHistory(date: String, time: String, foodItem: String, quantity: String,
                                familyId: String, familyName: String, location: String): Boolean = {
    println(s"=== DATABASE INSERT DISTRIBUTION HISTORY ===")
    println(s"Date: $date, Time: $time")
    println(s"Food Item: $foodItem, Quantity: $quantity")
    println(s"Family: $familyName ($familyId)")
    println(s"Location: $location")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for insertDistributionHistory")
        return false
      }

      println("Database connection established, preparing SQL statement...")

      val sql = "INSERT INTO distribution_history (distribution_date, distribution_time, food_item, quantity, family_id, family_name, location) VALUES (?, ?, ?, ?, ?, ?, ?)"
      println(s"SQL: $sql")

      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, date)
      preparedStatement.setString(2, time)
      preparedStatement.setString(3, foodItem)
      preparedStatement.setString(4, quantity)
      preparedStatement.setString(5, familyId)
      preparedStatement.setString(6, familyName)
      preparedStatement.setString(7, location)

      println("Executing SQL statement...")
      val rowsAffected = preparedStatement.executeUpdate()
      println(s"Distribution insert rows affected: $rowsAffected")

      preparedStatement.close()

      val result = rowsAffected > 0
      if (result) {
        println(s"Distribution history recorded successfully: $foodItem to $familyName")

        // Immediate verification
        println("Immediately verifying insert...")
        val verifySQL = "SELECT COUNT(*) FROM distribution_history WHERE family_id = ? AND distribution_date = ? AND food_item = ?"
        val verifyStmt = connection.prepareStatement(verifySQL)
        verifyStmt.setString(1, familyId)
        verifyStmt.setString(2, date)
        verifyStmt.setString(3, foodItem)
        val verifyResult = verifyStmt.executeQuery()
        if (verifyResult.next()) {
          val count = verifyResult.getInt(1)
          println(s"VERIFICATION: Found $count matching records in database")
          if (count > 0) {
            println("✅ SUCCESS: Distribution was successfully inserted into database")
          } else {
            println("❌ ERROR: Distribution was NOT found in database after insert")
          }
        }
        verifyResult.close()
        verifyStmt.close()

        // Show total count in distribution_history table
        val countSQL = "SELECT COUNT(*) FROM distribution_history"
        val countStmt = connection.createStatement()
        val countResult = countStmt.executeQuery(countSQL)
        if (countResult.next()) {
          val totalCount = countResult.getInt(1)
          println(s"TOTAL DISTRIBUTION RECORDS IN DATABASE: $totalCount")
        }
        countResult.close()
        countStmt.close()

      } else {
        println("❌ ERROR: No rows were inserted - database operation failed")
      }

      result
    } match {
      case Success(result) =>
        println(s"insertDistributionHistory completed with result: $result")
        result
      case Failure(e) =>
        println(s"❌ EXCEPTION in insertDistributionHistory: ${e.getMessage}")
        e.printStackTrace()
        false
    }
  }

  def getAllDistributionHistory(): List[DistributionHistoryData] = {
    println("=== DATABASE GET ALL DISTRIBUTION HISTORY ===")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for getAllDistributionHistory")
        return List.empty
      }

      val sql = "SELECT * FROM distribution_history ORDER BY distribution_date DESC, distribution_time DESC"
      println(s"SQL: $sql")

      val statement = connection.createStatement()
      val resultSet = statement.executeQuery(sql)

      val history = ListBuffer[DistributionHistoryData]()
      var recordCount = 0

      while (resultSet.next()) {
        recordCount += 1
        val record = DistributionHistoryData(
          resultSet.getString("distribution_date"),
          resultSet.getString("distribution_time"),
          resultSet.getString("food_item"),
          resultSet.getString("quantity"),
          resultSet.getString("family_id"),
          resultSet.getString("family_name"),
          resultSet.getString("location"),
          resultSet.getString("status")
        )
        history += record
        println(s"  Record $recordCount: ${record.date} ${record.time} - ${record.foodItem} to ${record.familyName} (${record.familyId})")
      }

      resultSet.close()
      statement.close()

      println(s"✅ Retrieved ${history.size} distribution history records from database")
      history.toList
    } match {
      case Success(history) => history
      case Failure(e) =>
        println(s"❌ Error getting distribution history: ${e.getMessage}")
        e.printStackTrace()
        List.empty
    }
  }

  // =============================================
  // UTILITY METHODS
  // =============================================

  def familyExists(familyId: String): Boolean = {
    println(s"=== CHECKING IF FAMILY EXISTS: $familyId ===")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for familyExists")
        return false
      }

      val sql = "SELECT COUNT(*) FROM families WHERE family_id = ?"
      println(s"SQL: $sql")

      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, familyId)
      val resultSet = preparedStatement.executeQuery()

      val exists = resultSet.next() && resultSet.getInt(1) > 0
      resultSet.close()
      preparedStatement.close()

      println(s"Family $familyId exists: $exists")
      exists
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error checking if family exists: ${e.getMessage}")
        e.printStackTrace()
        false
    }
  }

  // =============================================
  // DEBUG UTILITY METHODS
  // =============================================

  def debugShowAllTables(): Unit = {
    println("=== DEBUG: SHOWING ALL TABLE CONTENTS ===")

    Try {
      if (!ensureConnection()) {
        println("Could not establish database connection for debug")
        return
      }

      // Show families
      val familiesSQL = "SELECT * FROM families"
      val familiesStmt = connection.createStatement()
      val familiesResult = familiesStmt.executeQuery(familiesSQL)
      println("\n--- FAMILIES TABLE ---")
      while (familiesResult.next()) {
        println(s"Family: ${familiesResult.getString("family_id")} - ${familiesResult.getString("family_name")} (${familiesResult.getString("members")} members)")
      }
      familiesResult.close()
      familiesStmt.close()

      // Show food items
      val foodSQL = "SELECT * FROM food_items"
      val foodStmt = connection.createStatement()
      val foodResult = foodStmt.executeQuery(foodSQL)
      println("\n--- FOOD ITEMS TABLE ---")
      while (foodResult.next()) {
        println(s"Food: ${foodResult.getString("name")} - ${foodResult.getString("food_type")} (${foodResult.getString("quantity")} ${foodResult.getString("unit")})")
      }
      foodResult.close()
      foodStmt.close()

      // Show distribution history
      val historySQL = "SELECT * FROM distribution_history ORDER BY distribution_date DESC"
      val historyStmt = connection.createStatement()
      val historyResult = historyStmt.executeQuery(historySQL)
      println("\n--- DISTRIBUTION HISTORY TABLE ---")
      while (historyResult.next()) {
        println(s"Distribution: ${historyResult.getString("distribution_date")} ${historyResult.getString("distribution_time")} - ${historyResult.getString("food_item")} to ${historyResult.getString("family_name")} (${historyResult.getString("family_id")})")
      }
      historyResult.close()
      historyStmt.close()

      println("=== END DEBUG TABLE CONTENTS ===\n")
    }.recover {
      case e => println(s"Error in debug method: ${e.getMessage}")
    }
  }
}

// Data case classes
case class FamilyData(familyId: String, familyName: String, members: String, phone: String, address: String, status: String, lastDistribution: String)
case class FoodItemData(id: Int, name: String, foodType: String, quantity: String, unit: String, calories: String, status: String)
case class DistributionHistoryData(date: String, time: String, foodItem: String, quantity: String, familyId: String, familyName: String, location: String, status: String)