package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenSearchRulesTest {
    @Test
    fun searchesAcrossPlantSeedHarvestTaskAndCareReminderRecords() {
        val plants = listOf(
            GardenPlant(name = "Tomato", variety = "Roma", gardenId = "north"),
            GardenPlant(name = "Potato", gardenId = "south"),
        )
        val seeds = listOf(SeedBatch(gardenId = "north", plantName = "Tomato", supplier = "Local seed shop"))
        val harvest = listOf(HarvestRecord(gardenId = "north", plantName = "Tomato", quantity = 4.0, unit = "kg"))
        val tasks = listOf(DachaTask(gardenId = "north", title = "Feed tomato beds", assignedTo = "Alex"))
        val reminders = listOf(GardenCareReminder(gardenId = "north", title = "Prune tomato vines", plantName = "Tomato", dueEpochDay = 100))
        val water = listOf(WaterSupplyRecord(gardenId = "north", name = "Rainwater tank", sourceType = "RAINWATER", capacityLitres = 500.0, currentLitres = 250.0))

        val results = GardenSearchRules.search(
            query = "tomato",
            gardenId = "north",
            plants = plants,
            zones = emptyList(),
            careEvents = emptyList(),
            seeds = seeds,
            soilProfiles = emptyList(),
            harvestRecords = harvest,
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = emptyList(),
            visits = emptyList(),
            tasks = tasks,
            expenses = emptyList(),
            rotationRecords = emptyList(),
            careReminders = reminders,
            waterSupplies = water,
            greenhouses = listOf(GreenhouseRecord(gardenId = "north", name = "Glasshouse", coveringType = "GLASS")),
            climateReadings = listOf(GreenhouseClimateReading(gardenId = "north", greenhouseId = "gh-1", temperatureCelsius = 21.0, humidityPercent = 60)),
            irrigationSystems = listOf(IrrigationSystem(gardenId = "north", name = "Drip line", method = "DRIP")),
            irrigationRuns = listOf(IrrigationRun(gardenId = "north", systemId = "ir-1", durationMinutes = 15, estimatedLitres = 20.0)),
            purchases = listOf(GardenPurchase(gardenId = "north", name = "Tomato seeds", plantName = "Tomato", quantity = 20.0, unit = "pcs", supplier = "Local shop")),
        )

        assertEquals(setOf("PLANT", "SEED", "HARVEST", "TASK", "REMINDER", "PURCHASE"), results.map { it.category }.toSet())
        val waterResults = GardenSearchRules.search(
            query = "rainwater", gardenId = "north", plants = emptyList(), zones = emptyList(), careEvents = emptyList(),
            seeds = emptyList(), soilProfiles = emptyList(), harvestRecords = emptyList(), propertyRecords = emptyList(),
            householdAssets = emptyList(), utilityReadings = emptyList(), visits = emptyList(), tasks = emptyList(),
            expenses = emptyList(), rotationRecords = emptyList(), careReminders = emptyList(), waterSupplies = water,
            greenhouses = emptyList(), climateReadings = emptyList(),
            irrigationSystems = emptyList(), irrigationRuns = emptyList(),
        )
        assertEquals("WATER", waterResults.single().category)
        val greenhouseResults = GardenSearchRules.search(
            query = "glasshouse", gardenId = "north", plants = emptyList(), zones = emptyList(), careEvents = emptyList(),
            seeds = emptyList(), soilProfiles = emptyList(), harvestRecords = emptyList(), propertyRecords = emptyList(),
            householdAssets = emptyList(), utilityReadings = emptyList(), visits = emptyList(), tasks = emptyList(),
            expenses = emptyList(), rotationRecords = emptyList(), careReminders = emptyList(), waterSupplies = emptyList(),
            greenhouses = listOf(GreenhouseRecord(gardenId = "north", name = "Glasshouse", coveringType = "GLASS")),
            climateReadings = emptyList(),
            irrigationSystems = emptyList(),
            irrigationRuns = emptyList(),
        )
        assertEquals("GREENHOUSE", greenhouseResults.single().category)
        val climateResults = GardenSearchRules.search(
            query = "ventilation check", gardenId = "north", plants = emptyList(), zones = emptyList(), careEvents = emptyList(),
            seeds = emptyList(), soilProfiles = emptyList(), harvestRecords = emptyList(), propertyRecords = emptyList(),
            householdAssets = emptyList(), utilityReadings = emptyList(), visits = emptyList(), tasks = emptyList(),
            expenses = emptyList(), rotationRecords = emptyList(), careReminders = emptyList(), waterSupplies = emptyList(),
            greenhouses = emptyList(),
            climateReadings = listOf(GreenhouseClimateReading(gardenId = "north", greenhouseId = "gh-1", temperatureCelsius = 21.0, humidityPercent = 60, notes = "ventilation check")),
            irrigationSystems = emptyList(),
            irrigationRuns = emptyList(),
        )
        assertEquals("CLIMATE", climateResults.single().category)
        val irrigationResults = GardenSearchRules.search(
            query = "drip line", gardenId = "north", plants = emptyList(), zones = emptyList(), careEvents = emptyList(),
            seeds = emptyList(), soilProfiles = emptyList(), harvestRecords = emptyList(), propertyRecords = emptyList(),
            householdAssets = emptyList(), utilityReadings = emptyList(), visits = emptyList(), tasks = emptyList(),
            expenses = emptyList(), rotationRecords = emptyList(), careReminders = emptyList(), waterSupplies = emptyList(),
            greenhouses = emptyList(), climateReadings = emptyList(),
            irrigationSystems = listOf(IrrigationSystem(gardenId = "north", name = "Drip line", method = "DRIP")),
            irrigationRuns = emptyList(),
        )
        assertEquals("IRRIGATION", irrigationResults.single().category)
        assertTrue(results.all { it.title.isNotBlank() })
    }

    @Test
    fun searchIsScopedToSelectedGardenAndBlankQueriesReturnNothing() {
        val plants = listOf(
            GardenPlant(name = "Tomato", gardenId = "north"),
            GardenPlant(name = "Tomato", gardenId = "south"),
        )
        val results = GardenSearchRules.search(
            query = "tomato",
            gardenId = "north",
            plants = plants,
            zones = emptyList(),
            careEvents = emptyList(),
            seeds = emptyList(),
            soilProfiles = emptyList(),
            harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = emptyList(),
            visits = emptyList(),
            tasks = emptyList(),
            expenses = emptyList(),
            rotationRecords = emptyList(),
            careReminders = emptyList(),
            waterSupplies = emptyList(),
            greenhouses = emptyList(),
            climateReadings = emptyList(),
            irrigationSystems = emptyList(),
            irrigationRuns = emptyList(),
        )
        assertEquals(1, results.size)
        assertEquals("north", plants.first { it.id == results.single().id }.gardenId)

        val blank = GardenSearchRules.search(
            query = "   ",
            gardenId = "north",
            plants = plants,
            zones = emptyList(),
            careEvents = emptyList(),
            seeds = emptyList(),
            soilProfiles = emptyList(),
            harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = emptyList(),
            visits = emptyList(),
            tasks = emptyList(),
            expenses = emptyList(),
            rotationRecords = emptyList(),
            careReminders = emptyList(),
            waterSupplies = emptyList(),
            greenhouses = emptyList(),
            climateReadings = emptyList(),
            irrigationSystems = emptyList(),
            irrigationRuns = emptyList(),
        )
        assertTrue(blank.isEmpty())
    }
}
