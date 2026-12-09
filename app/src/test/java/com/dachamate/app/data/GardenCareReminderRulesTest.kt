package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenCareReminderRulesTest {
    @Test
    fun oneTimeReminderDoesNotRepeat() {
        val reminder = GardenCareReminder(
            gardenId = "g",
            title = "Prune roses",
            dueEpochDay = 100,
            repeatIntervalDays = 0,
        )
        assertNull(GardenCareReminderRules.nextDueEpochDay(reminder, 100))
    }

    @Test
    fun recurringReminderAdvancesPastMissedOccurrences() {
        val reminder = GardenCareReminder(
            gardenId = "g",
            title = "Feed tomatoes",
            dueEpochDay = 10,
            repeatIntervalDays = 7,
        )
        assertEquals(31L, GardenCareReminderRules.nextDueEpochDay(reminder, 25))
    }

    @Test
    fun dueListIncludesOverdueEnabledItemsOnlyForSelectedGarden() {
        val reminders = listOf(
            GardenCareReminder(gardenId = "north", title = "Feed", dueEpochDay = 8),
            GardenCareReminder(gardenId = "north", title = "Prune", dueEpochDay = 12),
            GardenCareReminder(gardenId = "south", title = "Check pests", dueEpochDay = 9),
            GardenCareReminder(gardenId = "north", title = "Disabled", dueEpochDay = 7, enabled = false),
        )
        val due = GardenCareReminderRules.dueToday(reminders, "north", 10)
        assertEquals(listOf("Feed"), due.map { it.title })
        assertTrue(due.all { it.enabled && it.gardenId == "north" })
    }
}
