package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DachaRecordRulesTest {
    @Test
    fun propertyAndAssetNamesAreNormalized() {
        val property = DachaRecordRules.property(DachaPropertyRecord(gardenId = "", name = "  Shed  ", notes = "N".repeat(1200)))
        assertEquals("garden-default", property.gardenId)
        assertEquals("Shed", property.name)
        assertEquals(1000, property.notes.length)

        val asset = DachaRecordRules.asset(HouseholdAsset(gardenId = "", name = "  Mower  ", room = "  Shed "))
        assertEquals("garden-default", asset.gardenId)
        assertEquals("Mower", asset.name)
        assertEquals("Shed", asset.room)
    }

    @Test
    fun utilityReadingsRejectInvalidTypesAndNegativeValues() {
        val reading = DachaRecordRules.utility(
            UtilityReading(gardenId = "", meterType = "unknown", reading = -4.0, unit = ""),
        )
        assertEquals("OTHER", reading.meterType)
        assertEquals(0.0, reading.reading, 0.001)
        assertEquals("units", reading.unit)
    }

    @Test
    fun utilityReadingsPreserveValidValues() {
        val reading = DachaRecordRules.utility(
            UtilityReading(gardenId = "garden-default", meterType = "water", reading = 123.45, unit = "m3"),
        )
        assertEquals("WATER", reading.meterType)
        assertEquals(123.45, reading.reading, 0.001)
        assertEquals("m3", reading.unit)
    }

    @Test
    fun visitNotesAreBoundedAndIdsGenerated() {
        val visit = DachaRecordRules.visit(
            DachaVisit(gardenId = "", activities = "A".repeat(600), notes = "N".repeat(1200)),
        )
        assertTrue(visit.id.isNotBlank())
        assertEquals("garden-default", visit.gardenId)
        assertEquals(500, visit.activities.length)
        assertEquals(1000, visit.notes.length)
    }
    @Test
    fun utilityAndVisitDatesStayWithinSupportedCalendarRange() {
        val utility = DachaRecordRules.utility(
            UtilityReading(gardenId = "g", meterType = "WATER", reading = 10.0, unit = "L", recordedEpochDay = Long.MAX_VALUE),
        )
        val visit = DachaRecordRules.visit(DachaVisit(gardenId = "g", visitEpochDay = Long.MIN_VALUE))
        assertTrue(DachaRecordRules.isValidEpochDay(utility.recordedEpochDay))
        assertTrue(DachaRecordRules.isValidEpochDay(visit.visitEpochDay))
    }
}
