package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedBatchRulesTest {
    @Test
    fun clampsGerminatedCountToSownCount() {
        val batch = SeedBatchRules.normalize(
            SeedBatch(gardenId = "garden-default", plantName = "Tomato", sownCount = 10, germinatedCount = 15),
        )
        assertEquals(10, batch.germinatedCount)
        assertEquals(100, SeedBatchRules.germinationPercent(batch))
    }

    @Test
    fun calculatesPartialGerminationRate() {
        val batch = SeedBatch(gardenId = "garden-default", plantName = "Carrot", sownCount = 20, germinatedCount = 15)
        assertEquals(75, SeedBatchRules.germinationPercent(batch))
    }

    @Test
    fun emptyTestHasZeroGerminationRate() {
        val batch = SeedBatch(gardenId = "garden-default", plantName = "Dill")
        assertEquals(0, SeedBatchRules.germinationPercent(batch))
    }

    @Test
    fun normalizesNamesCountsAndGardenId() {
        val batch = SeedBatchRules.normalize(
            SeedBatch(gardenId = "", plantName = "  Basil  ", quantity = -5, sownCount = -1, germinatedCount = 3),
        )
        assertEquals("garden-default", batch.gardenId)
        assertEquals("Basil", batch.plantName)
        assertEquals(0, batch.quantity)
        assertEquals(0, batch.sownCount)
        assertEquals(0, batch.germinatedCount)
        assertTrue(batch.id.isNotBlank())
    }
    @Test
    fun unknownLegacyAcquisitionDateRemainsUnknownAndInvalidDatesAreDiscarded() {
        val legacy = SeedBatchRules.normalize(SeedBatch(gardenId = "g", plantName = "Tomato"))
        assertEquals(null, legacy.acquiredEpochDay)
        val invalid = SeedBatchRules.normalize(SeedBatch(
            gardenId = "g", plantName = "Tomato", acquiredEpochDay = Long.MAX_VALUE,
        ))
        assertEquals(null, invalid.acquiredEpochDay)
    }

}
