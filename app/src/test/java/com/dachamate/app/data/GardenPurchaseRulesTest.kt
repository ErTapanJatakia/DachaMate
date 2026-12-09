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
}
