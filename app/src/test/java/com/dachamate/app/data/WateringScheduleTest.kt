package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WateringScheduleTest {
    @Test
    fun nextWateringUsesConfiguredInterval() {
        assertEquals(20500L, WateringSchedule.nextWateringEpochDay(20493L, 7))
    }

    @Test
    fun intervalIsClampedToOneThroughSixtyDays() {
        assertEquals(20494L, WateringSchedule.nextWateringEpochDay(20493L, 0))
        assertEquals(20553L, WateringSchedule.nextWateringEpochDay(20493L, 90))
    }

    @Test
    fun daysUntilWateringCanRepresentOverdueItems() {
        assertEquals(-2L, WateringSchedule.daysUntilWatering(20495L, 20493L))
        assertEquals(3L, WateringSchedule.daysUntilWatering(20493L, 20496L))
    }
}
