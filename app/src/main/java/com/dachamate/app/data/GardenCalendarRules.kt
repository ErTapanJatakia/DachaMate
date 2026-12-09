package com.dachamate.app.data

import java.time.YearMonth

data class GardenAgendaItem(val epochDay: Long, val kind: String, val title: String, val detail: String = "")

object GardenCalendarRules {
    fun leadingBlankCells(month: YearMonth): Int = month.atDay(1).dayOfWeek.value - 1

    fun weekCount(month: YearMonth): Int =
        (leadingBlankCells(month) + month.lengthOfMonth() + 6) / 7

    fun plantsDueOn(plants: List<GardenPlant>, epochDay: Long): List<GardenPlant> =
        plants.filter { it.nextWateringEpochDay == epochDay }.sortedBy { it.name }

    fun overduePlants(plants: List<GardenPlant>, todayEpochDay: Long): List<GardenPlant> =
        plants.filter { it.nextWateringEpochDay < todayEpochDay }.sortedBy { it.nextWateringEpochDay }

    fun plantsExpectedHarvestOn(plants: List<GardenPlant>, epochDay: Long): List<GardenPlant> =
        plants.filter { it.expectedHarvestEpochDay == epochDay }.sortedBy { it.name.lowercase() }

    fun upcomingHarvests(plants: List<GardenPlant>, fromEpochDay: Long, throughEpochDay: Long): List<GardenPlant> =
        plants.filter { it.expectedHarvestEpochDay?.let { day -> day in fromEpochDay..throughEpochDay } == true }
            .sortedWith(compareBy<GardenPlant> { it.expectedHarvestEpochDay }.thenBy { it.name.lowercase() })

    fun agenda(plants: List<GardenPlant>, reminders: List<GardenCareReminder>, tasks: List<DachaTask>,
        irrigationSystems: List<IrrigationSystem>, fromEpochDay: Long, throughEpochDay: Long): List<GardenAgendaItem> {
        if (throughEpochDay < fromEpochDay) return emptyList()
        val items = mutableListOf<GardenAgendaItem>()
        plants.forEach { plant ->
            var due = plant.nextWateringEpochDay
            val interval = plant.wateringIntervalDays.coerceIn(1, 60).toLong()
            while (due < fromEpochDay) due += interval
            while (due <= throughEpochDay) { items += GardenAgendaItem(due, "WATERING", plant.name); due += interval }
            plant.expectedHarvestEpochDay?.takeIf { it in fromEpochDay..throughEpochDay }?.let {
                items += GardenAgendaItem(it, "HARVEST", plant.name)
            }
        }
        reminders.filter { it.enabled }.forEach { reminder ->
            var due = reminder.dueEpochDay
            val interval = reminder.repeatIntervalDays.coerceIn(0, 365).toLong()
            if (interval > 0L) while (due < fromEpochDay) due += interval
            if (interval == 0L && due in fromEpochDay..throughEpochDay) items += GardenAgendaItem(due, "CARE", reminder.title, reminder.plantName)
            else if (interval > 0L) while (due <= throughEpochDay) {
                if (due >= fromEpochDay) items += GardenAgendaItem(due, "CARE", reminder.title, reminder.plantName)
                due += interval
            }
        }
        tasks.filter { !it.completed }.forEach { task ->
            task.dueEpochDay?.takeIf { it in fromEpochDay..throughEpochDay }?.let { items += GardenAgendaItem(it, "TASK", task.title, task.category) }
        }
        val codes = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
        irrigationSystems.filter { it.enabled }.forEach { system ->
            val days = system.scheduleDays.split(',').map { it.trim().uppercase() }.toSet()
            var day = fromEpochDay
            while (days.isNotEmpty() && day <= throughEpochDay) {
                val date = java.time.LocalDate.ofEpochDay(day)
                if (codes[date.dayOfWeek.value - 1] in days) items += GardenAgendaItem(day, "IRRIGATION", system.name, system.startTime)
                day++
            }
        }
        return items.sortedWith(compareBy<GardenAgendaItem> { it.epochDay }.thenBy { it.kind }.thenBy { it.title.lowercase() })
    }
}
