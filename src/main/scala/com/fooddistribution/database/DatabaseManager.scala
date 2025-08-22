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
    Try {
      val sql = "INSERT INTO families (family_id, family_name, members, phone, address) VALUES (?, ?, ?, ?, ?)"
      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, familyId)
      preparedStatement.setString(2, familyName)
      preparedStatement.setInt(3, members.toInt)
      preparedStatement.setString(4, phone)
      preparedStatement.setString(5, address)

      val result = preparedStatement.executeUpdate() > 0
      preparedStatement.close()

      if (result) println(s"Family $familyId inserted successfully")
      result
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error inserting family: ${e.getMessage}")
        false
    }
  }

  def getAllFamilies(): List[FamilyData] = {
    Try {
      val sql = "SELECT * FROM families ORDER BY family_name"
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
      families.toList
    } match {
      case Success(families) => families
      case Failure(e) =>
        println(s"Error getting families: ${e.getMessage}")
        List.empty
    }
  }

  def updateFamilyLastDistribution(familyId: String, date: String): Boolean = {
    Try {
      val sql = "UPDATE families SET last_distribution = ? WHERE family_id = ?"
      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, date)
      preparedStatement.setString(2, familyId)

      val result = preparedStatement.executeUpdate() > 0
      preparedStatement.close()
      result
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error updating family last distribution: ${e.getMessage}")
        false
    }
  }

  // =============================================
  // FOOD ITEMS OPERATIONS
  // =============================================

  def insertFoodItem(name: String, foodType: String, quantity: String, unit: String, calories: String, location: String): Boolean = {
    Try {
      val sql = "INSERT INTO food_items (name, food_type, quantity, unit, calories, location) VALUES (?, ?, ?, ?, ?, ?)"
      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, name)
      preparedStatement.setString(2, foodType)
      preparedStatement.setString(3, quantity)
      preparedStatement.setString(4, unit)
      preparedStatement.setString(5, calories)
      preparedStatement.setString(6, location)

      val result = preparedStatement.executeUpdate() > 0
      preparedStatement.close()

      if (result) println(s"Food item $name inserted successfully")
      result
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error inserting food item: ${e.getMessage}")
        false
    }
  }

  def getAllFoodItems(): List[FoodItemData] = {
    Try {
      val sql = "SELECT * FROM food_items ORDER BY name"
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
      foodItems.toList
    } match {
      case Success(items) => items
      case Failure(e) =>
        println(s"Error getting food items: ${e.getMessage}")
        List.empty
    }
  }

  // =============================================
  // DISTRIBUTION HISTORY OPERATIONS
  // =============================================

  def insertDistributionHistory(date: String, time: String, foodItem: String, quantity: String,
                                familyId: String, familyName: String, location: String): Boolean = {
    Try {
      val sql = "INSERT INTO distribution_history (distribution_date, distribution_time, food_item, quantity, family_id, family_name, location) VALUES (?, ?, ?, ?, ?, ?, ?)"
      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, date)
      preparedStatement.setString(2, time)
      preparedStatement.setString(3, foodItem)
      preparedStatement.setString(4, quantity)
      preparedStatement.setString(5, familyId)
      preparedStatement.setString(6, familyName)
      preparedStatement.setString(7, location)

      val result = preparedStatement.executeUpdate() > 0
      preparedStatement.close()

      if (result) println(s"Distribution history recorded: $foodItem to $familyName")
      result
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error inserting distribution history: ${e.getMessage}")
        false
    }
  }

  def getAllDistributionHistory(): List[DistributionHistoryData] = {
    Try {
      val sql = "SELECT * FROM distribution_history ORDER BY distribution_date DESC, distribution_time DESC"
      val statement = connection.createStatement()
      val resultSet = statement.executeQuery(sql)

      val history = ListBuffer[DistributionHistoryData]()
      while (resultSet.next()) {
        history += DistributionHistoryData(
          resultSet.getString("distribution_date"),
          resultSet.getString("distribution_time"),
          resultSet.getString("food_item"),
          resultSet.getString("quantity"),
          resultSet.getString("family_id"),
          resultSet.getString("family_name"),
          resultSet.getString("location"),
          resultSet.getString("status")
        )
      }

      resultSet.close()
      statement.close()
      history.toList
    } match {
      case Success(history) => history
      case Failure(e) =>
        println(s"Error getting distribution history: ${e.getMessage}")
        List.empty
    }
  }

  // =============================================
  // UTILITY METHODS
  // =============================================

  def familyExists(familyId: String): Boolean = {
    Try {
      val sql = "SELECT COUNT(*) FROM families WHERE family_id = ?"
      val preparedStatement = connection.prepareStatement(sql)
      preparedStatement.setString(1, familyId)
      val resultSet = preparedStatement.executeQuery()

      val exists = resultSet.next() && resultSet.getInt(1) > 0
      resultSet.close()
      preparedStatement.close()
      exists
    } match {
      case Success(result) => result
      case Failure(e) =>
        println(s"Error checking if family exists: ${e.getMessage}")
        false
    }
  }
}

// Data case classes
case class FamilyData(familyId: String, familyName: String, members: String, phone: String, address: String, status: String, lastDistribution: String)
case class FoodItemData(id: Int, name: String, foodType: String, quantity: String, unit: String, calories: String, status: String)
case class DistributionHistoryData(date: String, time: String, foodItem: String, quantity: String, familyId: String, familyName: String, location: String, status: String)