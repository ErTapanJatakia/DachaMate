package com.dachamate.app.data

import java.time.LocalDate
import java.time.YearMonth

data class GardenAgendaItem(val epochDay: Long, val kind: String, val title: String, val detail: String = "")

data class GardenAgendaSummary(
    val total: Int,
    val watering: Int,
    val harvest: Int,
    val care: Int,
    val tasks: Int,
    val irrigation: Int,
    val planting: Int,
    val activeDays: Int,
    val nextEpochDay: Long?,
)

object GardenCalendarRules {
    private const val MAX_AGENDA_RANGE_DAYS = 365L
    private fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    private fun firstOccurrenceOnOrAfter(dueEpochDay: Long, intervalDays: Long, fromEpochDay: Long): Long {
        if (dueEpochDay >= fromEpochDay) return dueEpochDay
        val daysBehind = fromEpochDay - dueEpochDay
        val intervals = (daysBehind + intervalDays - 1L) / intervalDays
        return dueEpochDay + intervals * intervalDays
    }

    fun agendaSummary(items: List<GardenAgendaItem>): GardenAgendaSummary = GardenAgendaSummary(
        total = items.size,
        watering = items.count { it.kind == "WATERING" },
        harvest = items.count { it.kind == "HARVEST" },
        care = items.count { it.kind == "CARE" },
        tasks = items.count { it.kind == "TASK" },
        irrigation = items.count { it.kind == "IRRIGATION" },
        planting = items.count { it.kind == "PLANTING" },
        activeDays = items.map { it.epochDay }.distinct().size,
        nextEpochDay = items.minOfOrNull { it.epochDay },
    )

    fun leadingBlankCells(month: YearMonth): Int = month.atDay(1).dayOfWeek.value - 1

    fun weekCount(month: YearMonth): Int =
        (leadingBlankCells(month) + month.lengthOfMonth() + 6) / 7

    fun plantsDueOn(plants: List<GardenPlant>, epochDay: Long): List<GardenPlant> =
        plants.filter { isValidEpochDay(it.nextWateringEpochDay) && it.nextWateringEpochDay == epochDay }.sortedBy { it.name }

    fun overduePlants(plants: List<GardenPlant>, todayEpochDay: Long): List<GardenPlant> {
        if (!isValidEpochDay(todayEpochDay)) return emptyList()
        return plants.filter { isValidEpochDay(it.nextWateringEpochDay) && it.nextWateringEpochDay < todayEpochDay }
            .sortedBy { it.nextWateringEpochDay }
    }

    fun plantsExpectedHarvestOn(plants: List<GardenPlant>, epochDay: Long): List<GardenPlant> =
        plants.filter { it.expectedHarvestEpochDay?.let { day -> isValidEpochDay(day) && day == epochDay } == true }
            .sortedBy { it.name.lowercase() }

    fun upcomingHarvests(plants: List<GardenPlant>, fromEpochDay: Long, throughEpochDay: Long): List<GardenPlant> {
        if (!isValidEpochDay(fromEpochDay) || !isValidEpochDay(throughEpochDay) || throughEpochDay < fromEpochDay || throughEpochDay - fromEpochDay > MAX_AGENDA_RANGE_DAYS) return emptyList()
        return plants.filter { it.expectedHarvestEpochDay?.let { day -> isValidEpochDay(day) && day in fromEpochDay..throughEpochDay } == true }
            .sortedWith(compareBy<GardenPlant> { it.expectedHarvestEpochDay }.thenBy { it.name.lowercase() })
    }

