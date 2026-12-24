package com.dachamate.app.data

/**
 * Derived utility-meter usage. A decrease is treated as a meter reset/replacement,
 * not negative consumption; the interval is excluded and surfaced in resetCount.
 */
data class UtilityConsumptionSummary(
    val gardenId: String,
    val meterType: String,
    val unit: String,
    val totalUsage: Double,
    val latestPeriodUsage: Double?,
    val latestPeriodDays: Int?,
    val readingCount: Int,
    val resetCount: Int,
)

object UtilityConsumptionRules {
    private fun isValidRecordedDate(epochDay: Long): Boolean =
        try {
            java.time.LocalDate.ofEpochDay(epochDay)
            true
        } catch (_: java.time.DateTimeException) {
            false
        }

    fun summaries(readings: List<UtilityReading>): List<UtilityConsumptionSummary> {
        return readings
            .filter {
                it.meterType.isNotBlank() && it.unit.isNotBlank() &&
                    it.reading.isFinite() && it.reading >= 0.0 &&
                    isValidRecordedDate(it.recordedEpochDay)
            }
            .groupBy { Triple(it.gardenId, it.meterType.trim().uppercase(), it.unit.trim()) }
            .map { (key, group) ->
                // There is only a calendar date, not a timestamp. Keep the highest
                // same-day value so duplicate entries cannot create artificial usage.
                val ordered = group.groupBy { it.recordedEpochDay }
                    .toSortedMap()
                    .values
                    .map { sameDay -> sameDay.maxBy { it.reading } }
                var total = 0.0
                var resets = 0
                var latestUsage: Double? = null
                var latestDays: Int? = null
                ordered.zipWithNext().forEach { (previous, current) ->
                    val delta = current.reading - previous.reading
                    if (delta < 0.0) {
                        resets += 1
                        latestUsage = null
                        latestDays = null
                    } else {
                        total += delta
                        latestUsage = delta
                        latestDays = (current.recordedEpochDay - previous.recordedEpochDay)
                            .coerceAtMost(Int.MAX_VALUE.toLong())
                            .toInt()
                    }
                }
                UtilityConsumptionSummary(
                    gardenId = key.first,
                    meterType = key.second,
                    unit = key.third,
                    totalUsage = total,
                    latestPeriodUsage = latestUsage,
                    latestPeriodDays = latestDays,
                    readingCount = ordered.size,
                    resetCount = resets,
                )
            }
            .sortedWith(compareBy<UtilityConsumptionSummary> { it.gardenId }.thenBy { it.meterType }.thenBy { it.unit })
    }
}
