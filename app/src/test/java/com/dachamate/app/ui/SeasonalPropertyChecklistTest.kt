package com.dachamate.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeasonalPropertyChecklistTest {
    @Test
    fun everySeasonHasActionableChecksAcrossPropertyNeeds() {
        SeasonalPropertyChecklist.seasons.forEach { season ->
            val checks = SeasonalPropertyChecklist.forSeason(season)
            assertTrue("$season should have checklist items", checks.isNotEmpty())
            assertTrue("$season should have unique stable IDs", checks.map { it.id }.distinct().size == checks.size)
            assertTrue("$season should include a safety check", checks.any { it.category == "SAFETY" })
        }
    }

    @Test
    fun checklistCoversAllFourPropertyCategories() {
        assertEquals(
            setOf("SAFETY", "STRUCTURES", "UTILITIES", "EQUIPMENT"),
            SeasonalPropertyChecklist.checks.map { it.category }.toSet(),
        )
    }

    @Test
    fun progressIsScopedToSelectedSeasonAndValidIds() {
        val spring = SeasonalPropertyChecklist.forSeason("SPRING")
        val completed = setOf(spring.first().id, "winter_heating", "unknown_id")
        assertEquals(1, SeasonalPropertyChecklist.completedCount("SPRING", completed))
        assertEquals(100 / spring.size, SeasonalPropertyChecklist.completionPercent("SPRING", completed))
        assertEquals(0, SeasonalPropertyChecklist.completedCount("AUTUMN", emptySet()))
    }

    @Test
    fun categoryProgressAndSafetyCloseoutAreCalculatedIndependently() {
        val winter = SeasonalPropertyChecklist.forSeason("WINTER")
        val safetyIds = winter.filter { it.category == "SAFETY" }.map { it.id }
        assertTrue(safetyIds.isNotEmpty())
        assertEquals(safetyIds.size, SeasonalPropertyChecklist.remainingSafetyChecks("WINTER", emptySet()))
        val completed = setOf(safetyIds.first())
        assertEquals(safetyIds.size - 1, SeasonalPropertyChecklist.remainingSafetyChecks("WINTER", completed))
        val progress = SeasonalPropertyChecklist.categoryProgress("WINTER", completed)
        assertEquals(1 to safetyIds.size, progress["SAFETY"])
        assertTrue(progress["UTILITIES"]!!.first == 0)
        assertEquals(0, SeasonalPropertyChecklist.remainingSafetyChecks("UNKNOWN", emptySet()))
        assertTrue(SeasonalPropertyChecklist.categoryProgress("UNKNOWN", emptySet()).isEmpty())
    }

    @Test
    fun bilingualLabelsAndGuidanceArePresentForEveryCheck() {
        SeasonalPropertyChecklist.checks.forEach { check ->
            assertTrue(check.titleEn.isNotBlank())
            assertTrue(check.titleRu.isNotBlank())
            assertTrue(check.detailEn.isNotBlank())
            assertTrue(check.detailRu.isNotBlank())
        }
    }
    @Test
    fun closeOutRequiresEverySeasonalCheckAndRejectsUnknownSeason() {
        SeasonalPropertyChecklist.seasons.forEach { season ->
            val checks = SeasonalPropertyChecklist.forSeason(season)
            assertTrue(checks.isNotEmpty())
            assertEquals(checks.size, SeasonalPropertyChecklist.remainingChecks(season, emptySet()))
            assertEquals(false, SeasonalPropertyChecklist.isReadyForCloseOut(season, emptySet()))
            val completedIds = checks.map { it.id }.toSet()
            assertEquals(0, SeasonalPropertyChecklist.remainingChecks(season, completedIds))
            assertEquals(true, SeasonalPropertyChecklist.isReadyForCloseOut(season, completedIds))
        }
        assertEquals(0, SeasonalPropertyChecklist.remainingChecks("UNKNOWN", emptySet()))
        assertEquals(false, SeasonalPropertyChecklist.isReadyForCloseOut("UNKNOWN", emptySet()))
    }

}
