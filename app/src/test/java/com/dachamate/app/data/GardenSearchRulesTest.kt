package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenSearchRulesTest {
    private val emptyArguments = mapOf<String, Any>()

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
        )

        assertEquals(setOf("PLANT", "SEED", "HARVEST", "TASK", "REMINDER"), results.map { it.category }.toSet())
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
        )
        assertTrue(blank.isEmpty())
    }
}
