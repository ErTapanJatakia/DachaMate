package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SoilTestReviewRulesTest {
    private val today = LocalDate.of(2026, 12, 12).toEpochDay()
    private fun profile(daysAgo: Long) = SoilProfile(gardenId = "garden-a", zoneId = "bed-1", testedEpochDay = today - daysAgo)

    @Test fun recentTestRemainsCurrentUntilConfiguredInterval() {
        val review = requireNotNull(SoilTestReviewRules.review(profile(364), today))
        assertEquals(SoilTestReviewStatus.CURRENT, review.status)
        assertEquals(1L, review.daysUntilReview)
        assertTrue(review.titleEn.isNotBlank() && review.titleRu.isNotBlank())
    }

    @Test fun reviewBecomesDueAtExactIntervalBoundary() {
        val review = requireNotNull(SoilTestReviewRules.review(profile(365), today))
        assertEquals(SoilTestReviewStatus.REVIEW_DUE, review.status)
        assertEquals(0L, review.daysUntilReview)
        assertTrue(review.detailEn.contains("fresh"))
        assertTrue(review.detailRu.isNotBlank())
    }

    @Test fun oldTestIsMarkedOverdueWithoutClaimingSoilHasChanged() {
        val review = requireNotNull(SoilTestReviewRules.review(profile(400), today))
        assertEquals(SoilTestReviewStatus.REVIEW_OVERDUE, review.status)
        assertEquals(35L, review.daysSinceTest - 365L)
        assertTrue(review.detailEn.contains("before changing soil chemistry"))
    }

    @Test fun customReviewIntervalIsSupported() {
        val review = requireNotNull(SoilTestReviewRules.review(profile(30), today, reviewIntervalDays = 30))
        assertEquals(SoilTestReviewStatus.REVIEW_DUE, review.status)
    }

    @Test fun configurableIntervalBoundsAreCentralizedAndSafe() {
        assertEquals(30L, SoilTestReviewRules.normalizeInterval(30L))
        assertEquals(1095L, SoilTestReviewRules.normalizeInterval(1095L))
        assertEquals(365L, SoilTestReviewRules.normalizeInterval(null))
        assertEquals(365L, SoilTestReviewRules.normalizeInterval(29L))
        assertEquals(365L, SoilTestReviewRules.normalizeInterval(1096L))
    }

    @Test fun maximumCustomIntervalControlsDueDate() {
        val review = requireNotNull(SoilTestReviewRules.review(profile(1095), today, reviewIntervalDays = 1095))
        assertEquals(SoilTestReviewStatus.REVIEW_DUE, review.status)
        assertEquals(0L, review.daysUntilReview)
    }

    @Test fun invalidConfiguredReviewIntervalsFallBackToSafeDefault() {
        val tooShort = requireNotNull(SoilTestReviewRules.review(profile(365), today, reviewIntervalDays = 1))
        val tooLong = requireNotNull(SoilTestReviewRules.review(profile(365), today, reviewIntervalDays = 5000))
        assertEquals(SoilTestReviewStatus.REVIEW_DUE, tooShort.status)
        assertEquals(SoilTestReviewStatus.REVIEW_DUE, tooLong.status)
        assertEquals(365L, tooShort.daysSinceTest)
        assertEquals(365L, tooLong.daysSinceTest)
    }

    @Test fun futureDatesInvalidDatesAndNonPositiveIntervalsAreRejected() {
        assertNull(SoilTestReviewRules.review(profile(-1), today))
        assertNull(SoilTestReviewRules.review(profile(0), Long.MAX_VALUE))
        assertNull(SoilTestReviewRules.review(profile(0), today, reviewIntervalDays = 0))
        assertNull(SoilTestReviewRules.review(profile(0), today, reviewIntervalDays = -1))
    }
}
