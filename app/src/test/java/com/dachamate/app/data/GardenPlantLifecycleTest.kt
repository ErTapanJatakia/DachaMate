package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GardenPlantLifecycleTest {
    @Test fun transitionNoteStoresCanonicalPreviousAndNextStages() {
        assertEquals("FLOWERING->HARVEST_READY", GardenPlantLifecycle.transitionNote("flowering", "harvest ready"))
    }

    @Test fun transitionNoteRejectsIdenticalOrUnknownStages() {
        assertNull(GardenPlantLifecycle.transitionNote("GROWING", "growing"))
        assertNull(GardenPlantLifecycle.transitionNote("UNKNOWN", "FLOWERING"))
        assertNull(GardenPlantLifecycle.transitionNote("FLOWERING", "UNKNOWN"))
    }

    @Test fun transitionReaderRestoresBothStages() {
        assertEquals("FLOWERING" to "HARVEST_READY", GardenPlantLifecycle.transitionFromNote("FLOWERING->HARVEST_READY"))
        assertEquals("SEEDLING" to "DORMANT", GardenPlantLifecycle.transitionFromNote("seedling->dormant"))
    }

    @Test fun legacyStageNotesRemainReadableWithoutBeingMisreadAsTransitions() {
        assertNull(GardenPlantLifecycle.transitionFromNote("FLOWERING"))
        assertNull(GardenPlantLifecycle.transitionFromNote("FLOWERING->UNKNOWN"))
    }
    @Test fun stageGuidanceCoversEverySupportedLifecycleStageInBothLocales() {
        listOf("SEEDLING", "GROWING", "FLOWERING", "FRUITING", "HARVEST_READY", "DORMANT").forEach { stage ->
            val guidance = PlantStageGuidanceRules.forStage(stage)
            assertEquals(stage, guidance?.stage)
            assertEquals(false, guidance?.detailEn.isNullOrBlank())
            assertEquals(false, guidance?.detailRu.isNullOrBlank())
            assertEquals(false, guidance?.titleEn.isNullOrBlank())
            assertEquals(false, guidance?.titleRu.isNullOrBlank())
        }
    }

    @Test fun stageGuidanceNormalizesInputAndRejectsUnknownStages() {
        assertEquals("FLOWERING", PlantStageGuidanceRules.forStage(" flowering ")?.stage)
        assertNull(PlantStageGuidanceRules.forStage("unknown"))
        assertNull(PlantStageGuidanceRules.forStage(""))
    }

}
