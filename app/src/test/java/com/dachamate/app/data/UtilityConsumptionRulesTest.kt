package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UtilityConsumptionRulesTest {
    @Test
    fun calculatesTotalAndLatestPeriodUsage() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "water", reading = 100.0, unit = "m3", recordedEpochDay = 10),
                UtilityReading(gardenId = "g", meterType = "water", reading = 135.5, unit = "m3", recordedEpochDay = 20),
                UtilityReading(gardenId = "g", meterType = "water", reading = 150.0, unit = "m3", recordedEpochDay = 25),
            ),
        ).single()
        assertEquals(50.0, result.totalUsage, 0.001)
        assertEquals(14.5, result.latestPeriodUsage!!, 0.001)
        assertEquals(5, result.latestPeriodDays)
        assertEquals(3, result.readingCount)
        assertEquals(0, result.resetCount)
    }

    @Test
    fun excludesMeterResetIntervalsAndResumesAfterReset() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "ELECTRICITY", reading = 190.0, unit = "kWh", recordedEpochDay = 1),
                UtilityReading(gardenId = "g", meterType = "ELECTRICITY", reading = 12.0, unit = "kWh", recordedEpochDay = 2),
                UtilityReading(gardenId = "g", meterType = "ELECTRICITY", reading = 19.0, unit = "kWh", recordedEpochDay = 5),
            ),
        ).single()
        assertEquals(7.0, result.totalUsage, 0.001)
        assertEquals(7.0, result.latestPeriodUsage!!, 0.001)
        assertEquals(1, result.resetCount)
    }

    @Test
    fun collapsesSameDayDuplicatesToHighestReading() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 15.0, unit = "L", recordedEpochDay = 4),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 18.0, unit = "L", recordedEpochDay = 4),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 25.0, unit = "L", recordedEpochDay = 9),
            ),
        ).single()
        assertEquals(7.0, result.totalUsage, 0.001)
        assertEquals(2, result.readingCount)
        assertEquals(5, result.latestPeriodDays)
    }

    @Test
    fun keepsMeterUnitsIndependentAndRequiresTwoDates() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "water", reading = 10.0, unit = "L", recordedEpochDay = 1),
                UtilityReading(gardenId = "g", meterType = "water", reading = 10.0, unit = "m3", recordedEpochDay = 1),
            ),
        )
        assertEquals(2, result.size)
        assertTrue(result.all { it.totalUsage == 0.0 })
        assertTrue(result.all { it.latestPeriodUsage == null })
        assertTrue(result.all { it.latestPeriodDays == null })
    }

    @Test
    fun latestResetDoesNotPresentNegativeUsage() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "GAS", reading = 50.0, unit = "m3", recordedEpochDay = 1),
                UtilityReading(gardenId = "g", meterType = "GAS", reading = 2.0, unit = "m3", recordedEpochDay = 3),
            ),
        ).single()
        assertNull(result.latestPeriodUsage)
        assertNull(result.latestPeriodDays)
        assertEquals(1, result.resetCount)
    }
    @Test
    fun keepsIdenticalMetersInDifferentGardensCompletelyIndependent() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "north", meterType = "WATER", reading = 100.0, unit = "L", recordedEpochDay = 1),
                UtilityReading(gardenId = "north", meterType = "WATER", reading = 125.0, unit = "L", recordedEpochDay = 2),
                UtilityReading(gardenId = "south", meterType = "WATER", reading = 900.0, unit = "L", recordedEpochDay = 1),
                UtilityReading(gardenId = "south", meterType = "WATER", reading = 910.0, unit = "L", recordedEpochDay = 2),
            ),
        )
        assertEquals(2, result.size)
        val north = result.single { it.gardenId == "north" }
        val south = result.single { it.gardenId == "south" }
        assertEquals(25.0, north.totalUsage, 0.001)
        assertEquals(10.0, south.totalUsage, 0.001)
        assertEquals("WATER", north.meterType)
        assertEquals("L", south.unit)
    }

    @Test
    fun sortsUtilitySummariesByGardenThenMeterAndUnit() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "south", meterType = "WATER", reading = 1.0, unit = "L", recordedEpochDay = 1),
                UtilityReading(gardenId = "north", meterType = "GAS", reading = 1.0, unit = "m3", recordedEpochDay = 1),
                UtilityReading(gardenId = "north", meterType = "WATER", reading = 1.0, unit = "L", recordedEpochDay = 1),
            ),
        )
        assertEquals(listOf("north", "north", "south"), result.map { it.gardenId })
        assertEquals(listOf("GAS", "WATER", "WATER"), result.map { it.meterType })
    }


    @Test
    fun ignoresNegativeAndNonFiniteReadingsButKeepsZeroBaseline() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "WATER", reading = Double.NaN, unit = "L", recordedEpochDay = 0),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = Double.POSITIVE_INFINITY, unit = "L", recordedEpochDay = 1),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = -1.0, unit = "L", recordedEpochDay = 2),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 0.0, unit = "L", recordedEpochDay = 3),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 8.0, unit = "L", recordedEpochDay = 4),
            ),
        ).single()
        assertEquals(8.0, result.totalUsage, 0.001)
        assertEquals(2, result.readingCount)
        assertEquals(0, result.resetCount)
    }

    @Test
    fun normalizesMeterTypeAndUnitWhitespaceBeforeGrouping() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = " water ", reading = 10.0, unit = " L ", recordedEpochDay = 1),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 15.0, unit = "L", recordedEpochDay = 2),
            ),
        ).single()
        assertEquals("WATER", result.meterType)
        assertEquals("L", result.unit)
        assertEquals(5.0, result.totalUsage, 0.001)
    }

    @Test
    fun sameDayReadingsDoNotCreateAnIntervalOrNegativeUsage() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "GAS", reading = 25.0, unit = "m3", recordedEpochDay = 5),
                UtilityReading(gardenId = "g", meterType = "GAS", reading = 20.0, unit = "m3", recordedEpochDay = 5),
                UtilityReading(gardenId = "g", meterType = "GAS", reading = 30.0, unit = "m3", recordedEpochDay = 6),
            ),
        ).single()
        assertEquals(5.0, result.totalUsage, 0.001)
        assertEquals(2, result.readingCount)
        assertEquals(0, result.resetCount)
        assertEquals(1, result.latestPeriodDays)
    }


    @Test
    fun ignoresReadingsWithEpochDaysOutsideTheSupportedCalendarRange() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 500.0, unit = "L", recordedEpochDay = Long.MIN_VALUE),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 100.0, unit = "L", recordedEpochDay = 10),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 125.0, unit = "L", recordedEpochDay = 20),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 900.0, unit = "L", recordedEpochDay = Long.MAX_VALUE),
            ),
        ).single()

        assertEquals(25.0, result.totalUsage, 0.001)
        assertEquals(2, result.readingCount)
        assertEquals(10, result.latestPeriodDays)
    }

    @Test
    fun returnsNoSummaryWhenEveryReadingHasAnInvalidCalendarDate() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 10.0, unit = "L", recordedEpochDay = Long.MIN_VALUE),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 20.0, unit = "L", recordedEpochDay = Long.MAX_VALUE),
            ),
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun validReadingsRemainChronologicalWhenInputOrderIsReversed() {
        val result = UtilityConsumptionRules.summaries(
            listOf(
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 30.0, unit = "L", recordedEpochDay = 30),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 10.0, unit = "L", recordedEpochDay = 10),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 20.0, unit = "L", recordedEpochDay = 20),
            ),
        ).single()

        assertEquals(20.0, result.totalUsage, 0.001)
        assertEquals(10, result.latestPeriodDays)
        assertEquals(3, result.readingCount)
    }

}
