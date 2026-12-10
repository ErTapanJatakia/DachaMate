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

    @Test fun comparesSeasonalHarvestByBedWithoutCombiningBedsOrUnits() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg", bedName = "North", harvestedEpochDay = LocalDate.of(2025, 7, 10).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 15.0, unit = "kg", bedName = "North", harvestedEpochDay = LocalDate.of(2026, 7, 10).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 5.0, unit = "kg", bedName = "South", harvestedEpochDay = LocalDate.of(2026, 7, 11).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 4.0, unit = "pcs", bedName = "North", harvestedEpochDay = LocalDate.of(2026, 7, 12).toEpochDay()),
        )
        val result = GardenAnalyticsRules.compareSeasonalHarvestByBed(records, 2026, "SUMMER")
        val northKg = result.single { it.bedName == "North" && it.unit == "kg" }
        assertEquals(10.0, northKg.previousYearQuantity, 0.0)
        assertEquals(15.0, northKg.currentYearQuantity, 0.0)
        assertEquals(50.0, northKg.changePercent!!, 0.001)
        assertEquals(0.0, result.single { it.bedName == "South" }.previousYearQuantity, 0.0)
    }

    @Test fun comparesSeasonalHarvestAcrossMultipleYearsWithoutMixingUnits() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 5.0, unit = "kg", harvestedEpochDay = LocalDate.of(2023, 7, 2).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 8.0, unit = "kg", harvestedEpochDay = LocalDate.of(2024, 7, 2).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 3.0, unit = "pcs", harvestedEpochDay = LocalDate.of(2024, 7, 3).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 12.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 7, 2).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 4.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 7, 4).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 99.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 10, 4).toEpochDay()),
        )
        val trend = GardenAnalyticsRules.seasonalHarvestTrend(records, 2023, 2025, "SUMMER")
        assertEquals(9, trend.size)
        val tomatoKg = trend.filter { it.crop == "Tomato" && it.unit == "kg" }.associate { it.year to it.quantity }
        assertEquals(mapOf(2023 to 5.0, 2024 to 8.0, 2025 to 12.0), tomatoKg)
        val tomatoPieces = trend.filter { it.crop == "Tomato" && it.unit == "pcs" }.associate { it.year to it.quantity }
        assertEquals(mapOf(2023 to 0.0, 2024 to 3.0, 2025 to 0.0), tomatoPieces)
        val carrotKg = trend.filter { it.crop == "Carrot" && it.unit == "kg" }.associate { it.year to it.quantity }
        assertEquals(mapOf(2023 to 0.0, 2024 to 0.0, 2025 to 4.0), carrotKg)
        assertEquals(0, GardenAnalyticsRules.seasonalHarvestTrend(records, 2025, 2023, "SUMMER").size)
        assertEquals(0, GardenAnalyticsRules.seasonalHarvestTrend(records, 2023, 2050, "SUMMER").size)
        assertEquals(0, GardenAnalyticsRules.seasonalHarvestTrend(records, 2023, 2025, "INVALID").size)
    }

    @Test fun excludesOtherSeasonsAndInvalidSeasonNames() {
        val record = HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 3.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 10, 1).toEpochDay())
        assertTrueEmpty(GardenAnalyticsRules.compareSeasonalHarvest(listOf(record), 2026, "SPRING"))
        assertTrueEmpty(GardenAnalyticsRules.compareSeasonalHarvest(listOf(record), 2026, "INVALID"))
    }

    private fun assertTrueEmpty(value: List<*>) = org.junit.Assert.assertTrue(value.isEmpty())
}
