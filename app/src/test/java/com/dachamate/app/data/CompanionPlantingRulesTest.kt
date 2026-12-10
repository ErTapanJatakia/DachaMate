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
    fun expandedLibraryCropsReceiveCuratedCompanionLinks() {
        listOf("turnip", "parsnip", "celery", "leek", "broccoli", "cauliflower",
            "raspberry", "blackcurrant").forEach { crop ->
            assertTrue("$crop should have companion guidance",
                CompanionPlantingRules.companionsFor(crop, "en-IN").isNotEmpty())
        }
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
    fun resultsAreDistinctAndNeverRecommendTheCropItself() {
        val results = CompanionPlantingRules.companionsFor("carrot", "en-IN")
        assertEquals(results.size, results.distinct().size)
        assertFalse(results.contains("Carrot"))
    }
}
