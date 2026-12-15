package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EquipmentInventoryRulesTest {
    @Test fun assetNormalizationBoundsMetadataAndKeepsLegacyDefaults() {
        val legacy = DachaRecordRules.asset(HouseholdAsset(gardenId = " garden-a ", name = " Spade "))
        assertEquals("garden-a", legacy.gardenId)
        assertEquals("Spade", legacy.name)
        assertEquals("", legacy.serialNumber)
        assertEquals(0, legacy.serviceIntervalDays)

        val normalized = DachaRecordRules.asset(
            legacy.copy(
                manufacturerModel = " Maker / Model ".repeat(8),
                serialNumber = " SN-42 ",
                purchaseDate = "2026-01-15",
                warrantyUntil = "not-a-date",
                serviceIntervalDays = 99999,
            ),
        )
        assertEquals(100, normalized.manufacturerModel.length)
        assertEquals("SN-42", normalized.serialNumber)
        assertEquals("", normalized.warrantyUntil)
        assertEquals(3650, normalized.serviceIntervalDays)
    }

    @Test fun serviceStatusUsesDueDateAndThirtyDayWindow() {
        val today = LocalDate.parse("2026-12-15")
        fun asset(next: String) = HouseholdAsset(gardenId = "g1", name = "Pump", nextServiceDate = next)
        assertEquals("OVERDUE", HouseholdAssetRules.serviceStatus(asset("2026-12-14"), today))
        assertEquals("DUE_TODAY", HouseholdAssetRules.serviceStatus(asset("2026-12-15"), today))
        assertEquals("UPCOMING", HouseholdAssetRules.serviceStatus(asset("2027-01-01"), today))
        assertEquals("SCHEDULED", HouseholdAssetRules.serviceStatus(asset("2027-02-01"), today))
        assertEquals("UNSCHEDULED", HouseholdAssetRules.serviceStatus(asset("invalid"), today))
    }

    @Test fun warrantyStatusDistinguishesActiveExpiredAndUnspecified() {
        val today = LocalDate.parse("2026-12-15")
        assertEquals("ACTIVE", HouseholdAssetRules.warrantyStatus(
            HouseholdAsset(gardenId = "g1", name = "Mower", warrantyUntil = "2026-12-15"), today,
        ))
        assertEquals("EXPIRED", HouseholdAssetRules.warrantyStatus(
            HouseholdAsset(gardenId = "g1", name = "Mower", warrantyUntil = "2026-12-14"), today,
        ))
        assertEquals("UNSPECIFIED", HouseholdAssetRules.warrantyStatus(
            HouseholdAsset(gardenId = "g1", name = "Mower"), today,
        ))
    }

    @Test fun recordingServiceAdvancesNextDueDateFromServiceDate() {
        val pump = HouseholdAsset(
            gardenId = "g1", name = "Pump", serviceIntervalDays = 90, nextServiceDate = "2026-12-01",
        )
        val serviced = HouseholdAssetRules.recordService(pump, LocalDate.parse("2026-12-15"))
        assertEquals("2026-12-15", serviced.lastServiceDate)
        assertEquals("2027-03-15", serviced.nextServiceDate)
        assertEquals("2026-12-01", pump.nextServiceDate)
    }

    @Test fun zeroIntervalRecordsLastServiceWithoutInventingNextDate() {
        val asset = HouseholdAsset(gardenId = "g1", name = "Ladder")
        val serviced = HouseholdAssetRules.recordService(asset, LocalDate.parse("2026-12-15"))
        assertEquals("2026-12-15", serviced.lastServiceDate)
        assertEquals("", serviced.nextServiceDate)
    }

    @Test fun inventoryUpsertAndRemovalRemainGardenScoped() {
        val first = HouseholdAsset(gardenId = "g1", name = "Spade")
        val otherGarden = HouseholdAsset(gardenId = "g2", name = "Spade", id = first.id)
        val updated = HouseholdAssetRules.upsert(listOf(first, otherGarden), first.copy(serialNumber = "A-1"))
        assertEquals("A-1", updated.first().serialNumber)
        assertEquals("", updated.last().serialNumber)
        val removed = HouseholdAssetRules.remove(updated, "g1", first.id)
        assertEquals(listOf(otherGarden.id), removed.map { it.id })
        assertFalse(removed.any { it.gardenId == "g1" })
    }
}
