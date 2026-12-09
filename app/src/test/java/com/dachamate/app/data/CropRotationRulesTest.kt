package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CropRotationRulesTest {
    @Test
    fun identifiesCommonCropFamilies() {
        assertEquals("SOLANACEAE", CropRotationRules.familyForCrop("Tomato"))
        assertEquals("BRASSICACEAE", CropRotationRules.familyForCrop("cabbage"))
        assertEquals("APIACEAE", CropRotationRules.familyForCrop("Dill"))
        assertEquals(null, CropRotationRules.familyForCrop("Unknown crop"))
    }

    @Test
    fun warnsWhenSameFamilyWasGrownInSameZoneRecently() {
        val previous = CropRotationRecord(id = "old", gardenId = "g", zoneId = "z1", zoneName = "North", cropName = "Potato", cropFamily = "SOLANACEAE", year = 2025)
        val current = CropRotationRecord(id = "new", gardenId = "g", zoneId = "z1", zoneName = "North", cropName = "Tomato", cropFamily = "SOLANACEAE", year = 2026)
        assertTrue(CropRotationRules.hasRecentSameFamily(current, listOf(previous, current)))
    }

    @Test
    fun doesNotWarnForDifferentZoneFamilyOrOldRecords() {
        val current = CropRotationRecord(id = "new", gardenId = "g", zoneId = "z1", zoneName = "North", cropName = "Tomato", cropFamily = "SOLANACEAE", year = 2026)
        val differentZone = current.copy(id = "other", zoneId = "z2", year = 2025)
        val differentFamily = current.copy(id = "family", cropFamily = "APIACEAE", year = 2025)
        val old = current.copy(id = "old", year = 2020)
        assertFalse(CropRotationRules.hasRecentSameFamily(current, listOf(differentZone, differentFamily, old)))
    }
}
