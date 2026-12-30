package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantKnowledgeBaseTest {
    @Test
    fun offlineLibraryContainsCoreGardenCrops() {
        val guides = PlantKnowledgeBase.all("ru-RU")
        assertTrue(guides.size >= 30)
        assertTrue(guides.any { it.id == "tomato" })
        assertTrue(guides.any { it.id == "cucumber" })
        assertTrue(guides.any { it.id == "carrot" })
        assertTrue(guides.any { it.id == "broccoli" })
        assertTrue(guides.any { it.id == "blackcurrant" })
        assertTrue(PlantFeedingKnowledgeBase.find("broccoli") != null)
        assertTrue(PlantFeedingKnowledgeBase.find("raspberry") != null)
    }

    @Test
    fun searchFindsRussianAndEnglishPlantNames() {
        assertTrue(PlantKnowledgeBase.search("томат", "ru-RU").any { it.id == "tomato" })
        assertTrue(PlantKnowledgeBase.search("tomato", "en-IN").any { it.id == "tomato" })
    }

    @Test
    fun blankSearchReturnsEntireLibrary() {
        assertTrue(PlantKnowledgeBase.search(" ", "en-IN").size == PlantKnowledgeBase.all("en-IN").size)
    }

    @Test
    fun searchFindsCompanionSoilAndFeedingGuidance() {
        assertTrue(PlantKnowledgeBase.search("Basil", "en-IN").any { it.id == "tomato" })
        assertTrue(PlantKnowledgeBase.search("дренированная", "ru-RU").isNotEmpty())
        assertTrue(PlantKnowledgeBase.search("nitrogen", "en-IN").isNotEmpty())
    }

    @Test
    fun commonEnglishAndRussianAliasesResolveGuidesAndFeedingNotes() {
        assertTrue(PlantKnowledgeBase.find("помидоры")?.id == "tomato")
        assertTrue(PlantKnowledgeBase.search("помидоры", "ru-RU").any { it.id == "tomato" })
        assertTrue(PlantFeedingKnowledgeBase.find("томаты")?.plantId == "tomato")
        assertTrue(PlantFeedingKnowledgeBase.find("картофель")?.plantId == "potato")
    }

    @Test
    fun specialistCropsHaveCompleteBilingualGrowingFeedingAndRegionalGuidance() {
        val specialistIds = setOf(
            "blackberry", "blueberry", "gooseberry", "redcurrant", "sea-buckthorn", "rhubarb",
            "asparagus", "kale", "arugula", "chard", "watermelon", "melon",
        )
        val guides = PlantKnowledgeBase.all("en-IN").associateBy { it.id }
        assertTrue(specialistIds.all { it in guides })
        specialistIds.forEach { id ->
            val guide = guides[id]!!
            val feeding = PlantFeedingKnowledgeBase.find(id)
            assertNotNull("Missing feeding guide for $id", feeding)
            assertFalse("Missing English companions for $id", guide.companionsEn.isBlank())
            assertFalse("Missing Russian companions for $id", guide.companionsRu.isBlank())
            assertFalse("Missing English avoidance guidance for $id", guide.avoidEn.isBlank())
            assertFalse("Missing Russian avoidance guidance for $id", guide.avoidRu.isBlank())
            assertFalse("Missing English feeding for $id", feeding!!.feedingEn.isBlank())
            assertFalse("Missing Russian feeding for $id", feeding.feedingRu.isBlank())
            PlantingCalendarRules.regions.forEach { region ->
                assertNotNull("Missing $region planting window for $id", PlantingCalendarRules.windowFor(id, region))
            }
        }
    }

    @Test
    fun specialistCropAliasesResolveInBothLanguages() {
        assertEquals("blueberry", PlantKnowledgeBase.find("голубика")?.id)
        assertEquals("gooseberry", PlantKnowledgeBase.find("крыжовник")?.id)
        assertEquals("redcurrant", PlantKnowledgeBase.find("красная смородина")?.id)
        assertEquals("sea-buckthorn", PlantFeedingKnowledgeBase.find("облепиха")?.plantId)
        assertEquals("rhubarb", PlantKnowledgeBase.find("ревень")?.id)
        assertEquals("asparagus", PlantKnowledgeBase.find("спаржа")?.id)
        assertEquals("watermelon", PlantKnowledgeBase.find("арбуз")?.id)
        assertEquals("melon", PlantKnowledgeBase.find("дыня")?.id)
    }

    @Test
    fun everyOfflineCropHasBilingualCompanionAndAvoidGuidance() {
        PlantKnowledgeBase.all("en-IN").forEach { guide ->
            assertFalse("Blank English companion guidance for ${guide.id}", guide.companionsEn.isBlank())
            assertFalse("Blank Russian companion guidance for ${guide.id}", guide.companionsRu.isBlank())
            assertFalse("Blank English avoidance guidance for ${guide.id}", guide.avoidEn.isBlank())
            assertFalse("Blank Russian avoidance guidance for ${guide.id}", guide.avoidRu.isBlank())
        }
    }

    @Test
    fun everyOfflineCropHasIndicativeBilingualTemperatureGuidance() {
        val cropIds = PlantKnowledgeBase.all("en-IN").map { it.id }.toSet()
        val temperatureIds = PlantTemperatureKnowledgeBase.all().map { it.plantId }.toSet()
        assertEquals(cropIds, temperatureIds)
        assertEquals(cropIds.size, PlantTemperatureKnowledgeBase.all().size)
        cropIds.forEach { id ->
            val profile = PlantTemperatureKnowledgeBase.find(id)
            assertNotNull("Missing temperature guidance for $id", profile)
            assertTrue("Invalid germination band for $id", profile!!.germinationMinC <= profile.germinationMaxC)
            assertTrue("Invalid growing band for $id", profile.growingMinC <= profile.growingMaxC)
            assertTrue("Missing English temperature note for $id", profile.frostNoteEn.isNotBlank() && profile.heatNoteEn.isNotBlank())
            assertTrue("Missing Russian temperature note for $id", profile.frostNoteRu.isNotBlank() && profile.heatNoteRu.isNotBlank())
            assertTrue(profile.describe("en-IN").contains("Germination:"))
            assertTrue(profile.describe("ru-RU").contains("Прорастание:"))
        }
    }

    @Test
    fun unknownTemperatureProfileReturnsNoGuidance() {
        assertTrue(PlantTemperatureKnowledgeBase.find("unknown-crop") == null)
    }

    @Test
    fun unknownPlantIdReturnsNoGuide() {
        assertTrue(PlantKnowledgeBase.find("not-a-plant") == null)
    }
    @Test
    fun multiWordSearchRequiresEveryTokenAcrossKnowledgeFields() {
        val results = PlantKnowledgeBase.search("full sun", "en-IN")
        assertTrue(results.isNotEmpty())
        assertTrue(PlantKnowledgeBase.search("full sun impossibleterm", "en-IN").isEmpty())
    }

    @Test
    fun exactCropMatchesAreRankedBeforeBroadKnowledgeMatches() {
        val results = PlantKnowledgeBase.search("tomato", "en-IN")
        assertTrue(results.firstOrNull()?.id == "tomato")
    }

    @Test
    fun searchRemainsCrossLocaleForMultiWordQueries() {
        assertTrue(PlantKnowledgeBase.search("полное солнце", "en-IN").isNotEmpty())
        assertTrue(PlantKnowledgeBase.search("full sun", "ru-RU").any { it.id == "tomato" })
    }

    @Test
    fun everyOfflineCropHasCompleteBilingualGrowingGuidance() {
        PlantKnowledgeBase.all("en-IN").forEach { guide ->
            assertFalse("Blank English name for ${guide.id}", guide.nameEn.isBlank())
            assertFalse("Blank Russian name for ${guide.id}", guide.nameRu.isBlank())
            assertFalse("Blank English season for ${guide.id}", guide.seasonEn.isBlank())
            assertFalse("Blank Russian season for ${guide.id}", guide.seasonRu.isBlank())
            assertFalse("Blank English light guidance for ${guide.id}", guide.lightEn.isBlank())
            assertFalse("Blank Russian light guidance for ${guide.id}", guide.lightRu.isBlank())
            assertFalse("Blank English soil guidance for ${guide.id}", guide.soilEn.isBlank())
            assertFalse("Blank Russian soil guidance for ${guide.id}", guide.soilRu.isBlank())
            assertFalse("Blank English watering guidance for ${guide.id}", guide.waterEn.isBlank())
            assertFalse("Blank Russian watering guidance for ${guide.id}", guide.waterRu.isBlank())
            assertFalse("Blank English care advice for ${guide.id}", guide.adviceEn.isBlank())
            assertFalse("Blank Russian care advice for ${guide.id}", guide.adviceRu.isBlank())
        }
    }

    @Test
    fun everyOfflineCropHasCompleteBilingualFeedingGuidance() {
        val englishGuides = PlantKnowledgeBase.all("en-IN")
        val russianGuides = PlantKnowledgeBase.all("ru-RU")
        assertEquals(englishGuides.map { it.id }.toSet(), russianGuides.map { it.id }.toSet())
        englishGuides.forEach { guide ->
            val feeding = PlantFeedingKnowledgeBase.find(guide.id)
            assertTrue("Missing feeding guidance for ${guide.id}", feeding != null)
            assertFalse("Blank English feeding for ${guide.id}", feeding!!.feedingEn.isBlank())
            assertFalse("Blank Russian feeding for ${guide.id}", feeding.feedingRu.isBlank())
            assertFalse("Blank English timing for ${guide.id}", feeding.timingEn.isBlank())
            assertFalse("Blank Russian timing for ${guide.id}", feeding.timingRu.isBlank())
            assertFalse("Blank English caution for ${guide.id}", feeding.cautionEn.isBlank())
            assertFalse("Blank Russian caution for ${guide.id}", feeding.cautionRu.isBlank())
        }
    }

    @Test
    fun everyCropIsDiscoverableByItsEnglishAndRussianName() {
        val englishIds = PlantKnowledgeBase.all("en-IN").map { it.id }.toSet()
        val russianIds = PlantKnowledgeBase.all("ru-RU").map { it.id }.toSet()
        assertEquals(englishIds, russianIds)
        PlantKnowledgeBase.all("en-IN").forEach { guide ->
            assertEquals("English name lookup failed for ${guide.id}", guide.id, PlantKnowledgeBase.search(guide.nameEn, "en-IN").firstOrNull()?.id)
            assertEquals("Russian name lookup failed for ${guide.id}", guide.id, PlantKnowledgeBase.search(guide.nameRu, "ru-RU").firstOrNull()?.id)
        }
    }

    @Test
    fun impossibleSearchTermsReturnNoCropEntries() {
        assertTrue(PlantKnowledgeBase.search("zzqv impossible crop phrase", "en-IN").isEmpty())
        assertTrue(PlantKnowledgeBase.search("несуществующая культура", "ru-RU").isEmpty())
    }

    @Test
    fun cropSearchAcceptsSurroundingWhitespaceAndCaseDifferences() {
        assertEquals("tomato", PlantKnowledgeBase.search("  TOMATO  ", "en-IN").firstOrNull()?.id)
        assertEquals("tomato", PlantKnowledgeBase.search("  ТОМАТ  ", "ru-RU").firstOrNull()?.id)
    }

}
