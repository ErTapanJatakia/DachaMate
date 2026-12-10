package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenCareEventDateIntegrityTest {
    @Test
    fun journalDatesAreValidatedAndValidNegativeEpochDaysArePreserved() {
        assertTrue(GardenCareEventRules.isValidEpochDay(-1L))
        assertTrue(GardenCareEventRules.isValidEpochDay(20_000L))
        assertTrue(!GardenCareEventRules.isValidEpochDay(Long.MAX_VALUE))
        assertTrue(!GardenCareEventRules.isValidEpochDay(Long.MIN_VALUE))
    }

    @Test
    fun eventNormalizationTrimsGardenAndPreservesValidDate() {
        val event = GardenCareEventRules.normalize(
            GardenCareEvent(gardenId = " north ", plantName = " Tomato ", type = "watered", epochDay = -1L),
        )
        assertEquals("north", event.gardenId)
        assertEquals("Tomato", event.plantName)
        assertEquals(-1L, event.epochDay)
        assertEquals("WATERED", event.type)
    }

    @Test
    fun malformedEventDateIsNotAcceptedAsValidHistoricalDate() {
        val event = GardenCareEvent(gardenId = "g", plantName = "Tomato", type = "WATERED", epochDay = Long.MAX_VALUE)
        assertTrue(!GardenCareEventRules.isValidEpochDay(event.epochDay))
        assertTrue(GardenCareEventRules.isValidEpochDay(GardenCareEventRules.normalize(event).epochDay))
    }
}
