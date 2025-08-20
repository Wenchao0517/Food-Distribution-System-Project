// File: src/main/scala/com/fooddistribution/model/FoodDistributionManager.scala
package com.fooddistribution.model

import scala.collection.mutable.{ListBuffer, Map as MutableMap}
import java.time.LocalDate
import java.time.LocalDateTime
import com.fooddistribution.service.SimpleFoodService

// Main manager class with database integration
class FoodDistributionManager {

  // Database service for persistent storage
  private val foodService = new SimpleFoodService()

  // Collections to store all entities (except foods which are now in DB)
  private val foodBanks = ListBuffer[FoodBank]()
  private val distributionCenters = ListBuffer[DistributionCenter]()
  private val volunteers = ListBuffer[Volunteer]()
  private val beneficiaries = ListBuffer[Beneficiary]()
  private val administrators = ListBuffer[Administrator]()

  // Initialize database
  def initialize(): Unit = {
    foodService.initialize()
  }

  // Food Bank Management
  def addFoodBank(foodBank: FoodBank): Boolean = {
    if (!foodBanks.exists(_.id == foodBank.id)) {
      foodBanks += foodBank
      true
    } else false
  }

  def getFoodBank(id: String): Option[FoodBank] =
    foodBanks.find(_.id == id)

  def getAllFoodBanks: List[FoodBank] = foodBanks.toList

  // Distribution Center Management
  def addDistributionCenter(center: DistributionCenter): Boolean = {
    if (!distributionCenters.exists(_.id == center.id)) {
      distributionCenters += center
      true
    } else false
  }

  def getDistributionCenter(id: String): Option[DistributionCenter] =
    distributionCenters.find(_.id == id)

  def getAllDistributionCenters: List[DistributionCenter] = distributionCenters.toList

  // Food Management with Database Integration
  def addFood(food: Food): Boolean = {
    try {
      val success = foodService.saveFood(food)
      if (success) {
        println(s"Food '${food.name}' saved to database successfully")
      } else {
        println(s"Failed to save food '${food.name}' to database")
      }
      success
    } catch {
      case ex: Exception =>
        println(s"Error adding food: ${ex.getMessage}")
        false
    }
  }

  def deleteFood(id: String): Boolean = {
    try {
      val success = foodService.deleteFood(id)
      if (success) {
        println(s"Food with ID '$id' deleted from database successfully")
      } else {
        println(s"Failed to delete food with ID '$id' from database")
      }
      success
    } catch {
      case ex: Exception =>
        println(s"Error deleting food: ${ex.getMessage}")
        false
    }
  }

  def updateFood(food: Food): Boolean = {
    try {
      val success = foodService.updateFood(food)
      if (success) {
        println(s"Food '${food.name}' updated in database successfully")
      } else {
        println(s"Failed to update food '${food.name}' in database")
      }
      success
    } catch {
      case ex: Exception =>
        println(s"Error updating food: ${ex.getMessage}")
        false
    }
  }

  def getFood(id: String): Option[Food] = {
    try {
      getAllFoods.find(_.id == id)
    } catch {
      case ex: Exception =>
        println(s"Error getting food: ${ex.getMessage}")
        None
    }
  }

  def getAllFoods: List[Food] = {
    try {
      foodService.loadAllFoods()
    } catch {
      case ex: Exception =>
        println(s"Error loading foods from database: ${ex.getMessage}")
        List.empty
    }
  }

  def searchFoods(searchTerm: String): List[Food] = {
    try {
      foodService.searchFoods(searchTerm)
    } catch {
      case ex: Exception =>
        println(s"Error searching foods: ${ex.getMessage}")
        List.empty
    }
  }

  def getFoodsByType[T <: Food](implicit tag: reflect.ClassTag[T]): List[T] = {
    getAllFoods.collect { case food: T => food }
  }

  // Person Management
  def addVolunteer(volunteer: Volunteer): Boolean = {
    if (!volunteers.exists(_.id == volunteer.id)) {
      volunteers += volunteer
      true
    } else false
  }

  def addBeneficiary(beneficiary: Beneficiary): Boolean = {
    if (!beneficiaries.exists(_.id == beneficiary.id)) {
      beneficiaries += beneficiary
      true
    } else false
  }

  def addAdministrator(admin: Administrator): Boolean = {
    if (!administrators.exists(_.id == admin.id)) {
      administrators += admin
      true
    } else false
  }

  def getAllVolunteers: List[Volunteer] = volunteers.toList
  def getAllBeneficiaries: List[Beneficiary] = beneficiaries.toList
  def getAllAdministrators: List[Administrator] = administrators.toList

  // Business Operations
  def transferFood(fromBankId: String, toCenterId: String, foodId: String): Boolean = {
    val result = for {
      foodBank <- getFoodBank(fromBankId)
      center <- getDistributionCenter(toCenterId)
      food <- foodBank.removeFood(foodId)
    } yield center.receiveFood(food)

    result.getOrElse(false)
  }

