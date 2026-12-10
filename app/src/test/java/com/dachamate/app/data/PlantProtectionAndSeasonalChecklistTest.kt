package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PlantProtectionAndSeasonalChecklistTest {
    @Test
    fun protectionGuideIncludesPestsAndDiseases() {
        val entries = PlantProtectionKnowledgeBase.all("en-IN")
        assertTrue(entries.size >= 16)
        assertTrue(entries.any { it.category == "PEST" })
        assertTrue(entries.any { it.category == "DISEASE" })
        assertTrue(entries.any { it.id == "whiteflies" })
        assertTrue(entries.any { it.id == "root-rot" })
        assertTrue(entries.any { it.id == "downy-mildew" })
        assertTrue(entries.any { it.id == "flea-beetles" })
    }

    @Test
    fun protectionSearchSupportsBothLocales() {
        assertTrue(PlantProtectionKnowledgeBase.search("тля", "ru-RU").any { it.id == "aphids" })
        assertTrue(PlantProtectionKnowledgeBase.search("powdery", "en-IN").any { it.id == "powdery-mildew" })
    }

    @Test
    fun protectionSearchFindsPreventionAndResponseAdvice() {
        assertTrue(PlantProtectionKnowledgeBase.search("beneficial insects", "en-IN").any { it.id == "aphids" })
        assertTrue(PlantProtectionKnowledgeBase.search("струёй воды", "ru-RU").any { it.id == "aphids" })
    }


    @Test
    fun protectionSearchSupportsMultiWordAllTokenQueries() {
        val results = PlantProtectionKnowledgeBase.search("dark leaf", "en-IN")
        assertTrue(results.any { it.id == "late-blight" })
        assertTrue(PlantProtectionKnowledgeBase.search("dark leaf impossibleterm", "en-IN").isEmpty())
    }

    @Test
    fun protectionSearchRanksExactNamesAheadOfBroadNotes() {
        assertEquals("aphids", PlantProtectionKnowledgeBase.search("Aphids", "en-IN").first().id)
    }

    @Test
    fun eachSeasonHasAUsefulChecklist() {
        SeasonalChecklistBase.seasons.forEach { season ->
            assertTrue(SeasonalChecklistBase.tasks(season).size >= 4)
        }
        val ids = SeasonalChecklistBase.seasons.flatMap { SeasonalChecklistBase.tasks(it) }.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun seasonalCompletionStorageIsScopedByGardenAndYear() {
        assertEquals("completed_gardenA_2026", SeasonalChecklistStore.key("gardenA", 2026))
        assertTrue(SeasonalChecklistStore.key("gardenA", 2026) != SeasonalChecklistStore.key("gardenA", 2027))
        assertTrue(SeasonalChecklistStore.key("gardenA", 2026) != SeasonalChecklistStore.key("gardenB", 2026))
    }

    @Test
    fun currentSeasonUsesNorthernHemisphereCalendar() {
        assertEquals("SPRING", SeasonalChecklistBase.currentSeason(LocalDate.of(2026, 4, 15)))
        assertEquals("SUMMER", SeasonalChecklistBase.currentSeason(LocalDate.of(2026, 7, 15)))
        assertEquals("AUTUMN", SeasonalChecklistBase.currentSeason(LocalDate.of(2026, 10, 15)))
        assertEquals("WINTER", SeasonalChecklistBase.currentSeason(LocalDate.of(2026, 1, 15)))
    }
}
