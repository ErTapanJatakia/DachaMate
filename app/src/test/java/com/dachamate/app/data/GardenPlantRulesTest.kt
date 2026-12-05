package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenPlantRulesTest {
    @Test
    fun normalizesInvalidIntervalAndNegativeWateringCount() {
        val normalized = GardenPlant(name = "Tomato", wateringIntervalDays = 0, timesWatered = -4).normalized()
        assertEquals(1, normalized.wateringIntervalDays)
        assertEquals(0, normalized.timesWatered)
    }

    @Test
    fun clampsIntervalAtSixtyDays() {
        val normalized = GardenPlant(name = "Potato", wateringIntervalDays = 90).normalized()
        assertEquals(60, normalized.wateringIntervalDays)
    }

    @Test
    fun replacesBlankRecordIdentifier() {
        val normalized = GardenPlant(name = "Carrot", id = "").normalized()
        assertTrue(normalized.id.isNotBlank())
    }

    @Test
    fun preservesValidRecordFields() {
        val plant = GardenPlant(id = "plant-1", name = "Tomato", variety = "Cherry", bed = "North bed", wateringIntervalDays = 5, timesWatered = 3)
        assertEquals(plant, plant.normalized())
    }
}

class LanguageRulesTest {
    @Test
    fun acceptsEnglishIndia() {
        assertEquals("en-IN", LanguageRules.normalize("en-IN"))
    }

    @Test
    fun defaultsUnsupportedLanguagesToRussian() {
        assertEquals("ru-RU", LanguageRules.normalize("fr-FR"))
        assertEquals("ru-RU", LanguageRules.normalize("en-US"))
        assertEquals("ru-RU", LanguageRules.normalize(""))
    }
}
