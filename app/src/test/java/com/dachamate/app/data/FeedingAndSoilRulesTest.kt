package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedingAndSoilRulesTest {
    @Test
    fun feedingGuidanceExistsForOfflinePlantLibrary() {
        assertTrue(PlantFeedingKnowledgeBase.find("tomato") != null)
        assertTrue(PlantFeedingKnowledgeBase.find("carrot") != null)
        assertNull(PlantFeedingKnowledgeBase.find("unknown"))
    }

    @Test
    fun soilPhIsAcceptedOnlyWithinValidRange() {
        val valid = SoilProfileRules.normalize(SoilProfile(gardenId = "garden-default", zoneName = "North", ph = 6.5))
        assertEquals(6.5, valid.ph!!, 0.001)
        val invalidLow = SoilProfileRules.normalize(SoilProfile(gardenId = "garden-default", zoneName = "North", ph = -1.0))
        val invalidHigh = SoilProfileRules.normalize(SoilProfile(gardenId = "garden-default", zoneName = "North", ph = 15.0))
        assertNull(invalidLow.ph)
        assertNull(invalidHigh.ph)
    }

    @Test
    fun soilNotesAndNamesAreBounded() {
        val profile = SoilProfileRules.normalize(
            SoilProfile(
                gardenId = "",
                zoneName = "Z".repeat(60),
                texture = "T".repeat(100),
                notes = "N".repeat(1200),
            ),
        )
        assertEquals("garden-default", profile.gardenId)
        assertEquals(40, profile.zoneName.length)
        assertEquals(80, profile.texture.length)
        assertEquals(1000, profile.notes.length)
    }
}
