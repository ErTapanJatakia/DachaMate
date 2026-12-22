package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class AssetLifecycleRulesTest {
    private val purchaseDay = LocalDate.of(2022, 1, 1).toEpochDay()

    @Test
    fun estimatesStraightLineValueAndReplacementDateFromRecordedPurchaseData() {
        val asset = HouseholdAsset(
            gardenId = "north", name = "Mower",
            purchaseEpochDay = purchaseDay, purchaseCost = 1200.0,
            assetCurrency = "INR", expectedUsefulLifeYears = 2,
            warrantyExpiryEpochDay = LocalDate.of(2027, 1, 1).toEpochDay(),
        )
        val result = AssetLifecycleRules.snapshot(asset, LocalDate.of(2023, 1, 1).toEpochDay())
        assertEquals(600.0, result.estimatedCurrentValue!!, 0.01)
        assertEquals(LocalDate.of(2024, 1, 1).toEpochDay(), result.estimatedReplacementEpochDay)
        assertEquals(AssetLifecycleRules.WARRANTY_ACTIVE, result.warrantyStatus)
    }

    @Test
    fun estimatedValueNeverBecomesNegativeAndWarrantyExpiresAfterExpiryDate() {
        val asset = HouseholdAsset(
            gardenId = "north", name = "Pump",
            purchaseEpochDay = purchaseDay, purchaseCost = 900.0,
            expectedUsefulLifeYears = 2,
            warrantyExpiryEpochDay = LocalDate.of(2023, 1, 1).toEpochDay(),
        )
        val result = AssetLifecycleRules.snapshot(asset, LocalDate.of(2026, 1, 2).toEpochDay())
        assertEquals(0.0, result.estimatedCurrentValue!!, 0.001)
        assertEquals(AssetLifecycleRules.WARRANTY_EXPIRED, result.warrantyStatus)
    }

    @Test
    fun incompletePurchaseDataDoesNotInventValueOrReplacementDate() {
        val asset = HouseholdAsset(gardenId = "north", name = "Unknown purchase date", purchaseCost = 500.0, expectedUsefulLifeYears = 5)
        val result = AssetLifecycleRules.snapshot(asset, LocalDate.of(2026, 12, 15).toEpochDay())
        assertNull(result.estimatedCurrentValue)
        assertNull(result.estimatedReplacementEpochDay)
        assertEquals(AssetLifecycleRules.WARRANTY_NOT_RECORDED, result.warrantyStatus)
    }

    @Test
    fun missingPurchaseCostDoesNotProduceAZeroValueEstimate() {
        val asset = HouseholdAsset(
            gardenId = "north", name = "Inherited pump",
            purchaseEpochDay = purchaseDay, expectedUsefulLifeYears = 10,
        )
        val result = AssetLifecycleRules.snapshot(asset, LocalDate.of(2024, 1, 1).toEpochDay())
        assertNull(result.estimatedCurrentValue)
        assertEquals(LocalDate.of(2032, 1, 1).toEpochDay(), result.estimatedReplacementEpochDay)
    }

    @Test
    fun invalidLifecycleMetadataIsBoundedAndCanonicalized() {
        val normalized = DachaRecordRules.asset(
            HouseholdAsset(
                gardenId = "north", name = "Generator", manufacturer = "  Maker  ", model = " Model X ",
                serialNumber = " S-123 ", purchaseEpochDay = Long.MAX_VALUE, purchaseCost = Double.NaN,
                assetCurrency = "rupees", expectedUsefulLifeYears = 999,
                warrantyExpiryEpochDay = Long.MIN_VALUE, maintenanceIntervalDays = 999999,
            ),
        )
        assertEquals("Maker", normalized.manufacturer)
        assertEquals("Model X", normalized.model)
        assertEquals("S-123", normalized.serialNumber)
        assertNull(normalized.purchaseEpochDay)
        assertEquals(0.0, normalized.purchaseCost, 0.0)
        assertEquals("INR", normalized.assetCurrency)
        assertEquals(0, normalized.expectedUsefulLifeYears)
        assertNull(normalized.warrantyExpiryEpochDay)
        assertEquals(0, normalized.maintenanceIntervalDays)
    }
}
