// File: src/main/scala/com/fooddistribution/model/Food.scala
package com.fooddistribution.model

import java.time.LocalDate

// Abstract Food class demonstrating inheritance
abstract class Food(
                     val id: String,
                     val name: String,
                     val quantity: Int,
                     val unit: String,
                     val calories: Double,
                     val protein: Double,
                     val carbs: Double,
                     val fat: Double
                   ) extends Entity with Nutritional:

  def getDescription: String = s"$name ($quantity $unit)"
  def getTotalCalories: Double = calories * quantity

  // Add this method to check if food is expiring soon
  def isExpiringSoon: Boolean = this match {
    case p: PerishableFood => p.daysUntilExpiry <= 7 && !p.isExpired
    case _ => false
  }

  // Abstract method - polymorphism
  def getStorageRequirements: String

// Perishable food implementation
class PerishableFood(
                      id: String,
                      name: String,
                      quantity: Int,
                      unit: String,
                      calories: Double,
                      protein: Double,
                      carbs: Double,
                      fat: Double,
                      val expiryDate: LocalDate,
                      val storageTemp: String = "Refrigerated"
                    ) extends Food(id, name, quantity, unit, calories, protein, carbs, fat) with Perishable:

  override def getDescription: String =
    s"${super.getDescription} - Expires: $expiryDate (${daysUntilExpiry} days remaining)"

  override def getStorageRequirements: String =
    s"Storage: $storageTemp, Use by: $expiryDate"

// Non-perishable food implementation
class NonPerishableFood(
                         id: String,
                         name: String,
                         quantity: Int,
                         unit: String,
                         calories: Double,
                         protein: Double,
                         carbs: Double,
                         fat: Double,
                         val shelfLife: String,
                         val storageConditions: String = "Room Temperature"
                       ) extends Food(id, name, quantity, unit, calories, protein, carbs, fat):

  override def getDescription: String =
    s"${super.getDescription} - Shelf Life: $shelfLife"

  override def getStorageRequirements: String =
    s"Storage: $storageConditions, Shelf Life: $shelfLife"

// Companion object for factory methods
object Food:
  def createPerishable(
                        id: String, name: String, quantity: Int, unit: String,
                        calories: Double, protein: Double, carbs: Double, fat: Double,
                        expiryDate: LocalDate, storageTemp: String = "Refrigerated"
                      ): PerishableFood =
    PerishableFood(id, name, quantity, unit, calories, protein, carbs, fat, expiryDate, storageTemp)

  def createNonPerishable(
                           id: String, name: String, quantity: Int, unit: String,
                           calories: Double, protein: Double, carbs: Double, fat: Double,
                           shelfLife: String, storageConditions: String = "Room Temperature"
                         ): NonPerishableFood =
    NonPerishableFood(id, name, quantity, unit, calories, protein, carbs, fat, shelfLife, storageConditions)