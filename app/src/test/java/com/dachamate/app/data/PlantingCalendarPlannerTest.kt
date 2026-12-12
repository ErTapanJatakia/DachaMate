package com.dachamate.app.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantingCalendarPlannerTest {
    @Test fun resolvesCommonEnglishAndRussianAliases() {
        assertEquals("tomato", PlantingCalendarPlanner.normalizeCropId(" Помидор "))
        assertEquals("zucchini", PlantingCalendarPlanner.normalizeCropId("courgette"))
        assertEquals("corn", PlantingCalendarPlanner.normalizeCropId("sweet corn"))
        assertEquals("blackcurrant", PlantingCalendarPlanner.normalizeCropId("black currant"))
    }

    @Test fun resolvesExpandedProduceAliasesForPlantingAndHarvestReferences() {
        val cases = mapOf(
            "beans" to "beans",
            "фасоль" to "beans",
            "арбуз" to "watermelon",
            "дыни" to "melon",
            "ежевика" to "blackberry",
            "голубика" to "blueberry",
            "крыжовник" to "gooseberry",
            "руккола" to "arugula",
            "мангольд" to "chard",
        )
        cases.forEach { (input, expected) ->
            assertEquals(input, expected, PlantingCalendarPlanner.normalizeCropId(input))
        }
        assertEquals("beans", PlantKnowledgeBase.find("фасоль")?.id)
        assertEquals("beans", PlantFeedingKnowledgeBase.find("фасоль")?.plantId)
    }

    @Test fun resolvesAdditionalEnglishAndRussianCropAliases() {
        val cases = mapOf("aubergine" to "eggplant", "bell pepper" to "pepper", "spring onion" to "onion",
            "scallions" to "onion", "картошка" to "potato", "морковка" to "carrot",
            "перцы" to "pepper", "баклажаны" to "eggplant", "редиска" to "radish")
        cases.forEach { (input, expected) ->
            assertEquals(input, expected, PlantingCalendarPlanner.normalizeCropId(input))
        }
        assertEquals("eggplant", PlantKnowledgeBase.search("aubergine", "en-IN").firstOrNull()?.id)
        assertEquals("eggplant", PlantKnowledgeBase.search("баклажаны", "ru-RU").firstOrNull()?.id)
    }

    @Test fun reportsCurrentMonthAsActiveWindow() {
        val result = PlantingCalendarPlanner.nextOpportunity("tomato", PlantingRegion.CENTRAL_RUSSIA,
            PlantingPhase.OUTDOOR_PLANTING, LocalDate.of(2026, 5, 14))!!
        assertEquals(PlantingTiming.IN_WINDOW, result.timing)
        assertEquals(LocalDate.of(2026, 5, 1), result.startDate)
        assertEquals(LocalDate.of(2026, 6, 30), result.endDate)
        assertEquals(0L, result.daysUntilStart)
    }

    @Test fun rollsToNextSeasonWhenWindowHasPassed() {
        val result = PlantingCalendarPlanner.nextOpportunity("tomato", PlantingRegion.CENTRAL_RUSSIA,
            PlantingPhase.OUTDOOR_PLANTING, LocalDate.of(2026, 8, 10))!!
        assertEquals(PlantingTiming.UPCOMING, result.timing)
        assertEquals(LocalDate.of(2027, 5, 1), result.startDate)
        assertTrue(result.daysUntilStart > 0L)
    }

    @Test fun supportsAutumnWindowsAndNextYearRollover() {
        val active = PlantingCalendarPlanner.nextOpportunity("garlic", PlantingRegion.CENTRAL_RUSSIA,
            PlantingPhase.OUTDOOR_PLANTING, LocalDate.of(2026, 9, 10))!!
        assertEquals(PlantingTiming.IN_WINDOW, active.timing)
        assertEquals(LocalDate.of(2026, 9, 1), active.startDate)
        assertEquals(LocalDate.of(2026, 10, 31), active.endDate)
        val next = PlantingCalendarPlanner.nextOpportunity("garlic", PlantingRegion.CENTRAL_RUSSIA,
            PlantingPhase.OUTDOOR_PLANTING, LocalDate.of(2026, 11, 10))!!
        assertEquals(PlantingTiming.UPCOMING, next.timing)
        assertEquals(LocalDate.of(2027, 9, 1), next.startDate)
    }

    @Test fun unknownCropsAreNotGuessedAndListsAreDeduplicated() {
        assertNull(PlantingCalendarPlanner.nextOpportunity("mystery crop", PlantingRegion.CENTRAL_RUSSIA,
            PlantingPhase.OUTDOOR_PLANTING, LocalDate.of(2026, 4, 1)))
        val results = PlantingCalendarPlanner.opportunities(listOf("tomato", "tomatoes", "unknown"),
            PlantingRegion.CENTRAL_RUSSIA, PlantingPhase.OUTDOOR_PLANTING, LocalDate.of(2026, 4, 1))
        assertEquals(1, results.size)
        assertEquals("tomato", results.single().cropId)
    }
}
