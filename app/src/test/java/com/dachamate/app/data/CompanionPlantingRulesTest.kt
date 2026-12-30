package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionPlantingRulesTest {
    @Test
    fun companionLinksAreSymmetricAndLocalized() {
        assertTrue(CompanionPlantingRules.companionsFor("tomato", "en-IN").contains("Basil"))
        assertTrue(CompanionPlantingRules.companionsFor("basil", "en-IN").contains("Tomato"))
        assertTrue(CompanionPlantingRules.companionsFor("tomato", "ru-RU").contains("Базилик"))
    }

    @Test
    fun everyBundledCropHasAtLeastOneCuratedBeneficialNeighbour() {
        val guides = PlantKnowledgeBase.all("en-IN")
        assertEquals(42, guides.size)
        guides.forEach { guide ->
            assertTrue(
                "${guide.id} must have at least one curated beneficial neighbour",
                CompanionPlantingRules.companionsFor(guide.id, "en-IN").isNotEmpty(),
            )
        }
    }

    @Test
    fun expandedLibraryCropsReceiveCuratedCompanionLinks() {
        listOf("turnip", "parsnip", "celery", "leek", "broccoli", "cauliflower",
            "raspberry", "blackcurrant", "beetroot", "blackberry", "blueberry", "gooseberry",
            "redcurrant", "sea-buckthorn", "rhubarb", "asparagus", "kale", "arugula", "chard",
            "watermelon", "melon").forEach { crop ->
            assertTrue(
                "$crop should have companion guidance",
                CompanionPlantingRules.companionsFor(crop, "en-IN").isNotEmpty(),
            )
        }
    }

    @Test
    fun englishAndRussianAliasesResolveTheSameCompanionLinks() {
        assertEquals(
            CompanionPlantingRules.companionsFor("tomato", "en-IN"),
            CompanionPlantingRules.companionsFor("помидоры", "en-IN"),
        )
        assertTrue(CompanionPlantingRules.companionsFor(" ТОМАТ ", "ru-RU").contains("Базилик"))
        assertEquals(
            CompanionPlantingRules.cautionsFor("tomato", "en-IN"),
            CompanionPlantingRules.cautionsFor("помидоры", "en-IN"),
        )
    }

    @Test
    fun cautionsAreSeparateFromPositiveCompanionLinks() {
        assertTrue(CompanionPlantingRules.cautionsFor("tomato", "en-IN").contains("Potato"))
        assertFalse(CompanionPlantingRules.companionsFor("tomato", "en-IN").contains("Potato"))
    }

    @Test
    fun unknownCropsReturnNoRecommendations() {
        assertEquals(emptyList<String>(), CompanionPlantingRules.companionsFor("unknown", "en-IN"))
        assertEquals(emptyList<String>(), CompanionPlantingRules.cautionsFor("unknown", "ru-RU"))
    }

    @Test
    fun relationshipClassificationIsSymmetricAndKeepsCautionsDistinct() {
        assertEquals(CompanionRelationship.BENEFICIAL, CompanionPlantingRules.relationshipBetween("tomato", "basil"))
        assertEquals(CompanionRelationship.BENEFICIAL, CompanionPlantingRules.relationshipBetween("basil", "tomato"))
        assertEquals(CompanionRelationship.CAUTION, CompanionPlantingRules.relationshipBetween("tomato", "potato"))
        assertEquals(CompanionRelationship.NO_CURATED_RELATIONSHIP, CompanionPlantingRules.relationshipBetween("tomato", "tomato"))
        assertEquals(CompanionRelationship.NO_CURATED_RELATIONSHIP, CompanionPlantingRules.relationshipBetween("unknown", "basil"))
        assertEquals(CompanionRelationship.NO_CURATED_RELATIONSHIP, CompanionPlantingRules.relationshipBetween("tomato", "corn"))
    }

    @Test
    fun resultsAreDistinctAndNeverRecommendTheCropItself() {
        val results = CompanionPlantingRules.companionsFor("carrot", "en-IN")
        assertEquals(results.size, results.distinct().size)
        assertFalse(results.contains("Carrot"))
    }

    @Test
    fun relationshipClassificationIsSymmetricAcrossTheOfflineCropLibrary() {
        val cropIds = PlantKnowledgeBase.all("en-IN").map { it.id }
        cropIds.forEach { first ->
            assertEquals(
                CompanionRelationship.NO_CURATED_RELATIONSHIP,
                CompanionPlantingRules.relationshipBetween(first, first),
            )
            cropIds.forEach { second ->
                assertEquals(
                    "Relationship mismatch for $first / $second",
                    CompanionPlantingRules.relationshipBetween(first, second),
                    CompanionPlantingRules.relationshipBetween(second, first),
                )
            }
        }
    }
}
