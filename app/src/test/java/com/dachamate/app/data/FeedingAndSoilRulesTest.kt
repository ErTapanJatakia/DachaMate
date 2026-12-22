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
    fun soilProfileUpsertPreservesStableIdAndGardenIsolation() {
        val original = SoilProfile(id = "profile-1", gardenId = "north", zoneName = "North bed", ph = 6.2)
        val otherGarden = original.copy(gardenId = "south", zoneName = "South bed")
        val updated = SoilProfileRules.upsert(listOf(original, otherGarden), original.copy(ph = 6.8, notes = "Updated"))
        assertEquals(2, updated.size)
        assertEquals(6.8, updated.first { it.gardenId == "north" }.ph!!, 0.001)
        assertEquals("South bed", updated.first { it.gardenId == "south" }.zoneName)
        assertEquals("profile-1", updated.first { it.gardenId == "north" }.id)
    }

    @Test
    fun soilProfileEditRetainsStableIdAndTestDate() {
        val testDay = java.time.LocalDate.of(2026, 11, 20).toEpochDay()
        val original = SoilProfile(id = "soil-1", gardenId = "north", zoneName = "North bed", ph = 6.4, testedEpochDay = testDay)
        val edited = SoilProfileRules.upsert(listOf(original), original.copy(ph = 6.8, notes = "Reviewed")).single()
        assertEquals("soil-1", edited.id)
        assertEquals(testDay, edited.testedEpochDay)
        assertEquals(6.8, edited.ph!!, 0.001)
    }

    @Test
    fun soilProfileRemovalIsGardenScopedAndBlankScopeIsSafe() {
        val profiles = listOf(
            SoilProfile(id = "same", gardenId = "north", zoneName = "North"),
            SoilProfile(id = "same", gardenId = "south", zoneName = "South"),
        )
        assertEquals(2, SoilProfileRules.remove(profiles, " ", "same").size)
        val remaining = SoilProfileRules.remove(profiles, "north", "same")
        assertEquals(1, remaining.size)
        assertEquals("south", remaining.single().gardenId)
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


    @Test
    fun soilAmendmentsAreNormalizedAndHistoryIsGardenAndProfileScoped() {
        val today = java.time.LocalDate.of(2026, 12, 14).toEpochDay()
        val first = SoilAmendmentRules.normalize(
            SoilAmendment(
                gardenId = " garden-a ",
                soilProfileId = "profile-1",
                zoneId = " zone-1 ",
                material = "  compost  ",
                quantity = 2.5,
                unit = " kg ",
                appliedEpochDay = today,
                notes = "  mixed into topsoil  ",
            ),
        )
        val otherGarden = first.copy(gardenId = "garden-b")
        val otherProfile = first.copy(soilProfileId = "profile-2")
        val history = SoilAmendmentRules.history(
            listOf(first, otherGarden, otherProfile),
            gardenId = "garden-a",
            profileId = "profile-1",
        )
        assertEquals(1, history.size)
        assertEquals("compost", history.single().material)
        assertEquals("kg", history.single().unit)
        assertEquals("mixed into topsoil", history.single().notes)
        assertEquals(2.5, history.single().quantity!!, 0.001)
    }

    @Test
    fun soilAmendmentRejectsNonFiniteOrNonPositiveQuantities() {
        val base = SoilAmendment(gardenId = "g", soilProfileId = "p", material = "compost")
        assertNull(SoilAmendmentRules.normalize(base.copy(quantity = Double.NaN)).quantity)
        assertNull(SoilAmendmentRules.normalize(base.copy(quantity = Double.POSITIVE_INFINITY)).quantity)
        assertNull(SoilAmendmentRules.normalize(base.copy(quantity = -1.0)).quantity)
        assertNull(SoilAmendmentRules.normalize(base.copy(quantity = 0.0)).quantity)
    }

    @Test
    fun soilAmendmentHistoryExcludesInvalidDatesAndBlankMaterials() {
        val validDay = java.time.LocalDate.of(2026, 12, 14).toEpochDay()
        val valid = SoilAmendment(gardenId = "g", soilProfileId = "p", material = "compost", appliedEpochDay = validDay)
        val invalidDate = valid.copy(id = "invalid-date", appliedEpochDay = Long.MAX_VALUE)
        val blankMaterial = valid.copy(id = "blank", material = " ")
        assertEquals(
            listOf(valid.id),
            SoilAmendmentRules.history(listOf(valid, invalidDate, blankMaterial), "g", "p").map { it.id },
        )
    }

    @Test
    fun soilPhTrendComparesOnlyEarlierReadingsForSameGardenAndZone() {
        val older = SoilProfile(id = "old", gardenId = "north", zoneId = "bed-1", ph = 5.8, testedEpochDay = 100)
        val current = SoilProfile(id = "new", gardenId = "north", zoneId = "bed-1", ph = 6.4, testedEpochDay = 200)
        val later = current.copy(id = "future", ph = 7.0, testedEpochDay = 300)
        val otherGarden = older.copy(id = "other", gardenId = "south", testedEpochDay = 150)
        val trend = requireNotNull(SoilProfileTrendRules.compare(listOf(older, later, otherGarden), current))
        assertEquals(5.8, trend.previousPh, 0.001)
        assertEquals(6.4, trend.currentPh, 0.001)
        assertEquals("INCREASED", trend.direction)
    }

    @Test
    fun soilPhTrendRequiresComparableZoneAndValidPhValues() {
        val older = SoilProfile(id = "old", gardenId = "g", zoneName = "North bed", ph = 6.0, testedEpochDay = 10)
        val current = older.copy(id = "new", ph = 6.02, testedEpochDay = 20)
        assertEquals("STABLE", SoilProfileTrendRules.compare(listOf(older), current)?.direction)
        assertNull(SoilProfileTrendRules.compare(listOf(older), current.copy(zoneName = "South bed")))
        assertNull(SoilProfileTrendRules.compare(listOf(older), current.copy(ph = null)))
    }
}
