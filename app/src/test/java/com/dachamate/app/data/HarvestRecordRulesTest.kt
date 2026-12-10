package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HarvestRecordRulesTest {
    @Test
    fun clampsRemainingProduceToHarvestQuantity() {
        val record = HarvestRecordRules.normalize(
            HarvestRecord(gardenId = "garden-default", plantName = "Tomato", quantity = 10.0, unit = "kg", remainingQuantity = 15.0),
        )
        assertEquals(10.0, record.remainingQuantity, 0.001)
    }

    @Test
    fun rejectsInvalidOrNonPositiveHarvestQuantities() {
        val zero = HarvestRecordRules.normalize(HarvestRecord(gardenId = "garden-default", plantName = "Carrot", quantity = 0.0, unit = "kg"))
        val negative = HarvestRecordRules.normalize(HarvestRecord(gardenId = "garden-default", plantName = "Carrot", quantity = -3.0, unit = "kg"))
        assertEquals(0.0, zero.quantity, 0.001)
        assertEquals(0.0, negative.quantity, 0.001)
    }

    @Test
    fun calculatesTotalsSeparatelyForEachUnit() {
        val records = listOf(
            HarvestRecord(gardenId = "g", plantName = "Tomato", quantity = 2.5, unit = "kg"),
            HarvestRecord(gardenId = "g", plantName = "Potato", quantity = 4.0, unit = "kg"),
            HarvestRecord(gardenId = "g", plantName = "Carrot", quantity = 12.0, unit = "pcs"),
        )
        val totals = HarvestRecordRules.totalsByUnit(records)
        assertEquals(6.5, totals["kg"]!!, 0.001)
        assertEquals(12.0, totals["pcs"]!!, 0.001)
    }

    @Test
    fun boundsNotesAndDefaultsUnit() {
        val record = HarvestRecordRules.normalize(
            HarvestRecord(gardenId = "", plantName = "  Basil ", quantity = 1.0, unit = "", notes = "N".repeat(1200)),
        )
        assertEquals("garden-default", record.gardenId)
        assertEquals("Basil", record.plantName)
        assertEquals("pcs", record.unit)
        assertEquals(1000, record.notes.length)
        assertTrue(record.id.isNotBlank())
    }

    @Test
    fun harvestAndSaleDatesMustBeSupportedCalendarDays() {
        assertTrue(HarvestRecordRules.isValidEpochDay(20_000L))
        assertTrue(!HarvestRecordRules.isValidEpochDay(Long.MAX_VALUE))
        assertTrue(!HarvestRecordRules.isValidEpochDay(Long.MIN_VALUE))
        assertTrue(HarvestSaleRules.isValidEpochDay(20_000L))
        assertTrue(!HarvestSaleRules.isValidEpochDay(Long.MAX_VALUE))
        assertTrue(!HarvestSaleRules.isValidEpochDay(Long.MIN_VALUE))
    }

    @Test
    fun invalidHarvestDatesAreNotRetainedAsEpochZero() {
        val record = HarvestRecordRules.normalize(
            HarvestRecord(gardenId = " g ", plantName = "Tomato", quantity = 1.0, unit = "kg", harvestedEpochDay = Long.MAX_VALUE),
        )
        assertTrue(HarvestRecordRules.isValidEpochDay(record.harvestedEpochDay))
        assertEquals("g", record.gardenId)
        assertTrue(record.harvestedEpochDay != 0L)
    }

    @Test
    fun harvestSaleNormalizationBoundsAndSanitizesValues() {
        val sale = HarvestSaleRules.normalize(HarvestSale(
            gardenId = "", harvestRecordId = "record", cropName = " Tomato ", quantity = Double.NaN,
            unit = "", amount = Double.POSITIVE_INFINITY, currency = " inr ", soldEpochDay = -1, notes = " x ".repeat(300),
        ))
        assertEquals("garden-default", sale.gardenId)
        assertEquals("Tomato", sale.cropName)
        assertEquals(0.0, sale.quantity, 0.0)
        assertEquals(0.0, sale.amount, 0.0)
        assertEquals("INR", sale.currency)
        assertTrue(HarvestSaleRules.isValidEpochDay(sale.soldEpochDay))
        assertTrue(sale.notes.length <= 500)
    }
}
