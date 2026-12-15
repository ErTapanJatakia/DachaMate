package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenPurchaseRulesTest {
    @Test
    fun normalizesPurchaseFieldsAndBoundsRemainingStock() {
        val purchase = GardenPurchaseRules.normalize(
            GardenPurchase(
                gardenId = "",
                name = "  Organic compost  ",
                category = " soil ",
                plantName = " Tomato ",
                quantity = 10.0,
                remainingQuantity = 12.0,
                unit = " bags ",
                totalCost = 250.0,
                currency = "inr",
                supplier = " Local nursery ",
            ),
        )
        assertEquals("garden-default", purchase.gardenId)
        assertEquals("Organic compost", purchase.name)
        assertEquals("SOIL", purchase.category)
        assertEquals("Tomato", purchase.plantName)
        assertEquals(10.0, purchase.remainingQuantity, 0.001)
        assertEquals("bags", purchase.unit)
        assertEquals("INR", purchase.currency)
        assertEquals("Local nursery", purchase.supplier)
    }

    @Test
    fun stockStatusDistinguishesAvailableLowExpiredAndDepleted() {
        val today = 20_000L
        val base = GardenPurchase(gardenId = "g", name = "Seeds", quantity = 100.0, remainingQuantity = 100.0)
        assertEquals("AVAILABLE", GardenPurchaseRules.stockStatus(base, today))
        assertEquals("LOW", GardenPurchaseRules.stockStatus(base.copy(remainingQuantity = 20.0), today))
        assertEquals("EXPIRED", GardenPurchaseRules.stockStatus(base.copy(expiryEpochDay = today - 1), today))
        assertEquals("DEPLETED", GardenPurchaseRules.stockStatus(base.copy(remainingQuantity = 0.0, expiryEpochDay = today - 1), today))
    }

    @Test
    fun remainingStockCanBeUpdatedOnlyWithinPurchasedQuantity() {
        val base = GardenPurchase(gardenId = "g", name = "Compost", quantity = 8.0, remainingQuantity = 6.0)
        assertEquals(2.5, GardenPurchaseRules.updateRemaining(base, 2.5)!!.remainingQuantity, 0.001)
        assertNull(GardenPurchaseRules.updateRemaining(base, -1.0))
        assertNull(GardenPurchaseRules.updateRemaining(base, 9.0))
    }

    @Test
    fun consumptionCreatesNegativeMovementAndUpdatesOnlyAvailableStock() {
        val purchase = GardenPurchase(
            gardenId = "g", name = "Tomato feed", plantName = "Tomato",
            quantity = 10.0, remainingQuantity = 8.0, unit = "kg",
            totalCost = 500.0, currency = "INR",
        )
        val result = GardenStockMovementRules.consume(purchase, 2.5, notes = "Used on north bed")!!
        assertEquals(5.5, result.updatedPurchase.remainingQuantity, 0.001)
        assertEquals("CONSUMPTION", result.movement.movementType)
        assertEquals(-2.5, result.movement.quantityChange, 0.001)
        assertEquals("Tomato", result.movement.cropName)
        assertEquals(50.0, result.movement.unitCost, 0.001)
        assertEquals("INR", result.movement.currency)
        assertTrue(GardenStockMovementRules.consume(purchase, 9.0) == null)
        assertTrue(GardenStockMovementRules.consume(purchase, 0.0) == null)
    }

    @Test
    fun stockConsumptionAllowsExpiryDateButRejectsExpiredLots() {
        val expiry = 20_000L
        val purchase = GardenPurchase(
            gardenId = "g", name = "Seed mix", quantity = 10.0, remainingQuantity = 8.0,
            expiryEpochDay = expiry,
        )
        val onExpiryDate = GardenStockMovementRules.consume(purchase, 1.0, occurredEpochDay = expiry)
        assertEquals(7.0, onExpiryDate!!.updatedPurchase.remainingQuantity, 0.001)
        assertNull(GardenStockMovementRules.consume(purchase, 1.0, occurredEpochDay = expiry + 1))
        assertEquals(8.0, purchase.remainingQuantity, 0.001)
    }

    @Test
    fun manualStockCorrectionsCreateSignedAdjustmentMovements() {
        val before = GardenPurchase(gardenId = "g", name = "Compost", quantity = 20.0, remainingQuantity = 12.0)
        val after = GardenPurchaseRules.updateRemaining(before, 15.0)!!
        val increase = GardenStockMovementRules.adjustment(before, after)!!
        assertEquals("ADJUSTMENT", increase.movementType)
        assertEquals(3.0, increase.quantityChange, 0.001)
        val decrease = GardenStockMovementRules.adjustment(after, GardenPurchaseRules.updateRemaining(after, 10.0)!!)!!
        assertEquals(-5.0, decrease.quantityChange, 0.001)
        assertTrue(GardenStockMovementRules.adjustment(after, after) == null)
    }

    @Test
    fun stockConsumptionValuationGroupsByCropAndCurrencyWithoutDoubleCountingExpenses() {
        val movements = listOf(
            GardenStockMovement(gardenId = "g", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 10.0, currency = "INR"),
            GardenStockMovement(gardenId = "g", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -3.0, unit = "kg", cropName = "Tomato", unitCost = 10.0, currency = "INR"),
            GardenStockMovement(gardenId = "g", purchaseId = "p2", itemName = "Seed", movementType = "CONSUMPTION", quantityChange = -4.0, unit = "pcs", cropName = "Carrot", unitCost = 2.0, currency = "INR"),
            GardenStockMovement(gardenId = "g", purchaseId = "p3", itemName = "Tool", movementType = "ADJUSTMENT", quantityChange = -1.0, unit = "pcs", cropName = "Tomato", unitCost = 100.0, currency = "INR"),
            GardenStockMovement(gardenId = "g", purchaseId = "p4", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -1.0, unit = "kg", cropName = "Tomato", unitCost = 10.0, currency = "USD"),
        )
        val result = GardenStockMovementRules.consumptionByCrop(movements)
        assertEquals(3, result.size)
        assertEquals(50.0, result.single { it.crop == "Tomato" && it.currency == "INR" }.consumedValue, 0.001)
        assertEquals(8.0, result.single { it.crop == "Carrot" }.consumedValue, 0.001)
        assertEquals(10.0, result.single { it.currency == "USD" }.consumedValue, 0.001)
    }

    @Test
    fun stockTotalsStaySeparatedByUnitAndIgnoreDepletedRecords() {
        val totals = GardenPurchaseRules.totalRemaining(
            listOf(
                GardenPurchase(gardenId = "g", name = "Compost", quantity = 10.0, remainingQuantity = 4.0, unit = "kg"),
                GardenPurchase(gardenId = "g", name = "Seeds", quantity = 100.0, remainingQuantity = 50.0, unit = "pcs"),
                GardenPurchase(gardenId = "g", name = "Empty bag", quantity = 5.0, remainingQuantity = 0.0, unit = "kg"),
            ),
        )
        assertEquals(4.0, totals["kg"]!!, 0.001)
        assertEquals(50.0, totals["pcs"]!!, 0.001)
        assertFalse("litres" in totals)
    }
    @Test
    fun invalidDatesAreNormalizedAndInvalidCurrentDateHasUnknownStatus() {
        val purchase = GardenPurchase(
            gardenId = "g", name = "Seeds", quantity = 5.0,
            purchasedEpochDay = Long.MAX_VALUE, expiryEpochDay = Long.MIN_VALUE,
        )
        val normalized = GardenPurchaseRules.normalize(purchase)
        assertTrue(GardenPurchaseRules.isValidEpochDay(normalized.purchasedEpochDay))
        assertNull(normalized.expiryEpochDay)
        assertEquals("UNKNOWN", GardenPurchaseRules.stockStatus(normalized, Long.MAX_VALUE))
        assertEquals("AVAILABLE", GardenPurchaseRules.stockStatus(normalized, 20_000L))
    }

    @Test
    fun stockExpiryBoundaryIsInclusiveOnExpiryDay() {
        val purchase = GardenPurchase(gardenId = "g", name = "Seeds", quantity = 5.0, expiryEpochDay = 20_000L)
        assertEquals("AVAILABLE", GardenPurchaseRules.stockStatus(purchase, 20_000L))
        assertEquals("EXPIRED", GardenPurchaseRules.stockStatus(purchase, 20_001L))
    }

    @Test
    fun stockMovementsRejectUnsupportedDatesAndNormalizeGardenScope() {
        val invalid = GardenStockMovement(
            gardenId = " north ",
            purchaseId = "p1",
            itemName = "Compost",
            movementType = "CONSUMPTION",
            quantityChange = -1.0,
            unit = "kg",
            occurredEpochDay = Long.MAX_VALUE,
        )
        assertNull(GardenStockMovementRules.normalize(invalid))

        val valid = GardenStockMovementRules.normalize(invalid.copy(occurredEpochDay = 20_000L))
        assertEquals("north", valid!!.gardenId)
        assertEquals(20_000L, valid.occurredEpochDay)
    }

    @Test
    fun consumptionRejectsInvalidMovementDatesWithoutChangingStock() {
        val purchase = GardenPurchase(gardenId = "g", name = "Compost", quantity = 10.0, remainingQuantity = 8.0)
        assertNull(GardenStockMovementRules.consume(purchase, 2.0, occurredEpochDay = Long.MAX_VALUE))
        assertEquals(8.0, purchase.remainingQuantity, 0.001)
    }

    @Test
    fun purchaseAlertsAreGardenScopedPrioritizedAndIncludeRestockQuantities() {
        val today = 20_000L
        val records = listOf(
            GardenPurchase(id = "soon", gardenId = "north", name = "Seed trays", quantity = 10.0, remainingQuantity = 8.0, expiryEpochDay = today + 7),
            GardenPurchase(id = "low", gardenId = "north", name = "Compost", quantity = 20.0, remainingQuantity = 3.0, unit = "kg"),
            GardenPurchase(id = "expired", gardenId = "north", name = "Old feed", quantity = 5.0, remainingQuantity = 2.0, expiryEpochDay = today - 1),
            GardenPurchase(id = "empty", gardenId = "north", name = "Empty seed", quantity = 10.0, remainingQuantity = 0.0),
            GardenPurchase(id = "other", gardenId = "south", name = "Other garden", quantity = 10.0, remainingQuantity = 1.0),
            GardenPurchase(id = "healthy", gardenId = "north", name = "Healthy stock", quantity = 10.0, remainingQuantity = 9.0),
        )
        val alerts = GardenPurchaseRules.alerts(records, " north ", today)
        assertEquals(listOf("expired", "empty", "low", "soon"), alerts.map { it.purchaseId })
        assertEquals("EXPIRED", alerts[0].status)
        assertEquals("DEPLETED", alerts[1].status)
        assertEquals("LOW", alerts[2].status)
        assertEquals(17.0, alerts[2].suggestedRestockQuantity, 0.001)
        assertEquals("EXPIRING_SOON", alerts[3].status)
        assertEquals(7L, alerts[3].expiryDaysRemaining)
        assertTrue(alerts.none { it.purchaseId == "other" || it.purchaseId == "healthy" })
    }

    @Test
    fun replenishmentPlanAggregatesMatchingLotsAndHonoursCustomMinimums() {
        val records = listOf(
            GardenPurchase(id = "a", gardenId = "g1", name = "Compost", category = "SOIL", quantity = 20.0, remainingQuantity = 2.0, unit = "kg"),
            GardenPurchase(id = "b", gardenId = "g1", name = " compost ", category = "SOIL", quantity = 10.0, remainingQuantity = 8.0, unit = "kg"),
            GardenPurchase(id = "c", gardenId = "g2", name = "Compost", category = "SOIL", quantity = 100.0, remainingQuantity = 0.0, unit = "kg"),
        )
        val plan = GardenPurchaseRules.replenishmentPlan(records, "g1", 20_000L, mapOf("a" to 5.0, "b" to 13.0))
        val item = plan.single()
        assertEquals("Compost", item.itemName)
        assertEquals(10.0, item.currentQuantity, 0.001)
        assertEquals(18.0, item.minimumQuantity, 0.001)
        assertEquals(8.0, item.suggestedQuantity, 0.001)
    }

    @Test
    fun replenishmentPlanCountsExpiredLotsAsUnusableAndNeverCrossesGardens() {
        val today = 20_000L
        val records = listOf(
            GardenPurchase(id = "expired", gardenId = "g1", name = "Seed mix", quantity = 10.0, remainingQuantity = 8.0, unit = "kg", expiryEpochDay = today - 1),
            GardenPurchase(id = "valid", gardenId = "g1", name = "Seed mix", quantity = 10.0, remainingQuantity = 1.0, unit = "kg", expiryEpochDay = today + 20),
            GardenPurchase(id = "other", gardenId = "g2", name = "Seed mix", quantity = 100.0, remainingQuantity = 0.0, unit = "kg"),
        )
        val item = GardenPurchaseRules.replenishmentPlan(records, "g1", today).single()
        assertEquals(1.0, item.currentQuantity, 0.001)
        assertEquals(4.0, item.minimumQuantity, 0.001)
        assertEquals(3.0, item.suggestedQuantity, 0.001)
        assertEquals(1, item.expiredLots)
        val forced = GardenPurchaseRules.replenishmentPlan(records, "g1", today, mapOf("expired" to 10.0, "valid" to 2.0)).single()
        assertEquals(11.0, forced.suggestedQuantity, 0.001)
    }

    @Test
    fun replenishmentPlanRejectsInvalidScopeDateAndThresholdFraction() {
        val purchase = GardenPurchase(gardenId = "g", name = "Seeds", quantity = 10.0, remainingQuantity = 0.0)
        assertTrue(GardenPurchaseRules.replenishmentPlan(listOf(purchase), " ", 20_000L).isEmpty())
        assertTrue(GardenPurchaseRules.replenishmentPlan(listOf(purchase), "g", Long.MAX_VALUE).isEmpty())
        assertTrue(GardenPurchaseRules.replenishmentPlan(listOf(purchase), "g", 20_000L, defaultMinimumFraction = Double.NaN).isEmpty())
    }

    @Test
    fun purchaseAlertsValidateDateHorizonAndThreshold() {
        val purchase = GardenPurchase(gardenId = "g", name = "Seeds", quantity = 10.0, remainingQuantity = 1.0)
        assertTrue(GardenPurchaseRules.alerts(listOf(purchase), "g", Long.MAX_VALUE).isEmpty())
        assertTrue(GardenPurchaseRules.alerts(listOf(purchase), "g", 20_000L, expiryWindowDays = 366L).isEmpty())
        assertTrue(GardenPurchaseRules.alerts(listOf(purchase), "g", 20_000L, lowStockThreshold = Double.NaN).isEmpty())
        assertTrue(GardenPurchaseRules.alerts(listOf(purchase), " ", 20_000L).isEmpty())
    }

    @Test fun validNegativeExpiryDaysRemainSupported() {
        val purchase = GardenPurchaseRules.normalize(GardenPurchase(gardenId = "g", name = "Seeds", quantity = 1.0, purchasedEpochDay = 10L, expiryEpochDay = -1L))
        assertEquals(-1L, purchase.expiryEpochDay)
    }

    @Test
    fun remainingStockCanBeScopedToSelectedGarden() {
        val records = listOf(
            GardenPurchase(id = "p1", gardenId = "g1", name = "Compost", quantity = 10.0, remainingQuantity = 4.0, unit = "kg"),
            GardenPurchase(id = "p2", gardenId = "g2", name = "Compost", quantity = 100.0, remainingQuantity = 90.0, unit = "kg"),
            GardenPurchase(id = "p3", gardenId = "g1", name = "Seed trays", quantity = 5.0, remainingQuantity = 2.0, unit = "pcs"),
        )
        assertEquals(94.0, GardenPurchaseRules.totalRemaining(records)["kg"]!!, 0.001)
        val selected = GardenPurchaseRules.totalRemaining(records, gardenId = "g1")
        assertEquals(4.0, selected["kg"]!!, 0.001)
        assertEquals(2.0, selected["pcs"]!!, 0.001)
        assertTrue(GardenPurchaseRules.totalRemaining(records, gardenId = " ").isEmpty())
    }

    @Test
    fun stockConsumptionCanBeScopedToSelectedGarden() {
        val movements = listOf(
            GardenStockMovement(gardenId = "g1", purchaseId = "p1", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 5.0),
            GardenStockMovement(gardenId = "g2", purchaseId = "p2", itemName = "Feed", movementType = "CONSUMPTION", quantityChange = -10.0, unit = "kg", cropName = "Tomato", unitCost = 50.0),
        )
        val selected = GardenStockMovementRules.consumptionByCrop(movements, gardenId = "g1").single()
        assertEquals(10.0, selected.consumedValue, 0.001)
        assertEquals(1, selected.movementCount)
        assertTrue(GardenStockMovementRules.consumptionByCrop(movements, gardenId = "").isEmpty())
    }

    @Test
    fun stockStatusSupportsConfiguredThresholdAndRejectsCorruptQuantities() {
        val purchase = GardenPurchase(
            gardenId = "g", name = "Compost", quantity = 100.0, remainingQuantity = 35.0,
        )
        assertEquals("AVAILABLE", GardenPurchaseRules.stockStatus(purchase, 20_000L))
        assertEquals("LOW", GardenPurchaseRules.stockStatus(purchase, 20_000L, lowStockThreshold = 0.4))
        assertEquals("AVAILABLE", GardenPurchaseRules.stockStatus(purchase, 20_000L, lowStockThreshold = 0.3))
        assertEquals("UNKNOWN", GardenPurchaseRules.stockStatus(purchase, 20_000L, lowStockThreshold = Double.NaN))
        assertEquals("UNKNOWN", GardenPurchaseRules.stockStatus(purchase.copy(quantity = Double.NaN), 20_000L))
        assertEquals("UNKNOWN", GardenPurchaseRules.stockStatus(purchase.copy(remainingQuantity = Double.POSITIVE_INFINITY), 20_000L))
        assertEquals("UNKNOWN", GardenPurchaseRules.stockStatus(purchase.copy(remainingQuantity = 101.0), 20_000L))
    }

    @Test
    fun replenishmentPlanKeepsCategoryAndPhysicalUnitsSeparate() {
        val records = listOf(
            GardenPurchase(id = "soil-kg", gardenId = "g", name = "Compost", category = "SOIL", quantity = 10.0, remainingQuantity = 0.0, unit = "kg"),
            GardenPurchase(id = "soil-bag", gardenId = "g", name = "Compost", category = "SOIL", quantity = 10.0, remainingQuantity = 0.0, unit = "bags"),
            GardenPurchase(id = "feed-kg", gardenId = "g", name = "Compost", category = "FERTILIZER", quantity = 10.0, remainingQuantity = 0.0, unit = "kg"),
        )
        val plan = GardenPurchaseRules.replenishmentPlan(records, "g", 20_000L)
        assertEquals(3, plan.size)
        assertEquals(setOf("SOIL" to "kg", "SOIL" to "bags", "FERTILIZER" to "kg"), plan.map { it.category to it.unit }.toSet())
    }

    @Test
    fun replenishmentPlanKeepsStockUsableOnExpiryDateAndRejectsExpiredStockAfterward() {
        val purchase = GardenPurchase(
            id = "dated", gardenId = "g", name = "Seed mix",
            quantity = 10.0, remainingQuantity = 8.0, unit = "kg", expiryEpochDay = 20_000L,
        )
        val onExpiryDay = GardenPurchaseRules.replenishmentPlan(listOf(purchase), "g", 20_000L)
        assertTrue("Stock remains usable through its expiry date, so no restock is needed", onExpiryDay.isEmpty())
        val afterExpiry = GardenPurchaseRules.replenishmentPlan(listOf(purchase), "g", 20_001L).single()
        assertEquals(0.0, afterExpiry.currentQuantity, 0.001)
        assertEquals(2.0, afterExpiry.minimumQuantity, 0.001)
        assertEquals(2.0, afterExpiry.suggestedQuantity, 0.001)
        assertEquals(1, afterExpiry.expiredLots)
    }

    @Test
    fun replenishmentPlanIgnoresInvalidCustomMinimumAndUsesDefaultThreshold() {
        val purchase = GardenPurchase(
            id = "lot", gardenId = "g", name = "Compost",
            quantity = 10.0, remainingQuantity = 1.0, unit = "kg",
        )
        val plan = GardenPurchaseRules.replenishmentPlan(
            listOf(purchase), "g", 20_000L,
            minimumByPurchaseId = mapOf("lot" to Double.NaN),
            defaultMinimumFraction = 0.2,
        ).single()
        assertEquals(2.0, plan.minimumQuantity, 0.001)
        assertEquals(1.0, plan.suggestedQuantity, 0.001)
    }

    @Test
    fun configuredStockThresholdIncludesExactBoundaryAndZeroMeansNoLowStock() {
        val purchase = GardenPurchase(
            gardenId = "g", name = "Compost", quantity = 100.0, remainingQuantity = 20.0,
        )
        assertEquals("LOW", GardenPurchaseRules.stockStatus(purchase, 20_000L, lowStockThreshold = 0.2))
        assertEquals("AVAILABLE", GardenPurchaseRules.stockStatus(purchase, 20_000L, lowStockThreshold = 0.0))
        assertEquals("LOW", GardenPurchaseRules.stockStatus(purchase, 20_000L, lowStockThreshold = 1.0))
    }

}
