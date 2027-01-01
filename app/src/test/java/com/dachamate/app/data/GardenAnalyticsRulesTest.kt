package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class GardenAnalyticsRulesTest {
    @Test
    fun harvestYearAndCropAnalyticsIgnoreInvalidDatesAndQuantities() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 2.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = Double.NaN, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 2).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = -5.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 3).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Pepper", quantity = 4.0, unit = "pcs", harvestedEpochDay = Long.MAX_VALUE),
        )
        assertEquals(mapOf(2026 to mapOf("kg" to 2.0)), GardenAnalyticsRules.harvestByYear(records))
        assertEquals(2.0, GardenAnalyticsRules.harvestByCrop(records)["Tomato"]!!["kg"]!!, 0.001)
        // Crop totals are date-independent; the valid Pepper quantity remains in the all-time crop summary.
        assertEquals(4.0, GardenAnalyticsRules.harvestByCrop(records)["Pepper"]!!["pcs"]!!, 0.001)
    }

    @Test
    fun perPlantYieldRejectsBlankGardenAndTrimsGardenAndPlantIdentifiers() {
        val plants = listOf(GardenPlant(id = " plant-1 ", name = "Tomato", gardenId = " garden-a "))
        val records = listOf(
            HarvestRecord(gardenId = " garden-a ", plantId = " plant-1 ", plantName = "Tomato", quantity = 3.0, unit = "kg"),
            HarvestRecord(gardenId = "garden-default", plantId = "default-plant", plantName = "Tomato", quantity = 8.0, unit = "kg"),
        )
        assertTrue(GardenAnalyticsRules.harvestPerPlant(records, plants, "  ").isEmpty())
        val result = GardenAnalyticsRules.harvestPerPlant(records, plants, "garden-a")
        assertEquals(1, result.size)
        assertEquals(3.0, result.single().quantity, 0.001)
    }

    @Test
    fun seasonalComparisonsRejectInvalidYearAndExcludeInvalidHarvestValues() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 4.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = Double.POSITIVE_INFINITY, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 6.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 2).toEpochDay()),
        )
        val comparison = GardenAnalyticsRules.compareSeasonalHarvest(records, 2026, "SUMMER").single()
        assertEquals(4.0, comparison.previousYearQuantity, 0.001)
        assertEquals(6.0, comparison.currentYearQuantity, 0.001)
        assertTrue(GardenAnalyticsRules.compareSeasonalHarvest(records, 1, "SUMMER").isEmpty())
        assertTrue(GardenAnalyticsRules.compareSeasonalHarvest(records, 2026, "MONSOON").isEmpty())
        assertTrue(GardenAnalyticsRules.compareSeasonalHarvestByBed(records, 1, "SUMMER").isEmpty())
    }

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
    fun expensesGroupByCategoryAndCurrencyWithoutCombiningCurrencies() {
        val records = listOf(
            GardenExpense(gardenId = "g", description = "Seed", category = "SUPPLIES", amount = 50.0, currency = "INR"),
            GardenExpense(gardenId = "g", description = "Soil", category = "SUPPLIES", amount = 20.0, currency = "INR"),
            GardenExpense(gardenId = "g", description = "Repair", category = "PROPERTY", amount = 100.0, currency = "INR"),
            GardenExpense(gardenId = "g", description = "Tool", category = "SUPPLIES", amount = 5.0, currency = "USD"),
        )
        val totals = GardenAnalyticsRules.expensesByCategory(records)
        assertEquals(75.0, totals["SUPPLIES"]!!, 0.001)
        assertEquals(100.0, totals["PROPERTY"]!!, 0.001)
        assertEquals(170.0, GardenAnalyticsRules.expensesByCurrency(records)["INR"]!!, 0.001)
        assertEquals(5.0, GardenAnalyticsRules.expensesByCurrency(records)["USD"]!!, 0.001)
    }

    @Test
    fun seedUsageAggregatesSowingAndGerminationByCrop() {
        val summaries = GardenAnalyticsRules.seedUsageByCrop(
            listOf(
                SeedBatch(gardenId = "g", plantName = "Tomato", quantity = 100, sownCount = 20, germinatedCount = 15),
                SeedBatch(gardenId = "g", plantName = "Tomato", quantity = 50, sownCount = 10, germinatedCount = 8),
                SeedBatch(gardenId = "g", plantName = "Carrot", quantity = 200, sownCount = 40, germinatedCount = 20),
            ),
        )
        val tomato = summaries.single { it.crop == "Tomato" }
        assertEquals(150, tomato.seedCount)
        assertEquals(30, tomato.sownCount)
        assertEquals(23, tomato.germinatedCount)
        assertEquals(76, tomato.germinationPercent)
    }

    @Test
    fun irrigationWaterUsageGroupsByMonthAndYear() {
        val runs = listOf(
            IrrigationRun(gardenId = "g", systemId = "s", durationMinutes = 10, estimatedLitres = 12.0, recordedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
            IrrigationRun(gardenId = "g", systemId = "s", durationMinutes = 10, estimatedLitres = 8.0, recordedEpochDay = LocalDate.of(2026, 4, 8).toEpochDay()),
            IrrigationRun(gardenId = "g", systemId = "s", durationMinutes = 10, estimatedLitres = 9.0, recordedEpochDay = LocalDate.of(2026, 5, 1).toEpochDay()),
            IrrigationRun(gardenId = "g", systemId = "s", durationMinutes = 10, estimatedLitres = 100.0, recordedEpochDay = LocalDate.of(2025, 4, 1).toEpochDay()),
        )
        val totals = GardenAnalyticsRules.irrigationWaterByMonth(runs, 2026)
        assertEquals(20.0, totals[YearMonth.of(2026, 4)]!!, 0.001)
        assertEquals(9.0, totals[YearMonth.of(2026, 5)]!!, 0.001)
        assertEquals(2, totals.size)
    }

    @Test
    fun resourceSnapshotConsolidatesGardenInputsWithoutMixingCurrenciesOrUnits() {
        val snapshot = GardenAnalyticsRules.resourceUsageSnapshot(
            seeds = listOf(
                SeedBatch(gardenId = "g", plantName = "Tomato", quantity = 100, sownCount = 20, germinatedCount = 15),
                SeedBatch(gardenId = "g", plantName = "Carrot", quantity = 50, sownCount = 10, germinatedCount = 7),
            ),
            irrigationRuns = listOf(
                IrrigationRun(gardenId = "g", systemId = "s", durationMinutes = 10, estimatedLitres = 12.0, recordedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
                IrrigationRun(gardenId = "g", systemId = "s", durationMinutes = 10, estimatedLitres = 8.0, recordedEpochDay = LocalDate.of(2025, 4, 2).toEpochDay()),
            ),
            movements = listOf(
                GardenStockMovement(gardenId = "g", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 15.0, currency = "INR", occurredEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
                GardenStockMovement(gardenId = "g", purchaseId = "p2", itemName = "Seed", movementType = "CONSUMPTION", quantityChange = -5.0, unit = "pcs", cropName = "Carrot", unitCost = 2.0, currency = "USD", occurredEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
            ),
            preservation = listOf(
                PreservationBatch(gardenId = "g", cropName = "Tomato", method = "Freezing", quantity = 3.0, unit = "kg", preservedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
                PreservationBatch(gardenId = "g", cropName = "Carrot", method = "Drying", quantity = 500.0, unit = "g", preservedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
            ),
            year = 2026,
        )
        assertEquals(2, snapshot.seedLots)
        assertEquals(30, snapshot.seedsSown)
        assertEquals(22, snapshot.seedsGerminated)
        assertEquals(1, snapshot.irrigationRuns)
        assertEquals(12.0, snapshot.irrigationLitres, 0.001)
        assertEquals(30.0, snapshot.consumedStockByCurrency["INR"]!!, 0.001)
        assertEquals(10.0, snapshot.consumedStockByCurrency["USD"]!!, 0.001)
        assertEquals(2, snapshot.preservationBatches)
        assertEquals(3.0, snapshot.preservedByMethodAndUnit["Freezing" to "kg"]!!, 0.001)
        assertEquals(500.0, snapshot.preservedByMethodAndUnit["Drying" to "g"]!!, 0.001)
    }

    @Test
    fun resourceSnapshotCalculatesWaterPerHarvestUnitOnlyForSelectedGardenAndYear() {
        val snapshot = GardenAnalyticsRules.resourceUsageSnapshot(
            seeds = emptyList(),
            irrigationRuns = listOf(
                IrrigationRun(gardenId = "g1", systemId = "s1", durationMinutes = 10, estimatedLitres = 24.0, recordedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
                IrrigationRun(gardenId = "g1", systemId = "s1", durationMinutes = 10, estimatedLitres = 40.0, recordedEpochDay = LocalDate.of(2025, 4, 2).toEpochDay()),
                IrrigationRun(gardenId = "g2", systemId = "s2", durationMinutes = 10, estimatedLitres = 900.0, recordedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
            ),
            movements = emptyList(),
            preservation = emptyList(),
            year = 2026,
            gardenId = "g1",
            harvest = listOf(
                HarvestRecord(gardenId = "g1", plantName = "Tomato", quantity = 4.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 6, 1).toEpochDay()),
                HarvestRecord(gardenId = "g1", plantName = "Potato", quantity = 2.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
                HarvestRecord(gardenId = "g1", plantName = "Previous year", quantity = 100.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 7, 1).toEpochDay()),
                HarvestRecord(gardenId = "g2", plantName = "Other garden", quantity = 200.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            ),
        )

        val intensity = snapshot.waterHarvestIntensity!!
        assertEquals("kg", intensity.harvestUnit)
        assertEquals(6.0, intensity.harvestedQuantity, 0.001)
        assertEquals(24.0, intensity.irrigationLitres, 0.001)
        assertEquals(4.0, intensity.litresPerHarvestUnit, 0.001)
    }

    @Test
    fun resourceSnapshotWithMixedUnitsOrNoIrrigationDoesNotInventWaterIntensity() {
        val run = IrrigationRun(
            gardenId = "g1",
            systemId = "s1",
            durationMinutes = 10,
            estimatedLitres = 20.0,
            recordedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay(),
        )
        val mixedUnits = GardenAnalyticsRules.resourceUsageSnapshot(
            seeds = emptyList(),
            irrigationRuns = listOf(run),
            movements = emptyList(),
            preservation = emptyList(),
            year = 2026,
            gardenId = "g1",
            harvest = listOf(
                HarvestRecord(gardenId = "g1", plantName = "Tomato", quantity = 2.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 6, 1).toEpochDay()),
                HarvestRecord(gardenId = "g1", plantName = "Lettuce", quantity = 10.0, unit = "pcs", harvestedEpochDay = LocalDate.of(2026, 6, 2).toEpochDay()),
            ),
        )
        val noIrrigation = GardenAnalyticsRules.resourceUsageSnapshot(
            seeds = emptyList(),
            irrigationRuns = emptyList(),
            movements = emptyList(),
            preservation = emptyList(),
            year = 2026,
            gardenId = "g1",
            harvest = listOf(
                HarvestRecord(gardenId = "g1", plantName = "Tomato", quantity = 2.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 6, 1).toEpochDay()),
            ),
        )

        assertNull(mixedUnits.waterHarvestIntensity)
        assertNull(noIrrigation.waterHarvestIntensity)
    }

    @Test
    fun costPerHarvestUnitRequiresOneCurrencyAndOneHarvestUnit() {
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Seeds", amount = 100.0, currency = "INR"),
            GardenExpense(gardenId = "g", description = "Compost", amount = 50.0, currency = "INR"),
        )
        val harvest = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantName = "Potato", quantity = 5.0, unit = "kg"),
        )
        val summary = GardenAnalyticsRules.costPerHarvestUnit(expenses, harvest)!!
        assertEquals(150.0, summary.totalCost, 0.001)
        assertEquals(15.0, summary.totalHarvest, 0.001)
        assertEquals(10.0, summary.costPerUnit, 0.001)
        assertEquals("INR", summary.currency)
        assertNull(GardenAnalyticsRules.costPerHarvestUnit(expenses + GardenExpense(gardenId = "g", description = "Tool", amount = 5.0, currency = "USD"), harvest))
        assertNull(GardenAnalyticsRules.costPerHarvestUnit(expenses, harvest + HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 10.0, unit = "pcs")))
    }

    @Test
    fun cropCostPerHarvestUnitUsesOnlyExplicitlyAttributedExpenses() {
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Tomato seeds", amount = 100.0, currency = "INR", cropName = "Tomato"),
            GardenExpense(gardenId = "g", description = "Tomato feed", amount = 50.0, currency = "INR", cropName = "tomato"),
            GardenExpense(gardenId = "g", description = "General tools", amount = 500.0, currency = "INR"),
        )
        val harvest = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 15.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantName = "Potato", quantity = 4.0, unit = "kg"),
        )
        val result = GardenAnalyticsRules.cropCostPerHarvestUnit(expenses, harvest)
        assertEquals(1, result.size)
        assertEquals("Tomato", result.single().crop)
        assertEquals(150.0, result.single().totalCost, 0.001)
        assertEquals(10.0, result.single().costPerUnit, 0.001)
        assertEquals("INR", result.single().currency)
    }

    @Test
    fun cropCostAnalyticsRejectsMixedCurrenciesAndMixedHarvestUnits() {
        val tomatoHarvest = listOf(HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg"))
        val mixedCurrency = listOf(
            GardenExpense(gardenId = "g", description = "Seeds", amount = 10.0, currency = "INR", cropName = "Tomato"),
            GardenExpense(gardenId = "g", description = "Feed", amount = 5.0, currency = "USD", cropName = "Tomato"),
        )
        assertTrue(GardenAnalyticsRules.cropCostPerHarvestUnit(mixedCurrency, tomatoHarvest).isEmpty())
        val mixedUnits = tomatoHarvest + HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 3.0, unit = "pcs")
        assertTrue(
            GardenAnalyticsRules.cropCostPerHarvestUnit(
                listOf(GardenExpense(gardenId = "g", description = "Seeds", amount = 10.0, cropName = "Tomato")),
                mixedUnits,
            ).isEmpty(),
        )
    }

    @Test
    fun harvestYieldGroupsByZoneCropAndUnit() {
        val result = GardenAnalyticsRules.harvestByZone(
            listOf(
                HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 2.0, unit = "kg", zoneName = "North bed"),
                HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 3.0, unit = "kg", zoneName = "North bed"),
                HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 4.0, unit = "kg", zoneName = "South bed"),
                HarvestRecord(gardenId = "g", plantName = "Pepper", quantity = 5.0, unit = "pcs"),
            ),
        )
        assertEquals(3, result.size)
        assertEquals(5.0, result.single { it.zoneName == "North bed" }.quantity, 0.001)
        assertEquals("Unassigned", result.single { it.crop == "Pepper" }.zoneName)
    }

    @Test
    fun harvestAnalyticsGroupsByBedAndCalendarMonthWithoutMixingUnits() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 2.0, unit = "kg", bedName = "North", harvestedEpochDay = LocalDate.of(2026, 7, 2).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 3.0, unit = "kg", bedName = "North", harvestedEpochDay = LocalDate.of(2026, 7, 18).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 8.0, unit = "pcs", bedName = "South", harvestedEpochDay = LocalDate.of(2026, 8, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Pepper", quantity = 1.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 4).toEpochDay()),
        )
        val beds = GardenAnalyticsRules.harvestByBed(records)
        assertEquals(5.0, beds.single { it.bedName == "North" }.quantity, 0.001)
        assertEquals("Unassigned", beds.single { it.crop == "Pepper" }.bedName)
        val months = GardenAnalyticsRules.harvestByMonth(records)
        assertEquals(2, months.count { it.yearMonth == YearMonth.of(2026, 7) })
        assertEquals(5.0, months.single { it.crop == "Tomato" }.quantity, 0.001)
        assertEquals(YearMonth.of(2026, 8), months.first().yearMonth)
    }

    @Test
    fun stockConsumptionAnalyticsShowsValuationWithoutCombiningCurrencies() {
        val summaries = GardenAnalyticsRules.stockConsumptionByCrop(
            listOf(
                GardenStockMovement(gardenId = "g", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 15.0, currency = "INR"),
                GardenStockMovement(gardenId = "g", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -1.0, unit = "kg", cropName = "Tomato", unitCost = 15.0, currency = "INR"),
                GardenStockMovement(gardenId = "g", purchaseId = "p2", itemName = "Seed", movementType = "CONSUMPTION", quantityChange = -5.0, unit = "pcs", cropName = "Carrot", unitCost = 2.0, currency = "USD"),
                GardenStockMovement(gardenId = "g", purchaseId = "p3", itemName = "Tool", movementType = "ADJUSTMENT", quantityChange = -1.0, unit = "pcs", cropName = "Tomato", unitCost = 99.0, currency = "INR"),
                GardenStockMovement(gardenId = "g", purchaseId = "p4", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -1.0, unit = "kg", unitCost = 15.0, currency = "INR"),
            ),
        )
        assertEquals(2, summaries.size)
        assertEquals(45.0, summaries.single { it.crop == "Tomato" }.consumedValue, 0.001)
        assertEquals("USD", summaries.single { it.crop == "Carrot" }.currency)
        assertEquals(10.0, summaries.single { it.crop == "Carrot" }.consumedValue, 0.001)
    }

    @Test
    fun fertilizerSpendIsGroupedByCurrency() {
        val records = listOf(
            GardenExpense(gardenId = "g", description = "Compost", category = "FERTILIZER", amount = 20.0),
            GardenExpense(gardenId = "g", description = "Feed", category = "FEEDING", amount = 10.0),
            GardenExpense(gardenId = "g", description = "Repair", category = "PROPERTY", amount = 50.0),
        )
        assertEquals(30.0, GardenAnalyticsRules.fertilizerSpend(records)["INR"]!!, 0.001)
    }

    @Test
    fun produceInventorySeparatesRemainingAndUsedByCropAndUnit() {
        val summaries = GardenAnalyticsRules.produceInventory(
            listOf(
                HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, remainingQuantity = 6.0, unit = "kg"),
                HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 5.0, remainingQuantity = 2.0, unit = "kg"),
                HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 8.0, remainingQuantity = 3.0, unit = "pcs"),
            ),
        )
        val tomato = summaries.single { it.crop == "Tomato" }
        assertEquals(15.0, tomato.harvested, 0.001)
        assertEquals(8.0, tomato.remaining, 0.001)
        assertEquals(7.0, tomato.used, 0.001)
        assertEquals("pcs", summaries.single { it.crop == "Carrot" }.unit)
    }

    @Test
    fun preservationAnalyticsGroupsByMethodAndUnitWithoutMixing() {
        val summaries = GardenAnalyticsRules.preservationByMethod(
            listOf(
                HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 4.0, unit = "kg", storageMethod = "Canning"),
                HarvestRecord(gardenId = "g", plantName = "Pepper", quantity = 2.0, unit = "kg", storageMethod = "Canning"),
                HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 10.0, unit = "pcs", storageMethod = "Canning"),
                HarvestRecord(gardenId = "g", plantName = "Potato", quantity = 3.0, unit = "kg"),
            ),
        )
        assertEquals(2, summaries.size)
        assertEquals(6.0, summaries.single { it.unit == "kg" }.quantity, 0.001)
        assertEquals(2, summaries.single { it.unit == "kg" }.records)
        assertEquals(10.0, summaries.single { it.unit == "pcs" }.quantity, 0.001)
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
    @Test
    fun seasonalHarvestTrendIncludesZeroYieldYearsAndKeepsUnitsSeparate() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 4.0, unit = "kg", harvestedEpochDay = LocalDate.of(2024, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 6.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 8.0, unit = "pcs", harvestedEpochDay = LocalDate.of(2026, 7, 2).toEpochDay()),
            HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 3.0, unit = "kg", harvestedEpochDay = LocalDate.of(2025, 7, 1).toEpochDay()),
        )
        val trend = GardenAnalyticsRules.seasonalHarvestTrend(records, 2024, 2026, "SUMMER")
        val tomatoKg = trend.filter { it.crop == "Tomato" && it.unit == "kg" }.associate { it.year to it.quantity }
        assertEquals(mapOf(2024 to 4.0, 2025 to 0.0, 2026 to 6.0), tomatoKg)
        val tomatoPieces = trend.filter { it.crop == "Tomato" && it.unit == "pcs" }
        assertEquals(3, tomatoPieces.size)
        assertEquals(0.0, tomatoPieces.single { it.year == 2024 }.quantity, 0.001)
        assertEquals(8.0, tomatoPieces.single { it.year == 2026 }.quantity, 0.001)
        val carrotKg = trend.filter { it.crop == "Carrot" && it.unit == "kg" }
        assertEquals(3, carrotKg.size)
        assertEquals(3.0, carrotKg.single { it.year == 2025 }.quantity, 0.001)
    }

    @Test
    fun seasonalHarvestTrendRejectsInvalidWindowsAndSeasons() {
        val records = listOf(HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 2.0, unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()))
        assertTrue(GardenAnalyticsRules.seasonalHarvestTrend(records, 2026, 2025, "SUMMER").isEmpty())
        assertTrue(GardenAnalyticsRules.seasonalHarvestTrend(records, 2026, 2026, "MONSOON").isEmpty())
        assertTrue(GardenAnalyticsRules.seasonalHarvestTrend(records, 2000, 2026, "SUMMER").isEmpty())
    }

    @Test
    fun cropOperationalEconomicsCombinesDirectAndConsumedInputsWithoutDoubleCounting() {
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Pruning", amount = 50.0, currency = "INR", cropName = "Tomato"),
            GardenExpense(gardenId = "g", description = "Purchased feed", amount = 200.0, currency = "INR", cropName = "Tomato", purchaseId = "purchase-feed"),
            GardenExpense(gardenId = "g", description = "General tools", amount = 900.0, currency = "INR"),
        )
        val movements = listOf(
            GardenStockMovement(gardenId = "g", purchaseId = "purchase-feed", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -3.0, unit = "kg", cropName = "Tomato", unitCost = 20.0, currency = "INR"),
            GardenStockMovement(gardenId = "g", purchaseId = "other", itemName = "Tool", movementType = "ADJUSTMENT", quantityChange = -1.0, unit = "pcs", cropName = "Tomato", unitCost = 500.0, currency = "INR"),
        )
        val harvest = listOf(HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg"))
        val summary = GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(expenses, movements, harvest).single()
        assertEquals(50.0, summary.directExpenseCost, 0.001)
        assertEquals(60.0, summary.stockConsumedCost, 0.001)
        assertEquals(110.0, summary.totalCost, 0.001)
        assertEquals(11.0, summary.costPerUnit, 0.001)
        assertEquals("INR", summary.currency)
    }

    @Test
    fun plantOperationalCostsAllocateByTrackedHarvestShareAndLeaveUnlinkedShareUnassigned() {
        val plants = listOf(
            GardenPlant(id = "plant-a", name = "Tomato A", bed = "North", gardenId = "g"),
            GardenPlant(id = "plant-b", name = "Tomato B", bed = "South", gardenId = "g"),
            GardenPlant(id = "other-garden", name = "Tomato C", gardenId = "other"),
        )
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Pruning", amount = 100.0, currency = "INR", cropName = "Tomato"),
            GardenExpense(gardenId = "other", description = "Other garden", amount = 900.0, currency = "INR", cropName = "Tomato"),
        )
        val movements = listOf(
            GardenStockMovement(
                gardenId = "g", purchaseId = "feed", itemName = "Feed", movementType = "CONSUMPTION",
                quantityChange = -5.0, unit = "kg", cropName = "Tomato", unitCost = 10.0, currency = "INR",
            ),
            GardenStockMovement(
                gardenId = "other", purchaseId = "feed-other", itemName = "Feed", movementType = "CONSUMPTION",
                quantityChange = -10.0, unit = "kg", cropName = "Tomato", unitCost = 50.0, currency = "INR",
            ),
        )
        val harvest = listOf(
            HarvestRecord(gardenId = "g", plantId = "plant-a", plantName = "Tomato", quantity = 6.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantId = "plant-b", plantName = "Tomato", quantity = 4.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantId = "", plantName = "Tomato", quantity = 10.0, unit = "kg"),
            HarvestRecord(gardenId = "other", plantId = "other-garden", plantName = "Tomato", quantity = 100.0, unit = "kg"),
        )
        val result = GardenAnalyticsRules.plantOperationalCostPerHarvestUnit(
            expenses, movements, harvest, plants, "g",
        )
        assertEquals(2, result.size)
        val north = result.single { it.plantId == "plant-a" }
        assertEquals("Tomato", north.crop)
        assertEquals("North", north.bedName)
        assertEquals(45.0, north.allocatedTotalCost, 0.001)
        assertEquals(30.0, north.allocatedDirectExpenseCost, 0.001)
        assertEquals(15.0, north.allocatedStockConsumedCost, 0.001)
        assertEquals(7.5, north.costPerHarvestUnit, 0.001)
        assertEquals(30.0, north.allocationSharePercent, 0.001)
        val south = result.single { it.plantId == "plant-b" }
        assertEquals(30.0, south.allocatedTotalCost, 0.001)
        assertEquals(20.0, south.allocationSharePercent, 0.001)
        assertEquals(75.0, result.sumOf { it.allocatedTotalCost }, 0.001)
    }

    @Test
    fun plantOperationalCostsWithholdMixedCurrencyAndMixedUnitAllocations() {
        val plants = listOf(GardenPlant(id = "plant-a", name = "Tomato A", gardenId = "g"))
        val harvest = listOf(
            HarvestRecord(gardenId = "g", plantId = "plant-a", plantName = "Tomato", quantity = 6.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantId = "plant-a", plantName = "Tomato", quantity = 4.0, unit = "pcs"),
        )
        val expenses = listOf(GardenExpense(gardenId = "g", description = "Direct", amount = 10.0, currency = "INR", cropName = "Tomato"))
        assertTrue(GardenAnalyticsRules.plantOperationalCostPerHarvestUnit(
            expenses, emptyList(), harvest, plants, "g",
        ).isEmpty())
        val singleUnitHarvest = listOf(harvest.first())
        val mixedCurrencyMovements = listOf(
            GardenStockMovement(
                gardenId = "g", purchaseId = "p", itemName = "Feed", movementType = "CONSUMPTION",
                quantityChange = -1.0, unit = "kg", cropName = "Tomato", unitCost = 2.0, currency = "USD",
            ),
        )
        assertTrue(GardenAnalyticsRules.plantOperationalCostPerHarvestUnit(
            expenses, mixedCurrencyMovements, singleUnitHarvest, plants, "g",
        ).isEmpty())
        assertTrue(GardenAnalyticsRules.plantOperationalCostPerHarvestUnit(
            expenses, emptyList(), singleUnitHarvest, plants, " ",
        ).isEmpty())
    }

    @Test
    fun cropOperationalEconomicsRejectsMixedCurrenciesAndIncompatibleHarvestUnits() {
        val harvest = listOf(HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg"))
        val directExpenses = listOf(
            GardenExpense(gardenId = "g", description = "Direct", amount = 10.0, currency = "INR", cropName = "Tomato"),
        )
        val mixedCurrencyMovements = listOf(
            GardenStockMovement(gardenId = "g", purchaseId = "p", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -1.0, unit = "kg", cropName = "Tomato", unitCost = 2.0, currency = "USD"),
        )
        assertTrue(GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(directExpenses, mixedCurrencyMovements, harvest).isEmpty())
        val mixedUnits = harvest + HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 4.0, unit = "pcs")
        assertTrue(
            GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(
                listOf(GardenExpense(gardenId = "g", description = "Direct", amount = 10.0, cropName = "Tomato")),
                emptyList(),
                mixedUnits,
            ).isEmpty(),
        )
    }

    @Test
    fun salesRevenueAndEstimatedProfitRequireMatchingCurrencyAndUnit() {
        val operational = listOf(CropOperationalCostSummary("Tomato", 80.0, 20.0, 100.0, 20.0, "kg", "INR", 5.0))
        val harvest = listOf(HarvestRecord(id = "h1", gardenId = "g", plantName = "Tomato", quantity = 20.0, unit = "kg"))
        val sales = listOf(
            HarvestSale(gardenId = "g", harvestRecordId = "h1", cropName = "Tomato", quantity = 4.0, unit = "kg", amount = 60.0),
            HarvestSale(gardenId = "g", harvestRecordId = "h1", cropName = "Tomato", quantity = 2.0, unit = "kg", amount = 35.0),
        )
        val result = GardenAnalyticsRules.cropRevenueAndProfit(sales, harvest, operational).single()
        assertEquals(95.0, result.revenue, 0.001)
        assertEquals(30.0, result.estimatedCost!!, 0.001)
        assertEquals(65.0, result.grossProfit!!, 0.001)
        val mismatch = sales.map { it.copy(currency = "USD") }
        assertNull(GardenAnalyticsRules.cropRevenueAndProfit(mismatch, harvest, operational).single().grossProfit)
    }

    @Test
    fun dashboardSnapshotKeepsCurrenciesSeparateAndValidatesSalesLinks() {
        val harvest = listOf(
            HarvestRecord(id = "h1", gardenId = "g", plantName = "Tomato", quantity = 8.0, unit = "kg"),
            HarvestRecord(id = "h2", gardenId = "g", plantName = "Carrot", quantity = 5.0, unit = "kg"),
        )
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Seeds", category = "SUPPLIES", amount = 40.0, currency = "INR"),
            GardenExpense(gardenId = "g", description = "Tools", category = "SUPPLIES", amount = 10.0, currency = "USD"),
        )
        val sales = listOf(
            HarvestSale(gardenId = "g", harvestRecordId = "h1", cropName = "Tomato", quantity = 2.0, unit = "kg", amount = 30.0, currency = "INR"),
            HarvestSale(gardenId = "g", harvestRecordId = "missing", cropName = "Tomato", quantity = 1.0, unit = "kg", amount = 15.0, currency = "INR"),
            HarvestSale(gardenId = "other", harvestRecordId = "h2", cropName = "Carrot", quantity = 1.0, unit = "kg", amount = 20.0, currency = "USD"),
        )
        val snapshot = GardenAnalyticsRules.dashboardSnapshot(
            plantCount = 12, zoneCount = 3, harvest = harvest, completedTasks = 4, totalTasks = 6,
            irrigationLitres = 125.5, expenses = expenses, sales = sales,
        )
        assertEquals(12, snapshot.plantCount)
        assertEquals(2, snapshot.cropCount)
        assertEquals(13.0, snapshot.harvestedByCropAndUnit.values.sum(), 0.001)
        assertEquals(40.0, snapshot.expensesByCurrency["INR"]!!, 0.001)
        assertEquals(10.0, snapshot.expensesByCurrency["USD"]!!, 0.001)
        assertEquals(30.0, snapshot.revenueByCurrency["INR"]!!, 0.001)
        assertFalse(snapshot.revenueByCurrency.containsKey("USD"))
        assertEquals(125.5, snapshot.irrigationLitres, 0.001)
        assertEquals(4, snapshot.completedTasks)
        assertEquals(66, snapshot.taskCompletionPercent)
        assertEquals(-10.0, snapshot.netByCurrency["INR"]!!, 0.001)
        assertEquals(-10.0, snapshot.netByCurrency["USD"]!!, 0.001)
    }

    @Test
    fun dashboardSnapshotHandlesEmptyTasksAndRevenueOnlyCurrencies() {
        val snapshot = GardenAnalyticsRules.dashboardSnapshot(
            plantCount = -2, zoneCount = 0, harvest = emptyList(), completedTasks = 0, totalTasks = 0,
            irrigationLitres = Double.NaN, expenses = emptyList(),
            sales = emptyList(),
        )
        assertEquals(0, snapshot.taskCompletionPercent)
        assertTrue(snapshot.netByCurrency.isEmpty())
        assertEquals(0.0, snapshot.irrigationLitres, 0.001)
    }

    
    @Test
    fun perPlantYieldUsesExplicitPlantLinksAndKeepsGardensAndUnitsSeparate() {
        val plants = listOf(
            GardenPlant(id = "plant-1", name = "Tomato A", bed = "North", gardenId = "g"),
            GardenPlant(id = "plant-2", name = "Tomato B", bed = "South", gardenId = "g"),
            GardenPlant(id = "plant-other-garden", name = "Tomato C", bed = "North", gardenId = "other"),
        )
        val harvest = listOf(
            HarvestRecord(gardenId = "g", plantId = "plant-1", plantName = "Tomato", quantity = 2.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantId = "plant-1", plantName = "Tomato", quantity = 1.5, unit = "kg"),
            HarvestRecord(gardenId = "g", plantId = "plant-1", plantName = "Tomato", quantity = 4.0, unit = "pcs"),
            HarvestRecord(gardenId = "g", plantId = "plant-2", plantName = "Tomato", quantity = 5.0, unit = "kg"),
            HarvestRecord(gardenId = "other", plantId = "plant-other-garden", plantName = "Tomato", quantity = 9.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantId = "", plantName = "Tomato", quantity = 99.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantId = "missing", plantName = "Tomato", quantity = 88.0, unit = "kg"),
        )
        val result = GardenAnalyticsRules.harvestPerPlant(harvest, plants, "g")
        assertEquals(3, result.size)
        assertEquals(3.5, result.single { it.plantId == "plant-1" && it.unit == "kg" }.quantity, 0.001)
        assertEquals(2, result.single { it.plantId == "plant-1" && it.unit == "kg" }.harvestRecords)
        assertEquals(4.0, result.single { it.plantId == "plant-1" && it.unit == "pcs" }.quantity, 0.001)
        assertEquals("South", result.single { it.plantId == "plant-2" }.bedName)
        assertFalse(result.any { it.plantId == "plant-other-garden" })
    }

    @Test
    fun completedMaintenanceCostsAreReportedPerHarvestUnitWithoutPlannedOrOtherGardenCosts() {
        val tasks = listOf(
            DachaTask(
                gardenId = "g1", title = "Mower service", category = "EQUIPMENT",
                linkedAssetId = "mower", completed = true, partsCost = 80.0,
                labourCost = 120.0, maintenanceCurrency = "INR",
            ),
            DachaTask(
                gardenId = "g1", title = "Shed repair", category = "PROPERTY",
                completed = true, partsCost = 25.0, labourCost = 25.0, maintenanceCurrency = "USD",
            ),
            DachaTask(
                gardenId = "g1", title = "Planned service", category = "EQUIPMENT",
                linkedAssetId = "mower", completed = false, partsCost = 900.0,
                labourCost = 500.0, maintenanceCurrency = "INR",
            ),
            DachaTask(
                gardenId = "g2", title = "Other garden", category = "EQUIPMENT",
                linkedAssetId = "other", completed = true, partsCost = 700.0,
                labourCost = 300.0, maintenanceCurrency = "INR",
            ),
        )
        val harvest = listOf(
            HarvestRecord(gardenId = "g1", plantName = "Tomato", quantity = 100.0, unit = "kg"),
            HarvestRecord(gardenId = "g2", plantName = "Tomato", quantity = 900.0, unit = "kg"),
        )
        val result = GardenAnalyticsRules.maintenanceCostPerHarvestUnit(tasks, harvest, "g1")
        assertEquals(listOf("INR", "USD"), result.map { it.currency })
        val inr = result.first()
        assertEquals(1, inr.completedServiceCount)
        assertEquals(80.0, inr.partsCost, 0.001)
        assertEquals(120.0, inr.labourCost, 0.001)
        assertEquals(200.0, inr.totalMaintenanceCost, 0.001)
        assertEquals(100.0, inr.totalHarvest, 0.001)
        assertEquals(2.0, inr.costPerHarvestUnit, 0.001)
        val usd = result.last()
        assertEquals(50.0, usd.totalMaintenanceCost, 0.001)
        assertEquals(0.5, usd.costPerHarvestUnit, 0.001)
    }

    @Test
    fun maintenanceCostYieldWithholdsMixedHarvestUnitsAndBlankGardenScope() {
        val tasks = listOf(
            DachaTask(
                gardenId = "g", title = "Repair", category = "EQUIPMENT",
                linkedAssetId = "pump", completed = true, partsCost = 10.0,
                maintenanceCurrency = "INR",
            ),
        )
        val mixedHarvest = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantName = "Potato", quantity = 20.0, unit = "pcs"),
        )
        assertTrue(GardenAnalyticsRules.maintenanceCostPerHarvestUnit(tasks, mixedHarvest, "g").isEmpty())
        assertTrue(GardenAnalyticsRules.maintenanceCostPerHarvestUnit(tasks, mixedHarvest, " ").isEmpty())
    }

    @Test
    fun costYieldAnalyticsCanBeScopedToOneGarden() {
        val expenses = listOf(
            GardenExpense(gardenId = "g1", description = "Seeds", amount = 100.0, currency = "INR"),
            GardenExpense(gardenId = "g2", description = "Seeds", amount = 900.0, currency = "INR"),
        )
        val harvest = listOf(
            HarvestRecord(gardenId = "g1", plantName = "Tomato", quantity = 10.0, unit = "kg"),
            HarvestRecord(gardenId = "g2", plantName = "Tomato", quantity = 90.0, unit = "kg"),
        )
        val selected = GardenAnalyticsRules.costPerHarvestUnit(expenses, harvest, gardenId = "g1")
        assertTrue(selected != null)
        assertEquals(100.0, selected!!.totalCost, 0.001)
        assertEquals(10.0, selected.totalHarvest, 0.001)
        assertEquals(10.0, selected.costPerUnit, 0.001)
        assertNull(GardenAnalyticsRules.costPerHarvestUnit(expenses, harvest, gardenId = " "))
    }

    @Test
    fun cropOperationalCostAnalyticsDoesNotMixGardensWithSameCropName() {
        val expenses = listOf(
            GardenExpense(gardenId = "g1", description = "Tomato feed", amount = 20.0, currency = "INR", cropName = "Tomato"),
            GardenExpense(gardenId = "g2", description = "Tomato feed", amount = 800.0, currency = "INR", cropName = "Tomato"),
        )
        val movements = listOf(
            GardenStockMovement(gardenId = "g1", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 5.0),
            GardenStockMovement(gardenId = "g2", purchaseId = "p2", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -10.0, unit = "kg", cropName = "Tomato", unitCost = 50.0),
        )
        val harvest = listOf(
            HarvestRecord(gardenId = "g1", plantName = "Tomato", quantity = 10.0, unit = "kg"),
            HarvestRecord(gardenId = "g2", plantName = "Tomato", quantity = 100.0, unit = "kg"),
        )
        val selected = GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(expenses, movements, harvest, gardenId = "g1").single()
        assertEquals(20.0, selected.directExpenseCost, 0.001)
        assertEquals(10.0, selected.stockConsumedCost, 0.001)
        assertEquals(30.0, selected.totalCost, 0.001)
        assertEquals(3.0, selected.costPerUnit, 0.001)
        assertTrue(GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(expenses, movements, harvest, gardenId = "").isEmpty())
    }

    @Test
    fun resourceUsageSnapshotKeepsAllResourceStreamsInsideSelectedGarden() {
        val snapshot = GardenAnalyticsRules.resourceUsageSnapshot(
            seeds = listOf(
                SeedBatch(gardenId = "g1", plantName = "Tomato", quantity = 10, sownCount = 4, germinatedCount = 3),
                SeedBatch(gardenId = "g2", plantName = "Tomato", quantity = 100, sownCount = 80, germinatedCount = 70),
            ),
            irrigationRuns = listOf(
                IrrigationRun(gardenId = "g1", systemId = "s1", durationMinutes = 5, estimatedLitres = 12.0, recordedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
                IrrigationRun(gardenId = "g2", systemId = "s2", durationMinutes = 5, estimatedLitres = 500.0, recordedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
            ),
            movements = listOf(
                GardenStockMovement(gardenId = "g1", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 5.0, currency = "INR", occurredEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
                GardenStockMovement(gardenId = "g2", purchaseId = "p2", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -10.0, unit = "kg", cropName = "Tomato", unitCost = 50.0, currency = "INR", occurredEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
            ),
            preservation = listOf(
                PreservationBatch(gardenId = "g1", cropName = "Tomato", method = "Freezing", quantity = 2.0, unit = "kg", preservedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
                PreservationBatch(gardenId = "g2", cropName = "Tomato", method = "Drying", quantity = 20.0, unit = "kg", preservedEpochDay = LocalDate.of(2026, 4, 2).toEpochDay()),
            ),
            year = 2026,
            gardenId = "g1",
        )
        assertEquals(1, snapshot.seedLots)
        assertEquals(4, snapshot.seedsSown)
        assertEquals(3, snapshot.seedsGerminated)
        assertEquals(1, snapshot.irrigationRuns)
        assertEquals(12.0, snapshot.irrigationLitres, 0.001)
        assertEquals(10.0, snapshot.consumedStockByCurrency["INR"]!!, 0.001)
        assertEquals(1, snapshot.preservationBatches)
        assertEquals(2.0, snapshot.preservedByMethodAndUnit["Freezing" to "kg"]!!, 0.001)
        assertFalse(snapshot.preservedByMethodAndUnit.containsKey("Drying" to "kg"))
    }


    @Test
    fun annualResourceSnapshotExcludesConsumptionAndPreservationOutsideSelectedYear() {
        val movements = listOf(
            GardenStockMovement(
                gardenId = "g1", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION",
                quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 5.0,
                occurredEpochDay = LocalDate.of(2025, 6, 1).toEpochDay(),
            ),
            GardenStockMovement(
                gardenId = "g1", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION",
                quantityChange = -3.0, unit = "kg", cropName = "Tomato", unitCost = 5.0,
                occurredEpochDay = LocalDate.of(2026, 6, 1).toEpochDay(),
            ),
        )
        val preservation = listOf(
            PreservationBatch(
                gardenId = "g1", cropName = "Tomato", method = "Freezing", quantity = 2.0, unit = "kg",
                preservedEpochDay = LocalDate.of(2025, 7, 1).toEpochDay(),
            ),
            PreservationBatch(
                gardenId = "g1", cropName = "Tomato", method = "Freezing", quantity = 4.0, unit = "kg",
                preservedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay(),
            ),
        )
        val previous = GardenAnalyticsRules.resourceUsageSnapshot(emptyList(), emptyList(), movements, preservation, 2025, "g1")
        val current = GardenAnalyticsRules.resourceUsageSnapshot(emptyList(), emptyList(), movements, preservation, 2026, "g1")
        assertEquals(10.0, previous.consumedStockByCurrency["INR"] ?: 0.0, 0.001)
        assertEquals(15.0, current.consumedStockByCurrency["INR"] ?: 0.0, 0.001)
        assertEquals(2.0, previous.preservedByMethodAndUnit["Freezing" to "kg"]!!, 0.001)
        assertEquals(4.0, current.preservedByMethodAndUnit["Freezing" to "kg"]!!, 0.001)
    }

    @Test
    fun itemConsumptionAnalyticsIsGardenAndCalendarYearScopedAndKeepsUnitsSeparate() {
        val movements = listOf(
            GardenStockMovement(gardenId = "g1", purchaseId = "p1", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", unitCost = 5.0, currency = "INR", occurredEpochDay = LocalDate.of(2026, 3, 1).toEpochDay()),
            GardenStockMovement(gardenId = "g1", purchaseId = "p1", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -3.0, unit = "kg", unitCost = 5.0, currency = "INR", occurredEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            GardenStockMovement(gardenId = "g1", purchaseId = "p2", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -4.0, unit = "bags", unitCost = 2.0, currency = "INR", occurredEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            GardenStockMovement(gardenId = "g2", purchaseId = "p3", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -50.0, unit = "kg", unitCost = 5.0, currency = "INR", occurredEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            GardenStockMovement(gardenId = "g1", purchaseId = "p1", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -20.0, unit = "kg", unitCost = 5.0, currency = "INR", occurredEpochDay = LocalDate.of(2025, 7, 1).toEpochDay()),
        )
        val result = GardenAnalyticsRules.stockConsumptionByItem(movements, 2026, "g1")
        assertEquals(2, result.size)
        val kg = result.first { it.unit == "kg" }
        assertEquals(5.0, kg.consumedQuantity, 0.001)
        assertEquals(25.0, kg.consumedValue, 0.001)
        assertEquals(2, kg.movementCount)
        assertTrue(GardenAnalyticsRules.stockConsumptionByItem(movements, 2026, " ").isEmpty())
    }

    @Test
    fun stockConsumptionAnalyticsSupportsGardenScope() {
        val movements = listOf(
            GardenStockMovement(gardenId = "g1", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 5.0),
            GardenStockMovement(gardenId = "g2", purchaseId = "p2", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -10.0, unit = "kg", cropName = "Tomato", unitCost = 50.0),
        )
        val selected = GardenAnalyticsRules.stockConsumptionByCrop(movements, gardenId = "g1").single()
        assertEquals(10.0, selected.consumedValue, 0.001)
        assertEquals(1, selected.movementCount)
        assertTrue(GardenAnalyticsRules.stockConsumptionByCrop(movements, gardenId = "").isEmpty())
    }

}


class AdvancedResourceAnalyticsRulesTest {
    @Test
    fun preservationValuationUsesOperationalCostBasisWithoutMixingGardens() {
        val batches = listOf(
            PreservationBatch(gardenId = "g1", cropName = "Tomato", method = "Freezing", quantity = 2.0, unit = "kg"),
            PreservationBatch(gardenId = "g1", cropName = "Tomato", method = "Freezing", quantity = 1.0, unit = "kg"),
            PreservationBatch(gardenId = "g2", cropName = "Tomato", method = "Freezing", quantity = 50.0, unit = "kg"),
        )
        val cost = CropOperationalCostSummary(
            crop = "Tomato", directExpenseCost = 20.0, stockConsumedCost = 10.0,
            totalCost = 30.0, totalHarvest = 10.0, harvestUnit = "kg",
            currency = "INR", costPerUnit = 3.0,
        )
        val result = GardenAnalyticsRules.preservationValuation(batches, listOf(cost), "g1").single()
        assertEquals(3.0, result.quantity, 0.001)
        assertEquals(2, result.batches)
        assertEquals(9.0, result.estimatedCostBasis!!, 0.001)
        assertEquals("INR", result.currency)
        assertTrue(GardenAnalyticsRules.preservationValuation(batches, listOf(cost), " ").isEmpty())
    }

    @Test
    fun resourceComparisonKeepsCurrenciesAndPhysicalUnitsSeparate() {
        val previous = ResourceUsageSnapshot(
            seedLots = 2, seedsSown = 10, seedsGerminated = 8,
            irrigationRuns = 3, irrigationLitres = 100.0,
            consumedStockByCurrency = mapOf("INR" to 20.0),
            preservationBatches = 1, preservedByMethodAndUnit = mapOf(("Freezing" to "kg") to 4.0),
        )
        val current = ResourceUsageSnapshot(
            seedLots = 3, seedsSown = 15, seedsGerminated = 10,
            irrigationRuns = 4, irrigationLitres = 150.0,
            consumedStockByCurrency = mapOf("INR" to 30.0, "USD" to 5.0),
            preservationBatches = 2,
            preservedByMethodAndUnit = mapOf(("Freezing" to "kg") to 2.0, ("Drying" to "kg") to 3.0),
        )
        val comparison = GardenAnalyticsRules.compareResourceUsage(2025, previous, 2026, current)
        assertEquals(2025, comparison.previousYear)
        assertEquals(2026, comparison.currentYear)
        assertEquals(50.0, comparison.irrigationLitres.changePercent!!, 0.001)
        assertEquals(50.0, comparison.consumedStockByCurrency["INR"]!!.changePercent!!, 0.001)
        assertTrue(comparison.consumedStockByCurrency["USD"]!!.changePercent == null)
        assertEquals(-50.0, comparison.preservedByMethodAndUnit["Freezing" to "kg"]!!.changePercent!!, 0.001)
        assertTrue(comparison.preservedByMethodAndUnit["Drying" to "kg"]!!.changePercent == null)
    }
}


class CropOperationalCostOverflowTest {
    @Test
    fun withholdsOperationalCostWhenConsumedStockValueOverflows() {
        val harvest = listOf(HarvestRecord(
            id = "h", gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg",
        ))
        val movements = listOf(
            GardenStockMovement(
                gardenId = "g", purchaseId = "purchase-1", itemName = "Fertilizer",
                movementType = "CONSUMPTION", quantityChange = -1.0e308,
                unit = "kg", cropName = "Tomato", unitCost = 10.0,
            ),
        )
        assertTrue(GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(
            emptyList(), movements, harvest, gardenId = "g",
        ).isEmpty())
    }

    @Test
    fun withholdsOperationalCostWhenDirectExpenseTotalsOverflow() {
        val harvest = listOf(HarvestRecord(
            id = "h", gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg",
        ))
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "A", amount = Double.MAX_VALUE * 0.75,
                cropName = "Tomato", currency = "INR"),
            GardenExpense(gardenId = "g", description = "B", amount = Double.MAX_VALUE * 0.75,
                cropName = "Tomato", currency = "INR"),
        )
        assertTrue(GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(
            expenses, emptyList(), harvest, gardenId = "g",
        ).isEmpty())
    }
}

class CropProfitabilityMarginRulesTest {
    @Test
    fun reportsAverageSellingPriceAndGrossMarginWithoutMixingGardenData() {
        val harvest = listOf(
            HarvestRecord(id = "h1", gardenId = "g1", plantName = "Tomato", quantity = 20.0, unit = "kg"),
            HarvestRecord(id = "h2", gardenId = "g2", plantName = "Tomato", quantity = 200.0, unit = "kg"),
        )
        val sales = listOf(
            HarvestSale(gardenId = "g1", harvestRecordId = "h1", cropName = "Tomato", quantity = 4.0, unit = "kg", amount = 60.0),
            HarvestSale(gardenId = "g1", harvestRecordId = "h1", cropName = "Tomato", quantity = 2.0, unit = "kg", amount = 35.0),
            HarvestSale(gardenId = "g2", harvestRecordId = "h2", cropName = "Tomato", quantity = 100.0, unit = "kg", amount = 5_000.0),
        )
        val costs = listOf(
            CropOperationalCostSummary("Tomato", 80.0, 20.0, 100.0, 20.0, "kg", "INR", 5.0),
        )
        val result = GardenAnalyticsRules.cropRevenueAndProfit(sales, harvest, costs, gardenId = "g1").single()
        assertEquals(6.0, result.soldQuantity, 0.001)
        assertEquals(95.0, result.revenue, 0.001)
        assertEquals(15.833333, result.averageSellingPricePerUnit!!, 0.001)
        assertEquals(30.0, result.estimatedCost!!, 0.001)
        assertEquals(65.0, result.grossProfit!!, 0.001)
        assertEquals((65.0 / 95.0) * 100.0, result.grossMarginPercent!!, 0.001)
        assertEquals(5.0, result.breakEvenPricePerUnit!!, 0.001)
        assertEquals(10.833333, result.priceAboveBreakEvenPerUnit!!, 0.001)
        assertTrue(GardenAnalyticsRules.cropRevenueAndProfit(sales, harvest, costs, gardenId = " ").isEmpty())
    }

    @Test
    fun profitabilityWithholdsOverflowedAggregateMetrics() {
        val harvest = listOf(
            HarvestRecord(id = "h1", gardenId = "g", plantName = "Tomato", quantity = 1.0, unit = "kg"),
            HarvestRecord(id = "h2", gardenId = "g", plantName = "Tomato", quantity = 1.0, unit = "kg"),
        )
        val sales = listOf(
            HarvestSale(gardenId = "g", harvestRecordId = "h1", cropName = "Tomato",
                quantity = 1.0, unit = "kg", amount = Double.MAX_VALUE * 0.75),
            HarvestSale(gardenId = "g", harvestRecordId = "h2", cropName = "Tomato",
                quantity = 1.0, unit = "kg", amount = Double.MAX_VALUE * 0.75),
        )
        assertTrue(GardenAnalyticsRules.cropRevenueAndProfit(
            sales, harvest, emptyList(),
        ).isEmpty())
    }

    @Test
    fun grossMarginCanBeNegativeAndIsNotClampedToZero() {
        val harvest = listOf(HarvestRecord(id = "h", gardenId = "g", plantName = "Carrot", quantity = 10.0, unit = "kg"))
        val sales = listOf(HarvestSale(gardenId = "g", harvestRecordId = "h", cropName = "Carrot", quantity = 2.0, unit = "kg", amount = 5.0))
        val costs = listOf(CropOperationalCostSummary("Carrot", 40.0, 10.0, 50.0, 10.0, "kg", "INR", 5.0))
        val result = GardenAnalyticsRules.cropRevenueAndProfit(sales, harvest, costs).single()
        assertEquals(-5.0, result.grossProfit!!, 0.001)
        assertEquals(-100.0, result.grossMarginPercent!!, 0.001)
        assertEquals(5.0, result.breakEvenPricePerUnit!!, 0.001)
        assertEquals(-2.5, result.priceAboveBreakEvenPerUnit!!, 0.001)
    }
    @Test
    fun allocatesSharedGardenOverheadByRevenueWithoutCombiningCurrenciesOrGardens() {
        val harvest = listOf(
            HarvestRecord(id = "tomato-h", gardenId = "g1", plantName = "Tomato", quantity = 20.0, unit = "kg"),
            HarvestRecord(id = "carrot-h", gardenId = "g1", plantName = "Carrot", quantity = 20.0, unit = "kg"),
            HarvestRecord(id = "other-h", gardenId = "g2", plantName = "Tomato", quantity = 10.0, unit = "kg"),
        )
        val sales = listOf(
            HarvestSale(gardenId = "g1", harvestRecordId = "tomato-h", cropName = "Tomato", quantity = 10.0, unit = "kg", amount = 100.0, currency = "INR"),
            HarvestSale(gardenId = "g1", harvestRecordId = "carrot-h", cropName = "Carrot", quantity = 10.0, unit = "kg", amount = 300.0, currency = "INR"),
            HarvestSale(gardenId = "g2", harvestRecordId = "other-h", cropName = "Tomato", quantity = 10.0, unit = "kg", amount = 500.0, currency = "USD"),
        )
        val costs = listOf(
            CropOperationalCostSummary("Tomato", 20.0, 0.0, 20.0, 20.0, "kg", "INR", 2.0),
            CropOperationalCostSummary("Carrot", 30.0, 0.0, 30.0, 20.0, "kg", "INR", 3.0),
        )
        val overhead = listOf(
            GardenExpense(id = "shared", gardenId = "g1", description = "Shared garden utilities", amount = 40.0, currency = "INR"),
            GardenExpense(id = "foreign", gardenId = "g2", description = "Other garden overhead", amount = 90.0, currency = "USD"),
        )
        val result = GardenAnalyticsRules.cropRevenueAndProfit(
            sales, harvest, costs, gardenId = "g1", sharedExpenses = overhead,
        ).associateBy { it.crop }

        assertEquals(10.0, result.getValue("Tomato").sharedOverheadAllocated!!, 0.001)
        assertEquals(30.0, result.getValue("Carrot").sharedOverheadAllocated!!, 0.001)
        assertEquals(30.0, result.getValue("Tomato").estimatedCost!!, 0.001)
        assertEquals(60.0, result.getValue("Carrot").estimatedCost!!, 0.001)
        assertEquals(70.0, result.getValue("Tomato").grossProfit!!, 0.001)
        assertEquals(240.0, result.getValue("Carrot").grossProfit!!, 0.001)
    }

    @Test
    fun doesNotAllocateCropTaggedOrPurchaseLinkedExpensesAsSharedOverhead() {
        val harvest = listOf(HarvestRecord(id = "h", gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg"))
        val sales = listOf(HarvestSale(gardenId = "g", harvestRecordId = "h", cropName = "Tomato", quantity = 5.0, unit = "kg", amount = 100.0))
        val costs = listOf(CropOperationalCostSummary("Tomato", 10.0, 0.0, 10.0, 10.0, "kg", "INR", 1.0))
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Tomato seeds", amount = 50.0, cropName = "Tomato"),
            GardenExpense(gardenId = "g", description = "Linked purchase", amount = 60.0, purchaseId = "purchase-1"),
        )
        val result = GardenAnalyticsRules.cropRevenueAndProfit(sales, harvest, costs, sharedExpenses = expenses).single()
        assertEquals(0.0, result.sharedOverheadAllocated!!, 0.001)
        assertEquals(5.0, result.estimatedCost!!, 0.001)
    }

    @Test
    fun sharedOverheadRequiresAnExplicitGardenScope() {
        val harvest = listOf(
            HarvestRecord(id = "h1", gardenId = "g1", plantName = "Tomato", quantity = 10.0, unit = "kg"),
            HarvestRecord(id = "h2", gardenId = "g2", plantName = "Tomato", quantity = 10.0, unit = "kg"),
        )
        val sales = listOf(
            HarvestSale(gardenId = "g1", harvestRecordId = "h1", cropName = "Tomato", quantity = 5.0, unit = "kg", amount = 100.0),
            HarvestSale(gardenId = "g2", harvestRecordId = "h2", cropName = "Tomato", quantity = 5.0, unit = "kg", amount = 100.0),
        )
        val costs = listOf(CropOperationalCostSummary("Tomato", 10.0, 0.0, 10.0, 10.0, "kg", "INR", 1.0))
        val shared = listOf(
            GardenExpense(gardenId = "g1", description = "Garden A overhead", amount = 20.0),
            GardenExpense(gardenId = "g2", description = "Garden B overhead", amount = 80.0),
        )

        val unscoped = GardenAnalyticsRules.cropRevenueAndProfit(sales, harvest, costs, sharedExpenses = shared)
        assertTrue(unscoped.all { it.sharedOverheadAllocated == 0.0 })

        val scoped = GardenAnalyticsRules.cropRevenueAndProfit(sales, harvest, costs, gardenId = "g1", sharedExpenses = shared)
        assertEquals(20.0, scoped.single().sharedOverheadAllocated!!, 0.001)
    }




}

class CropProfitabilityPeriodRulesTest {
    @Test
    fun profitabilityUsesOnlyEventsInsideInclusivePeriodAndKeepsSaleSourceLinks() {
        val start = LocalDate.of(2026, 6, 1).toEpochDay()
        val end = LocalDate.of(2026, 8, 31).toEpochDay()
        val before = LocalDate.of(2026, 5, 31).toEpochDay()
        val after = LocalDate.of(2026, 9, 1).toEpochDay()
        val harvest = listOf(
            HarvestRecord(id = "tomato-current", gardenId = "g", plantName = "Tomato", quantity = 20.0,
                unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
            HarvestRecord(id = "tomato-old", gardenId = "g", plantName = "Tomato", quantity = 100.0,
                unit = "kg", harvestedEpochDay = before),
            HarvestRecord(id = "other-garden", gardenId = "other", plantName = "Tomato", quantity = 500.0,
                unit = "kg", harvestedEpochDay = LocalDate.of(2026, 7, 1).toEpochDay()),
        )
        val sales = listOf(
            HarvestSale(gardenId = "g", harvestRecordId = "tomato-current", cropName = "Tomato",
                quantity = 4.0, unit = "kg", amount = 80.0, soldEpochDay = LocalDate.of(2026, 7, 10).toEpochDay()),
            HarvestSale(gardenId = "g", harvestRecordId = "tomato-old", cropName = "Tomato",
                quantity = 2.0, unit = "kg", amount = 30.0, soldEpochDay = LocalDate.of(2026, 7, 15).toEpochDay()),
            HarvestSale(gardenId = "g", harvestRecordId = "tomato-current", cropName = "Tomato",
                quantity = 50.0, unit = "kg", amount = 900.0, soldEpochDay = before),
            HarvestSale(gardenId = "g", harvestRecordId = "tomato-current", cropName = "Tomato",
                quantity = 50.0, unit = "kg", amount = 900.0, soldEpochDay = after),
        )
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "In-period crop costs", amount = 20.0,
                cropName = "Tomato", spentEpochDay = LocalDate.of(2026, 7, 5).toEpochDay()),
            GardenExpense(gardenId = "g", description = "Old crop costs", amount = 900.0,
                cropName = "Tomato", spentEpochDay = before),
            GardenExpense(gardenId = "g", description = "Shared overhead", amount = 12.0,
                spentEpochDay = LocalDate.of(2026, 7, 6).toEpochDay()),
            GardenExpense(gardenId = "other", description = "Other garden", amount = 500.0,
                spentEpochDay = LocalDate.of(2026, 7, 6).toEpochDay()),
        )
        val result = GardenAnalyticsRules.cropRevenueAndProfitForPeriod(
            sales, harvest, expenses, emptyList(), "g", start, end,
        ).single()

        assertEquals(6.0, result.soldQuantity, 0.001)
        assertEquals(110.0, result.revenue, 0.001)
        assertEquals(18.0, result.estimatedCost!!, 0.001)
        assertEquals(92.0, result.grossProfit!!, 0.001)
        assertEquals(12.0, result.sharedOverheadAllocated!!, 0.001)
        assertEquals(110.0 / 6.0, result.averageSellingPricePerUnit!!, 0.001)
        assertEquals(3.0, result.breakEvenPricePerUnit!!, 0.001)
        assertEquals((92.0 / 110.0) * 100.0, result.grossMarginPercent!!, 0.001)
        assertEquals((110.0 / 6.0) - 3.0, result.priceAboveBreakEvenPerUnit!!, 0.001)
    }

    @Test
    fun profitabilityPeriodRejectsInvalidScopeAndReversedOrInvalidDates() {
        val sale = HarvestSale(gardenId = "g", harvestRecordId = "h", cropName = "Tomato",
            quantity = 1.0, unit = "kg", amount = 10.0)
        val harvest = listOf(HarvestRecord(id = "h", gardenId = "g", plantName = "Tomato", quantity = 1.0, unit = "kg"))
        assertTrue(GardenAnalyticsRules.cropRevenueAndProfitForPeriod(
            listOf(sale), harvest, emptyList(), emptyList(), " ", 1L, 2L,
        ).isEmpty())
        assertTrue(GardenAnalyticsRules.cropRevenueAndProfitForPeriod(
            listOf(sale), harvest, emptyList(), emptyList(), "g", 2L, 1L,
        ).isEmpty())
        assertTrue(GardenAnalyticsRules.cropRevenueAndProfitForPeriod(
            listOf(sale), harvest, emptyList(), emptyList(), "g", Long.MAX_VALUE, Long.MAX_VALUE,
        ).isEmpty())
    }
}


class CropProfitabilityYearComparisonTest {
    @Test
    fun comparesAdjacentYearsWithoutMixingGardensUnitsOrCurrencies() {
        fun day(year: Int, month: Int, day: Int) = LocalDate.of(year, month, day).toEpochDay()
        val harvest = listOf(
            HarvestRecord(id = "tomato-25", gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg", harvestedEpochDay = day(2025, 7, 1)),
            HarvestRecord(id = "tomato-26", gardenId = "g", plantName = "Tomato", quantity = 10.0, unit = "kg", harvestedEpochDay = day(2026, 7, 1)),
            HarvestRecord(id = "carrot-25", gardenId = "g", plantName = "Carrot", quantity = 10.0, unit = "pcs", harvestedEpochDay = day(2025, 8, 1)),
            HarvestRecord(id = "carrot-26", gardenId = "g", plantName = "Carrot", quantity = 10.0, unit = "pcs", harvestedEpochDay = day(2026, 8, 1)),
            HarvestRecord(id = "foreign", gardenId = "other", plantName = "Tomato", quantity = 100.0, unit = "kg", harvestedEpochDay = day(2026, 7, 1)),
        )
        val sales = listOf(
            HarvestSale(gardenId = "g", harvestRecordId = "tomato-25", cropName = "Tomato", quantity = 5.0, unit = "kg", amount = 100.0, currency = "INR", soldEpochDay = day(2025, 7, 10)),
            HarvestSale(gardenId = "g", harvestRecordId = "tomato-26", cropName = "Tomato", quantity = 5.0, unit = "kg", amount = 150.0, currency = "INR", soldEpochDay = day(2026, 7, 10)),
            HarvestSale(gardenId = "g", harvestRecordId = "carrot-25", cropName = "Carrot", quantity = 5.0, unit = "pcs", amount = 20.0, currency = "USD", soldEpochDay = day(2025, 8, 10)),
            HarvestSale(gardenId = "g", harvestRecordId = "carrot-26", cropName = "Carrot", quantity = 5.0, unit = "pcs", amount = 25.0, currency = "USD", soldEpochDay = day(2026, 8, 10)),
            HarvestSale(gardenId = "other", harvestRecordId = "foreign", cropName = "Tomato", quantity = 50.0, unit = "kg", amount = 900.0, currency = "INR", soldEpochDay = day(2026, 7, 10)),
        )
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Tomato inputs 2025", cropName = "Tomato", amount = 40.0, currency = "INR", spentEpochDay = day(2025, 6, 1)),
            GardenExpense(gardenId = "g", description = "Tomato inputs 2026", cropName = "Tomato", amount = 60.0, currency = "INR", spentEpochDay = day(2026, 6, 1)),
            GardenExpense(gardenId = "g", description = "Carrot inputs 2025", cropName = "Carrot", amount = 10.0, currency = "USD", spentEpochDay = day(2025, 7, 1)),
            GardenExpense(gardenId = "g", description = "Carrot inputs 2026", cropName = "Carrot", amount = 15.0, currency = "USD", spentEpochDay = day(2026, 7, 1)),
        )

        val comparisons = GardenAnalyticsRules.compareCropProfitabilityByYear(
            sales, harvest, expenses, emptyList(), gardenId = "g", currentYear = 2026,
        ).associateBy { it.crop }

        val tomato = comparisons.getValue("Tomato")
        assertEquals("INR", tomato.currency)
        assertEquals("kg", tomato.unit)
        assertEquals(100.0, tomato.previousYearRevenue, 0.001)
        assertEquals(150.0, tomato.currentYearRevenue, 0.001)
        assertEquals(50.0, tomato.revenueChangePercent!!, 0.001)
        assertEquals(80.0, tomato.previousYearGrossProfit!!, 0.001)
        assertEquals(120.0, tomato.currentYearGrossProfit!!, 0.001)
        assertEquals(40.0, tomato.grossProfitChange!!, 0.001)
        assertEquals(80.0, tomato.previousYearGrossMarginPercent!!, 0.001)
        assertEquals(80.0, tomato.currentYearGrossMarginPercent!!, 0.001)

        val carrot = comparisons.getValue("Carrot")
        assertEquals("USD", carrot.currency)
        assertEquals("pcs", carrot.unit)
        assertEquals(20.0, carrot.previousYearRevenue, 0.001)
        assertEquals(25.0, carrot.currentYearRevenue, 0.001)
    }

    @Test
    fun yearComparisonRetainsUnknownCostAsNullAndRejectsInvalidScopeOrYear() {
        val harvest = listOf(HarvestRecord(
            id = "h", gardenId = "g", plantName = "Tomato", quantity = 2.0, unit = "kg",
            harvestedEpochDay = LocalDate.of(2026, 5, 1).toEpochDay(),
        ))
        val sales = listOf(HarvestSale(
            gardenId = "g", harvestRecordId = "h", cropName = "Tomato",
            quantity = 1.0, unit = "kg", amount = 10.0, soldEpochDay = LocalDate.of(2026, 5, 2).toEpochDay(),
        ))
        val result = GardenAnalyticsRules.compareCropProfitabilityByYear(
            sales, harvest, emptyList(), emptyList(), "g", 2026,
        ).single()
        assertEquals(0.0, result.previousYearRevenue, 0.001)
        assertEquals(10.0, result.currentYearRevenue, 0.001)
        assertNull(result.previousYearGrossProfit)
        assertNull(result.currentYearGrossProfit)
        assertNull(result.grossProfitChange)
        assertNull(result.currentYearGrossMarginPercent)
        assertTrue(GardenAnalyticsRules.compareCropProfitabilityByYear(
            sales, harvest, emptyList(), emptyList(), " ", 2026,
        ).isEmpty())
        assertTrue(GardenAnalyticsRules.compareCropProfitabilityByYear(
            sales, harvest, emptyList(), emptyList(), "g", 1,
        ).isEmpty())
    }
}


class AnnualSeedAcquisitionAnalyticsTest {
    @Test
    fun annualSeedAcquisitionUsesOnlyDatedLotsInSelectedGardenAndYear() {
        val seeds = listOf(
            SeedBatch(gardenId = "g1", plantName = "Tomato", quantity = 20, acquiredEpochDay = java.time.LocalDate.of(2025, 2, 1).toEpochDay()),
            SeedBatch(gardenId = "g1", plantName = "Carrot", quantity = 40, acquiredEpochDay = java.time.LocalDate.of(2026, 3, 1).toEpochDay()),
            SeedBatch(gardenId = "g2", plantName = "Potato", quantity = 90, acquiredEpochDay = java.time.LocalDate.of(2026, 4, 1).toEpochDay()),
            SeedBatch(gardenId = "g1", plantName = "Legacy", quantity = 10),
        )
        val previous = GardenAnalyticsRules.resourceUsageSnapshot(seeds, emptyList(), emptyList(), emptyList(), 2025, "g1")
        val current = GardenAnalyticsRules.resourceUsageSnapshot(seeds, emptyList(), emptyList(), emptyList(), 2026, "g1")
        assertEquals(1, previous.seedLotsAcquired)
        assertEquals(20, previous.seedQuantityAcquired)
        assertEquals(1, current.seedLotsAcquired)
        assertEquals(40, current.seedQuantityAcquired)
        val comparison = GardenAnalyticsRules.compareResourceUsage(2025, previous, 2026, current)
        assertEquals(0.0, comparison.seedLotsAcquired.changePercent!!, 0.001)
        assertEquals(100.0, comparison.seedQuantityAcquired.changePercent!!, 0.001)
    }
}
