package com.fooddistribution.database

import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet, SQLException}
import java.time.LocalDate
import java.sql.Date
import scala.util.{Try, Success, Failure, Using}
import com.fooddistribution.model._

case class FoodRow(
                    id: String,
                    name: String,
                    quantity: Int,
                    unit: String,
                    calories: Double,
                    protein: Double,
                    carbs: Double,
                    fat: Double,
                    foodType: String,  // "Perishable" or "NonPerishable"
                    expiryDate: Option[Date] = None,
                    shelfLife: Option[String] = None,
                    storageRequirements: String
                  )

class SimpleDatabase {
  private val url = "jdbc:sqlite:food_distribution.db"

  // Initialize database
  def initialize(): Boolean = {
    try {
      Class.forName("org.sqlite.JDBC")
      Using(DriverManager.getConnection(url)) { conn =>
        val createTableSQL = """
          CREATE TABLE IF NOT EXISTS foods (
            id TEXT PRIMARY KEY,
            name TEXT NOT NULL,
            quantity INTEGER NOT NULL,
            unit TEXT NOT NULL,
            calories REAL NOT NULL,
            protein REAL NOT NULL,
            carbs REAL NOT NULL,
            fat REAL NOT NULL,
            food_type TEXT NOT NULL,
            expiry_date DATE,
            shelf_life TEXT,
            storage_requirements TEXT NOT NULL
          )
        """
        val stmt = conn.createStatement()
        stmt.execute(createTableSQL)
        stmt.close()
        println("Database initialized successfully")
      }.isSuccess
    } catch {
      case e: Exception =>
        println(s"Database initialization failed: ${e.getMessage}")
        e.printStackTrace()
        false
    }
  }

  // Insert food
  def insertFood(food: FoodRow): Boolean = {
    val sql = """
      INSERT INTO foods (id, name, quantity, unit, calories, protein, carbs, fat, 
                        food_type, expiry_date, shelf_life, storage_requirements)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """

    try {
      Using(DriverManager.getConnection(url)) { conn =>
        Using(conn.prepareStatement(sql)) { pstmt =>
          pstmt.setString(1, food.id)
          pstmt.setString(2, food.name)
          pstmt.setInt(3, food.quantity)
          pstmt.setString(4, food.unit)
          pstmt.setDouble(5, food.calories)
          pstmt.setDouble(6, food.protein)
          pstmt.setDouble(7, food.carbs)
          pstmt.setDouble(8, food.fat)
          pstmt.setString(9, food.foodType)

          food.expiryDate match {
            case Some(date) => pstmt.setDate(10, date)
            case None => pstmt.setNull(10, java.sql.Types.DATE)
          }

          food.shelfLife match {
            case Some(shelf) => pstmt.setString(11, shelf)
            case None => pstmt.setNull(11, java.sql.Types.VARCHAR)
          }

          pstmt.setString(12, food.storageRequirements)

          pstmt.executeUpdate() > 0
        }
      }.flatten.getOrElse(false)
    } catch {
      case e: SQLException =>
        println(s"Error inserting food: ${e.getMessage}")
        false
    }
  }

  // Get all foods
  def getAllFoods(): List[FoodRow] = {
    val sql = "SELECT * FROM foods"

    try {
      Using(DriverManager.getConnection(url)) { conn =>
        Using(conn.createStatement()) { stmt =>
          Using(stmt.executeQuery(sql)) { rs =>
            val foods = scala.collection.mutable.ListBuffer[FoodRow]()
            while (rs.next()) {
              foods += rowFromResultSet(rs)
            }
            foods.toList
          }
        }.flatten
      }.flatten.getOrElse(List.empty)
    } catch {
      case e: SQLException =>
        println(s"Error getting all foods: ${e.getMessage}")
        List.empty
    }
  }

  // Delete food
  def deleteFood(id: String): Boolean = {
    val sql = "DELETE FROM foods WHERE id = ?"

    try {
      Using(DriverManager.getConnection(url)) { conn =>
        Using(conn.prepareStatement(sql)) { pstmt =>
          pstmt.setString(1, id)
          pstmt.executeUpdate() > 0
        }
      }.flatten.getOrElse(false)
    } catch {
      case e: SQLException =>
        println(s"Error deleting food: ${e.getMessage}")
        false
    }
  }

  // Update food
  def updateFood(food: FoodRow): Boolean = {
    val sql = """
      UPDATE foods SET name = ?, quantity = ?, unit = ?, calories = ?, protein = ?, 
                      carbs = ?, fat = ?, food_type = ?, expiry_date = ?, shelf_life = ?, 
                      storage_requirements = ?
      WHERE id = ?
    """

    try {
      Using(DriverManager.getConnection(url)) { conn =>
        Using(conn.prepareStatement(sql)) { pstmt =>
          pstmt.setString(1, food.name)
          pstmt.setInt(2, food.quantity)
          pstmt.setString(3, food.unit)
          pstmt.setDouble(4, food.calories)
          pstmt.setDouble(5, food.protein)
          pstmt.setDouble(6, food.carbs)
          pstmt.setDouble(7, food.fat)
          pstmt.setString(8, food.foodType)

          food.expiryDate match {
            case Some(date) => pstmt.setDate(9, date)
            case None => pstmt.setNull(9, java.sql.Types.DATE)
          }

          food.shelfLife match {
            case Some(shelf) => pstmt.setString(10, shelf)
            case None => pstmt.setNull(10, java.sql.Types.VARCHAR)
          }

          pstmt.setString(11, food.storageRequirements)
          pstmt.setString(12, food.id)

          pstmt.executeUpdate() > 0
        }
      }.flatten.getOrElse(false)
    } catch {
      case e: SQLException =>
        println(s"Error updating food: ${e.getMessage}")
        false
    }
  }

  // Search foods by name
  def searchFoodsByName(searchTerm: String): List[FoodRow] = {
    val sql = "SELECT * FROM foods WHERE LOWER(name) LIKE ?"

    try {
      Using(DriverManager.getConnection(url)) { conn =>
        Using(conn.prepareStatement(sql)) { pstmt =>
          pstmt.setString(1, s"%${searchTerm.toLowerCase}%")
          Using(pstmt.executeQuery()) { rs =>
            val foods = scala.collection.mutable.ListBuffer[FoodRow]()
            while (rs.next()) {
              foods += rowFromResultSet(rs)
            }
            foods.toList
          }
        }.flatten
      }.flatten.getOrElse(List.empty)
    } catch {
      case e: SQLException =>
        println(s"Error searching foods: ${e.getMessage}")
        List.empty
    }
  }

  private def rowFromResultSet(rs: ResultSet): FoodRow = {
    val expiryDate = Option(rs.getDate("expiry_date"))
    val shelfLife = Option(rs.getString("shelf_life")).filter(_ != null)

    FoodRow(
      id = rs.getString("id"),
      name = rs.getString("name"),
      quantity = rs.getInt("quantity"),
      unit = rs.getString("unit"),
      calories = rs.getDouble("calories"),
      protein = rs.getDouble("protein"),
      carbs = rs.getDouble("carbs"),
      fat = rs.getDouble("fat"),
      foodType = rs.getString("food_type"),
      expiryDate = expiryDate,
      shelfLife = shelfLife,
      storageRequirements = rs.getString("storage_requirements")
    )
  }
}