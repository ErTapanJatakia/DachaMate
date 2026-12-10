package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V1EnhancementRulesTest {
    @Test
    fun soilAmendmentsAreBoundedAndHistoryIsGardenAndProfileScoped() {
        val a = SoilAmendmentRules.normalize(
            SoilAmendment(id = "newest", gardenId = "", soilProfileId = "p1", material = " Compost ", quantity = 2.5, unit = "bags", notes = "N".repeat(700)),
        )
        assertEquals("garden-default", a.gardenId)
        assertEquals("Compost", a.material)
        assertEquals(500, a.notes.length)
        val entries = listOf(a, a.copy(id = "older", appliedEpochDay = 10), a.copy(id = "other", soilProfileId = "p2"))
        assertEquals(listOf("newest", "older"), SoilAmendmentRules.history(entries, "garden-default", "p1").map { it.id })
    }

    @Test
    fun propertyInspectionsNormalizeConditionAndSortNewestFirst() {
        val latest = PropertyInspectionRules.normalize(
            PropertyInspection(id = "latest", gardenId = "g", propertyId = "shed", inspectedEpochDay = 200L, condition = "critical", defects = "Roof leak"),
        )
        assertEquals("CRITICAL", latest.condition)
        val invalid = PropertyInspectionRules.normalize(
            PropertyInspection(id = "older", gardenId = "g", propertyId = "shed", inspectedEpochDay = 100L, condition = "unknown", recommendedAction = "Repair"),
        )
        assertEquals("GOOD", invalid.condition)
        assertEquals(listOf(latest.id, invalid.id), PropertyInspectionRules.history(listOf(invalid, latest), "g", "shed").map { it.id })
    }

    @Test
    fun lowStockAlertsRespectConfiguredThresholdAndGardenScope() {
        val purchases = listOf(
            GardenPurchase(id = "low", gardenId = "g", name = "Compost", quantity = 10.0, remainingQuantity = 2.0),
            GardenPurchase(id = "ok", gardenId = "g", name = "Seeds", quantity = 10.0, remainingQuantity = 8.0),
            GardenPurchase(id = "other", gardenId = "elsewhere", name = "Feed", quantity = 10.0, remainingQuantity = 1.0),
            GardenPurchase(id = "depleted", gardenId = "g", name = "Seed mix", quantity = 5.0, remainingQuantity = 0.0),
        )
        val thresholds = listOf(
            StockThreshold("low", "g", 3.0),
            StockThreshold("ok", "g", 2.0),
            StockThreshold("other", "elsewhere", 4.0),
            StockThreshold("depleted", "g", 1.0),
        )
        assertEquals(listOf("depleted", "low"), LowStockRules.alerts(purchases, thresholds, "g").map { it.purchase.id })
    }

    @Test
    fun harvestEstimatesPreferUserDateAndClassifyWindowWithoutWeatherClaims() {
        val today = 20_000L
        val explicit = GardenPlant(id = "a", name = "Tomato", gardenId = "g", plantedEpochDay = today - 30, expectedHarvestEpochDay = today + 4)
        val estimate = HarvestEstimateRules.estimate(explicit, today)!!
        assertEquals("READY_WINDOW", estimate.status)
        assertEquals(4L, estimate.daysUntil)
        assertEquals("USER_ENTERED", estimate.source)
        assertEquals(today + 4, estimate.expectedEpochDay)
        val inferred = HarvestEstimateRules.estimate(
            GardenPlant(id = "b", name = "Tomato", plantedEpochDay = today - 85, gardenId = "g"),
            today,
        )!!
        assertEquals("READY_WINDOW", inferred.status)
        assertEquals("CROP_REFERENCE", inferred.source)
        val russianAlias = HarvestEstimateRules.estimate(
            GardenPlant(id = "c", name = "томаты", plantedEpochDay = today - 85, gardenId = "g"),
            today,
        )!!
        assertEquals(inferred.expectedEpochDay, russianAlias.expectedEpochDay)
        val blackcurrantAlias = HarvestEstimateRules.estimate(
            GardenPlant(id = "e", name = "чёрная смородина", plantedEpochDay = today - 365, gardenId = "g"),
            today,
        )!!
        assertEquals(today, blackcurrantAlias.expectedEpochDay)
        val varietyAlias = HarvestEstimateRules.estimate(
            GardenPlant(id = "d", name = "Courgette", plantedEpochDay = today - 55, gardenId = "g"),
            today,
        )!!
        assertEquals("READY_WINDOW", varietyAlias.status)
        assertNull(HarvestEstimateRules.estimate(GardenPlant(name = "Unknown crop", gardenId = "g"), today))
        assertNull(HarvestEstimateRules.estimate(explicit.copy(lifecycleStage = "HARVESTED"), today))
    }

    @Test
    fun harvestEstimatesStayGardenScopedAndSortByExpectedDate() {
        val plants = listOf(
            GardenPlant(id = "later", name = "Unknown", gardenId = "g", plantedEpochDay = 10, expectedHarvestEpochDay = 80),
            GardenPlant(id = "earlier", name = "Unknown", gardenId = "g", plantedEpochDay = 10, expectedHarvestEpochDay = 40),
            GardenPlant(id = "other-garden", name = "Tomato", gardenId = "other", plantedEpochDay = 10),
        )
        assertEquals(listOf("earlier", "later"), HarvestEstimateRules.forGarden(plants, "g", 20).map { it.plantId })
    }

    @Test
    fun taskHistoryCanFilterByCategoryAndInclusiveDateRange() {
        val tasks = listOf(
            DachaTask(id = "1", gardenId = "g", title = "Water", category = "GARDEN", completed = true, completedEpochDay = 100),
            DachaTask(id = "2", gardenId = "g", title = "Fence", category = "PROPERTY", completed = true, completedEpochDay = 110),
            DachaTask(id = "3", gardenId = "g", title = "Prune", category = "GARDEN", completed = true, completedEpochDay = 120),
        )
        assertEquals(listOf("3", "1"), TaskHistoryFilterRules.filter(tasks, "g", "garden", 100, 120).map { it.id })
        assertTrue(TaskHistoryFilterRules.filter(tasks, "g", "GARDEN", 130, 120).isEmpty())
    }

    @Test
    fun specialistOfflineKnowledgeSearchesEnglishAndRussianTerms() {
        assertTrue(OfflineKnowledgeExpansion.search("blossom-end").any { it.id == "blossom-end-rot" })
        assertTrue(OfflineKnowledgeExpansion.search("мучнистая роса").any { it.id == "powdery-mildew" })
        assertTrue(OfflineKnowledgeExpansion.search("transplant").any { it.id == "transplant-shock" })
        assertEquals(12, OfflineKnowledgeExpansion.all().size)
    }
}
