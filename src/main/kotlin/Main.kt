package com.ivanluniaka.coreconcepts
// Interface for vehicles that can be fixed
interface Repairable {
    fun repair()
}

// Base class for all vehicles, cannot be created directly.
abstract class Vehicle(
    val brand: String,
    val model: String,
    val year: Int,
    var mileAge: Int
) : Repairable {

    // Each child class must create its own drive logic
    abstract fun drive(km: Int)

    override fun toString(): String {
        return "$brand $model $year $mileAge km"
    }
}

open class Car(brand: String, model: String, year: Int, mileAge: Int) : Vehicle(brand, model, year, mileAge) {

    // Custom setter to keep fuel between 0 and 100
    var fuelLevel: Int = 0
        set(value) {
            if (value in 0..100) {
                field = value
            }
        }

    override fun repair() {
        println("Car $brand $model is repaired.")
    }

    override fun drive(km: Int) {
        val consumption = km / 10
        fuelLevel = if (fuelLevel - consumption < 0) 0 else fuelLevel - consumption
        mileAge += km
        println("$brand drove $km km. Fuel left: $fuelLevel L.")
    }

    fun refuel(liters: Int) {
        fuelLevel = if (fuelLevel + liters > 100) 100 else fuelLevel + liters
        println("$brand refueled. Current fuel: $fuelLevel L.")
    }

    fun carInfo(): String {
        return "Car: $brand $model ($year), mileage: $mileAge km"
    }
}

class SportsCar(brand: String, model: String, year: Int, mileAge: Int, var boostEnabled: Boolean = false) : Car(brand, model, year, mileAge) {

    fun enableBoost(boostEnabled: Boolean) {
        this.boostEnabled = boostEnabled
    }

    // Sports car uses more fuel when boost is on
    override fun drive(km: Int) {
        val consumption = if (boostEnabled) km / 20 else km / 10
        fuelLevel = if (fuelLevel - consumption < 0) 0 else fuelLevel - consumption
        mileAge += km
        println("SportsCar $brand drove $km km (Boost: $boostEnabled). Fuel left: $fuelLevel L.")
    }
}

class Truck(brand: String, model: String, year: Int, mileAge: Int, var cargoWeight: Int = 0) : Car(brand, model, year, mileAge) {

    override fun repair() {
        println("Truck $brand $model is repaired.")
    }

    fun loadCargo(weight: Int) {
        if (weight >= 0) cargoWeight = weight
    }

    override fun drive(km: Int) {
        val consumption = 10 + (10 * (cargoWeight.toDouble() / 1000) / 10).toInt()
        fuelLevel = if (fuelLevel - consumption < 0) 0 else fuelLevel - consumption
        mileAge += km
        println("Truck $brand drove $km km. Fuel left: $fuelLevel L.")
    }
}

class Motorcycle(brand: String, model: String, year: Int, mileAge: Int, var engineCapacity: Int) : Vehicle(brand, model, year, mileAge) {

    override fun repair() {
        println("Motorcycle $brand $model is repaired.")
    }

    override fun drive(km: Int) {
        mileAge += km
        println("$brand $model drove $km km. Total mileage: $mileAge km.")
    }
}

// Class to manage a list of vehicles
class Garage(val vehicles: MutableList<Vehicle>, val capacity: Int) {

    fun addVehicle(vehicle: Vehicle) {
        if (vehicles.size < capacity) {
            vehicles.add(vehicle)
            println("Added: ${vehicle.brand} ${vehicle.model}")
        } else {
            println("Garage is full! Cannot add ${vehicle.brand} ${vehicle.model}")
        }
    }

    fun removeVehicleByBrandAndModel(brand: String, model: String) {
        val vehicle = vehicles.find { it.brand == brand && it.model == model }
        if (vehicle != null) {
            vehicles.remove(vehicle)
            println("Removed: $brand $model")
        } else {
            println("Vehicle $brand $model not found.")
        }
    }

    // Filter vehicles using lambda
    fun findVehicleByCondition(condition: (Vehicle) -> Boolean): List<Vehicle> {
        return vehicles.filter { condition(it) }
    }

    // Refuel only cars, ignore motorcycles
    fun fuelAllCars(amount: Int) {
        vehicles.forEach { if (it is Car) it.refuel(amount) }
    }

    // Group by vehicle class name
    fun countVehiclesByType(): Map<String?, Int> {
        return vehicles.groupingBy { it::class.simpleName }.eachCount()
    }

    fun getTotalMileage(): Int {
        return vehicles.sumOf { it.mileAge }
    }

    fun sortVehicleByMileAge(ascending: Boolean) {
        if (ascending) vehicles.sortBy { it.mileAge } else vehicles.sortByDescending { it.mileAge }
        println("\nSorted by mileage:")
        vehicles.forEach { println("- ${it.brand} ${it.model}: ${it.mileAge} km") }
    }

    fun garageInfo(): String {
        return vehicles.joinToString(separator = "\n") {
            when (it) {
                is SportsCar -> "- SportsCar ${it.brand} ${it.model} (Fuel: ${it.fuelLevel})"
                is Truck -> "- Truck ${it.brand} ${it.model} (Cargo: ${it.cargoWeight}kg)"
                is Motorcycle -> "- Motorcycle ${it.brand} ${it.model} (${it.engineCapacity}cc)"
                is Car -> "- Car ${it.brand} ${it.model} (Fuel: ${it.fuelLevel})"
                else -> "- Vehicle ${it.brand} ${it.model}"
            }
        }
    }
}

fun main() {
    val a1 = Car("Opel", "Corsa", 2007, 225000)
    val a2 = Car("Audi", "A6", 2015, 25000)
    val s1 = SportsCar("Porsche", "911", 2023, 10)
    val s2 = SportsCar("McQueen", "Lightning", 2006, 150000)
    val t1 = Truck("Volvo", "FH16", 2015, 435000)
    val m1 = Motorcycle("Yamaha", "YZF-R1", 2002, 13500, 1000)

    val myGarage = Garage(mutableListOf(a1, a2), 5)
    myGarage.addVehicle(s1)
    myGarage.addVehicle(s2)
    myGarage.addVehicle(t1)
    myGarage.addVehicle(m1)

    println("\n--- Testing drive and refuel ---")
    myGarage.fuelAllCars(50)
    s1.enableBoost(true)
    s1.drive(100)
    t1.loadCargo(5000)
    t1.drive(100)

    println("\n--- Garage Info ---")
    println(myGarage.garageInfo())

    println("\n--- Analytics ---")
    println("Total fleet mileage: ${myGarage.getTotalMileage()} km")
    println("Vehicle types: ${myGarage.countVehiclesByType()}")

    println("\n--- Search ---")
    val oldVehicles = myGarage.findVehicleByCondition { it.year < 2010 }
    println("Vehicles older than 2010: $oldVehicles")
}