package com.dachamate.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Derived, non-binding household equipment lifecycle indicators. */
data class AssetLifecycleSnapshot(
    val estimatedCurrentValue: Double?,
    val estimatedReplacementEpochDay: Long?,
    val warrantyStatus: String,
)

/**
 * Uses only dates and values explicitly recorded by the household.
 * Straight-line depreciation is an estimate, not an appraisal or resale quote.
 */
object AssetLifecycleRules {
    const val WARRANTY_NOT_RECORDED = "NOT_RECORDED"
    const val WARRANTY_ACTIVE = "ACTIVE"
    const val WARRANTY_EXPIRED = "EXPIRED"

    fun snapshot(asset: HouseholdAsset, todayEpochDay: Long): AssetLifecycleSnapshot {
        if (!DachaRecordRules.isValidEpochDay(todayEpochDay)) {
            return AssetLifecycleSnapshot(null, null, WARRANTY_NOT_RECORDED)
        }
        val today = LocalDate.ofEpochDay(todayEpochDay)
        val purchase = asset.purchaseEpochDay
            ?.takeIf(DachaRecordRules::isValidEpochDay)
            ?.let(LocalDate::ofEpochDay)
        val usefulLife = asset.expectedUsefulLifeYears.takeIf { it in 1..100 }
        val replacement = if (purchase != null && usefulLife != null) {
            runCatching { purchase.plusYears(usefulLife.toLong()).toEpochDay() }.getOrNull()
        } else null
        val estimatedValue = if (
            purchase != null && usefulLife != null &&
            asset.purchaseCost.isFinite() && asset.purchaseCost >= 0.0 &&
            !today.isBefore(purchase)
        ) {
            val end = runCatching { purchase.plusYears(usefulLife.toLong()) }.getOrNull()
            if (end == null || !end.isAfter(purchase)) null
            else {
                val totalDays = ChronoUnit.DAYS.between(purchase, end).toDouble()
                val elapsedDays = ChronoUnit.DAYS.between(purchase, today).toDouble().coerceAtMost(totalDays)
                (asset.purchaseCost * (1.0 - elapsedDays / totalDays)).coerceAtLeast(0.0)
            }
        } else null
        val warrantyStatus = asset.warrantyExpiryEpochDay
            ?.takeIf(DachaRecordRules::isValidEpochDay)
            ?.let { if (it >= todayEpochDay) WARRANTY_ACTIVE else WARRANTY_EXPIRED }
            ?: WARRANTY_NOT_RECORDED
        return AssetLifecycleSnapshot(estimatedValue, replacement, warrantyStatus)
    }
}
