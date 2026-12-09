package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class GardenReminderRulesTest {
    @Test
    fun schedulesReminderAtNineInTheMorningLocalTime() {
        val date = LocalDate.of(2026, 7, 12)
        val zone = ZoneId.of("Asia/Kolkata")
        val expected = date.atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        assertEquals(expected, GardenReminderRules.triggerEpochMillis(date, zone))
    }

    @Test
    fun onlyFutureRemindersAreScheduled() {
        assertTrue(GardenReminderRules.shouldSchedule(2000L, 1000L))
        assertFalse(GardenReminderRules.shouldSchedule(1000L, 1000L))
        assertFalse(GardenReminderRules.shouldSchedule(500L, 1000L))
    }
}
