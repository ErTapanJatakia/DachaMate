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
        soilProfiles: List<SoilProfile> = emptyList(),
        soilReviewIntervalDays: Long = 365L,
    ): List<GardenRecommendation> {
        val selectedGardenId = gardenId.trim()
        if (selectedGardenId.isBlank() || runCatching { java.time.LocalDate.ofEpochDay(todayEpochDay) }.isFailure) return emptyList()
        val result = mutableListOf<GardenRecommendation>()
        val wateringWindowEnd = todayEpochDay + 2L
        val reminderWindowEnd = todayEpochDay + 3L
        val gardenPlants = plants.filter {
            it.gardenId.trim() == selectedGardenId && it.id.isNotBlank() && it.name.isNotBlank()
        }

        gardenPlants.forEach { plant ->
            // A future planting must not generate care, lifecycle or harvest prompts yet.
            // Ignore unrepresentable planting dates rather than treating corrupt data as current.
            val plantedDate = runCatching { java.time.LocalDate.ofEpochDay(plant.plantedEpochDay) }.getOrNull()
            if (plantedDate == null || plantedDate.toEpochDay() > todayEpochDay) return@forEach

            val due = plant.nextWateringEpochDay
            val validWateringDate = runCatching { java.time.LocalDate.ofEpochDay(due) }.isSuccess
            if (validWateringDate && due <= wateringWindowEnd) {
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

            val harvestEstimate = HarvestEstimateRules.estimate(plant, todayEpochDay)
            if (harvestEstimate != null && harvestEstimate.daysUntil in -7L..7L) {
                val guide = PlantKnowledgeBase.find(plant.name)
                val overdue = harvestEstimate.daysUntil < 0L
                val sourceEn = if (harvestEstimate.source == "USER_ENTERED") "from the recorded date" else "from the offline crop reference"
                val sourceRu = if (harvestEstimate.source == "USER_ENTERED") "по указанной дате" else "по справочному сроку культуры"
                val timingEn = if (overdue) "Indicative date has passed by " + (-harvestEstimate.daysUntil) + " day(s). " else "Indicative date is " + harvestEstimate.daysUntil + " day(s) away. "
                val timingRu = if (overdue) "Ориентир прошёл на " + (-harvestEstimate.daysUntil) + " дн. " else "Ориентир через " + harvestEstimate.daysUntil + " дн. "
                result += GardenRecommendation(id = "harvest:${plant.id}", priority = if (overdue) 1 else 2, dueEpochDay = harvestEstimate.expectedEpochDay, titleRu = if (overdue) "Проверьте урожай: ${plant.name}" else "Проверьте готовность урожая: ${plant.name}", titleEn = if (overdue) "Harvest check overdue: ${plant.name}" else "Check harvest readiness: ${plant.name}", detailRu = (guide?.adviceRu.orEmpty() + " " + timingRu + sourceRu + ".").trim(), detailEn = (guide?.adviceEn.orEmpty() + " " + timingEn + sourceEn + ".").trim())
            }

            val stageGuidance = PlantStageGuidanceRules.forStage(plant.lifecycleStage)
            if (stageGuidance != null) {
                result += GardenRecommendation(
                    id = "stage:${plant.id}:${stageGuidance.stage.lowercase()}",
                    priority = if (stageGuidance.stage == "HARVEST_READY") 2 else 4,
                    dueEpochDay = todayEpochDay,
                    titleRu = "${stageGuidance.titleRu}: ${plant.name}",
                    titleEn = "${stageGuidance.titleEn}: ${plant.name}",
                    detailRu = stageGuidance.detailRu,
                    detailEn = stageGuidance.detailEn,
                )
            }

            val stage = GardenPlantLifecycle.normalize(plant.lifecycleStage)
            if (stage in setOf("FLOWERING", "FRUITING")) {
                val guide = PlantKnowledgeBase.find(plant.name)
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

        soilProfiles.asSequence()
            .filter { it.gardenId.trim() == selectedGardenId && SoilProfileRules.hasMeaningfulData(it) }
            .forEach { profile ->
                val review = SoilTestReviewRules.review(profile, todayEpochDay, soilReviewIntervalDays)
                if (review != null && review.status != SoilTestReviewStatus.CURRENT) {
                    val overdue = review.status == SoilTestReviewStatus.REVIEW_OVERDUE
                    result += GardenRecommendation(
                        id = "soil-review:${profile.id}",
                        priority = if (overdue) 1 else 2,
                        dueEpochDay = profile.testedEpochDay + soilReviewIntervalDays,
                        titleRu = review.titleRu,
                        titleEn = review.titleEn,
                        detailRu = review.detailRu,
                        detailEn = review.detailEn,
                    )
                }
            }

        reminders.asSequence()
            .filter {
                it.enabled && it.gardenId.trim() == selectedGardenId &&
                    runCatching { java.time.LocalDate.ofEpochDay(it.dueEpochDay) }.isSuccess &&
                    it.dueEpochDay <= reminderWindowEnd
            }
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
