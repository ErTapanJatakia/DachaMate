package com.dachamate.app.data

enum class SoilTestReviewStatus { CURRENT, REVIEW_DUE, REVIEW_OVERDUE }

data class SoilTestReview(
    val status: SoilTestReviewStatus,
    val daysSinceTest: Long,
    val daysUntilReview: Long,
    val titleEn: String,
    val titleRu: String,
    val detailEn: String,
    val detailRu: String,
)

/** Review reminders do not claim that soil conditions have changed. */
object SoilTestReviewRules {
    const val MIN_REVIEW_INTERVAL_DAYS = 30L
    const val MAX_REVIEW_INTERVAL_DAYS = 1095L
    const val DEFAULT_REVIEW_INTERVAL_DAYS = 365L

    fun normalizeInterval(days: Long?): Long =
        days?.takeIf { it in MIN_REVIEW_INTERVAL_DAYS..MAX_REVIEW_INTERVAL_DAYS }
            ?: DEFAULT_REVIEW_INTERVAL_DAYS

    fun review(
        profile: SoilProfile,
        todayEpochDay: Long,
        reviewIntervalDays: Long = DEFAULT_REVIEW_INTERVAL_DAYS,
    ): SoilTestReview? {
        if (!SoilProfileRules.isValidEpochDay(todayEpochDay) ||
            !SoilProfileRules.isValidEpochDay(profile.testedEpochDay) ||
            reviewIntervalDays <= 0L
        ) return null

        val daysSince = todayEpochDay - profile.testedEpochDay
        if (daysSince < 0L) return null
        val safeInterval = normalizeInterval(reviewIntervalDays)
        val remaining = safeInterval - daysSince
        val status = when {
            remaining > 0L -> SoilTestReviewStatus.CURRENT
            remaining == 0L -> SoilTestReviewStatus.REVIEW_DUE
            else -> SoilTestReviewStatus.REVIEW_OVERDUE
        }
        val titleEn = when (status) {
            SoilTestReviewStatus.CURRENT -> "Soil test on file"
            SoilTestReviewStatus.REVIEW_DUE -> "Review soil test"
            SoilTestReviewStatus.REVIEW_OVERDUE -> "Soil test review overdue"
        }
        val titleRu = when (status) {
            SoilTestReviewStatus.CURRENT -> "Анализ почвы актуален"
            SoilTestReviewStatus.REVIEW_DUE -> "Пора пересмотреть анализ почвы"
            SoilTestReviewStatus.REVIEW_OVERDUE -> "Срок пересмотра анализа почвы прошёл"
        }
        val detailEn = when (status) {
            SoilTestReviewStatus.CURRENT -> "Recorded test is $daysSince day(s) old. Compare it with current crop plans."
            SoilTestReviewStatus.REVIEW_DUE -> "The review interval has been reached. Consider a fresh representative soil test."
            SoilTestReviewStatus.REVIEW_OVERDUE -> "The review interval passed ${-remaining} day(s) ago. Consider retesting before changing soil chemistry."
        }
        val detailRu = when (status) {
            SoilTestReviewStatus.CURRENT -> "С момента анализа прошло $daysSince дн. Сопоставьте результат с текущими планами посадок."
            SoilTestReviewStatus.REVIEW_DUE -> "Наступил срок пересмотра. Рассмотрите возможность нового репрезентативного анализа почвы."
            SoilTestReviewStatus.REVIEW_OVERDUE -> "Срок пересмотра прошёл на ${-remaining} дн. Перед изменением состава почвы рассмотрите повторный анализ."
        }
        return SoilTestReview(status, daysSince, remaining.coerceAtLeast(0L), titleEn, titleRu, detailEn, detailRu)
    }
}
