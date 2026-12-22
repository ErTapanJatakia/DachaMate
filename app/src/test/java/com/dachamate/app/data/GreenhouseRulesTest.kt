package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GreenhouseRulesTest {
    @Test
    fun normalizesStructureMetadataAndBoundsArea() {
        val value = GreenhouseRules.normalizeGreenhouse(
            GreenhouseRecord(
                gardenId = "",
                name = "  Main greenhouse  ",
                coveringType = "glass",
                areaSquareMetres = 150000.0,
                ventilation = "automatic",
                heating = "unknown",
            ),
        )
        assertEquals("Main greenhouse", value.name)
        assertEquals("garden-default", value.gardenId)
        assertEquals("GLASS", value.coveringType)
        assertEquals(100000.0, value.areaSquareMetres, 0.0)
        assertEquals("AUTOMATIC", value.ventilation)
        assertEquals("OTHER", value.heating)
    }

    @Test
    fun rejectsOutOfRangeClimateReadingsAndAcceptsValidReadings() {
        val base = GreenhouseClimateReading(
            gardenId = "north",
            greenhouseId = "gh-1",
            temperatureCelsius = 22.5,
            humidityPercent = 65,
        )
        assertNull(GreenhouseRules.normalizeReading(base.copy(temperatureCelsius = 81.0)))
        assertNull(GreenhouseRules.normalizeReading(base.copy(humidityPercent = 101)))
        assertEquals(22.5, GreenhouseRules.normalizeReading(base)?.temperatureCelsius ?: 0.0, 0.0)
    }

    @Test
    fun flagsFrostAndHighHumidityConditions() {
        val frost = GreenhouseClimateReading(gardenId = "north", greenhouseId = "gh-1", temperatureCelsius = -1.0, humidityPercent = 90)
        val warm = frost.copy(temperatureCelsius = 18.0, humidityPercent = 70)
        assertTrue(GreenhouseRules.frostRisk(frost))
        assertFalse(GreenhouseRules.frostRisk(warm))
        assertTrue(GreenhouseRules.highHumidity(frost))
        assertFalse(GreenhouseRules.highHumidity(warm))
    }

    @Test
    fun latestClimateReadingsAreScopedToGreenhouseAndSortedNewestFirst() {
        val readings = listOf(
            GreenhouseClimateReading(gardenId = "north", greenhouseId = "gh-1", recordedEpochDay = 10, temperatureCelsius = 18.0, humidityPercent = 60),
            GreenhouseClimateReading(gardenId = "north", greenhouseId = "gh-1", recordedEpochDay = 20, temperatureCelsius = 20.0, humidityPercent = 55),
            GreenhouseClimateReading(gardenId = "north", greenhouseId = "gh-2", recordedEpochDay = 30, temperatureCelsius = 17.0, humidityPercent = 65),
        )
        val latest = GreenhouseRules.latestReadings(readings, "gh-1")
        assertEquals(2, latest.size)
        assertEquals(20L, latest.first().recordedEpochDay)
    }
    @Test fun climateReadingPreservesSupportedNegativeEpochDaysAndRejectsInvalidDays() {
        val historical = GreenhouseClimateReading(gardenId = " g ", greenhouseId = "house", recordedEpochDay = -1L, temperatureCelsius = 4.0, humidityPercent = 50)
        val normalized = requireNotNull(GreenhouseRules.normalizeReading(historical))
        assertEquals("g", normalized.gardenId)
        assertEquals(-1L, normalized.recordedEpochDay)
        assertNull(GreenhouseRules.normalizeReading(historical.copy(recordedEpochDay = Long.MAX_VALUE)))
    }

    @Test
    fun acceptsInclusiveTemperatureAndHumidityBoundaries() {
        val base = GreenhouseClimateReading(
            gardenId = "north",
            greenhouseId = "gh-1",
            temperatureCelsius = -50.0,
            humidityPercent = 0,
        )
        assertEquals(-50.0, GreenhouseRules.normalizeReading(base)?.temperatureCelsius ?: 0.0, 0.0)
        assertEquals(0, GreenhouseRules.normalizeReading(base)?.humidityPercent)
        val upper = base.copy(temperatureCelsius = 80.0, humidityPercent = 100)
        assertEquals(80.0, GreenhouseRules.normalizeReading(upper)?.temperatureCelsius ?: 0.0, 0.0)
        assertEquals(100, GreenhouseRules.normalizeReading(upper)?.humidityPercent)
    }

    @Test
    fun rejectsMissingGreenhouseIdentityAndInvalidEpochDays() {
        val base = GreenhouseClimateReading(
            gardenId = "north",
            greenhouseId = " ",
            temperatureCelsius = 12.0,
            humidityPercent = 50,
        )
        assertNull(GreenhouseRules.normalizeReading(base))
        assertNull(GreenhouseRules.normalizeReading(base.copy(greenhouseId = "gh-1", recordedEpochDay = Long.MIN_VALUE)))
        assertNull(GreenhouseRules.normalizeReading(base.copy(greenhouseId = "gh-1", recordedEpochDay = Long.MAX_VALUE)))
    }

    @Test
    fun rejectsNonFiniteTemperaturesAndPreservesTrimmedNotes() {
        val base = GreenhouseClimateReading(
            gardenId = " north ",
            greenhouseId = " gh-1 ",
            temperatureCelsius = Double.NaN,
            humidityPercent = 50,
            notes = "  inspected  ",
        )
        assertNull(GreenhouseRules.normalizeReading(base))
        val valid = GreenhouseRules.normalizeReading(base.copy(temperatureCelsius = 0.0))
        assertEquals("north", valid?.gardenId)
        assertEquals("gh-1", valid?.greenhouseId)
        assertEquals("inspected", valid?.notes)
    }

}
