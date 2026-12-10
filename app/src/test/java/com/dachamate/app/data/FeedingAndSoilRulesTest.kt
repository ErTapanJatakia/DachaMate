package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedingAndSoilRulesTest {
    @Test
    fun feedingGuidanceExistsForOfflinePlantLibrary() {
        assertTrue(PlantFeedingKnowledgeBase.find("tomato") != null)
        val expectedCropIds = listOf(
            "tomato", "cucumber", "carrot", "potato", "lettuce", "radish", "beetroot",
            "strawberry", "basil", "dill", "onion", "cabbage", "turnip", "parsnip",
            "celery", "leek", "broccoli", "cauliflower", "raspberry", "blackcurrant",
            "pepper", "eggplant", "zucchini", "pumpkin", "garlic", "peas", "spinach",
            "parsley", "beans", "corn",
        )
        expectedCropIds.forEach { cropId ->
            val guide = requireNotNull(PlantFeedingKnowledgeBase.find(cropId)) { "Missing feeding guide for $cropId" }
            assertTrue("Missing English guidance for $cropId", guide.feedingEn.isNotBlank() && guide.timingEn.isNotBlank() && guide.cautionEn.isNotBlank())
            assertTrue("Missing Russian guidance for $cropId", guide.feedingRu.isNotBlank() && guide.timingRu.isNotBlank() && guide.cautionRu.isNotBlank())
        }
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
    @Test
    fun soilTestDatesAreKeptWithinSupportedCalendarRange() {
        val normalized = SoilProfileRules.normalize(
            SoilProfile(gardenId = "g", zoneName = "North", testedEpochDay = Long.MAX_VALUE),
        )
        assertTrue(runCatching { java.time.LocalDate.ofEpochDay(normalized.testedEpochDay) }.isSuccess)
    }
}
