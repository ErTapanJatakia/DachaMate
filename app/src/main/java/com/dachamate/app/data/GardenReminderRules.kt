package com.dachamate.app.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object GardenReminderRules {
    fun triggerEpochMillis(dueDate: LocalDate, zoneId: ZoneId): Long =
        dueDate.atTime(LocalTime.of(9, 0)).atZone(zoneId).toInstant().toEpochMilli()

    fun shouldSchedule(triggerEpochMillis: Long, nowEpochMillis: Long): Boolean =
        triggerEpochMillis > nowEpochMillis
}
