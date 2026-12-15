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
    fun expectedHarvestDateCannotPrecedePlantingDate() {
        assertTrue(GardenPlant(name = "Tomato").normalized().expectedHarvestEpochDay == null)
        val plant = GardenPlant(name = "Tomato", plantedEpochDay = 20, expectedHarvestEpochDay = 10).normalized()
        assertEquals(20L, plant.expectedHarvestEpochDay)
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


class GardenExpansionRulesTest {
    @Test
    fun lifecycleStageAcceptsKnownValues() {
        assertEquals("FLOWERING", GardenPlantLifecycle.normalize("flowering"))
        assertEquals("HARVEST_READY", GardenPlantLifecycle.normalize("harvest ready"))
    }

    @Test
    fun unknownLifecycleStageFallsBackSafely() {
        assertEquals("SEEDLING", GardenPlantLifecycle.normalize("unknown-stage"))
        assertEquals("SEEDLING", GardenPlantLifecycle.normalize(""))
    }

    @Test
    fun legacyPlantsBelongToDefaultGarden() {
        val plant = GardenPlant(name = "Tomato")
        assertEquals("garden-default", plant.gardenId)
        assertEquals("SEEDLING", plant.lifecycleStage)
    }

    @Test
    fun gardenNamesAreTrimmedAndLimitedToFortyCharacters() {
        assertEquals("North plot", GardenProfileRules.normalizeName("  North plot  "))
        assertEquals(40, GardenProfileRules.normalizeName("A".repeat(60)).length)
    }
}


class GardenCareEventRulesTest {
    @Test
    fun normalizesKnownEventTypes() {
        assertEquals("HEALTH_NOTE", GardenCareEventRules.normalizeType("health note"))
        assertEquals("PEST_TREATMENT", GardenCareEventRules.normalizeType("pest_treatment"))
        assertEquals("LIFECYCLE_STAGE", GardenCareEventRules.normalizeType("lifecycle_stage"))
    }

    @Test
    fun unknownEventTypesBecomeOther() {
        assertEquals("OTHER", GardenCareEventRules.normalizeType("unknown"))
    }

    @Test
    fun normalizesAndBoundsCareEventFields() {
        val normalized = GardenCareEventRules.normalize(
            GardenCareEvent(
                id = "",
                gardenId = "",
                plantName = "  Tomato  ",
                type = "unknown",
                note = "N".repeat(1200),
                epochDay = -10,
            ),
        )
        assertTrue(normalized.id.isNotBlank())
        assertEquals("garden-default", normalized.gardenId)
        assertEquals("Tomato", normalized.plantName)
        assertEquals("OTHER", normalized.type)
        assertEquals(1000, normalized.note.length)
        assertEquals(-10L, normalized.epochDay)
    }
}


class GardenZoneRulesTest {
    @Test
    fun normalizesZoneNamesAndTypes() {
        val zone = GardenZoneRules.normalize(
            GardenZone(gardenId = "", name = "  North beds  ", type = "invalid"),
        )
        assertEquals("garden-default", zone.gardenId)
        assertEquals("North beds", zone.name)
        assertEquals("OTHER", zone.type)
    }

    @Test
    fun normalizesPlantGridCoordinates() {
        val plant = GardenPlant(name = "Tomato", positionX = 0, positionY = 9).normalized()
        assertEquals(1, plant.positionX)
        assertEquals(9, plant.positionY)
    }

    @Test
    fun gardenPlannerSupportsTenByTenCoordinatesAndClampsOutsideGrid() {
        val edge = GardenPlant(name = "Tomato", positionX = 10, positionY = 10).normalized()
        assertEquals(10, edge.positionX)
        assertEquals(10, edge.positionY)
        val outside = GardenPlant(name = "Carrot", positionX = 99, positionY = 0).normalized()
        assertEquals(10, outside.positionX)
        assertEquals(1, outside.positionY)
    }

    @Test
    fun preservesValidZoneAndPlantPosition() {
        val zone = GardenZone(id = "zone-1", gardenId = "garden-default", name = "Greenhouse", type = "GREENHOUSE")
        assertEquals(zone, GardenZoneRules.normalize(zone))
        val plant = GardenPlant(name = "Cucumber", zoneId = "zone-1", positionX = 4, positionY = 2)
        assertEquals(plant, plant.normalized())
    }
}


class GardenInfrastructureOverlayRulesTest {
    @Test
    fun normalizesOverlayTypeLabelAndTenByTenCoordinates() {
        val overlay = GardenInfrastructureOverlayRules.normalize(
            GardenInfrastructureOverlay(
                id = "",
                gardenId = " garden-1 ",
                zoneId = " zone-1 ",
                type = "unknown",
                label = "  Water point  ",
                positionX = 12,
                positionY = 0,
            ),
        )
        assertTrue(overlay.id.isNotBlank())
        assertEquals("garden-1", overlay.gardenId)
        assertEquals("zone-1", overlay.zoneId)
        assertEquals("OTHER", overlay.type)
        assertEquals("Water point", overlay.label)
        assertEquals(10, overlay.positionX)
        assertEquals(1, overlay.positionY)
    }

    @Test
    fun upsertRejectsBlankLabelsAndKeepsStableIdWithinGarden() {
        val original = GardenInfrastructureOverlay(
            id = "overlay-1", gardenId = "garden-1", zoneId = "zone-1",
            type = "PATH", label = "Main path", positionX = 2, positionY = 3,
        )
        val rejected = GardenInfrastructureOverlayRules.upsert(
            listOf(original),
            original.copy(label = "  "),
        )
        assertEquals(listOf(original), rejected)

        val updated = GardenInfrastructureOverlayRules.upsert(
            listOf(original),
            original.copy(label = "New path", positionX = 4),
        )
        assertEquals(1, updated.size)
        assertEquals("New path", updated.single().label)
        assertEquals(4, updated.single().positionX)
    }

    @Test
    fun zoneQueriesAndRemovalAreGardenScoped() {
        val first = GardenInfrastructureOverlay(
            id = "shared", gardenId = "garden-1", zoneId = "zone-1",
            type = "SHED", label = "Tool shed", positionX = 5, positionY = 5,
        )
        val secondGarden = first.copy(gardenId = "garden-2", label = "Other shed")
        assertEquals(listOf(first), GardenInfrastructureOverlayRules.forZone(listOf(first, secondGarden), "garden-1", "zone-1"))
        val afterRemoval = GardenInfrastructureOverlayRules.remove(listOf(first, secondGarden), "garden-1", "shared")
        assertEquals(listOf(secondGarden), afterRemoval)
    }
}
