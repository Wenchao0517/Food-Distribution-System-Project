// File: src/main/scala/com/fooddistribution/service/SimpleFoodService.scala
package com.fooddistribution.service

import com.fooddistribution.database.{SimpleDatabase, FoodRow}
import com.fooddistribution.model._
import java.time.LocalDate
import java.sql.Date

class SimpleFoodService {

  private val database = new SimpleDatabase()

  // Initialize database on service creation
  def initialize(): Unit = {
    if (database.initialize()) {
      println("Database ready")
    } else {
      println("Database initialization failed")
    }
  }

  // Convert Food domain object to database row
  private def foodToRow(food: Food): FoodRow = {
    food match {
      case p: PerishableFood =>
        FoodRow(
          id = p.id,
          name = p.name,
          quantity = p.quantity,
          unit = p.unit,
          calories = p.calories,
          protein = p.protein,
          carbs = p.carbs,
          fat = p.fat,
          foodType = "Perishable",
          expiryDate = Some(Date.valueOf(p.expiryDate)),
          shelfLife = None,
          storageRequirements = p.storageTemp
        )
      case np: NonPerishableFood =>
        FoodRow(
          id = np.id,
          name = np.name,
          quantity = np.quantity,
          unit = np.unit,
          calories = np.calories,
          protein = np.protein,
          carbs = np.carbs,
          fat = np.fat,
          foodType = "NonPerishable",
          expiryDate = None,
          shelfLife = Some(np.shelfLife),
          storageRequirements = np.storageConditions
        )
    }
  }

  // Convert database row to Food domain object
  private def rowToFood(row: FoodRow): Food = {
    row.foodType match {
      case "Perishable" =>
        val expiryDate = row.expiryDate.map(_.toLocalDate).getOrElse(LocalDate.now().plusDays(7))
        new PerishableFood(
          row.id, row.name, row.quantity, row.unit,
          row.calories, row.protein, row.carbs, row.fat,
          expiryDate, row.storageRequirements
        )
      case "NonPerishable" =>
        val shelfLife = row.shelfLife.getOrElse("1 year")
        new NonPerishableFood(
          row.id, row.name, row.quantity, row.unit,
          row.calories, row.protein, row.carbs, row.fat,
          shelfLife, row.storageRequirements
        )
      case _ =>
        // Default to non-perishable if unknown type
        new NonPerishableFood(
          row.id, row.name, row.quantity, row.unit,
          row.calories, row.protein, row.carbs, row.fat,
          "1 year", row.storageRequirements
        )
    }
  }

  // Save food to database
  def saveFood(food: Food): Boolean = {
    try {
      val row = foodToRow(food)
      val success = database.insertFood(row)
      if (success) {
        println(s"Food '${food.name}' saved to database")
      } else {
        println(s"Failed to save food '${food.name}'")
      }
      success
    } catch {
      case ex: Exception =>
        println(s"Error saving food: ${ex.getMessage}")
        false
    }
  }

  // Load all foods from database
  def loadAllFoods(): List[Food] = {
    try {
      database.getAllFoods().map(rowToFood)
    } catch {
      case ex: Exception =>
        println(s"Error loading foods: ${ex.getMessage}")
        List.empty
    }
  }

  // Delete food from database
  def deleteFood(id: String): Boolean = {
    try {
      val success = database.deleteFood(id)
      if (success) {
        println(s"Food with ID '$id' deleted from database")
      } else {
        println(s"Failed to delete food with ID '$id'")
      }
      success
    } catch {
      case ex: Exception =>
        println(s"Error deleting food: ${ex.getMessage}")
        false
    }
  }

  // Update food in database
  def updateFood(food: Food): Boolean = {
    try {
      val row = foodToRow(food)
      val success = database.updateFood(row)
      if (success) {
        println(s"Food '${food.name}' updated in database")
      } else {
        println(s"Failed to update food '${food.name}'")
      }
      success
    } catch {
      case ex: Exception =>
        println(s"Error updating food: ${ex.getMessage}")
        false
    }
  }

  // Search foods by name
  def searchFoods(searchTerm: String): List[Food] = {
    try {
      database.searchFoodsByName(searchTerm).map(rowToFood)
    } catch {
      case ex: Exception =>
        println(s"Error searching foods: ${ex.getMessage}")
        List.empty
    }
  }
}