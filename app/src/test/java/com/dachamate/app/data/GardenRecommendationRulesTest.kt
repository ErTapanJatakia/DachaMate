package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GardenRecommendationRulesTest {
    private val today = LocalDate.of(2026, 6, 10).toEpochDay()

    @Test
    fun recommendationsAreGardenScopedAndPrioritizeOverdueWatering() {
        val plants = listOf(
            GardenPlant(id = "late", name = "Tomato", gardenId = "g1", plantedEpochDay = today - 10, nextWateringEpochDay = today - 2),
            GardenPlant(id = "other", name = "Cucumber", gardenId = "g2", plantedEpochDay = today - 10, nextWateringEpochDay = today - 5),
        )
        val results = GardenRecommendationRules.forGarden(plants, emptyList(), "g1", today)
        assertEquals(1, results.count { it.id.startsWith("watering:") })
        assertTrue(results.first().id == "watering:late")
        assertTrue(results.first().titleEn.contains("overdue"))
    }

    @Test
    fun recommendationsIncludeUpcomingHarvestAndStageSpecificFeeding() {
        val plants = listOf(
            GardenPlant(id = "tomato", name = "Tomato", gardenId = "g1", plantedEpochDay = today - 80, nextWateringEpochDay = today + 20,
                expectedHarvestEpochDay = today + 3, lifecycleStage = "FRUITING"),
        )
        val results = GardenRecommendationRules.forGarden(plants, emptyList(), "g1", today)
        assertTrue(results.any { it.id == "harvest:tomato" })
        assertTrue(results.any { it.id == "feeding:tomato" })
    }

    @Test
    fun recommendationsUseOfflineMaturityForHarvestAndExplainEstimateSource() {
        val plant = GardenPlant(id = "tomato-inferred", name = "томаты", gardenId = "g1", plantedEpochDay = today - 80, lifecycleStage = "FRUITING", nextWateringEpochDay = today + 20)
        val result = GardenRecommendationRules.forGarden(listOf(plant), emptyList(), "g1", today)
        val harvest = result.single { it.id == "harvest:tomato-inferred" }
        assertTrue(harvest.titleEn.contains("harvest readiness"))
        assertTrue(harvest.detailEn.contains("offline crop reference"))
        assertTrue(result.any { it.id == "feeding:tomato-inferred" })
    }

    @Test
    fun overdueHarvestGetsActionableRecommendation() {
        val plant = GardenPlant(id = "late-crop", name = "Tomato", gardenId = "g1", plantedEpochDay = today - 92, nextWateringEpochDay = today + 20)
        val harvest = GardenRecommendationRules.forGarden(listOf(plant), emptyList(), "g1", today).single { it.id == "harvest:late-crop" }
        assertTrue(harvest.titleEn.contains("overdue"))
        assertEquals(1, harvest.priority)
    }

    @Test
    fun lifecycleRecommendationsCoverEveryCanonicalStageInBothLocales() {
        val expectedStages = listOf("SEEDLING", "GROWING", "FLOWERING", "FRUITING", "HARVEST_READY", "DORMANT")
        expectedStages.forEach { stage ->
            val guidance = PlantStageGuidanceRules.forStage(stage)
            val value = requireNotNull(guidance) { "Missing guidance for $stage" }
            assertTrue(value.titleEn.isNotBlank())
            assertTrue(value.titleRu.isNotBlank())
            assertTrue(value.detailEn.isNotBlank())
            assertTrue(value.detailRu.isNotBlank())
        }
    }

    @Test
    fun lifecycleRecommendationsAreGardenScopedAndStageSpecific() {
        val plant = GardenPlant(id = "dormant-plant", name = "Raspberry", gardenId = "g1", lifecycleStage = "DORMANT", plantedEpochDay = today - 10, nextWateringEpochDay = today + 20)
        val results = GardenRecommendationRules.forGarden(listOf(plant), emptyList(), "g1", today)
        val stage = results.single { it.id == "stage:dormant-plant:dormant" }
        assertTrue(stage.titleEn.contains("Dormant"))
        assertTrue(stage.detailEn.contains("feeding"))
        assertTrue(GardenRecommendationRules.forGarden(listOf(plant), emptyList(), "g2", today).isEmpty())
    }

    @Test
    fun lifecycleFeedingPromptsRemainLimitedToFloweringAndFruitingStages() {
        val plants = listOf("SEEDLING", "GROWING", "HARVEST_READY", "DORMANT").map { stage ->
            GardenPlant(id = stage, name = "Tomato", gardenId = "g1", plantedEpochDay = today - 10, lifecycleStage = stage, nextWateringEpochDay = today + 20)
        }
        val results = GardenRecommendationRules.forGarden(plants, emptyList(), "g1", today)
        assertTrue(results.none { it.id.startsWith("feeding:") })
        assertEquals(4, results.count { it.id.startsWith("stage:") })
    }

    @Test
    fun recommendationsIncludeDueCareRemindersAndIgnoreDisabledOrDistantOnes() {
        val reminders = listOf(
            GardenCareReminder(id = "due", gardenId = "g1", title = "Prune roses", dueEpochDay = today),
            GardenCareReminder(id = "off", gardenId = "g1", title = "Disabled", dueEpochDay = today, enabled = false),
            GardenCareReminder(id = "later", gardenId = "g1", title = "Later", dueEpochDay = today + 10),
            GardenCareReminder(id = "elsewhere", gardenId = "g2", title = "Other garden", dueEpochDay = today),
        )
        val results = GardenRecommendationRules.forGarden(emptyList(), reminders, "g1", today)
        assertEquals(listOf("care:due"), results.map { it.id })
    }

    @Test
    fun recommendationsNormalizeGardenIdsAndIgnoreInvalidCalendarDays() {
        val plant = GardenPlant(
            id = "trimmed",
            name = "Tomato",
            gardenId = " g1 ",
            plantedEpochDay = today - 10,
            nextWateringEpochDay = today - 1,
        )
        val reminders = listOf(
            GardenCareReminder(id = "valid", gardenId = " g1 ", title = "Prune", dueEpochDay = today),
            GardenCareReminder(id = "invalid", gardenId = "g1", title = "Invalid date", dueEpochDay = Long.MAX_VALUE),
        )
        val results = GardenRecommendationRules.forGarden(listOf(plant), reminders, " g1 ", today)
        assertTrue(results.any { it.id == "watering:trimmed" })
        assertTrue(results.any { it.id == "care:valid" })
        assertTrue(results.none { it.id == "care:invalid" })
    }

    @Test
    fun recommendationsRejectUnrepresentableCurrentDay() {
        val plant = GardenPlant(id = "tomato", name = "Tomato", gardenId = "g1", plantedEpochDay = today - 10)
        assertTrue(GardenRecommendationRules.forGarden(listOf(plant), emptyList(), "g1", Long.MAX_VALUE).isEmpty())
    }

    @Test
    fun blankGardenAndEmptyRecordsReturnNoRecommendations() {
        assertTrue(GardenRecommendationRules.forGarden(emptyList(), emptyList(), "", today).isEmpty())
        assertTrue(GardenRecommendationRules.forGarden(emptyList(), emptyList(), "g1", today).isEmpty())
    }
    @Test
    fun soilTestReviewRecommendationsAreGardenScopedAndBilingual() {
        val profiles = listOf(
            SoilProfile(id = "old-g1", gardenId = "g1", zoneId = "bed-1", testedEpochDay = today - 400),
            SoilProfile(id = "fresh-g1", gardenId = "g1", zoneId = "bed-2", testedEpochDay = today - 30),
            SoilProfile(id = "old-g2", gardenId = "g2", zoneId = "bed-3", testedEpochDay = today - 500),
        )
        val results = GardenRecommendationRules.forGarden(emptyList(), emptyList(), "g1", today, profiles)
        val soil = results.single { it.id == "soil-review:old-g1" }
        assertTrue(soil.titleEn.contains("overdue"))
        assertTrue(soil.titleRu.isNotBlank() && soil.detailRu.isNotBlank())
        assertTrue(results.none { it.id == "soil-review:fresh-g1" || it.id == "soil-review:old-g2" })
    }

    @Test
    fun soilReviewRecommendationsRespectConfiguredIntervalAndDueDate() {
        val profile = SoilProfile(id = "custom-due", gardenId = "g1", zoneId = "bed-1", testedEpochDay = today - 90)
        val result = GardenRecommendationRules.forGarden(
            emptyList(), emptyList(), "g1", today, listOf(profile), soilReviewIntervalDays = 90L
        )
        val recommendation = result.single { it.id == "soil-review:custom-due" }
        assertEquals(today, recommendation.dueEpochDay)
        assertEquals(SoilTestReviewStatus.REVIEW_DUE, SoilTestReviewRules.review(profile, today, 90L)?.status)
        assertTrue(recommendation.titleEn == "Review soil test")
    }

    @Test
    fun soilReviewRecommendationsIgnoreNonPositiveConfiguredIntervals() {
        val profile = SoilProfile(id = "invalid-interval", gardenId = "g1", zoneId = "bed-1", testedEpochDay = today - 400)
        listOf(0L, -1L).forEach { interval ->
            assertTrue(
                GardenRecommendationRules.forGarden(
                    emptyList(), emptyList(), "g1", today, listOf(profile),
                    soilReviewIntervalDays = interval
                ).none { it.id == "soil-review:invalid-interval" }
            )
            assertEquals(null, SoilTestReviewRules.review(profile, today, interval))
        }
    }

    @Test
    fun soilReviewRecommendationIsDueAtDefaultIntervalBoundary() {
        val profile = SoilProfile(id = "due", gardenId = "g1", zoneId = "bed-1", testedEpochDay = today - 365)
        val result = GardenRecommendationRules.forGarden(emptyList(), emptyList(), "g1", today, listOf(profile))
        assertEquals(SoilTestReviewStatus.REVIEW_DUE, SoilTestReviewRules.review(profile, today)?.status)
        assertTrue(result.any { it.id == "soil-review:due" && it.titleEn == "Review soil test" })
    }

    @Test
    fun futurePlantingDatesDoNotGeneratePlantCareOrLifecyclePrompts() {
        val futurePlant = GardenPlant(
            id = "not-yet-planted",
            name = "Tomato",
            gardenId = "g1",
            plantedEpochDay = today + 5,
            nextWateringEpochDay = today - 1,
            expectedHarvestEpochDay = today + 2,
            lifecycleStage = "FRUITING",
        )
        val reminder = GardenCareReminder(
            id = "preparation",
            gardenId = "g1",
            title = "Prepare the bed",
            dueEpochDay = today,
        )

        val results = GardenRecommendationRules.forGarden(
            listOf(futurePlant),
            listOf(reminder),
            "g1",
            today,
        )

        assertEquals(listOf("care:preparation"), results.map { it.id })
        assertTrue(results.none { it.id.startsWith("watering:") })
        assertTrue(results.none { it.id.startsWith("harvest:") })
        assertTrue(results.none { it.id.startsWith("stage:") })
        assertTrue(results.none { it.id.startsWith("feeding:") })
    }

    @Test
    fun unrepresentablePlantingDatesDoNotGeneratePlantRecommendations() {
        val invalidPlant = GardenPlant(
            id = "invalid-date",
            name = "Tomato",
            gardenId = "g1",
            plantedEpochDay = Long.MAX_VALUE,
            nextWateringEpochDay = today,
            lifecycleStage = "SEEDLING",
        )
        val results = GardenRecommendationRules.forGarden(listOf(invalidPlant), emptyList(), "g1", today)
        assertTrue(results.isEmpty())
    }

}
