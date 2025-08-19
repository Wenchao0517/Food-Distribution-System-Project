// File: src/main/scala/com/fooddistribution/model/Location.scala
package com.fooddistribution.model

import scala.collection.mutable.{ListBuffer, Map as MutableMap}
import java.time.LocalDateTime

// Abstract class for locations
abstract class Location(
                         val id: String,
                         val name: String,
                         val address: String
                       ) extends Entity:
  def getCapacity: Int
  def canReceiveFood(quantity: Int): Boolean
  def getLocationInfo: String = s"$name at $address"

// Food Bank implementation
class FoodBank(
                id: String,
                name: String,
                address: String,
                val capacity: Int,
                val contactPerson: String,
                val phoneNumber: String
              ) extends Location(id, name, address):

  private val currentStock = ListBuffer[Food]()
  private val donationHistory = ListBuffer[Donation]()

  override def getCapacity: Int = capacity

  override def canReceiveFood(quantity: Int): Boolean =
    currentStock.size + quantity <= capacity

  def addFood(food: Food): Boolean =
    if canReceiveFood(1) then
      currentStock += food
      donationHistory += Donation(
        java.util.UUID.randomUUID().toString,
        food.id,
        food.name,
        food.quantity,
        LocalDateTime.now(),
        "Direct Donation"
      )
      true
    else false

  def removeFood(foodId: String): Option[Food] =
    currentStock.find(_.id == foodId) match
      case Some(food) =>
        currentStock -= food
        Some(food)
      case None => None

  def getCurrentStock: List[Food] = currentStock.toList
  def getAvailableCapacity: Int = capacity - currentStock.size
  def getDonationHistory: List[Donation] = donationHistory.toList

  def getExpiringItems(days: Int): List[Food] =
    currentStock.filter {
      case p: PerishableFood => p.daysUntilExpiry <= days
      case _ => false
    }.toList

// Distribution Center implementation
class DistributionCenter(
                          id: String,
                          name: String,
                          address: String,
                          val capacity: Int,
                          val serviceArea: String,
                          val operatingHours: String
                        ) extends Location(id, name, address):

  private val inventory = MutableMap[String, (Food, Int)]()
  private val distributionHistory = ListBuffer[Distribution]()

  override def getCapacity: Int = capacity

  override def canReceiveFood(quantity: Int): Boolean =
    inventory.values.map(_._2).sum + quantity <= capacity

  def receiveFood(food: Food): Boolean =
    if canReceiveFood(food.quantity) then
      inventory.get(food.id) match
        case Some((existingFood, existingQty)) =>
          inventory(food.id) = (existingFood, existingQty + food.quantity)
        case None =>
          inventory(food.id) = (food, food.quantity)
      true
    else false

  def distributeFood(foodId: String, quantity: Int, recipient: String): Boolean =
    inventory.get(foodId) match
      case Some((food, available)) if available >= quantity =>
        val newQty = available - quantity
        if newQty > 0 then
          inventory(foodId) = (food, newQty)
        else
          inventory.remove(foodId)

        distributionHistory += Distribution(
          java.util.UUID.randomUUID().toString,
          foodId,
          food.name,
          quantity,
          recipient,
          LocalDateTime.now()
        )
        true
      case _ => false

  def getInventory: Map[String, (Food, Int)] = inventory.toMap
  def getDistributionHistory: List[Distribution] = distributionHistory.toList
  def getTotalItemsDistributed: Int = distributionHistory.map(_.quantity).sum

// Case classes for records
case class Donation(
                     id: String,
                     foodId: String,
                     foodName: String,
                     quantity: Int,
                     timestamp: LocalDateTime,
                     donorInfo: String
                   )

case class Distribution(
                         id: String,
                         foodId: String,
                         foodName: String,
                         quantity: Int,
                         recipient: String,
                         timestamp: LocalDateTime
                       )