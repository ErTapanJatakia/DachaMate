package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreservationBatchRulesTest {
    @Test
    fun normalizesAndBoundsPreservationBatchFields() {
        val normalized = PreservationBatchRules.normalize(
            PreservationBatch(gardenId = "", cropName = "  Tomato  ", method = "  Drying  ", quantity = 2.5, unit = " kg ", notes = " note "),
        )
        assertEquals("garden-default", normalized.gardenId)
        assertEquals("Tomato", normalized.cropName)
        assertEquals("Drying", normalized.method)
        assertEquals("kg", normalized.unit)
        assertEquals("note", normalized.notes)
    }

    @Test
    fun rejectsNonPositiveAndNonFiniteQuantities() {
        assertEquals(0.0, PreservationBatchRules.normalize(PreservationBatch(gardenId = "g", cropName = "Tomato", method = "Drying", quantity = Double.NaN, unit = "kg")).quantity, 0.0)
        assertEquals(0.0, PreservationBatchRules.normalize(PreservationBatch(gardenId = "g", cropName = "Tomato", method = "Drying", quantity = -1.0, unit = "kg")).quantity, 0.0)
    }

    @Test
    fun aggregatesByMethodAndUnitWithoutMixingUnits() {
        val totals = PreservationBatchRules.totalsByMethod(listOf(
            PreservationBatch(gardenId = "g", cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg"),
            PreservationBatch(gardenId = "g", cropName = "Apple", method = "Drying", quantity = 500.0, unit = "g"),
            PreservationBatch(gardenId = "g", cropName = "Pepper", method = "Freezing", quantity = 1.0, unit = "kg"),
        ))
        assertEquals(2.0, totals["Drying" to "kg"] ?: Double.NaN, 0.0)
        assertEquals(500.0, totals["Drying" to "g"] ?: Double.NaN, 0.0)
        assertEquals(1.0, totals["Freezing" to "kg"] ?: Double.NaN, 0.0)
        assertTrue(totals.size == 3)
    }
}
