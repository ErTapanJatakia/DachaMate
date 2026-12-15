package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AssetMaintenanceForecastRulesTest {
    private val today = LocalDate.of(2026, 12, 15).toEpochDay()

    @Test
    fun derivesNextServiceFromLatestCompletedRecurringMaintenance() {
        val tasks = listOf(
            DachaTask(
                id = "old", gardenId = "north", title = "Old boiler service",
                linkedAssetId = "boiler", completed = true, completedEpochDay = today - 400,
                recurrenceIntervalDays = 365,
            ),
            DachaTask(
                id = "recent", gardenId = "north", title = "Recent boiler service",
                linkedAssetId = "boiler", completed = true, completedEpochDay = today - 20,
                recurrenceIntervalDays = 365,
            ),
        )
        val result = AssetMaintenanceForecastRules.summarize(tasks, "north", listOf("boiler"), today).single()
        assertEquals(today - 20, result.lastServiceEpochDay)
        assertEquals(today + 345, result.nextDueEpochDay)
        assertEquals(2, result.completedServiceCount)
        assertEquals(AssetMaintenanceForecastRules.SCHEDULED, result.status)
    }

    @Test
    fun explicitOpenTaskCanBringForecastForwardAndMarkDueSoon() {
        val tasks = listOf(
            DachaTask(
                gardenId = "north", title = "Annual pump service", linkedAssetId = "pump",
                completed = true, completedEpochDay = today - 10, recurrenceIntervalDays = 365,
            ),
            DachaTask(
                gardenId = "north", title = "Inspect pump", linkedAssetId = "pump",
                dueEpochDay = today + 5,
            ),
        )
        val result = AssetMaintenanceForecastRules.summarize(tasks, "north", emptyList(), today).single()
        assertEquals(today + 5, result.nextDueEpochDay)
        assertEquals(1, result.openTaskCount)
        assertEquals(AssetMaintenanceForecastRules.DUE_SOON, result.status)
    }

    @Test
    fun overdueForecastReportsDaysAndDoesNotMixGardens() {
        val tasks = listOf(
            DachaTask(
                gardenId = "north", title = "Boiler service", linkedAssetId = "boiler",
                completed = true, completedEpochDay = today - 400, recurrenceIntervalDays = 365,
            ),
            DachaTask(
                gardenId = "south", title = "South service", linkedAssetId = "boiler",
                completed = true, completedEpochDay = today - 5, recurrenceIntervalDays = 365,
            ),
        )
        val result = AssetMaintenanceForecastRules.summarize(tasks, "north", emptyList(), today).single()
        assertEquals(35L, result.overdueByDays)
        assertEquals(AssetMaintenanceForecastRules.OVERDUE, result.status)
    }

    @Test
    fun includesAssetsWithoutHistoryWithoutInventingDueDates() {
        val result = AssetMaintenanceForecastRules.summarize(emptyList(), "north", listOf("tool", " ", "shed"), today)
        assertEquals(listOf("shed", "tool"), result.map { it.assetId })
        assertTrue(result.all { it.status == AssetMaintenanceForecastRules.NO_SCHEDULE })
        assertTrue(result.all { it.nextDueEpochDay == null && it.lastServiceEpochDay == null })
    }

    @Test
    fun rejectsInvalidScopeDateAndWarningWindow() {
        assertTrue(AssetMaintenanceForecastRules.summarize(emptyList(), " ", listOf("a"), today).isEmpty())
        assertTrue(AssetMaintenanceForecastRules.summarize(emptyList(), "north", listOf("a"), Long.MAX_VALUE).isEmpty())
        assertTrue(AssetMaintenanceForecastRules.summarize(emptyList(), "north", listOf("a"), today, -1).isEmpty())
    }
    @Test
    fun reportsPartsAndLabourCostsAndAvoidsSummingDifferentCurrencies() {
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "Pump repair", linkedAssetId = "pump",
                partsCost = 120.50, labourCost = 80.0, maintenanceCurrency = "INR"),
            DachaTask(gardenId = "north", title = "Pump inspection", linkedAssetId = "pump",
                partsCost = 10.0, labourCost = 20.0, maintenanceCurrency = "INR"),
        )
        val result = AssetMaintenanceForecastRules.summarize(tasks, "north", emptyList(), today).single()
        assertEquals(130.50, result.partsCostTotal!!, 0.001)
        assertEquals(100.0, result.labourCostTotal!!, 0.001)
        assertEquals(230.50, result.maintenanceCostTotal!!, 0.001)
        assertEquals("INR", result.currency)

        val mixed = AssetMaintenanceForecastRules.summarize(
            tasks + tasks.first().copy(id = "usd", maintenanceCurrency = "USD"),
            "north", emptyList(), today,
        ).single()
        assertEquals("MIXED", mixed.currency)
        assertEquals(null, mixed.maintenanceCostTotal)
    }
    @Test
    fun assetConfiguredIntervalUsesLastRecordedServiceWithoutInventingHistory() {
        val asset = HouseholdAsset(
            id = "boiler", gardenId = "north", name = "Boiler", maintenanceIntervalDays = 180,
        )
        val tasks = listOf(
            DachaTask(
                gardenId = "north", title = "Boiler inspection", linkedAssetId = "boiler",
                completed = true, completedEpochDay = today - 170,
            ),
        )
        val forecast = AssetMaintenanceForecastRules.summarize(
            tasks, "north", listOf("boiler"), today, assets = listOf(asset),
        ).single()
        assertEquals(today + 10, forecast.nextDueEpochDay)
        assertEquals(AssetMaintenanceForecastRules.DUE_SOON, forecast.status)

        val noHistory = AssetMaintenanceForecastRules.summarize(
            emptyList(), "north", listOf("boiler"), today, assets = listOf(asset),
        ).single()
        assertEquals(null, noHistory.nextDueEpochDay)
        assertEquals(AssetMaintenanceForecastRules.NO_SCHEDULE, noHistory.status)
    }

}

