// File: src/main/scala/com/fooddistribution/model/Entity.scala
package com.fooddistribution.model

import java.time.LocalDate

// Base trait for all entities
trait Entity:
  val id: String
  val name: String

// Trait for items that can expire
trait Perishable:
  val expiryDate: LocalDate
  def isExpired: Boolean = expiryDate.isBefore(LocalDate.now())
  def daysUntilExpiry: Long = {
    // Simple calculation to avoid ChronoUnit issues
    val today = LocalDate.now()
    if (expiryDate.isAfter(today)) {
      expiryDate.toEpochDay - today.toEpochDay
    } else {
      0L
    }
  }

// Trait for nutritional information
trait Nutritional:
  val calories: Double
  val protein: Double
  val carbs: Double
  val fat: Double

  def getNutritionalValue: String =
    f"Calories: $calories%.1f, Protein: $protein%.1fg, Carbs: $carbs%.1fg, Fat: $fat%.1fg"