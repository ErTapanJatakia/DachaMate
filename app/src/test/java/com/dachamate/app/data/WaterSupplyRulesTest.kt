package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WaterSupplyRulesTest {
    @Test
    fun normalizesSourceTypeAndKeepsCurrentVolumeWithinCapacity() {
        val record = WaterSupplyRules.normalize(
            WaterSupplyRecord(
                gardenId = "",
                name = "  Rain tank  ",
                sourceType = "unknown",
                capacityLitres = 500.0,
                currentLitres = 800.0,
            ),
        )
        assertEquals("Rain tank", record.name)
        assertEquals("garden-default", record.gardenId)
        assertEquals("OTHER", record.sourceType)
        assertEquals(500.0, record.currentLitres, 0.0)
        assertEquals(100, WaterSupplyRules.remainingPercent(record))
    }

    @Test
    fun rejectsInvalidLevelsAndUpdatesDateForValidLevel() {
        val source = WaterSupplyRecord(
            gardenId = "north",
            name = "Well",
            sourceType = "WELL",
            capacityLitres = 1000.0,
            currentLitres = 600.0,
        )
        assertNull(WaterSupplyRules.updateLevel(source, -1.0, 200))
        assertNull(WaterSupplyRules.updateLevel(source, 1001.0, 200))
        val updated = WaterSupplyRules.updateLevel(source, 150.0, 200)
        assertEquals(150.0, updated?.currentLitres ?: -1.0, 0.0)
        assertEquals(200L, updated?.updatedEpochDay)
        assertTrue(WaterSupplyRules.isLow(updated!!))
        assertFalse(WaterSupplyRules.isLow(source))
        val justAboveThreshold = source.copy(currentLitres = 209.0)
        assertFalse(WaterSupplyRules.isLow(justAboveThreshold))
    }

    @Test
    fun calculatesAggregateCapacityAndAvailableWater() {
        val records = listOf(
            WaterSupplyRecord(gardenId = "north", name = "Tank A", capacityLitres = 1000.0, currentLitres = 300.0),
            WaterSupplyRecord(gardenId = "north", name = "Tank B", capacityLitres = 500.0, currentLitres = 250.0),
        )
        assertEquals(1500.0, WaterSupplyRules.totalCapacity(records), 0.0)
        assertEquals(550.0, WaterSupplyRules.totalAvailable(records), 0.0)
    }
}
