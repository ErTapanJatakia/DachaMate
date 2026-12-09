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
    fun duePlantsAreSortedByName() {
        val day = 21000L
        val plants = listOf(
            GardenPlant(name = "Tomato", nextWateringEpochDay = day),
            GardenPlant(name = "Basil", nextWateringEpochDay = day),
        )
        assertEquals("Basil", GardenCalendarRules.plantsDueOn(plants, day).first().name)
    }
}
