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
    @Test
    fun invalidDatesAndOverflowAreRejectedWithoutBreakingValidReminders() {
        val invalid = GardenCareReminder(gardenId = "g", title = "Bad", dueEpochDay = Long.MAX_VALUE, repeatIntervalDays = 7)
        val valid = GardenCareReminder(gardenId = "g", title = "Good", dueEpochDay = 10, repeatIntervalDays = 7)
        assertTrue(GardenCareReminderRules.nextDueEpochDay(invalid, 20) == null)
        assertTrue(GardenCareReminderRules.dueToday(listOf(invalid, valid), "g", Long.MAX_VALUE).isEmpty())
        assertEquals(null, GardenCareReminderRules.nextDueEpochDay(valid, Long.MAX_VALUE))
        assertTrue(GardenCareReminderRules.isValidEpochDay(GardenCareReminderRules.normalize(invalid).dueEpochDay))
    }

    @Test
    fun dueTodayTrimsGardenIdentifiersAndRejectsInvalidCurrentDate() {
        val reminder = GardenCareReminder(gardenId = " north ", title = "Feed", dueEpochDay = 8)
        assertEquals(listOf("Feed"), GardenCareReminderRules.dueToday(listOf(reminder), "north", 10).map { it.title })
        assertEquals("north", GardenCareReminderRules.normalize(reminder).gardenId)
        assertTrue(GardenCareReminderRules.dueToday(listOf(reminder), "north", Long.MIN_VALUE).isEmpty())
    }
}
