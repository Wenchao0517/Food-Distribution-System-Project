// File: src/main/scala/com/fooddistribution/model/Person.scala
package com.fooddistribution.model

import scala.collection.mutable.ListBuffer
import java.time.LocalDateTime

// Abstract Person class
abstract class Person(
                       val id: String,
                       val name: String,
                       val contactInfo: String
                     ) extends Entity:
  def getRole: String

// Volunteer implementation
class Volunteer(
                 id: String,
                 name: String,
                 contactInfo: String,
                 val availability: List[String],
                 val skills: List[String]
               ) extends Person(id, name, contactInfo):

  private val assignedTasks = ListBuffer[Task]()
  private val completedTasks = ListBuffer[Task]()

  override def getRole: String = "Volunteer"

  def assignTask(task: Task): Boolean =
    if isAvailable(task.scheduledTime) then
      assignedTasks += task
      true
    else false

  def completeTask(taskId: String): Boolean =
    assignedTasks.find(_.id == taskId) match
      case Some(task) =>
        assignedTasks -= task
        completedTasks += task.copy(completed = true, completedTime = Some(LocalDateTime.now()))
        true
      case None => false

  def isAvailable(timeSlot: String): Boolean = availability.contains(timeSlot)

  def getAssignedTasks: List[Task] = assignedTasks.toList
  def getCompletedTasks: List[Task] = completedTasks.toList

// Beneficiary implementation
class Beneficiary(
                   id: String,
                   name: String,
                   contactInfo: String,
                   val householdSize: Int,
                   val specialNeeds: List[String],
                   val registrationDate: LocalDateTime
                 ) extends Person(id, name, contactInfo):

  private val receivedItems = ListBuffer[ReceivedItem]()

  override def getRole: String = "Beneficiary"

  def receiveFood(food: Food, quantity: Int): Unit =
    receivedItems += ReceivedItem(
      java.util.UUID.randomUUID().toString,
      food.id,
      food.name,
      quantity,
      LocalDateTime.now()
    )

  def getReceivedItems: List[ReceivedItem] = receivedItems.toList
  def getTotalItemsReceived: Int = receivedItems.map(_.quantity).sum

  def hasSpecialNeed(need: String): Boolean = specialNeeds.contains(need)

// Administrator implementation
class Administrator(
                     id: String,
                     name: String,
                     contactInfo: String,
                     val permissions: List[String],
                     val department: String
                   ) extends Person(id, name, contactInfo):

  override def getRole: String = "Administrator"

  def hasPermission(permission: String): Boolean = permissions.contains(permission)

  def canManageLocation: Boolean = hasPermission("MANAGE_LOCATIONS")
  def canManageUsers: Boolean = hasPermission("MANAGE_USERS")
  def canViewReports: Boolean = hasPermission("VIEW_REPORTS")

// Supporting case classes
case class Task(
                 id: String,
                 title: String,
                 description: String,
                 scheduledTime: String,
                 estimatedDuration: Int, // in minutes
                 priority: String,
                 completed: Boolean = false,
                 completedTime: Option[LocalDateTime] = None
               )

case class ReceivedItem(
                         id: String,
                         foodId: String,
                         foodName: String,
                         quantity: Int,
                         receivedDate: LocalDateTime
                       )