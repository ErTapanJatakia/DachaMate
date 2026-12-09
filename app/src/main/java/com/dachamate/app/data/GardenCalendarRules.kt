package com.dachamate.app.data

import java.time.YearMonth

object GardenCalendarRules {
    fun leadingBlankCells(month: YearMonth): Int = month.atDay(1).dayOfWeek.value - 1

    fun weekCount(month: YearMonth): Int =
        (leadingBlankCells(month) + month.lengthOfMonth() + 6) / 7

    fun plantsDueOn(plants: List<GardenPlant>, epochDay: Long): List<GardenPlant> =
        plants.filter { it.nextWateringEpochDay == epochDay }.sortedBy { it.name }

    fun overduePlants(plants: List<GardenPlant>, todayEpochDay: Long): List<GardenPlant> =
        plants.filter { it.nextWateringEpochDay < todayEpochDay }.sortedBy { it.nextWateringEpochDay }
}
