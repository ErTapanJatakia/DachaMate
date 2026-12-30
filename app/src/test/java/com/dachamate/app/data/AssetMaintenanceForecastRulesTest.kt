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
    fun costBreakdownSeparatesCompletedAndPlannedPartsAndLabour() {
        val tasks = listOf(
            DachaTask(id = "done", gardenId = "north", title = "Pump repair", linkedAssetId = "pump",
                completed = true, completedEpochDay = today - 3, partsCost = 120.50,
                labourCost = 80.0, maintenanceCurrency = "INR"),
            DachaTask(id = "planned", gardenId = "north", title = "Pump inspection", linkedAssetId = "pump",
                dueEpochDay = today + 5, partsCost = 10.0, labourCost = 20.0, maintenanceCurrency = "INR"),
        )
        val result = AssetMaintenanceForecastRules.costBreakdowns(tasks, "north", "pump").single()
        assertEquals(1, result.completedTaskCount)
        assertEquals(1, result.plannedTaskCount)
        assertEquals(120.50, result.completedPartsCost, 0.001)
        assertEquals(80.0, result.completedLabourCost, 0.001)
        assertEquals(200.50, result.completedTotal, 0.001)
        assertEquals(10.0, result.plannedPartsCost, 0.001)
        assertEquals(20.0, result.plannedLabourCost, 0.001)
        assertEquals(30.0, result.plannedTotal, 0.001)
    }

    @Test
    fun costBreakdownKeepsCurrenciesAndGardenAssetScopesSeparate() {
        val base = DachaTask(id = "inr", gardenId = "north", title = "Service", linkedAssetId = "pump",
            completed = true, completedEpochDay = today, partsCost = 100.0, maintenanceCurrency = "INR")
        val result = AssetMaintenanceForecastRules.costBreakdowns(
            listOf(base, base.copy(id = "usd", maintenanceCurrency = "USD"),
                base.copy(id = "other-asset", linkedAssetId = "mower"),
                base.copy(id = "other-garden", gardenId = "south")),
            "north", "pump",
        )
        assertEquals(listOf("INR", "USD"), result.map { it.currency })
        assertTrue(result.all { it.completedTotal == 100.0 })
    }

    @Test
    fun costBreakdownSupportsInclusiveDateWindowsAndRejectsInvalidRanges() {
        val tasks = listOf(
            DachaTask(id = "before", gardenId = "north", title = "Before", linkedAssetId = "pump",
                completed = true, completedEpochDay = today - 2, partsCost = 10.0),
            DachaTask(id = "inside", gardenId = "north", title = "Inside", linkedAssetId = "pump",
                completed = true, completedEpochDay = today, partsCost = 20.0),
            DachaTask(id = "after", gardenId = "north", title = "After", linkedAssetId = "pump",
                dueEpochDay = today + 2, partsCost = 30.0),
        )
        val result = AssetMaintenanceForecastRules.costBreakdowns(
            tasks, "north", "pump", today - 1, today + 1,
        ).single()
        assertEquals(20.0, result.completedTotal, 0.001)
        assertTrue(AssetMaintenanceForecastRules.costBreakdowns(
            tasks, "north", "pump", today + 1, today - 1,
        ).isEmpty())
        assertTrue(AssetMaintenanceForecastRules.costBreakdowns(
            tasks, "north", "pump", Long.MAX_VALUE, null,
        ).isEmpty())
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
}



class AssetMaintenanceSuggestionRulesTest {
    private val today = LocalDate.of(2026, 12, 22).toEpochDay()

    @Test
    fun usesLatestCompletedServiceAndDoesNotDuplicateOpenTasks() {
        val assets = listOf(
            HouseholdAsset(id = "pump", gardenId = "north", name = "Water pump", maintenanceIntervalDays = 180),
            HouseholdAsset(id = "mower", gardenId = "north", name = "Mower", maintenanceIntervalDays = 90,
                purchaseEpochDay = today - 100),
        )
        val tasks = listOf(
            DachaTask(id = "old", gardenId = "north", title = "Old pump service", linkedAssetId = "pump",
                completed = true, completedEpochDay = today - 400),
            DachaTask(id = "recent", gardenId = "north", title = "Recent pump service", linkedAssetId = "pump",
                completed = true, completedEpochDay = today - 20),
            DachaTask(id = "open", gardenId = "north", title = "Mower inspection", linkedAssetId = "mower",
                dueEpochDay = today + 10),
        )

        val suggestions = AssetMaintenanceSuggestionRules.suggest(assets, tasks, "north", today)
        assertEquals(1, suggestions.size)
        assertEquals("pump", suggestions.single().assetId)
        assertEquals(today + 160, suggestions.single().dueEpochDay)
        assertEquals(AssetMaintenanceSuggestionRules.BASIS_LAST_SERVICE, suggestions.single().basis)
        assertEquals(false, suggestions.single().overdue)
    }

    @Test
    fun fallsBackToRecordedPurchaseDateAndMarksOverdueSuggestions() {
        val asset = HouseholdAsset(
            id = "generator", gardenId = "north", name = "Generator",
            purchaseEpochDay = today - 400, maintenanceIntervalDays = 365,
        )
        val suggestion = AssetMaintenanceSuggestionRules.suggest(
            listOf(asset), emptyList(), "north", today,
        ).single()
        assertEquals(today - 35, suggestion.dueEpochDay)
        assertEquals(AssetMaintenanceSuggestionRules.BASIS_PURCHASE_DATE, suggestion.basis)
        assertEquals(true, suggestion.overdue)
    }

    @Test
    fun neverInventsDatesOrCrossesGardenBoundaries() {
        val assets = listOf(
            HouseholdAsset(id = "unknown", gardenId = "north", name = "Unknown date", maintenanceIntervalDays = 30),
            HouseholdAsset(id = "south", gardenId = "south", name = "Other garden", purchaseEpochDay = today - 90, maintenanceIntervalDays = 30),
        )
        assertTrue(AssetMaintenanceSuggestionRules.suggest(assets, emptyList(), "north", today).isEmpty())
        assertTrue(AssetMaintenanceSuggestionRules.suggest(assets, emptyList(), " ", today).isEmpty())
        assertTrue(AssetMaintenanceSuggestionRules.suggest(assets, emptyList(), "north", Long.MAX_VALUE).isEmpty())
    }

    @Test
    fun ignoresInvalidIntervalsAndDateOverflow() {
        val assets = listOf(
            HouseholdAsset(id = "bad-interval", gardenId = "north", name = "Bad interval",
                purchaseEpochDay = today, maintenanceIntervalDays = 0),
            HouseholdAsset(id = "overflow", gardenId = "north", name = "Overflow",
                purchaseEpochDay = LocalDate.MAX.toEpochDay(), maintenanceIntervalDays = 365),
        )
        assertTrue(AssetMaintenanceSuggestionRules.suggest(assets, emptyList(), "north", today).isEmpty())
    }
}
