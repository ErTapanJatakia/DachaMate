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
    fun identifiesAllBundledKnowledgebaseCropFamiliesAndCommonAliases() {
        val expected = mapOf(
            "zucchini" to "CUCURBITACEAE",
            "courgette" to "CUCURBITACEAE",
            "pumpkin" to "CUCURBITACEAE",
            "garlic" to "AMARYLLIDACEAE",
            "leek" to "AMARYLLIDACEAE",
            "spinach" to "AMARANTHACEAE",
            "parsnip" to "APIACEAE",
            "celery" to "APIACEAE",
            "parsley" to "APIACEAE",
            "turnip" to "BRASSICACEAE",
            "broccoli" to "BRASSICACEAE",
            "cauliflower" to "BRASSICACEAE",
            "raspberry" to "ROSACEAE",
            "blackcurrant" to "GROSSULARIACEAE",
            "black currant" to "GROSSULARIACEAE",
            "corn" to "POACEAE",
            "sweet corn" to "POACEAE",
        )
        expected.forEach { (crop, family) -> assertEquals("$crop should map to $family", family, CropRotationRules.familyForCrop(crop)) }
        assertEquals("BRASSICACEAE", CropRotationRules.familyForCrop("  BROCCOLI  "))
        assertEquals("SOLANACEAE", CropRotationRules.familyForCrop("томаты"))
        assertEquals("SOLANACEAE", CropRotationRules.familyForCrop("potatoes"))
        assertEquals("CUCURBITACEAE", CropRotationRules.familyForCrop("огурцы"))
        assertEquals("AMARANTHACEAE", CropRotationRules.familyForCrop("свёкла"))
        assertEquals("GROSSULARIACEAE", CropRotationRules.familyForCrop("black currant"))
    }

    @Test
    fun warnsWhenSameFamilyWasGrownInSameZoneRecently() {
        val previous = CropRotationRecord(id = "old", gardenId = "g", zoneId = "z1", zoneName = "North", cropName = "Potato", cropFamily = "SOLANACEAE", year = 2025)
        val current = CropRotationRecord(id = "new", gardenId = "g", zoneId = "z1", zoneName = "North", cropName = "Tomato", cropFamily = "SOLANACEAE", year = 2026)
        assertTrue(CropRotationRules.hasRecentSameFamily(current, listOf(previous, current)))
    }

    @Test
    fun doesNotWarnAcrossGardensEvenWhenZoneIdsCollide() {
        val current = CropRotationRecord(id = "new", gardenId = "garden-a", zoneId = "same-zone", zoneName = "North", cropName = "Tomato", cropFamily = "SOLANACEAE", year = 2026)
        val otherGarden = current.copy(id = "other-garden", gardenId = "garden-b", year = 2025)
        assertFalse(CropRotationRules.hasRecentSameFamily(current, listOf(otherGarden, current)))
    }

    @Test
    fun infersMissingFamilyAndReturnsRecentHistoryNewestFirst() {
        val current = CropRotationRecord(id = "new", gardenId = "g", zoneId = "z1", zoneName = "North", cropName = "Tomato", cropFamily = "", year = 2026)
        val older = current.copy(id = "older", cropName = "Potato", year = 2024)
        val newer = current.copy(id = "newer", cropName = "Pepper", year = 2025)
        val unrelated = current.copy(id = "other", cropName = "Carrot", year = 2025)
        assertEquals("SOLANACEAE", CropRotationRules.normalize(current).cropFamily)
        val history = CropRotationRules.recentFamilyHistory(current, listOf(older, newer, unrelated, current))
        assertEquals(listOf("newer", "older"), history.map { it.id })
    }

    @Test
    fun rotationHistoryClampsLookbackAndExcludesCurrentYear() {
        val current = CropRotationRecord(id = "new", gardenId = "g", zoneId = "z1", zoneName = "North", cropName = "Tomato", cropFamily = "", year = 2026)
        val boundary = current.copy(id = "boundary", year = 2016)
        val included = current.copy(id = "included", year = 2017)
        val sameYear = current.copy(id = "same-year", year = 2026)
        val history = CropRotationRules.recentFamilyHistory(current, listOf(boundary, included, sameYear), lookbackYears = 99)
        assertEquals(listOf("included"), history.map { it.id })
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
