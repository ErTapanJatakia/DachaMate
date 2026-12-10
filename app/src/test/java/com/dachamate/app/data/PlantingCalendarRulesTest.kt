package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantingCalendarRulesTest {
    @Test fun calendarCoversTheExpandedOfflineCropLibrary() {
        assertTrue(PlantKnowledgeBase.all("ru-RU").size >= 22)
        PlantKnowledgeBase.all("ru-RU").forEach { guide ->
            assertNotNull("Missing planting window for ${guide.id}", PlantingCalendarRules.windowFor(guide.id, PlantingRegion.CENTRAL_RUSSIA))
        }
    }

    @Test fun regionalWindowsShiftForRussianClimateBands() {
        val central = PlantingCalendarRules.windowFor("tomato", PlantingRegion.CENTRAL_RUSSIA)!!
        val north = PlantingCalendarRules.windowFor("tomato", PlantingRegion.NORTHWEST_RUSSIA)!!
        val siberia = PlantingCalendarRules.windowFor("tomato", PlantingRegion.SIBERIA)!!
        val south = PlantingCalendarRules.windowFor("tomato", PlantingRegion.SOUTHERN_RUSSIA)!!
        assertEquals(2, central.sowingStartMonth)
        assertEquals(3, north.sowingStartMonth)
        assertEquals(4, siberia.sowingStartMonth)
        assertEquals(1, south.sowingStartMonth)
        assertEquals(7, siberia.outdoorStartMonth)
    }

    @Test fun descriptionsAreLocalizedAndUnknownCropsAreNotInvented() {
        val window = PlantingCalendarRules.windowFor("garlic", PlantingRegion.CENTRAL_RUSSIA)!!
        assertTrue(PlantingCalendarRules.describe(window, "en-IN").contains("Plant sets"))
        assertTrue(PlantingCalendarRules.describe(window, "ru-RU").contains("Посадка"))
        assertEquals(null, PlantingCalendarRules.windowFor("unknown", PlantingRegion.CENTRAL_RUSSIA))
    }
    @Test
    fun plannerNormalizesCropAliasesAndRejectsCalendarBoundaryOverflow() {
        val alias = PlantingCalendarPlanner.nextOpportunity(
            "помидоры", PlantingRegion.CENTRAL_RUSSIA, PlantingPhase.INDOOR_SOWING,
            java.time.LocalDate.of(2026, 1, 15),
        )
        assertEquals("tomato", alias?.cropId)
        assertEquals(null, PlantingCalendarPlanner.nextOpportunity(
            "tomato", PlantingRegion.CENTRAL_RUSSIA, PlantingPhase.INDOOR_SOWING,
            java.time.LocalDate.MAX,
        ))
    }

}
