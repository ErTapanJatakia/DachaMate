package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GardenPurchaseOrderRulesTest {
    private val today = LocalDate.of(2026, 12, 30).toEpochDay()
    private val plan = listOf(
        GardenRestockPlanItem(
            itemName = "Compost",
            category = "SOIL",
            unit = "kg",
            currentQuantity = 2.0,
            minimumQuantity = 10.0,
            suggestedQuantity = 8.0,
            affectedLots = 2,
            expiredLots = 1,
        ),
        GardenRestockPlanItem(
            itemName = "Tomato seeds",
            category = "SEEDS",
            unit = "packs",
            currentQuantity = 0.0,
            minimumQuantity = 3.0,
            suggestedQuantity = 3.0,
            affectedLots = 1,
            expiredLots = 0,
        ),
    )

    @Test
    fun createsGardenScopedDraftFromConsolidatedRestockPlan() {
        val order = GardenPurchaseOrderRules.createDraft(
            gardenId = " north ",
            plan = plan,
            createdEpochDay = today,
            supplier = " Local nursery ",
            notes = " Spring restock ",
        )!!

        assertEquals("north", order.gardenId)
        assertEquals("DRAFT", order.status)
        assertEquals("Local nursery", order.supplier)
        assertEquals("Spring restock", order.notes)
        assertEquals(2, order.lines.size)
        assertEquals("Compost", order.lines.first().itemName)
        assertEquals(8.0, order.lines.first().quantity, 0.001)
        assertEquals(2.0, order.lines.first().currentQuantity, 0.001)
        assertEquals(10.0, order.lines.first().minimumQuantity, 0.001)
        assertEquals(1, order.lines.first().expiredLots)
    }

    @Test
    fun equivalentOpenOrderIsIdempotentButCancelledOrderCanBeRecreated() {
        val first = GardenPurchaseOrderRules.createDraft("north", plan, today)!!
        assertTrue(GardenPurchaseOrderRules.hasEquivalentOpenOrder(listOf(first), "north", plan))
        assertNull(GardenPurchaseOrderRules.createDraft("north", plan, today, existing = listOf(first)))

        val cancelled = GardenPurchaseOrderRules.cancel(first)!!
        assertFalse(GardenPurchaseOrderRules.hasEquivalentOpenOrder(listOf(cancelled), "north", plan))
        assertTrue(GardenPurchaseOrderRules.createDraft("north", plan, today, existing = listOf(cancelled)) != null)
    }

    @Test
    fun orderTransitionsRequireDraftAndNeverMutateStock() {
        val draft = GardenPurchaseOrderRules.createDraft("north", plan, today)!!
        val ordered = GardenPurchaseOrderRules.markOrdered(draft)!!
        assertEquals("ORDERED", ordered.status)
        assertEquals(draft.lines, ordered.lines)
        assertEquals(draft.id, ordered.id)
        assertNull(GardenPurchaseOrderRules.markOrdered(ordered))

        val cancelled = GardenPurchaseOrderRules.cancel(ordered)!!
        assertEquals("CANCELLED", cancelled.status)
        assertNull(GardenPurchaseOrderRules.cancel(cancelled))
    }

    @Test
    fun rejectsInvalidGardenDateAndEmptyOrNonPositiveRestockPlans() {
        assertNull(GardenPurchaseOrderRules.createDraft(" ", plan, today))
        assertNull(GardenPurchaseOrderRules.createDraft("north", emptyList(), today))
        assertNull(GardenPurchaseOrderRules.createDraft("north", plan, Long.MAX_VALUE))
        val invalidPlan = listOf(
            GardenRestockPlanItem(
                itemName = "Invalid",
                category = "SUPPLIES",
                unit = "kg",
                currentQuantity = 0.0,
                minimumQuantity = 0.0,
                suggestedQuantity = Double.NaN,
                affectedLots = 1,
                expiredLots = 0,
            ),
        )
        assertNull(GardenPurchaseOrderRules.createDraft("north", invalidPlan, today))
    }

    @Test
    fun openOrderForAnotherGardenDoesNotSuppressReorderDraft() {
        val otherGardenOrder = GardenPurchaseOrderRules.createDraft("south", plan, today)!!
        assertFalse(GardenPurchaseOrderRules.hasEquivalentOpenOrder(listOf(otherGardenOrder), "north", plan))
        assertTrue(GardenPurchaseOrderRules.createDraft("north", plan, today, existing = listOf(otherGardenOrder)) != null)
    }
}
