package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreservationBatchRulesTest {
    @Test
    fun normalizesAndBoundsPreservationBatchFields() {
        val normalized = PreservationBatchRules.normalize(
            PreservationBatch(gardenId = "", cropName = "  Tomato  ", method = "  Drying  ", quantity = 2.5, unit = " kg ", notes = " note "),
        )
        assertEquals("garden-default", normalized.gardenId)
        assertEquals("Tomato", normalized.cropName)
        assertEquals("Drying", normalized.method)
        assertEquals("kg", normalized.unit)
        assertEquals("note", normalized.notes)
    }

    @Test
    fun upsertPreservesStableIdAndUpdatesOnlyMatchingGarden() {
        val original = PreservationBatch(id = "batch-1", gardenId = "north", cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg")
        val otherGarden = original.copy(gardenId = "south", cropName = "Pepper")
        val updated = PreservationBatchRules.upsert(listOf(original, otherGarden), original.copy(cropName = "Cherry tomato", quantity = 3.0))
        assertEquals(2, updated.size)
        assertEquals("Cherry tomato", updated.first { it.gardenId == "north" }.cropName)
        assertEquals("Pepper", updated.first { it.gardenId == "south" }.cropName)
        assertEquals("batch-1", updated.first { it.gardenId == "north" }.id)
    }

    @Test
    fun editingBatchRetainsHarvestLinkAndPreservationDate() {
        val day = java.time.LocalDate.of(2026, 12, 15).toEpochDay()
        val original = PreservationBatch(
            id = "linked-batch", gardenId = "north", harvestRecordId = "harvest-7",
            cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg",
            preservedEpochDay = day,
        )
        val edited = PreservationBatchRules.upsert(listOf(original), original.copy(cropName = "Cherry tomato", quantity = 2.5)).single()
        assertEquals("harvest-7", edited.harvestRecordId)
        assertEquals(day, edited.preservedEpochDay)
        assertEquals("linked-batch", edited.id)
    }

    @Test
    fun removeIsGardenScopedAndBlankScopeIsSafe() {
        val entries = listOf(
            PreservationBatch(id = "same", gardenId = "north", cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg"),
            PreservationBatch(id = "same", gardenId = "south", cropName = "Pepper", method = "Freezing", quantity = 1.0, unit = "kg"),
        )
        assertEquals(2, PreservationBatchRules.remove(entries, " ", "same").size)
        val remaining = PreservationBatchRules.remove(entries, "north", "same")
        assertEquals(1, remaining.size)
        assertEquals("south", remaining.single().gardenId)
    }

    @Test
    fun rejectsNonPositiveAndNonFiniteQuantities() {
        assertEquals(0.0, PreservationBatchRules.normalize(PreservationBatch(gardenId = "g", cropName = "Tomato", method = "Drying", quantity = Double.NaN, unit = "kg")).quantity, 0.0)
        assertEquals(0.0, PreservationBatchRules.normalize(PreservationBatch(gardenId = "g", cropName = "Tomato", method = "Drying", quantity = -1.0, unit = "kg")).quantity, 0.0)
    }

    @Test
    fun aggregatesByMethodAndUnitWithoutMixingUnits() {
        val totals = PreservationBatchRules.totalsByMethod(listOf(
            PreservationBatch(gardenId = "g", cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg"),
            PreservationBatch(gardenId = "g", cropName = "Apple", method = "Drying", quantity = 500.0, unit = "g"),
            PreservationBatch(gardenId = "g", cropName = "Pepper", method = "Freezing", quantity = 1.0, unit = "kg"),
        ))
        assertEquals(2.0, totals["Drying" to "kg"] ?: Double.NaN, 0.0)
        assertEquals(500.0, totals["Drying" to "g"] ?: Double.NaN, 0.0)
        assertEquals(1.0, totals["Freezing" to "kg"] ?: Double.NaN, 0.0)
        assertTrue(totals.size == 3)
    }

    @Test
    fun linkedHarvestUsageIsScopedToGardenAndUnit() {
        val batches = listOf(
            PreservationBatch(id = "a", gardenId = "north", harvestRecordId = "harvest-1", cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg"),
            PreservationBatch(id = "b", gardenId = "north", harvestRecordId = "harvest-1", cropName = "Tomato", method = "Freezing", quantity = 500.0, unit = "g"),
            PreservationBatch(id = "c", gardenId = "south", harvestRecordId = "harvest-1", cropName = "Tomato", method = "Drying", quantity = 50.0, unit = "kg"),
        )
        val usage = PreservationBatchRules.linkedHarvestUsage(batches, "north")
        assertEquals(2.0, usage["harvest-1" to "kg"] ?: 0.0, 0.0)
        assertEquals(500.0, usage["harvest-1" to "g"] ?: 0.0, 0.0)
        assertTrue(PreservationBatchRules.linkedHarvestUsage(batches, " ").isEmpty())
    }

    @Test
    fun harvestLinkMustBelongToSameGarden() {
        val batch = PreservationBatch(
            id = "batch-1", gardenId = "north", harvestRecordId = "harvest-1",
            cropName = "Tomato", method = "Drying", quantity = 1.0, unit = "kg",
        )
        val harvests = listOf(
            HarvestRecord(id = "harvest-1", gardenId = "south", plantName = "Tomato", quantity = 10.0, unit = "kg"),
            HarvestRecord(id = "harvest-2", gardenId = "north", plantName = "Tomato", quantity = 5.0, unit = "kg"),
        )
        assertEquals("", PreservationBatchRules.validHarvestLink(batch, harvests))
        assertEquals("harvest-2", PreservationBatchRules.validHarvestLink(batch.copy(harvestRecordId = "harvest-2"), harvests))
        assertEquals("", PreservationBatchRules.validHarvestLink(batch.copy(harvestRecordId = ""), harvests))
    }


    @Test
    fun harvestAllocationReconcilesLinkedPreservationWithoutMutatingStock() {
        val batches = listOf(
            PreservationBatch(id = "a", gardenId = "north", harvestRecordId = "h1",
                cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg"),
            PreservationBatch(id = "b", gardenId = "north", harvestRecordId = "h1",
                cropName = "Tomato", method = "Freezing", quantity = 1.0, unit = "kg"),
            PreservationBatch(id = "c", gardenId = "south", harvestRecordId = "h1",
                cropName = "Tomato", method = "Drying", quantity = 50.0, unit = "kg"),
            PreservationBatch(id = "d", gardenId = "north", harvestRecordId = "h1",
                cropName = "Tomato", method = "Drying", quantity = 500.0, unit = "g"),
        )
        val allocation = PreservationBatchRules.allocationForHarvest(batches, "north", "h1", 5.0, "kg")!!
        assertEquals(5.0, allocation.harvestedQuantity, 0.0)
        assertEquals(3.0, allocation.preservedQuantity, 0.0)
        assertEquals(2.0, allocation.remainingQuantity, 0.0)
        assertEquals(2, allocation.batchCount)
        assertEquals(false, allocation.overAllocated)
        assertEquals(4, batches.size)
    }

    @Test
    fun harvestAllocationFlagsOverPreservationAndRejectsInvalidInputs() {
        val batches = listOf(
            PreservationBatch(gardenId = "g", harvestRecordId = "h",
                cropName = "Apple", method = "Drying", quantity = 4.0, unit = "kg"),
        )
        val allocation = PreservationBatchRules.allocationForHarvest(batches, "g", "h", 2.0, "kg")!!
        assertEquals(4.0, allocation.preservedQuantity, 0.0)
        assertEquals(0.0, allocation.remainingQuantity, 0.0)
        assertTrue(allocation.overAllocated)
        assertEquals(null, PreservationBatchRules.allocationForHarvest(batches, " ", "h", 2.0, "kg"))
        assertEquals(null, PreservationBatchRules.allocationForHarvest(batches, "g", "h", Double.NaN, "kg"))
    }
    @Test
    fun preservationMethodTotalsCanBeScopedToOneGarden() {
        val batches = listOf(
            PreservationBatch(gardenId = "north", cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg"),
            PreservationBatch(gardenId = "south", cropName = "Pepper", method = "Drying", quantity = 90.0, unit = "kg"),
            PreservationBatch(gardenId = "north", cropName = "Apple", method = "Drying", quantity = 500.0, unit = "g"),
        )
        val totals = PreservationBatchRules.totalsByMethod(batches, " north ")
        assertEquals(2.0, totals["Drying" to "kg"] ?: 0.0, 0.0)
        assertEquals(500.0, totals["Drying" to "g"] ?: 0.0, 0.0)
        assertEquals(emptyMap<Pair<String, String>, Double>(), PreservationBatchRules.totalsByMethod(batches, " "))
    }


    @Test
    fun convertsPreservationBatchToInventoryWithStableIdAndNoPurchaseCost() {
        val batch = PreservationBatch(
            id = "batch-42", gardenId = "north", cropName = "Tomato", method = "Drying",
            quantity = 2.5, unit = "kg", preservedEpochDay = java.time.LocalDate.of(2026, 12, 15).toEpochDay(),
            notes = "Sun dried",
        )
        val converted = PreservationBatchRules.convertToInventory(batch, emptyList(), emptyList())!!
        assertEquals("preservation-north-batch-42", converted.purchase.id)
        assertEquals("north", converted.purchase.gardenId)
        assertEquals("PRESERVED", converted.purchase.category)
        assertEquals(2.5, converted.purchase.quantity, 0.0)
        assertEquals(2.5, converted.purchase.remainingQuantity, 0.0)
        assertEquals(0.0, converted.purchase.totalCost, 0.0)
        assertEquals(batch.preservedEpochDay, converted.purchase.purchasedEpochDay)
        assertEquals("PRESERVATION_CONVERSION", converted.movement.movementType)
        assertEquals(2.5, converted.movement.quantityChange, 0.0)
        assertEquals(0.0, converted.movement.unitCost, 0.0)
    }

    @Test
    fun conversionIsIdempotentAndGardenScoped() {
        val batch = PreservationBatch(
            id = "same-batch", gardenId = "north", cropName = "Apple", method = "Canning",
            quantity = 4.0, unit = "jars",
        )
        val first = PreservationBatchRules.convertToInventory(batch, emptyList(), emptyList())!!
        assertEquals(null, PreservationBatchRules.convertToInventory(batch, listOf(first.purchase), listOf(first.movement)))
        val otherGardenBatch = batch.copy(gardenId = "south")
        assertTrue(PreservationBatchRules.convertToInventory(otherGardenBatch, listOf(first.purchase), listOf(first.movement)) != null)
    }

    @Test
    fun conversionRejectsInvalidOrNonPositiveBatchQuantities() {
        val valid = PreservationBatch(
            id = "invalid-check", gardenId = "north", cropName = "Apple", method = "Drying",
            quantity = 0.0, unit = "kg",
        )
        assertEquals(null, PreservationBatchRules.convertToInventory(valid, emptyList(), emptyList()))
        assertEquals(null, PreservationBatchRules.convertToInventory(valid.copy(quantity = Double.NaN), emptyList(), emptyList()))
        assertEquals(null, PreservationBatchRules.convertToInventory(valid.copy(quantity = -1.0), emptyList(), emptyList()))
    }



    @Test
    fun derivesGardenScopedPreservedInventoryWithoutMixingCropsMethodsOrUnits() {
        val day1 = java.time.LocalDate.of(2026, 12, 10).toEpochDay()
        val day2 = java.time.LocalDate.of(2026, 12, 20).toEpochDay()
        val batches = listOf(
            PreservationBatch(id = "a", gardenId = "north", harvestRecordId = "h1",
                cropName = "Tomato", method = "Drying", quantity = 2.0, unit = "kg", preservedEpochDay = day1),
            PreservationBatch(id = "b", gardenId = "north", cropName = "tomato", method = "Drying",
                quantity = 1.5, unit = "kg", preservedEpochDay = day2),
            PreservationBatch(id = "c", gardenId = "north", cropName = "Tomato", method = "Freezing",
                quantity = 500.0, unit = "g", preservedEpochDay = day2),
            PreservationBatch(id = "d", gardenId = "south", cropName = "Tomato", method = "Drying",
                quantity = 100.0, unit = "kg", preservedEpochDay = day2),
        )

        val inventory = PreservationBatchRules.inventoryByCropMethod(batches, " north ")
        assertEquals(2, inventory.size)
        val dried = inventory.single { it.method == "Drying" }
        assertEquals(3.5, dried.availableQuantity, 0.0)
        assertEquals(2, dried.batchCount)
        assertEquals(1, dried.linkedBatchCount)
        assertEquals(1, dried.unlinkedBatchCount)
        assertEquals(day1, dried.earliestPreservedEpochDay)
        assertEquals(day2, dried.latestPreservedEpochDay)
        val frozen = inventory.single { it.method == "Freezing" }
        assertEquals("g", frozen.unit)
        assertEquals(500.0, frozen.availableQuantity, 0.0)
        assertTrue(PreservationBatchRules.inventoryByCropMethod(batches, " ").isEmpty())
    }

    @Test
    fun derivedPreservedInventoryDoesNotMutateOrDuplicateSourceBatches() {
        val batches = listOf(
            PreservationBatch(id = "batch-1", gardenId = "north", cropName = "Apple",
                method = "Canning", quantity = 4.0, unit = "jar"),
        )
        val first = PreservationBatchRules.inventoryByCropMethod(batches, "north")
        val second = PreservationBatchRules.inventoryByCropMethod(batches + batches, "north")
        assertEquals(1, first.single().batchCount)
        assertEquals(2, second.single().batchCount)
        assertEquals(1, batches.size)
        assertEquals(4.0, batches.single().quantity, 0.0)
    }

    @Test
    fun derivedInventoryExcludesUnrepresentableDatesAndBoundsExtremeQuantities() {
        val validDay = java.time.LocalDate.of(2026, 12, 24).toEpochDay()
        val rows = listOf(
            PreservationBatch(id = "bounded", gardenId = "north", cropName = "Apple",
                method = "Drying", quantity = Double.MAX_VALUE, unit = "kg", preservedEpochDay = validDay),
            PreservationBatch(id = "bad-date", gardenId = "north", cropName = "Pear",
                method = "Canning", quantity = 2.0, unit = "jar", preservedEpochDay = Long.MAX_VALUE),
        )
        val inventory = PreservationBatchRules.inventoryByCropMethod(rows, "north")
        assertEquals(1, inventory.size)
        assertEquals(1_000_000.0, inventory.single().availableQuantity, 0.0)
        assertEquals("Apple", inventory.single().cropName)
    }


    @Test
    fun convertedPreservedProduceSupportsAuditableStockConsumption() {
        val batch = PreservationBatch(
            id = "preserved-tomato-1",
            gardenId = "north",
            cropName = "Tomato",
            method = "Drying",
            quantity = 3.0,
            unit = "kg",
            preservedEpochDay = 20_000L,
        )
        val conversion = PreservationBatchRules.convertToInventory(
            batch,
            existingPurchases = emptyList(),
            existingMovements = emptyList(),
        )!!

        assertEquals("PRESERVED", conversion.purchase.category)
        assertEquals(3.0, conversion.purchase.remainingQuantity, 0.001)
        assertEquals(0.0, conversion.purchase.totalCost, 0.001)
        assertEquals("PRESERVATION_CONVERSION", conversion.movement.movementType)
        assertEquals(3.0, conversion.movement.quantityChange, 0.001)

        val issue = GardenStockMovementRules.consume(
            purchase = conversion.purchase,
            quantity = 1.25,
            cropName = batch.cropName,
            notes = "Kitchen use",
            occurredEpochDay = 20_001L,
        )!!

        assertEquals(1.75, issue.updatedPurchase.remainingQuantity, 0.001)
        assertEquals("CONSUMPTION", issue.movement.movementType)
        assertEquals(conversion.purchase.id, issue.movement.purchaseId)
        assertEquals(-1.25, issue.movement.quantityChange, 0.001)
        assertEquals("Tomato", issue.movement.cropName)
        assertEquals("kg", issue.movement.unit)
        assertEquals(0.0, issue.movement.unitCost, 0.001)
        assertEquals(3.0, conversion.purchase.remainingQuantity, 0.001)
        assertTrue(
            PreservationBatchRules.convertToInventory(
                batch,
                existingPurchases = listOf(conversion.purchase),
                existingMovements = listOf(conversion.movement),
            ) == null,
        )
    }

}
