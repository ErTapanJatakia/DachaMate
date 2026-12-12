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
    fun soilNotesAndNamesAreBoundedAndGardenIdsAreCanonicalized() {
        val profile = SoilProfileRules.normalize(
            SoilProfile(
                gardenId = " north ",
                zoneId = " Z ".repeat(50),
                zoneName = "Z".repeat(60),
                texture = "T".repeat(100),
                notes = "N".repeat(1200),
            ),
        )
        assertEquals("north", profile.gardenId)
        assertEquals(80, profile.zoneId.length)
        assertEquals(40, profile.zoneName.length)
        assertEquals(80, profile.texture.length)
        assertEquals(1000, profile.notes.length)
    }

    @Test
    fun soilTestDatesAreValidatedBeforePersistedRecordsAreAccepted() {
        assertTrue(SoilProfileRules.isValidEpochDay(20_000L))
        assertTrue(!SoilProfileRules.isValidEpochDay(Long.MAX_VALUE))
        assertTrue(!SoilProfileRules.isValidEpochDay(Long.MIN_VALUE))
    }

    @Test
    fun soilRecordsWithOnlyPhOrOrganicMatterAreMeaningful() {
        assertTrue(SoilProfileRules.hasMeaningfulData(SoilProfile(gardenId = "g", ph = 6.4)))
        assertTrue(SoilProfileRules.hasMeaningfulData(SoilProfile(gardenId = "g", organicMatter = "High")))
        assertTrue(SoilProfileRules.hasMeaningfulData(SoilProfile(gardenId = "g", zoneId = "zone-1")))
        assertTrue(!SoilProfileRules.hasMeaningfulData(SoilProfile(gardenId = "g")))
    }

    @Test
    fun soilPhAssessmentUsesConservativeBilingualBands() {
        assertEquals("strongly-acidic", SoilAssessmentRules.assessPh(5.49)?.band)
        assertEquals("acidic", SoilAssessmentRules.assessPh(5.5)?.band)
        assertEquals("near-neutral", SoilAssessmentRules.assessPh(6.0)?.band)
        assertEquals("near-neutral", SoilAssessmentRules.assessPh(7.5)?.band)
        assertEquals("alkaline", SoilAssessmentRules.assessPh(7.51)?.band)
        assertEquals("strongly-alkaline", SoilAssessmentRules.assessPh(8.51)?.band)
        val neutral = requireNotNull(SoilAssessmentRules.assessPh(6.8))
        assertTrue(neutral.titleEn.isNotBlank() && neutral.titleRu.isNotBlank())
        assertTrue(neutral.guidanceEn.isNotBlank() && neutral.guidanceRu.isNotBlank())
        assertTrue(neutral.cautionEn.isNotBlank() && neutral.cautionRu.isNotBlank())
    }

    @Test
    fun soilPhAssessmentRejectsMissingAndInvalidReadings() {
        assertNull(SoilAssessmentRules.assessPh(null))
        assertNull(SoilAssessmentRules.assessPh(Double.NaN))
        assertNull(SoilAssessmentRules.assessPh(Double.POSITIVE_INFINITY))
        assertNull(SoilAssessmentRules.assessPh(-0.1))
        assertNull(SoilAssessmentRules.assessPh(14.1))
    }

}