    /** Builds a single-garden agenda so household records never leak across dachas. */
    fun agendaForGarden(
        gardenId: String,
        plants: List<GardenPlant>,
        reminders: List<GardenCareReminder>,
        tasks: List<DachaTask>,
        irrigationSystems: List<IrrigationSystem>,
        fromEpochDay: Long,
        throughEpochDay: Long,
        plantingRegion: PlantingRegion? = null,
        plantingCropIds: Collection<String> = emptyList(),
        plantingPhases: Collection<PlantingPhase> = emptyList(),
        languageTag: String = "ru-RU",
    ): List<GardenAgendaItem> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return emptyList()
        val scheduled = agenda(
            plants.filter { it.gardenId.trim() == scope },
            reminders.filter { it.gardenId.trim() == scope },
            tasks.filter { it.gardenId.trim() == scope },
            irrigationSystems.filter { it.gardenId.trim() == scope },
            fromEpochDay,
            throughEpochDay,
        )
        val planting = if (plantingRegion == null || plantingCropIds.isEmpty() || plantingPhases.isEmpty()) {
            emptyList()
        } else {
            plantingAgenda(plantingCropIds, plantingRegion, plantingPhases, fromEpochDay, throughEpochDay)
        }
        val estimatedHarvests = plants.asSequence()
            .filter { it.gardenId.trim() == scope && it.expectedHarvestEpochDay == null }
            .mapNotNull { plant ->
                val estimate = HarvestEstimateRules.estimate(plant, fromEpochDay) ?: return@mapNotNull null
                val day = estimate.expectedEpochDay
                if (!isValidEpochDay(day) || day !in fromEpochDay..throughEpochDay) return@mapNotNull null
                val english = LanguageRules.normalize(languageTag) == "en-IN"
                GardenAgendaItem(
                    epochDay = day,
                    kind = "HARVEST",
                    title = if (english) "Harvest estimate: ${plant.name}" else "Ориентир сбора: ${plant.name}",
                    detail = if (english) {
                        "Estimated from the offline crop guide; inspect actual ripeness before harvesting."
                    } else {
                        "Оценка по офлайн-справочнику; проверьте фактическую зрелость перед сбором."
                    },
                )
            }
            .toList()
        return (scheduled + planting + estimatedHarvests).sortedWith(
            compareBy<GardenAgendaItem> { it.epochDay }.thenBy { it.kind }.thenBy { it.title.lowercase() },
        )
    }

    private fun careReminderDetail(reminder: GardenCareReminder): String =
        listOf(reminder.type, reminder.plantName, reminder.note)
            .map(String::trim)
            .filter(String::isNotBlank)
            .joinToString(" · ")

    /** Adds verified regional planting windows without presenting them as weather forecasts. */
    fun plantingAgenda(
        cropIds: Collection<String>,
        region: PlantingRegion,
        phases: Collection<PlantingPhase>,
        fromEpochDay: Long,
        throughEpochDay: Long,
    ): List<GardenAgendaItem> {
        if (!isValidEpochDay(fromEpochDay) || !isValidEpochDay(throughEpochDay) ||
            throughEpochDay < fromEpochDay || throughEpochDay - fromEpochDay > MAX_AGENDA_RANGE_DAYS
        ) return emptyList()
        val today = LocalDate.ofEpochDay(fromEpochDay)
        return cropIds.flatMap { cropId ->
            phases.mapNotNull { phase ->
                val opportunity = PlantingCalendarPlanner.nextOpportunity(cropId, region, phase, today)
                    ?: return@mapNotNull null
                val eventDay = if (opportunity.timing == PlantingTiming.IN_WINDOW) fromEpochDay
                    else opportunity.startDate.toEpochDay()
                if (eventDay !in fromEpochDay..throughEpochDay) return@mapNotNull null
                GardenAgendaItem(
                    epochDay = eventDay,
                    kind = "PLANTING",
                    title = opportunity.cropId,
                    detail = phase.name,
                )
            }
        }.distinctBy { Triple(it.title, it.detail, it.epochDay) }
            .sortedWith(compareBy<GardenAgendaItem> { it.epochDay }.thenBy { it.title })
    }

    fun agenda(
        plants: List<GardenPlant>,
        reminders: List<GardenCareReminder>,
        tasks: List<DachaTask>,
        irrigationSystems: List<IrrigationSystem>,
        fromEpochDay: Long,
        throughEpochDay: Long,
    ): List<GardenAgendaItem> {
        if (!isValidEpochDay(fromEpochDay) || !isValidEpochDay(throughEpochDay) || throughEpochDay < fromEpochDay || throughEpochDay - fromEpochDay > MAX_AGENDA_RANGE_DAYS) return emptyList()
        val items = mutableListOf<GardenAgendaItem>()
        plants.forEach { plant ->
            if (!isValidEpochDay(plant.nextWateringEpochDay)) return@forEach
            val interval = plant.wateringIntervalDays.coerceIn(1, 60).toLong()
            var due = firstOccurrenceOnOrAfter(plant.nextWateringEpochDay, interval, fromEpochDay)
            while (due <= throughEpochDay) {
                items += GardenAgendaItem(due, "WATERING", plant.name)
                due += interval
            }
            plant.expectedHarvestEpochDay?.takeIf { isValidEpochDay(it) && it in fromEpochDay..throughEpochDay }?.let {
                items += GardenAgendaItem(it, "HARVEST", plant.name)
            }
        }
        reminders.filter { it.enabled && isValidEpochDay(it.dueEpochDay) }.forEach { reminder ->
            val interval = reminder.repeatIntervalDays.coerceIn(0, 365).toLong()
            var due = if (interval > 0L) firstOccurrenceOnOrAfter(reminder.dueEpochDay, interval, fromEpochDay) else reminder.dueEpochDay
            if (interval == 0L && due in fromEpochDay..throughEpochDay) {
                items += GardenAgendaItem(due, "CARE", reminder.title, careReminderDetail(reminder))
            } else if (interval > 0L) {
                while (due <= throughEpochDay) {
                    if (due >= fromEpochDay) items += GardenAgendaItem(due, "CARE", reminder.title, careReminderDetail(reminder))
                    due += interval
                }
            }
        }
        tasks.filter { !it.completed }.forEach { task ->
            val dueEpochDay = task.dueEpochDay ?: return@forEach
            if (!isValidEpochDay(dueEpochDay)) return@forEach
            val interval = task.recurrenceIntervalDays.coerceIn(0, 365).toLong()
            if (interval == 0L) {
                if (dueEpochDay in fromEpochDay..throughEpochDay) {
                    items += GardenAgendaItem(dueEpochDay, "TASK", task.title, task.category)
                }
            } else {
                var due = firstOccurrenceOnOrAfter(dueEpochDay, interval, fromEpochDay)
                while (due <= throughEpochDay) {
                    items += GardenAgendaItem(due, "TASK", task.title, task.category)
                    due += interval
                }
            }
        }
        val codes = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
        irrigationSystems.filter { it.enabled }.forEach { system ->
            val days = system.scheduleDays.split(',').map { it.trim().uppercase() }.filter { it in codes }.toSet()
            var day = fromEpochDay
            while (days.isNotEmpty() && day <= throughEpochDay) {
                val date = LocalDate.ofEpochDay(day)
                if (codes[date.dayOfWeek.value - 1] in days) items += GardenAgendaItem(day, "IRRIGATION", system.name, system.startTime)
                day++
            }
        }
        return items.sortedWith(compareBy<GardenAgendaItem> { it.epochDay }.thenBy { it.kind }.thenBy { it.title.lowercase() })
    }
}
