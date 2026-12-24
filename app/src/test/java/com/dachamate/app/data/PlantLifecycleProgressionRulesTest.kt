package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantLifecycleProgressionRulesTest {
    @Test
    fun normalLifecycleProgressionIsAccepted() {
        val transitions = listOf(
            "SEEDLING" to "GROWING",
            "GROWING" to "FLOWERING",
            "FLOWERING" to "FRUITING",
            "FRUITING" to "HARVEST_READY",
            "HARVEST_READY" to "FRUITING",
        )
        transitions.forEach { (from, to) ->
            assertTrue("$from -> $to", PlantLifecycleProgressionRules.assess(from, to).allowed)
        }
    }

    @Test
    fun skippingStagesIsRejected() {
        assertFalse(PlantLifecycleProgressionRules.assess("SEEDLING", "FLOWERING").allowed)
        assertFalse(PlantLifecycleProgressionRules.assess("GROWING", "HARVEST_READY").allowed)
    }

    @Test
    fun dormancyCanBeEnteredAndResumedConservatively() {
        assertTrue(PlantLifecycleProgressionRules.assess("FLOWERING", "DORMANT").allowed)
        assertTrue(PlantLifecycleProgressionRules.assess("DORMANT", "GROWING").allowed)
        assertTrue(PlantLifecycleProgressionRules.assess("DORMANT", "SEEDLING").allowed)
        assertFalse(PlantLifecycleProgressionRules.assess("DORMANT", "FLOWERING").allowed)
    }

    @Test
    fun identicalAndUnknownStagesAreRejectedWithBilingualReasons() {
        val identical = PlantLifecycleProgressionRules.assess("growing", "GROWING")
        assertFalse(identical.allowed)
        assertTrue(identical.reasonEn.isNotBlank())
        assertTrue(identical.reasonRu.isNotBlank())

        assertFalse(PlantLifecycleProgressionRules.assess("unknown", "FLOWERING").allowed)
        assertFalse(PlantLifecycleProgressionRules.assess("SEEDLING", "unknown").allowed)
    }

    @Test
    fun nextStageSuggestionsAreStableAndUnknownInputReturnsNoSuggestions() {
        assertEquals(listOf("GROWING", "DORMANT"), PlantLifecycleProgressionRules.nextStages("seedling"))
        assertEquals(listOf("SEEDLING", "GROWING"), PlantLifecycleProgressionRules.nextStages("DORMANT"))
        assertTrue(PlantLifecycleProgressionRules.nextStages("unknown").isEmpty())
    }
    @Test
    fun everySuggestedTransitionIsAcceptedAndEveryUnlistedTransitionIsRejected() {
        GardenPlantLifecycle.stages.forEach { from ->
            val suggested = PlantLifecycleProgressionRules.nextStages(from)
            assertTrue("No next stage suggestions for $from", suggested.isNotEmpty())
            suggested.forEach { to ->
                assertTrue("$from -> $to should be permitted", PlantLifecycleProgressionRules.assess(from, to).allowed)
            }
            GardenPlantLifecycle.stages.filterNot { it in suggested || it == from }.forEach { to ->
                assertFalse("$from -> $to should require review", PlantLifecycleProgressionRules.assess(from, to).allowed)
            }
        }
    }

    @Test
    fun everyActiveStageCanEnterDormancyAndDormancyCannotBeRepeated() {
        GardenPlantLifecycle.stages.filterNot { it == "DORMANT" }.forEach { stage ->
            assertTrue(PlantLifecycleProgressionRules.assess(stage, "DORMANT").allowed)
        }
        assertFalse(PlantLifecycleProgressionRules.assess("DORMANT", "DORMANT").allowed)
    }

}
