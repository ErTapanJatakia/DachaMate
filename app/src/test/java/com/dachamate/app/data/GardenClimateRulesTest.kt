package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenClimateRulesTest {
    private val house = GreenhouseRecord(id = "house-1", gardenId = "g1", name = "Glasshouse", zoneId = "z1")

    @Test
    fun everyOfflineCropHasEnglishAndRussianFrostProtectionCoverage() {
        val guides = PlantKnowledgeBase.all("en-IN")
        val plants = guides.flatMap { guide ->
            listOf(
                GardenPlant(id = "en-${guide.id}", name = guide.nameEn, gardenId = "g1", zoneId = "z1"),
                GardenPlant(id = "ru-${guide.id}", name = guide.nameRu, gardenId = "g1", zoneId = "z1"),
            )
        }
        val coldReading = GreenhouseClimateReading(
            gardenId = "g1", greenhouseId = house.id, recordedEpochDay = 100,
            temperatureCelsius = -10.0, humidityPercent = 55,
        )
        val alerts = GardenClimateRules.frostAlerts(
            plants, listOf(house), listOf(coldReading), todayEpochDay = 100L,
        )
        assertEquals(guides.size * 2, alerts.size)
        assertTrue(alerts.all { it.actionEn.isNotBlank() && it.actionRu.isNotBlank() })
        assertTrue(guides.all { guide ->
            alerts.any { it.plantName == guide.nameEn } && alerts.any { it.plantName == guide.nameRu }
        })
    }

    @Test
    fun frostThresholdsCoverTenderCoolSeasonAndFruitCropGroups() {
        fun thresholdFor(name: String): Double = GardenClimateRules.frostAlerts(
            listOf(GardenPlant(name = name, gardenId = "g1", zoneId = "z1")),
            listOf(house),
            listOf(GreenhouseClimateReading(
                gardenId = "g1", greenhouseId = house.id, recordedEpochDay = 100,
                temperatureCelsius = -10.0, humidityPercent = 55,
            )),
            todayEpochDay = 100L,
        ).single().minimumSafeCelsius
        assertEquals(5.0, thresholdFor("Tomato"), 0.0)
        assertEquals(-2.0, thresholdFor("Lettuce"), 0.0)
        assertEquals(0.0, thresholdFor("Strawberry"), 0.0)
        assertEquals(-2.0, thresholdFor("Gooseberry"), 0.0)
        assertEquals(0.0, thresholdFor("Potato"), 0.0)
    }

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

    @Test fun cropMatchingUsesWholeWordsAndDoesNotConfuseSimilarNames() {
        val cold = GreenhouseClimateReading(
            gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 100,
            temperatureCelsius = 2.0, humidityPercent = 55,
        )
        val falsePositives = listOf(
            GardenPlant(name = "Peanut", gardenId = "g1", zoneId = "z1"),
            GardenPlant(name = "Peppermint", gardenId = "g1", zoneId = "z1"),
        )
        assertTrue(GardenClimateRules.frostAlerts(falsePositives, listOf(house), listOf(cold), todayEpochDay = 100L).isEmpty())

        val validAliases = listOf(
            GardenPlant(name = "Sweet pepper", gardenId = "g1", zoneId = "z1"),
            GardenPlant(name = "Помидоры", gardenId = "g1", zoneId = "z1"),
        )
        assertEquals(2, GardenClimateRules.frostAlerts(validAliases, listOf(house), listOf(cold), todayEpochDay = 100L).size)
    }

    @Test fun bothLocalesHavePracticalActions() {
        val alert = GardenClimateRules.frostAlerts(
            listOf(GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")), listOf(house),
            listOf(GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", temperatureCelsius = 3.0, humidityPercent = 55)),
        ).single()
        assertFalse(alert.actionRu.isBlank())
        assertFalse(alert.actionEn.isBlank())
    }

    @Test fun staleAndFutureReadingsNeverCreateColdAlerts() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val readings = listOf(
            GreenhouseClimateReading(id = "stale", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 97, temperatureCelsius = -5.0, humidityPercent = 60),
            GreenhouseClimateReading(id = "future", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 101, temperatureCelsius = -5.0, humidityPercent = 60),
        )
        assertTrue(GardenClimateRules.frostAlerts(listOf(plant), listOf(house), readings, todayEpochDay = 100L).isEmpty())
    }

    @Test fun freshReadingIncludesItsAgeAndRemainsActionable() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val alert = GardenClimateRules.frostAlerts(
            listOf(plant), listOf(house),
            listOf(GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 99, temperatureCelsius = 4.0, humidityPercent = 55)),
            todayEpochDay = 100L,
        ).single()
        assertEquals(99L, alert.readingEpochDay)
        assertEquals(1L, alert.readingAgeDays)
        assertEquals("WARNING", alert.severity)
    }

    @Test fun invalidSensorReadingsNeverTriggerFrostAlerts() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val readings = listOf(
            GreenhouseClimateReading(id = "nan", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 100, temperatureCelsius = Double.NaN, humidityPercent = 50),
            GreenhouseClimateReading(id = "infinite", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 100, temperatureCelsius = Double.NEGATIVE_INFINITY, humidityPercent = 50),
            GreenhouseClimateReading(id = "out-of-range", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 100, temperatureCelsius = -60.0, humidityPercent = 50),
        )
        assertTrue(GardenClimateRules.frostAlerts(listOf(plant), listOf(house), readings, todayEpochDay = 100L).isEmpty())
    }

    @Test fun evaluatesEveryGreenhouseLinkedToTheSameGardenZone() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val secondHouse = house.copy(id = "house-2", name = "Poly Tunnel")
        val readings = listOf(
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 100, temperatureCelsius = 8.0, humidityPercent = 55),
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-2", recordedEpochDay = 100, temperatureCelsius = 2.0, humidityPercent = 55),
        )
        val alerts = GardenClimateRules.frostAlerts(listOf(plant), listOf(house, secondHouse), readings, todayEpochDay = 100L)
        assertEquals(1, alerts.size)
        assertEquals("Poly Tunnel", alerts.single().greenhouseName)
        assertEquals("WARNING", alerts.single().severity)
    }

    @Test fun validPreEpochSensorReadingsAreNotDiscarded() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val alert = GardenClimateRules.frostAlerts(listOf(plant), listOf(house), listOf(GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = -2, temperatureCelsius = 3.0, humidityPercent = 55)), todayEpochDay = -1L).single()
        assertEquals(-2L, alert.readingEpochDay)
        assertEquals(1L, alert.readingAgeDays)
    }

    @Test fun invalidCurrentDateCannotBeCoercedIntoFrostAlertWindow() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val reading = GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 0, temperatureCelsius = -5.0, humidityPercent = 55)
        assertTrue(GardenClimateRules.frostAlerts(listOf(plant), listOf(house), listOf(reading), todayEpochDay = Long.MAX_VALUE).isEmpty())
    }

    @Test fun frostThresholdsAreInclusiveAndCropSpecific() {
        val tomato = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val lettuce = GardenPlant(name = "Lettuce", gardenId = "g1", zoneId = "z1")
        fun alertsAt(celsius: Double, plant: GardenPlant) = GardenClimateRules.frostAlerts(
            listOf(plant), listOf(house),
            listOf(GreenhouseClimateReading(gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 100, temperatureCelsius = celsius, humidityPercent = 55)),
            todayEpochDay = 100L,
        )
        assertEquals("WARNING", alertsAt(5.0, tomato).single().severity)
        assertTrue(alertsAt(5.01, tomato).isEmpty())
        assertEquals("CRITICAL", alertsAt(-2.0, lettuce).single().severity)
        assertTrue(alertsAt(-1.99, lettuce).isEmpty())
    }

    @Test fun readingAgeBoundaryIsInclusiveAndNegativeWindowMeansCurrentDayOnly() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val twoDaysOld = GreenhouseClimateReading(
            id = "accepted", gardenId = "g1", greenhouseId = "house-1",
            recordedEpochDay = 98, temperatureCelsius = 3.0, humidityPercent = 55,
        )
        val threeDaysOld = twoDaysOld.copy(id = "stale", recordedEpochDay = 97, temperatureCelsius = -5.0)
        val accepted = GardenClimateRules.frostAlerts(
            listOf(plant), listOf(house), listOf(twoDaysOld, threeDaysOld), todayEpochDay = 100L,
        ).single()
        assertEquals(98L, accepted.readingEpochDay)
        assertTrue(
            GardenClimateRules.frostAlerts(
                listOf(plant), listOf(house), listOf(twoDaysOld),
                todayEpochDay = 100L, maxReadingAgeDays = -1L,
            ).isEmpty(),
        )
    }

    @Test fun sameDayReadingWinsOverOlderColdReading() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val readings = listOf(
            GreenhouseClimateReading(id = "old", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 99, temperatureCelsius = -5.0, humidityPercent = 55),
            GreenhouseClimateReading(id = "new", gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 100, temperatureCelsius = 4.0, humidityPercent = 55),
        )
        val alert = GardenClimateRules.frostAlerts(listOf(plant), listOf(house), readings, todayEpochDay = 100L).single()
        assertEquals(100L, alert.readingEpochDay)
        assertEquals(4.0, alert.temperatureCelsius, 0.0)
        assertEquals("WARNING", alert.severity)
    }


    @Test fun alertsAreSortedCriticalFirstThenByTemperatureAndNames() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val houses = listOf(
            house.copy(id = "warm", name = "Warm House"),
            house.copy(id = "warning-z", name = "Zulu House"),
            house.copy(id = "critical", name = "Critical House"),
            house.copy(id = "warning-a", name = "Alpha House"),
        )
        val readings = listOf(
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "warm", recordedEpochDay = 100, temperatureCelsius = 8.0, humidityPercent = 55),
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "warning-z", recordedEpochDay = 100, temperatureCelsius = 3.0, humidityPercent = 55),
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "critical", recordedEpochDay = 100, temperatureCelsius = -1.0, humidityPercent = 55),
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "warning-a", recordedEpochDay = 100, temperatureCelsius = 3.0, humidityPercent = 55),
        )
        val alerts = GardenClimateRules.frostAlerts(listOf(plant), houses, readings, todayEpochDay = 100L)
        assertEquals(listOf("CRITICAL", "WARNING", "WARNING"), alerts.map { it.severity })
        assertEquals(listOf("Critical House", "Alpha House", "Zulu House"), alerts.map { it.greenhouseName })
    }

    @Test fun greenhouseZoneAndGardenMustBothMatchPlant() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val wrongZone = house.copy(id = "wrong-zone", zoneId = "z2", name = "Wrong Zone")
        val otherGarden = house.copy(id = "other-garden", gardenId = "g2", name = "Other Garden")
        val readings = listOf(
            GreenhouseClimateReading(gardenId = "g1", greenhouseId = "wrong-zone", recordedEpochDay = 100, temperatureCelsius = -8.0, humidityPercent = 55),
            GreenhouseClimateReading(gardenId = "g2", greenhouseId = "other-garden", recordedEpochDay = 100, temperatureCelsius = -9.0, humidityPercent = 55),
        )
        assertTrue(GardenClimateRules.frostAlerts(listOf(plant), listOf(wrongZone, otherGarden), readings, todayEpochDay = 100L).isEmpty())
    }

    @Test fun alertAgeWindowCanBeExpandedButIsCappedAndNeverAcceptsFutureDates() {
        val plant = GardenPlant(name = "Tomato", gardenId = "g1", zoneId = "z1")
        val olderReading = GreenhouseClimateReading(
            gardenId = "g1", greenhouseId = "house-1", recordedEpochDay = 90,
            temperatureCelsius = 2.0, humidityPercent = 55,
        )
        val expanded = GardenClimateRules.frostAlerts(
            listOf(plant), listOf(house), listOf(olderReading), todayEpochDay = 100L, maxReadingAgeDays = 10L,
        ).single()
        assertEquals(10L, expanded.readingAgeDays)
        val beyondMaximumAge = olderReading.copy(recordedEpochDay = -266L)
        assertTrue(
            GardenClimateRules.frostAlerts(
                listOf(plant), listOf(house), listOf(beyondMaximumAge), todayEpochDay = 100L, maxReadingAgeDays = 400L,
            ).isEmpty(),
        )
    }

}
