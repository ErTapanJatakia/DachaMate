package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class GardenCalendarRulesTest {
    @Test
    fun monthGridStartsOnMondayAndCalculatesWeeks() {
        val february2026 = YearMonth.of(2026, 2)
        assertEquals(6, GardenCalendarRules.leadingBlankCells(february2026))
        assertEquals(5, GardenCalendarRules.weekCount(february2026))
    }

    @Test
    fun monthsBeginningOnMondayHaveNoLeadingCells() {
        val june2026 = YearMonth.of(2026, 6)
        assertEquals(0, GardenCalendarRules.leadingBlankCells(june2026))
        assertEquals(5, GardenCalendarRules.weekCount(june2026))
    }

    @Test
    fun dueAndOverdueListsAreFilteredCorrectly() {
        val today = LocalDate.of(2026, 6, 15).toEpochDay()
        val overdue = GardenPlant(id = "old", name = "Old", nextWateringEpochDay = today - 2)
        val due = GardenPlant(id = "due", name = "Due", nextWateringEpochDay = today)
        val later = GardenPlant(id = "later", name = "Later", nextWateringEpochDay = today + 3)
        assertEquals(listOf(due), GardenCalendarRules.plantsDueOn(listOf(later, due, overdue), today))
        assertEquals(listOf(overdue), GardenCalendarRules.overduePlants(listOf(later, due, overdue), today))
    }

    @Test
    fun expectedHarvestCalendarFiltersAndSortsWithinDateRange() {
        val plants = listOf(GardenPlant(name = "Later", expectedHarvestEpochDay = 30), GardenPlant(name = "Tomato", expectedHarvestEpochDay = 20), GardenPlant(name = "Basil", expectedHarvestEpochDay = 20), GardenPlant(name = "Unscheduled"))
        assertEquals(listOf("Basil", "Tomato"), GardenCalendarRules.plantsExpectedHarvestOn(plants, 20).map { it.name })
        assertEquals(listOf("Basil", "Tomato", "Later"), GardenCalendarRules.upcomingHarvests(plants, 20, 30).map { it.name })
    }

    @Test
    fun duePlantsAreSortedByName() {
        val day = 21000L
        val plants = listOf(
            GardenPlant(name = "Tomato", nextWateringEpochDay = day),
            GardenPlant(name = "Basil", nextWateringEpochDay = day),
        )
        assertEquals("Basil", GardenCalendarRules.plantsDueOn(plants, day).first().name)
    }
    @Test fun agendaCombinesWateringHarvestCareTasksAndIrrigation() {
        val start = LocalDate.of(2026, 6, 15).toEpochDay()
        val plants = listOf(GardenPlant(name = "Tomato", nextWateringEpochDay = start, wateringIntervalDays = 7, expectedHarvestEpochDay = start + 5))
        val reminders = listOf(GardenCareReminder(gardenId = "g", title = "Feed", dueEpochDay = start + 2))
        val tasks = listOf(DachaTask(gardenId = "g", title = "Repair fence", dueEpochDay = start + 3), DachaTask(gardenId = "g", title = "Done", dueEpochDay = start + 1, completed = true))
        val systems = listOf(IrrigationSystem(gardenId = "g", name = "Drip", scheduleDays = "MON,WED", startTime = "08:00"))
        val agenda = GardenCalendarRules.agenda(plants, reminders, tasks, systems, start, start + 7)
        assertTrue(agenda.any { it.kind == "WATERING" && it.epochDay == start })
        assertTrue(agenda.any { it.kind == "HARVEST" && it.epochDay == start + 5 })
        assertTrue(agenda.any { it.kind == "CARE" && it.title == "Feed" })
        assertTrue(agenda.any { it.kind == "TASK" && it.title == "Repair fence" })
        assertTrue(agenda.none { it.title == "Done" })
        assertTrue(agenda.any { it.kind == "IRRIGATION" && it.epochDay == start + 2 })
        assertEquals(agenda.sortedBy { it.epochDay }, agenda)
    }

    @Test fun agendaExpandsRepeatingCareRemindersAndSkipsDisabledOnes() {
        val start = LocalDate.of(2026, 6, 15).toEpochDay()
        val reminders = listOf(GardenCareReminder(gardenId = "g", title = "Weekly", dueEpochDay = start - 7, repeatIntervalDays = 7),
            GardenCareReminder(gardenId = "g", title = "Disabled", dueEpochDay = start, enabled = false))
        val agenda = GardenCalendarRules.agenda(emptyList(), reminders, emptyList(), emptyList(), start, start + 14)
        assertEquals(listOf(start, start + 7, start + 14), agenda.map { it.epochDay })
        assertTrue(agenda.all { it.title == "Weekly" })
    }

}
