package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenClimateRulesTest {
    private val house = GreenhouseRecord(id = "house-1", gardenId = "g1", name = "Glasshouse", zoneId = "z1")

    @Test fun tenderPlantsWarnAtFiveDegreesAndBecomeCriticalAtFreezing() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val warning = GardenClimateRules.frostAlerts(listOf(plant), listOf(house), listOf(
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", temperatureCelsius = 4.0, humidityPercent = 60),
        )).single()
        assertEquals("WARNING", warning.severity)
        assertEquals(5.0, warning.minimumSafeCelsius, 0.0)
        val critical = GardenClimateRules.frostAlerts(listOf(plant), listOf(house), listOf(
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", temperatureCelsius = 0.0, humidityPercent = 60),
        )).single()
        assertEquals("CRITICAL", critical.severity)
    }

    @Test fun usesLatestReadingAndDoesNotCrossGardenBoundaries() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val readings = listOf(
            GreenhouseClimateReading(id = "old", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 10, temperatureCelsius = 0.0, humidityPercent = 60),
            GreenhouseClimateReading(id = "new", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 11, temperatureCelsius = 8.0, humidityPercent = 60),
            GreenhouseClimateReading(id = "other", gardenId = "g2", greenhouseId = "house-1", recordedEpochDay = 12, temperatureCelsius = -5.0, humidityPercent = 60),
        )
        assertTrue(GardenClimateRules.frostAlerts(listOf(plant), listOf(house), readings).isEmpty())
    }

    @Test fun unknownOrUnlinkedPlantsDoNotReceiveInventedAlerts() {
        val unknown = GardenPlant(name = "Unknown shrub", gardenId = "g1", zoneId = "z1")
        val unlinked = GardenPlant(name = "Tomato", gardenId = "g1")
        val cold = GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", temperatureCelsius = -4.0, humidityPercent = 50)
        assertTrue(GardenClimateRules.frostAlerts(listOf(unknown, unlinked), listOf(house), listOf(cold)).isEmpty())
    }

    @Test fun bothLocalesHavePracticalActions() {
        val alert = GardenClimateRules.frostAlerts(
            listOf(GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")), listOf(house),
            listOf(GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", temperatureCelsius = 3.0, humidityPercent = 55)),
        ).single()
        assertFalse(alert.actionRu.isBlank())
        assertFalse(alert.actionEn.isBlank())
    }
}
