package com.dachamate.app.data

/**
 * A deterministic, offline recommendation derived only from the selected garden's saved records.
 * These are prompts to review care, not weather forecasts or diagnoses.
 */
data class GardenRecommendation(
    val id: String,
    val priority: Int,
    val dueEpochDay: Long,
    val titleRu: String,
    val titleEn: String,
    val detailRu: String,
    val detailEn: String,
)

object GardenRecommendationRules {
    fun forGarden(
        plants: List<GardenPlant>,
        reminders: List<GardenCareReminder>,
        gardenId: String,
        todayEpochDay: Long,
    ): List<GardenRecommendation> {
        if (gardenId.isBlank()) return emptyList()
        val result = mutableListOf<GardenRecommendation>()
        val gardenPlants = plants.filter { it.gardenId == gardenId && it.name.isNotBlank() }

        gardenPlants.forEach { plant ->
            val due = plant.nextWateringEpochDay
            if (due <= todayEpochDay + 2L) {
                val overdueDays = (todayEpochDay - due).coerceAtLeast(0L)
                val overdue = overdueDays > 0L
                result += GardenRecommendation(
                    id = "watering:${plant.id}",
                    priority = if (overdue) 0 else 1,
                    dueEpochDay = due,
                    titleRu = if (overdue) "Пора полить: ${plant.name}" else "Скоро полив: ${plant.name}",
                    titleEn = if (overdue) "Watering overdue: ${plant.name}" else "Watering coming up: ${plant.name}",
                    detailRu = if (overdue) "Полив просрочен на $overdueDays дн. Проверьте влажность почвы перед поливом." else "Следующий полив запланирован в ближайшие два дня; проверьте влажность почвы.",
                    detailEn = if (overdue) "Watering is $overdueDays day(s) overdue. Check soil moisture before watering." else "Watering is scheduled within two days; check soil moisture.",
                )
            }

            val harvestDay = plant.expectedHarvestEpochDay
            if (harvestDay != null && harvestDay in todayEpochDay..(todayEpochDay + 7L)) {
                val guide = PlantKnowledgeBase.all("en-IN").firstOrNull {
                    it.id.equals(plant.name, true) || it.nameEn.equals(plant.name, true) || it.nameRu.equals(plant.name, true)
                }
                result += GardenRecommendation(
                    id = "harvest:${plant.id}",
                    priority = 2,
                    dueEpochDay = harvestDay,
                    titleRu = "Проверьте готовность урожая: ${plant.name}",
                    titleEn = "Check harvest readiness: ${plant.name}",
                    detailRu = if (guide != null) guide.adviceRu else "Оцените зрелость плодов и подготовьте сбор.",
                    detailEn = if (guide != null) guide.adviceEn else "Check crop maturity and prepare harvesting supplies.",
                )
            }

            val stage = plant.lifecycleStage.trim().uppercase()
            if (stage in setOf("FLOWERING", "FRUITING") ) {
                val guide = PlantKnowledgeBase.all("en-IN").firstOrNull {
                    it.id.equals(plant.name, true) || it.nameEn.equals(plant.name, true) || it.nameRu.equals(plant.name, true)
                }
                val feeding = guide?.let { PlantFeedingKnowledgeBase.find(it.id) }
                if (feeding != null) {
                    result += GardenRecommendation(
                        id = "feeding:${plant.id}",
                        priority = 3,
                        dueEpochDay = todayEpochDay,
                        titleRu = "Проверьте питание: ${plant.name}",
                        titleEn = "Review feeding: ${plant.name}",
                        detailRu = feeding.timingRu + " " + feeding.cautionRu,
                        detailEn = feeding.timingEn + " " + feeding.cautionEn,
                    )
                }
            }
        }

        reminders.asSequence()
            .filter { it.enabled && it.gardenId == gardenId && it.dueEpochDay <= todayEpochDay + 3L }
            .sortedBy { it.dueEpochDay }
            .forEach { reminder ->
                result += GardenRecommendation(
                    id = "care:${reminder.id}",
                    priority = if (reminder.dueEpochDay < todayEpochDay) 0 else 2,
                    dueEpochDay = reminder.dueEpochDay,
                    titleRu = if (reminder.dueEpochDay < todayEpochDay) "Просроченный уход: ${reminder.title}" else "Запланированный уход: ${reminder.title}",
                    titleEn = if (reminder.dueEpochDay < todayEpochDay) "Overdue care: ${reminder.title}" else "Scheduled care: ${reminder.title}",
                    detailRu = reminder.note.ifBlank { "Проверьте задачу и отметьте её выполнение в календаре ухода." },
                    detailEn = reminder.note.ifBlank { "Review this task and mark it complete in the care calendar." },
                )
            }

        return result.distinctBy { it.id }
            .sortedWith(compareBy<GardenRecommendation> { it.priority }.thenBy { it.dueEpochDay }.thenBy { it.titleEn })
    }
}
