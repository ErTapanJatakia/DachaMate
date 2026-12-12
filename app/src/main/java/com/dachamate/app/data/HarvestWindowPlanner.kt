package com.dachamate.app.data

import java.time.LocalDate

enum class HarvestWindowStatus { UPCOMING, IN_WINDOW, PASSED }

/**
 * A transparent harvest estimate based on the grower's recorded planting date
 * and the variety's stated days-to-maturity. It is not a weather or yield forecast.
 */
data class HarvestWindowEstimate(
    val cropId: String,
    val plantedDate: LocalDate,
    val earliestHarvestDate: LocalDate,
    val latestHarvestDate: LocalDate,
    val status: HarvestWindowStatus,
    val daysUntilEarliest: Long,
    val daysUntilLatest: Long,
)

object HarvestWindowPlanner {
    const val MIN_MATURITY_DAYS = 1
    const val MAX_MATURITY_DAYS = 365

    fun estimate(
        cropId: String,
        plantedDate: LocalDate,
        maturityMinDays: Int,
        maturityMaxDays: Int,
        today: LocalDate,
    ): HarvestWindowEstimate? {
        val normalizedCrop = PlantingCalendarPlanner.normalizeCropId(cropId)
        if (normalizedCrop.isBlank() || maturityMinDays !in MIN_MATURITY_DAYS..MAX_MATURITY_DAYS ||
            maturityMaxDays !in maturityMinDays..MAX_MATURITY_DAYS
        ) return null

        return runCatching {
            val earliest = plantedDate.plusDays(maturityMinDays.toLong())
            val latest = plantedDate.plusDays(maturityMaxDays.toLong())
            val status = when {
                today.isBefore(earliest) -> HarvestWindowStatus.UPCOMING
                today.isAfter(latest) -> HarvestWindowStatus.PASSED
                else -> HarvestWindowStatus.IN_WINDOW
            }
            HarvestWindowEstimate(
                cropId = normalizedCrop,
                plantedDate = plantedDate,
                earliestHarvestDate = earliest,
                latestHarvestDate = latest,
                status = status,
                daysUntilEarliest = today.toEpochDay().let { earliest.toEpochDay() - it },
                daysUntilLatest = today.toEpochDay().let { latest.toEpochDay() - it },
            )
        }.getOrNull()
    }

    /** Returns an estimate only when all required, user-supplied inputs are available. */
    fun estimateForToday(
        cropId: String,
        plantedDate: LocalDate?,
        maturityMinDays: Int?,
        maturityMaxDays: Int?,
        today: LocalDate,
    ): HarvestWindowEstimate? {
        if (plantedDate == null || maturityMinDays == null || maturityMaxDays == null) return null
        return estimate(cropId, plantedDate, maturityMinDays, maturityMaxDays, today)
    }
}
