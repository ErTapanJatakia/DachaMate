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
 * Depreciation is a simple straight-line estimate, not an appraisal or resale quote.
 */
object AssetLifecycleRules {
    const val WARRANTY_NOT_RECORDED = "NOT_RECORDED"
    const val WARRANTY_ACTIVE = "ACTIVE"
    const val WARRANTY_EXPIRED = "EXPIRED"

    fun snapshot(asset: HouseholdAsset, todayEpochDay: Long): AssetLifecycleSnapshot {
        val value = DachaRecordRules.asset(asset)
        if (!DachaRecordRules.isValidEpochDay(todayEpochDay)) {
            return AssetLifecycleSnapshot(null, null, WARRANTY_NOT_RECORDED)
        }
        val today = LocalDate.ofEpochDay(todayEpochDay)
        val purchase = value.purchaseEpochDay?.takeIf(DachaRecordRules::isValidEpochDay)?.let(LocalDate::ofEpochDay)
        val replacement = if (purchase != null && value.expectedUsefulLifeYears in 1..100) {
            runCatching { purchase.plusYears(value.expectedUsefulLifeYears.toLong()).toEpochDay() }.getOrNull()
        } else null
        val estimatedValue = if (purchase != null && value.expectedUsefulLifeYears in 1..100 &&
            value.purchaseCost.isFinite() && value.purchaseCost >= 0.0 && !today.isBefore(purchase)
        ) {
            val end = runCatching { purchase.plusYears(value.expectedUsefulLifeYears.toLong()) }.getOrNull()
            if (end == null || !end.isAfter(purchase)) null
            else {
                val totalDays = ChronoUnit.DAYS.between(purchase, end).toDouble()
                val elapsedDays = ChronoUnit.DAYS.between(purchase, today).toDouble().coerceAtMost(totalDays)
                (value.purchaseCost * (1.0 - elapsedDays / totalDays)).coerceAtLeast(0.0)
            }
        } else null
        val warrantyStatus = value.warrantyExpiryEpochDay?.takeIf(DachaRecordRules::isValidEpochDay)?.let {
            if (it >= todayEpochDay) WARRANTY_ACTIVE else WARRANTY_EXPIRED
        } ?: WARRANTY_NOT_RECORDED
        return AssetLifecycleSnapshot(estimatedValue, replacement, warrantyStatus)
    }
}
