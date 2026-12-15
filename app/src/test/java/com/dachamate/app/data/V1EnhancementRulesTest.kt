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
    fun soilAndPropertyHistoryPreserveValidPreEpochDatesAndRejectInvalidDates() {
        val soil = SoilAmendment(id = "pre-epoch", gardenId = "g", soilProfileId = "p", material = "Compost", appliedEpochDay = -10L)
        val invalidSoil = soil.copy(id = "invalid", appliedEpochDay = Long.MAX_VALUE)
        assertEquals(-10L, SoilAmendmentRules.normalize(soil).appliedEpochDay)
        assertEquals(listOf("pre-epoch"), SoilAmendmentRules.history(listOf(invalidSoil, soil), "g", "p").map { it.id })

        val inspection = PropertyInspection(id = "pre-epoch", gardenId = "g", propertyId = "shed", inspectedEpochDay = -20L)
        val invalidInspection = inspection.copy(id = "invalid", inspectedEpochDay = Long.MIN_VALUE)
        assertEquals(-20L, PropertyInspectionRules.normalize(inspection).inspectedEpochDay)
        assertEquals(listOf("pre-epoch"), PropertyInspectionRules.history(listOf(invalidInspection, inspection), "g", "shed").map { it.id })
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
        val alerts = LowStockRules.alerts(purchases, thresholds, "g")
        assertEquals(listOf("depleted", "low"), alerts.map { it.purchase.id })
        assertEquals(1.0, alerts.first { it.purchase.id == "low" }.suggestedRestockQuantity, 0.001)
        assertEquals(1.0, alerts.first { it.purchase.id == "depleted" }.suggestedRestockQuantity, 0.001)
        assertTrue(LowStockRules.alerts(purchases, thresholds, " ").isEmpty())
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
    fun harvestEstimatesNormalizeBilingualAliasesAndPluralCropNames() {
        val today = 25_000L
        val aliases = listOf(
            "tomatoes" to 85L,
            "помидоры" to 85L,
            "cucumbers" to 60L,
            "огурцы" to 60L,
            "carrots" to 75L,
            "морковь" to 75L,
            "peppers" to 100L,
            "перец" to 100L,
            "zucchini" to 55L,
            "кабачки" to 55L,
            "black currant" to 365L,
            "чёрная смородина" to 365L,
            "кукуруза" to 85L,
            "beans" to 65L,
            "фасоль" to 65L,
            "арбуз" to 90L,
            "дыни" to 90L,
            "ежевика" to 365L,
            "голубика" to 365L,
            "крыжовник" to 150L,
            "руккола" to 40L,
            "мангольд" to 55L,
        )
        aliases.forEachIndexed { index, (name, days) ->
            val estimate = HarvestEstimateRules.estimate(
                GardenPlant(id = "alias-$index", name = name, gardenId = "g", plantedEpochDay = today),
                today,
            )
            assertEquals("Alias should resolve: $name", today + days, estimate?.expectedEpochDay)
            assertEquals("CROP_REFERENCE", estimate?.source)
        }
    }

    @Test
    fun harvestEstimatesRejectInvalidDatesAndProtectAgainstEpochOverflow() {
        val today = 25_000L
        assertNull(HarvestEstimateRules.estimate(
            GardenPlant(name = "Tomato", gardenId = "g", plantedEpochDay = -1L), today,
        ))
        assertNull(HarvestEstimateRules.estimate(
            GardenPlant(name = "Tomato", gardenId = "g", plantedEpochDay = Long.MAX_VALUE - 2L), today,
        ))
        assertNull(HarvestEstimateRules.estimate(
            GardenPlant(name = "Unknown", gardenId = "g", plantedEpochDay = today, expectedHarvestEpochDay = -1L), today,
        ))
        assertNull(HarvestEstimateRules.estimate(
            GardenPlant(name = "Unknown", gardenId = "g", plantedEpochDay = today, expectedHarvestEpochDay = today - 1L), today,
        ))
        val explicit = HarvestEstimateRules.estimate(
            GardenPlant(name = "Unknown", gardenId = "g", plantedEpochDay = today, expectedHarvestEpochDay = today + 1L),
            today,
        )
        assertEquals("USER_ENTERED", explicit?.source)
        assertEquals(1L, explicit?.daysUntil)
    }

    @Test
    fun harvestEstimateGardenFilterRejectsBlankAndTrimsGardenIdentifiers() {
        val plant = GardenPlant(id = "p", name = "Tomato", gardenId = " garden-a ", plantedEpochDay = 100L)
        assertTrue(HarvestEstimateRules.forGarden(listOf(plant), "  ", 100L).isEmpty())
        assertEquals(listOf("p"), HarvestEstimateRules.forGarden(listOf(plant), "garden-a", 100L).map { it.plantId })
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
    fun taskHistoryAppliesFiltersBeforeLimitAndRejectsInvalidDateBounds() {
        val olderMatching = DachaTask(
            id = "old-match", gardenId = "g", title = "Old garden work",
            category = "GARDEN", completed = true, completedEpochDay = 10L,
        )
        val recentNonMatching = (1..110).map { index ->
            DachaTask(
                id = "recent-$index", gardenId = "g", title = "Property $index",
                category = "PROPERTY", completed = true, completedEpochDay = 1000L + index,
            )
        }
        val all = recentNonMatching + olderMatching
        assertEquals(listOf("old-match"), TaskHistoryFilterRules.filter(all, "g", "GARDEN", 10L, 10L).map { it.id })
        assertTrue(TaskHistoryFilterRules.filter(all, "g", "GARDEN", Long.MAX_VALUE, null).isEmpty())
        assertTrue(TaskHistoryFilterRules.filter(all, "  ", null).isEmpty())
    }

    @Test
    fun specialistOfflineKnowledgeSearchesEnglishAndRussianTerms() {
        assertTrue(OfflineKnowledgeExpansion.search("blossom-end").any { it.id == "blossom-end-rot" })
        assertTrue(OfflineKnowledgeExpansion.search("мучнистая роса").any { it.id == "powdery-mildew" })
        assertTrue(OfflineKnowledgeExpansion.search("transplant").any { it.id == "transplant-shock" })
        assertEquals(32, OfflineKnowledgeExpansion.all().size)
        assertTrue(OfflineKnowledgeExpansion.search("potassium").any { it.id == "potassium-deficiency" })
        assertTrue(OfflineKnowledgeExpansion.search("листовые минёры").any { it.id == "leaf-miner" })
        assertTrue(OfflineKnowledgeExpansion.search("botrytis").any { it.id == "botrytis" })
        assertTrue(OfflineKnowledgeExpansion.search("закаливание").any { it.id == "seedling-hardening" })
        assertTrue(OfflineKnowledgeExpansion.search("alternaria").any { it.id == "early-blight" })
        assertTrue(OfflineKnowledgeExpansion.search("чёрная ножка").any { it.id == "damping-off" })
        assertTrue(OfflineKnowledgeExpansion.search("pollinators").any { it.id == "pollination" })
        assertTrue(OfflineKnowledgeExpansion.search("заморозок").any { it.id == "frost-injury" })
        assertTrue(OfflineKnowledgeExpansion.search("магний").any { it.id == "magnesium-deficiency" })
        assertTrue(OfflineKnowledgeExpansion.search("phosphorus").any { it.id == "phosphorus-deficiency" })
        assertTrue(OfflineKnowledgeExpansion.search("sunscald").any { it.id == "sunscald" })
        assertTrue(OfflineKnowledgeExpansion.search("root rot").any { it.id == "root-rot-risk" })
        assertTrue(OfflineKnowledgeExpansion.search("гусеницы капусты").any { it.id == "cabbage-white-caterpillars" })
        assertTrue(OfflineKnowledgeExpansion.search("weed control").any { it.id == "weed-suppression" })
        assertTrue(OfflineKnowledgeExpansion.search("pH test").any { it.id == "soil-ph-testing" })
        assertTrue(OfflineKnowledgeExpansion.search("кислотность").any { it.id == "soil-ph-testing" })
        assertTrue(OfflineKnowledgeExpansion.search("compost maturity").any { it.id == "compost-maturity" })
        assertTrue(OfflineKnowledgeExpansion.search("сбор семян").any { it.id == "seed-saving-basics" })
        assertTrue(OfflineKnowledgeExpansion.search("clay soil").any { it.id == "soil-texture-check" })
        assertTrue(OfflineKnowledgeExpansion.search("суглинок").any { it.id == "soil-texture-check" })
        assertTrue(OfflineKnowledgeExpansion.search("compost use").any { it.id == "compost-application" })
        assertTrue(OfflineKnowledgeExpansion.search("fertilizer burn").any { it.id == "fertilizer-leaf-burn" })
        assertTrue(OfflineKnowledgeExpansion.search("ожог удобрением").any { it.id == "fertilizer-leaf-burn" })
        assertTrue(OfflineKnowledgeExpansion.topics().containsAll(listOf("PEST", "SOIL", "NUTRIENT")))
        assertEquals(
            OfflineKnowledgeExpansion.all().filter { it.topic == "PEST" }.map { it.id }.toSet(),
            OfflineKnowledgeExpansion.search("", "pest").map { it.id }.toSet(),
        )
        assertTrue(OfflineKnowledgeExpansion.search("гусеницы", "PEST").any { it.id == "cabbage-white-caterpillars" })
        assertTrue(OfflineKnowledgeExpansion.search("weed control", "PEST").isEmpty())
        assertTrue(OfflineKnowledgeExpansion.search("", "unknown-topic").isEmpty())
    }

    @Test
    fun infrastructureOverlayLifecyclePreservesStableIdsAndGardenBoundaries() {
        val original = GardenInfrastructureOverlay(
            id = "overlay-1", gardenId = "g1", zoneId = "zone-1",
            type = "water", label = " Water point ", positionX = 14, positionY = 0,
        )
        val normalized = GardenInfrastructureOverlayRules.normalize(original)
        assertEquals("WATER", normalized.type)
        assertEquals("Water point", normalized.label)
        assertEquals(10, normalized.positionX)
        assertEquals(1, normalized.positionY)

        val otherGarden = normalized.copy(gardenId = "g2", label = "Other garden marker")
        val edited = normalized.copy(label = "Garden tap", positionX = 5, positionY = 6)
        val inserted = GardenInfrastructureOverlayRules.upsert(listOf(normalized, otherGarden), edited)
        assertEquals(2, inserted.size)
        assertEquals("Garden tap", inserted.first { it.id == "overlay-1" && it.gardenId == "g1" }.label)
        assertEquals("Other garden marker", inserted.first { it.gardenId == "g2" }.label)

        val removed = GardenInfrastructureOverlayRules.remove(inserted, "g1", "overlay-1")
        assertEquals(listOf("g2"), removed.map { it.gardenId })
        assertEquals(1, GardenInfrastructureOverlayRules.forZone(inserted, "g1", "zone-1").size)
        assertTrue(GardenInfrastructureOverlayRules.upsert(inserted, edited.copy(label = "   ")).size == inserted.size)
    }

}
