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
}
