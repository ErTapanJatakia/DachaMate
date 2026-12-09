package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class GardenWidgetRulesTest {
    @Test
    fun summaryIsScopedToSelectedGardenAndCountsOverdueItems() {
        val today = LocalDate.of(2026, 6, 10).toEpochDay()
        val plants = listOf(
            GardenPlant(name = "Tomato", gardenId = "north", nextWateringEpochDay = today - 1),
            GardenPlant(name = "Carrot", gardenId = "north", nextWateringEpochDay = today + 2),
            GardenPlant(name = "Beans", gardenId = "south", nextWateringEpochDay = today - 2),
        )
        val reminders = listOf(
            GardenCareReminder(gardenId = "north", title = "Feed", dueEpochDay = today),
            GardenCareReminder(gardenId = "north", title = "Prune", dueEpochDay = today + 1),
            GardenCareReminder(gardenId = "south", title = "Pest check", dueEpochDay = today),
        )
        val summary = GardenWidgetRules.build("North garden", "north", plants, reminders, today)
        assertEquals("North garden", summary.gardenName)
        assertEquals(1, summary.wateringDueCount)
        assertEquals(1, summary.careDueCount)
        assertEquals("Tomato", summary.nextWateringPlant)
        assertEquals(today - 1, summary.nextWateringEpochDay)
    }

    @Test
    fun emptyGardenHasNoNextWatering() {
        val summary = GardenWidgetRules.build("Garden", "g", emptyList(), emptyList(), 100)
        assertEquals(0, summary.wateringDueCount)
        assertEquals(0, summary.careDueCount)
        assertNull(summary.nextWateringPlant)
        assertNull(summary.nextWateringEpochDay)
    }
}
