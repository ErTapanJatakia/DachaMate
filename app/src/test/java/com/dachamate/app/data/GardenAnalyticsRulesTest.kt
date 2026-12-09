package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GardenAnalyticsRulesTest {
    @Test
    fun harvestTotalsGroupByYearAndUnit() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 2.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 3.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 10.0, unit = "pcs", harvestedEpochDay = LocalDate.of(2026, 7, 2).toEpochDay()),
        )
        val totals = GardenAnalyticsRules.harvestByYear(records)
        assertEquals(2.0, totals[2025]!!["kg"]!!, 0.001)
        assertEquals(3.0, totals[2026]!!["kg"]!!, 0.001)
        assertEquals(10.0, totals[2026]!!["pcs"]!!, 0.001)
    }

    @Test
    fun expensesGroupByCategory() {
        val records = listOf(
            GardenExpense(gardenId = "g", description = "Seed", category = "SUPPLIES", amount = 50.0),
            GardenExpense(gardenId = "g", description = "Soil", category = "SUPPLIES", amount = 20.0),
            GardenExpense(gardenId = "g", description = "Repair", category = "PROPERTY", amount = 100.0),
        )
        val totals = GardenAnalyticsRules.expensesByCategory(records)
        assertEquals(70.0, totals["SUPPLIES"]!!, 0.001)
        assertEquals(100.0, totals["PROPERTY"]!!, 0.001)
    }

    @Test
    fun seasonalFilterUsesCalendarMonthRanges() {
        val spring = LocalDate.of(2026, 4, 15).toEpochDay()
        val summer = LocalDate.of(2026, 7, 15).toEpochDay()
        assertTrue(GardenAnalyticsRules.isInSeason(spring, 2026, "SPRING"))
        assertFalse(GardenAnalyticsRules.isInSeason(summer, 2026, "SPRING"))
        assertTrue(GardenAnalyticsRules.isInSeason(summer, 2026, "SUMMER"))
    }

    @Test
    fun seasonalHarvestFiltersByYearAndSeason() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 2.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 3.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 10, 1).toEpochDay()),
        )
        assertEquals(listOf("Tomato"), GardenAnalyticsRules.seasonalHarvest(records, 2026, "SUMMER").map { it.plantName })
    }
}
