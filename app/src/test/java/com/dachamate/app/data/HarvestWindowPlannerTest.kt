package com.dachamate.app.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HarvestWindowPlannerTest {
    @Test
    fun estimatesHarvestWindowFromGrowerSuppliedMaturityRange() {
        val result = requireNotNull(
            HarvestWindowPlanner.estimate(
                cropId = "Tomatoes",
                plantedDate = LocalDate.of(2026, 4, 10),
                maturityMinDays = 60,
                maturityMaxDays = 75,
                today = LocalDate.of(2026, 6, 1),
            ),
        )
        assertEquals("tomato", result.cropId)
        assertEquals(LocalDate.of(2026, 6, 9), result.earliestHarvestDate)
        assertEquals(LocalDate.of(2026, 6, 24), result.latestHarvestDate)
        assertEquals(HarvestWindowStatus.UPCOMING, result.status)
        assertEquals(8L, result.daysUntilEarliest)
        assertEquals(23L, result.daysUntilLatest)
    }

    @Test
    fun identifiesInclusiveHarvestWindowBoundaries() {
        val planted = LocalDate.of(2026, 3, 1)
        val before = HarvestWindowPlanner.estimate("carrot", planted, 60, 70, LocalDate.of(2026, 4, 29))!!
        val firstDay = HarvestWindowPlanner.estimate("carrot", planted, 60, 70, LocalDate.of(2026, 4, 30))!!
        val lastDay = HarvestWindowPlanner.estimate("carrot", planted, 60, 70, LocalDate.of(2026, 5, 10))!!
        val after = HarvestWindowPlanner.estimate("carrot", planted, 60, 70, LocalDate.of(2026, 5, 11))!!
        assertEquals(HarvestWindowStatus.UPCOMING, before.status)
        assertEquals(HarvestWindowStatus.IN_WINDOW, firstDay.status)
        assertEquals(HarvestWindowStatus.IN_WINDOW, lastDay.status)
        assertEquals(HarvestWindowStatus.PASSED, after.status)
    }

    @Test
    fun supportsLeapYearDateArithmetic() {
        val result = HarvestWindowPlanner.estimate(
            "beans", LocalDate.of(2024, 2, 1), 28, 30, LocalDate.of(2024, 2, 20),
        )!!
        assertEquals(LocalDate.of(2024, 2, 29), result.earliestHarvestDate)
        assertEquals(LocalDate.of(2024, 3, 2), result.latestHarvestDate)
    }

    @Test
    fun rejectsUnknownCropNamesAndInvalidMaturityRanges() {
        assertNull(HarvestWindowPlanner.estimate("", LocalDate.of(2026, 1, 1), 30, 40, LocalDate.of(2026, 1, 1)))
        assertNull(HarvestWindowPlanner.estimate("tomato", LocalDate.of(2026, 1, 1), 0, 40, LocalDate.of(2026, 1, 1)))
        assertNull(HarvestWindowPlanner.estimate("tomato", LocalDate.of(2026, 1, 1), 40, 30, LocalDate.of(2026, 1, 1)))
        assertNull(HarvestWindowPlanner.estimate("tomato", LocalDate.of(2026, 1, 1), 30, 366, LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun missingInputsDoNotProduceInventedDates() {
        assertNull(HarvestWindowPlanner.estimateForToday("tomato", null, 60, 75, LocalDate.of(2026, 1, 1)))
        assertNull(HarvestWindowPlanner.estimateForToday("tomato", LocalDate.of(2026, 1, 1), null, 75, LocalDate.of(2026, 1, 1)))
        assertNull(HarvestWindowPlanner.estimateForToday("tomato", LocalDate.of(2026, 1, 1), 60, null, LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun dateOffsetsRemainSignedAroundTheWindow() {
        val before = HarvestWindowPlanner.estimate(
            "potato", LocalDate.of(2026, 1, 1), 30, 40, LocalDate.of(2026, 1, 1),
        )!!
        assertTrue(before.daysUntilEarliest > 0)
        val after = HarvestWindowPlanner.estimate(
            "potato", LocalDate.of(2026, 1, 1), 30, 40, LocalDate.of(2026, 2, 20),
        )!!
        assertTrue(after.daysUntilLatest < 0)
    }
}
