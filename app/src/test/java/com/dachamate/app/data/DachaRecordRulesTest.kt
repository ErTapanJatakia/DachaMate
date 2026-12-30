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
    fun householdAssetBarcodeAndPhotoReferencesAreNormalizedSafely() {
        val asset = DachaRecordRules.asset(
            HouseholdAsset(
                gardenId = "g",
                name = "Mower",
                barcode = "  1234\n5678  ",
                photoFileName = "asset-mower-123.img",
            ),
        )
        assertEquals("12345678", asset.barcode)
        assertEquals("asset-mower-123.img", asset.photoFileName)
        assertEquals("", DachaRecordRules.asset(asset.copy(photoFileName = "../outside.img")).photoFileName)
        assertEquals(100, DachaRecordRules.asset(asset.copy(barcode = "B".repeat(120))).barcode.length)
    }

    @Test
    fun householdAssetUpsertEditsOnlyMatchingGardenAndStableId() {
        val original = HouseholdAsset(id = "asset-1", gardenId = "g1", name = "Mower", category = "TOOLS")
        val otherGarden = HouseholdAsset(id = "asset-1", gardenId = "g2", name = "Other mower")
        val updated = HouseholdAssetRules.upsert(
            listOf(original, otherGarden),
            original.copy(name = "Electric mower", condition = "FAIR"),
        )
        assertEquals(2, updated.size)
        assertEquals("Electric mower", updated.first { it.gardenId == "g1" }.name)
        assertEquals("Other mower", updated.first { it.gardenId == "g2" }.name)
    }

    @Test
    fun householdAssetUpsertAddsNewAndNormalizesValues() {
        val added = HouseholdAssetRules.upsert(
            emptyList(),
            HouseholdAsset(id = "new", gardenId = " g ", name = "  Spade  ", notes = "N".repeat(1200)),
        ).single()
        assertEquals("g", added.gardenId)
        assertEquals("Spade", added.name)
        assertEquals(1000, added.notes.length)
    }

    @Test
    fun householdAssetRemoveIsGardenScopedAndBlankScopeIsSafe() {
        val values = listOf(
            HouseholdAsset(id = "same", gardenId = "g1", name = "Mower"),
            HouseholdAsset(id = "same", gardenId = "g2", name = "Other mower"),
        )
        assertEquals(2, HouseholdAssetRules.remove(values, " ", "same").size)
        val remaining = HouseholdAssetRules.remove(values, "g1", "same")
        assertEquals(1, remaining.size)
        assertEquals("g2", remaining.single().gardenId)
    }

    @Test
    fun propertyLifecycleRulesPreserveStableIdsAndStayGardenScoped() {
        val north = DachaPropertyRecord(id = "property-1", gardenId = "north", name = "Shed")
        val south = north.copy(gardenId = "south", name = "South shed")
        val edited = DachaPropertyRules.upsert(
            listOf(north, south),
            north.copy(name = "  Workshop ", condition = "FAIR"),
        )
        assertEquals(2, edited.size)
        assertEquals("Workshop", edited.first { it.gardenId == "north" }.name)
        assertEquals("property-1", edited.first { it.gardenId == "north" }.id)
        assertEquals("South shed", edited.first { it.gardenId == "south" }.name)

        val added = DachaPropertyRules.upsert(edited, DachaPropertyRecord(gardenId = "north", name = "Greenhouse"))
        assertEquals(3, added.size)
        assertEquals(3, DachaPropertyRules.remove(added, " ", "property-1").size)
        val remaining = DachaPropertyRules.remove(added, "north", "property-1")
        assertEquals(2, remaining.size)
        assertTrue(remaining.any { it.gardenId == "south" && it.id == "property-1" })
    }

    @Test
    fun propertyLifecycleRejectsBlankNamesAndNormalizesGardenScope() {
        val existing = DachaPropertyRecord(id = "existing", gardenId = "north", name = "Shed")
        val unchanged = DachaPropertyRules.upsert(listOf(existing), existing.copy(name = "   "))
        assertEquals(listOf(existing), unchanged)
        val normalized = DachaRecordRules.property(existing.copy(gardenId = "  north  "))
        assertEquals("north", normalized.gardenId)
    }

    @Test
    fun householdAssetUpsertRejectsBlankNamesWithoutChangingExistingRecords() {
        val existing = HouseholdAsset(id = "asset-1", gardenId = "g", name = "Mower")
        val unchanged = HouseholdAssetRules.upsert(listOf(existing), existing.copy(name = "   "))
        assertEquals(listOf(existing), unchanged)
        val blankInsert = HouseholdAssetRules.upsert(listOf(existing), HouseholdAsset(gardenId = "g", name = " "))
        assertEquals(listOf(existing), blankInsert)
    }

    @Test
    fun propertyTypesAndConditionStatesAreCanonicalized() {
        val property = DachaRecordRules.property(
            DachaPropertyRecord(gardenId = "g", name = "Shed", type = " fence ", condition = " poor "),
        )
        assertEquals("FENCE", property.type)
        assertEquals("POOR", property.condition)

        val unknownProperty = DachaRecordRules.property(
            DachaPropertyRecord(gardenId = "g", name = "Unknown", type = "barn-ish", condition = "unmapped"),
        )
        assertEquals("OTHER", unknownProperty.type)
        assertEquals("GOOD", unknownProperty.condition)

        val asset = DachaRecordRules.asset(
            HouseholdAsset(gardenId = "g", name = "Mower", condition = " critical "),
        )
        assertEquals("CRITICAL", asset.condition)
        assertEquals("GOOD", DachaRecordRules.asset(asset.copy(condition = "unknown")).condition)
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
    @Test
    fun propertyConditionSummaryUsesLatestInspectionAndCountsActionRequired() {
        val properties = listOf(
            DachaPropertyRecord(id = "shed", gardenId = "g", name = "Shed", condition = "GOOD"),
            DachaPropertyRecord(id = "fence", gardenId = "g", name = "Fence", condition = "POOR"),
            DachaPropertyRecord(id = "path", gardenId = "g", name = "Path", condition = "FAIR"),
            DachaPropertyRecord(id = "other", gardenId = "other", name = "Other", condition = "CRITICAL"),
        )
        val inspections = listOf(
            PropertyInspection(id = "old", gardenId = "g", propertyId = "shed", inspectedEpochDay = 100, condition = "CRITICAL"),
            PropertyInspection(id = "new", gardenId = "g", propertyId = "shed", inspectedEpochDay = 200, condition = "EXCELLENT"),
            PropertyInspection(id = "invalid", gardenId = "g", propertyId = "fence", inspectedEpochDay = Long.MAX_VALUE, condition = "GOOD"),
        )
        val summary = PropertyConditionSummaryRules.summarize(properties, inspections, " g ")
        assertEquals(3, summary.total)
        assertEquals(1, summary.excellent)
        assertEquals(0, summary.good)
        assertEquals(1, summary.fair)
        assertEquals(1, summary.poor)
        assertEquals(0, summary.critical)
        assertEquals(1, summary.attentionRequired)
    }

    @Test
    fun propertyConditionSummaryRejectsBlankScopeAndNormalizesUnknownConditions() {
        val properties = listOf(
            DachaPropertyRecord(id = "a", gardenId = "g", name = "Unknown state", condition = "unmapped"),
        )
        assertEquals(0, PropertyConditionSummaryRules.summarize(properties, emptyList(), " ").total)
        val summary = PropertyConditionSummaryRules.summarize(properties, emptyList(), "g")
        assertEquals(1, summary.total)
        assertEquals(1, summary.good)
    }

}