  def distributeToFamily(centerId: String, beneficiaryId: String, foodId: String, quantity: Int): Boolean = {
    val centerOpt = getDistributionCenter(centerId)
    val beneficiaryOpt = beneficiaries.find(_.id == beneficiaryId)
    val foodOpt = getFood(foodId)

    (centerOpt, beneficiaryOpt, foodOpt) match {
      case (Some(center), Some(beneficiary), Some(food)) =>
        if (center.distributeFood(foodId, quantity, beneficiary.name)) {
          beneficiary.receiveFood(food, quantity)
          true
        } else false
      case _ => false
    }
  }

  // Analytics and Reporting
  def getExpiringFoods(days: Int): List[Food] = {
    getAllFoods.filter {
      case p: PerishableFood => p.daysUntilExpiry <= days && !p.isExpired
      case _ => false
    }
  }

  def getExpiredFoods: List[Food] = {
    getAllFoods.filter {
      case p: PerishableFood => p.isExpired
      case _ => false
    }
  }

  def getTotalFoodDistributed: Int = {
    distributionCenters.map(_.getTotalItemsDistributed).sum
  }

  def getBeneficiaryStats: Map[String, Int] = {
    beneficiaries.map(b => b.name -> b.getTotalItemsReceived).toMap
  }

  def getFoodBankCapacityReport: List[(String, Int, Int)] = {
    foodBanks.map(fb => (fb.name, fb.getCurrentStock.size, fb.getAvailableCapacity)).toList
  }

  def getDistributionCenterInventoryReport: List[(String, Int)] = {
    distributionCenters.map(dc => (dc.name, dc.getInventory.values.map(_._2).sum)).toList
  }

  // Cleanup method
  def shutdown(): Unit = {
    // No cleanup needed for simple JDBC
    println("Application shutdown complete")
  }
}

// Companion object with sample data initialization
object FoodDistributionManager {
  def withSampleData: FoodDistributionManager = {
    val manager = new FoodDistributionManager()

    // Initialize database first
    manager.initialize()

    // Add sample food banks
    val foodBank1 = FoodBank("FB001", "Central Food Bank", "123 Main St", 1000, "John Doe", "555-1234")
    val foodBank2 = FoodBank("FB002", "Community Food Hub", "456 Oak Ave", 500, "Jane Smith", "555-5678")
    manager.addFoodBank(foodBank1)
    manager.addFoodBank(foodBank2)

    // Add sample distribution centers
    val center1 = DistributionCenter("DC001", "North District Center", "789 Pine St", 200, "North District", "8AM-6PM")
    val center2 = DistributionCenter("DC002", "South Community Center", "321 Elm St", 150, "South District", "9AM-5PM")
    manager.addDistributionCenter(center1)
    manager.addDistributionCenter(center2)

    // Add sample foods to database (only if database is empty)
    val existingFoods = manager.getAllFoods
    if (existingFoods.isEmpty) {
      println("Adding sample foods to database...")

      val apple = Food.createPerishable("F001", "Fresh Apples", 50, "kg", 52.0, 0.3, 14.0, 0.2, LocalDate.now().plusDays(7))
      val rice = Food.createNonPerishable("F002", "White Rice", 100, "kg", 365.0, 7.1, 80.0, 0.7, "2 years", "Dry Storage")
      val bread = Food.createPerishable("F003", "Whole Wheat Bread", 30, "loaves", 247.0, 13.0, 41.0, 4.3, LocalDate.now().plusDays(3))
      val beans = Food.createNonPerishable("F004", "Canned Beans", 75, "cans", 347.0, 22.0, 60.0, 1.2, "3 years", "Pantry")

      List(apple, rice, bread, beans).foreach { food =>
        manager.addFood(food)
        foodBank1.addFood(food)
      }

      println("Sample foods added to database")
    } else {
      println(s"Database already contains ${existingFoods.size} food items")
      // Add existing foods to food banks for demo purposes
      existingFoods.foreach(food => foodBank1.addFood(food))
    }

    // Add sample people
    val volunteer1 = Volunteer("V001", "Alice Johnson", "alice@email.com",
      List("Monday Morning", "Wednesday Evening", "Saturday"),
      List("Food Sorting", "Delivery", "Customer Service"))
    val volunteer2 = Volunteer("V002", "Bob Wilson", "bob@email.com",
      List("Tuesday", "Thursday", "Friday Morning"),
      List("Heavy Lifting", "Truck Driving", "Inventory"))

    manager.addVolunteer(volunteer1)
    manager.addVolunteer(volunteer2)

    val beneficiary1 = Beneficiary("B001", "Maria Garcia", "maria@email.com", 4,
      List("Gluten-Free", "Vegetarian"), LocalDateTime.now().minusMonths(2))
    val beneficiary2 = Beneficiary("B002", "David Chen", "david@email.com", 2,
      List("Diabetic-Friendly"), LocalDateTime.now().minusMonths(1))

    manager.addBeneficiary(beneficiary1)
    manager.addBeneficiary(beneficiary2)

    val admin1 = Administrator("A001", "Sarah Thompson", "sarah@fooddist.org",
      List("MANAGE_LOCATIONS", "MANAGE_USERS", "VIEW_REPORTS"), "Operations")

    manager.addAdministrator(admin1)

    manager
  }
}