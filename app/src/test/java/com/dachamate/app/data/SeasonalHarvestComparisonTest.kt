package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class SeasonalHarvestComparisonTest {
    @Test fun comparesSameSeasonAcrossAdjacentYearsAndKeepsUnitsSeparate() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 7, 10).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 15.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 10).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 8.0, unit = "pcs", harvestedEpochDay = LocalDate.of(2026, 7, 11).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Cucumber", quantity = 4.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 12).toEpochDay()),
        )
        val result = GardenAnalyticsRules.compareSeasonalHarvest(records, 2026, "SUMMER")
        val tomatoKg = result.first { it.crop == "Tomato" && it.unit == "kg" }
        assertEquals(10.0, tomatoKg.previousYearQuantity, 0.0)
        assertEquals(15.0, tomatoKg.currentYearQuantity, 0.0)
        assertEquals(50.0, tomatoKg.changePercent!!, 0.001)
        val newUnit = result.first { it.crop == "Tomato" && it.unit == "pcs" }
        assertEquals(0.0, newUnit.previousYearQuantity, 0.0)
        assertNull(newUnit.changePercent)
    }

    @Test fun excludesOtherSeasonsAndInvalidSeasonNames() {
        val record = HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 3.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 10, 1).toEpochDay())
        assertTrueEmpty(GardenAnalyticsRules.compareSeasonalHarvest(listOf(record), 2026, "SPRING"))
        assertTrueEmpty(GardenAnalyticsRules.compareSeasonalHarvest(listOf(record), 2026, "INVALID"))
    }

    private fun assertTrueEmpty(value: List<*>) = org.junit.Assert.assertTrue(value.isEmpty())
}
