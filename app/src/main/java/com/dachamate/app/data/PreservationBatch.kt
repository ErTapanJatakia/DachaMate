package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class PreservationBatch(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val harvestRecordId: String = "",
    val cropName: String,
    val method: String,
    val quantity: Double,
    val unit: String,
    val preservedEpochDay: Long = LocalDate.now().toEpochDay(),
    val notes: String = "",
)

/** Derived inventory view of preserved batches; it does not create a second stock ledger. */
data class PreservedInventorySummary(
    val cropName: String,
    val method: String,
    val unit: String,
    val availableQuantity: Double,
    val batchCount: Int,
    val linkedBatchCount: Int,
    val unlinkedBatchCount: Int,
    val earliestPreservedEpochDay: Long,
    val latestPreservedEpochDay: Long,
)

object PreservationBatchRules {
    fun upsert(entries: List<PreservationBatch>, value: PreservationBatch): List<PreservationBatch> {
        val normalized = normalize(value)
        val exists = entries.any { it.id == normalized.id && it.gardenId.trim() == normalized.gardenId }
        return if (exists) entries.map { current ->
            if (current.id == normalized.id && current.gardenId.trim() == normalized.gardenId) normalized else current
        } else entries + normalized
    }

    fun remove(entries: List<PreservationBatch>, gardenId: String, batchId: String): List<PreservationBatch> {
        val scope = gardenId.trim()
        val id = batchId.trim()
        if (scope.isBlank() || id.isBlank()) return entries
        return entries.filterNot { it.gardenId.trim() == scope && it.id == id }
    }

    fun normalize(batch: PreservationBatch): PreservationBatch {
        val quantity = batch.quantity.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000.0) ?: 0.0
        return batch.copy(
            id = batch.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = batch.gardenId.ifBlank { "garden-default" },
            cropName = batch.cropName.trim().take(80),
            method = batch.method.trim().take(80),
            quantity = quantity,
            unit = batch.unit.trim().take(20).ifBlank { "kg" },
            preservedEpochDay = batch.preservedEpochDay.coerceAtLeast(0L),
            notes = batch.notes.trim().take(1000),
        )
    }

    /** Aggregate preservation totals for one garden only; blank scope returns no data. */
    fun totalsByMethod(batches: List<PreservationBatch>, gardenId: String): Map<Pair<String, String>, Double> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return emptyMap()
        return totalsByMethod(batches.filter { it.gardenId.trim() == scope })
    }

    fun totalsByMethod(batches: List<PreservationBatch>): Map<Pair<String, String>, Double> =
        batches.map(::normalize).filter { it.quantity > 0.0 }
            .groupBy { it.method to it.unit }
            .mapValues { (_, items) -> items.sumOf { it.quantity } }

    data class HarvestAllocation(
        val harvestRecordId: String,
        val unit: String,
        val harvestedQuantity: Double,
        val preservedQuantity: Double,
        val remainingQuantity: Double,
        val batchCount: Int,
        val overAllocated: Boolean,
    )

    /**
     * Read-only reconciliation for one harvest record. It never mutates harvest stock;
     * callers can show over-allocation for review without double-deducting inventory.
     */
    fun allocationForHarvest(
        batches: List<PreservationBatch>,
        gardenId: String,
        harvestRecordId: String,
        harvestedQuantity: Double,
        unit: String,
    ): HarvestAllocation? {
        val scope = gardenId.trim()
        val id = harvestRecordId.trim()
        val normalizedUnit = unit.trim()
        if (scope.isBlank() || id.isBlank() || normalizedUnit.isBlank() ||
            !harvestedQuantity.isFinite() || harvestedQuantity < 0.0
        ) return null
        val linked = batches.asSequence().map(::normalize)
            .filter {
                it.gardenId == scope && it.harvestRecordId == id &&
                    it.unit.equals(normalizedUnit, ignoreCase = true) && it.quantity > 0.0
            }.toList()
        val preserved = linked.sumOf { it.quantity }.takeIf { it.isFinite() } ?: Double.MAX_VALUE
        val remaining = (harvestedQuantity - preserved).coerceAtLeast(0.0)
        return HarvestAllocation(
            harvestRecordId = id,
            unit = normalizedUnit,
            harvestedQuantity = harvestedQuantity,
            preservedQuantity = preserved,
            remainingQuantity = remaining,
            batchCount = linked.size,
            overAllocated = preserved > harvestedQuantity,
        )
    }

    /**
     * Derives a garden-scoped preserved-produce inventory from existing batches.
     * No stock movements or duplicate persisted inventory records are created.
     * Different crops, methods and units remain separate; invalid dates and
     * unrepresentable aggregates are omitted rather than guessed.
     */
    fun inventoryByCropMethod(
        batches: List<PreservationBatch>,
        gardenId: String,
    ): List<PreservedInventorySummary> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return emptyList()
        val eligible = batches.asSequence()
            .filter { it.gardenId.trim() == scope }
            .map(::normalize)
            .filter {
                it.cropName.isNotBlank() && it.method.isNotBlank() && it.quantity > 0.0 &&
                    runCatching { LocalDate.ofEpochDay(it.preservedEpochDay) }.isSuccess
            }
            .toList()
        return eligible.groupBy {
            Triple(it.cropName.trim().lowercase(), it.method.trim().lowercase(), it.unit.trim().lowercase())
        }.mapNotNull { (_, rows) ->
            val quantity = rows.sumOf { it.quantity }
            if (!quantity.isFinite() || quantity <= 0.0) return@mapNotNull null
            val first = rows.first()
            PreservedInventorySummary(
                cropName = first.cropName,
                method = first.method,
                unit = first.unit,
                availableQuantity = quantity,
                batchCount = rows.size,
                linkedBatchCount = rows.count { it.harvestRecordId.isNotBlank() },
                unlinkedBatchCount = rows.count { it.harvestRecordId.isBlank() },
                earliestPreservedEpochDay = rows.minOf { it.preservedEpochDay },
                latestPreservedEpochDay = rows.maxOf { it.preservedEpochDay },
            )
        }.sortedWith(
            compareBy<PreservedInventorySummary> { it.cropName.lowercase() }
                .thenBy { it.method.lowercase() }.thenBy { it.unit.lowercase() },
        )
    }

    /** Quantity preserved from each linked harvest record, kept separate by unit. */
    fun linkedHarvestUsage(
        batches: List<PreservationBatch>,
        gardenId: String,
    ): Map<Pair<String, String>, Double> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return emptyMap()
        return batches.asSequence().map(::normalize)
            .filter { it.gardenId == scope && it.harvestRecordId.isNotBlank() && it.quantity > 0.0 }
            .groupBy { it.harvestRecordId to it.unit }
            .mapValues { (_, linked) -> linked.sumOf { it.quantity } }
    }


    data class InventoryConversion(
        val purchase: GardenPurchase,
        val movement: GardenStockMovement,
    )

    /**
     * Convert a complete preservation batch into one preserved-produce stock lot.
     * The deterministic lot/movement ID makes retries idempotent. No purchase expense
     * is created because preservation is not a new acquisition.
     */
    fun convertToInventory(
        batch: PreservationBatch,
        existingPurchases: List<GardenPurchase>,
        existingMovements: List<GardenStockMovement>,
    ): InventoryConversion? {
        val normalized = normalize(batch)
        if (normalized.gardenId.isBlank() || normalized.cropName.isBlank() ||
            normalized.method.isBlank() || !normalized.quantity.isFinite() ||
            normalized.quantity <= 0.0 || !GardenPurchaseRules.isValidEpochDay(normalized.preservedEpochDay)
        ) return null
        val lotId = "preservation-${normalized.gardenId}-${normalized.id}"
        if (existingPurchases.any { it.id == lotId && it.gardenId.trim() == normalized.gardenId }) return null
        if (existingMovements.any {
                it.id == lotId || (it.purchaseId == lotId && it.gardenId.trim() == normalized.gardenId)
            }) return null

        val itemName = "${normalized.cropName} — ${normalized.method}"
        val purchase = GardenPurchaseRules.normalize(
            GardenPurchase(
                id = lotId,
                gardenId = normalized.gardenId,
                name = itemName,
                category = "PRESERVED",
                plantName = normalized.cropName,
                quantity = normalized.quantity,
                remainingQuantity = normalized.quantity,
                unit = normalized.unit,
                totalCost = 0.0,
                currency = "INR",
                purchasedEpochDay = normalized.preservedEpochDay,
                notes = "Converted from preservation batch ${normalized.id}. ${normalized.notes}".trim(),
            ),
        )
        val movement = GardenStockMovementRules.normalize(
            GardenStockMovement(
                id = lotId,
                gardenId = normalized.gardenId,
                purchaseId = lotId,
                itemName = purchase.name,
                movementType = "PRESERVATION_CONVERSION",
                quantityChange = normalized.quantity,
                unit = normalized.unit,
                occurredEpochDay = normalized.preservedEpochDay,
                cropName = normalized.cropName,
                unitCost = 0.0,
                currency = "INR",
                notes = "Converted from preservation batch ${normalized.id}",
            ),
        ) ?: return null
        return InventoryConversion(purchase, movement)
    }

    /** Keep a link only when its harvest record belongs to the same garden. */
    fun validHarvestLink(
        batch: PreservationBatch,
        harvestRecords: List<HarvestRecord>,
    ): String {
        val normalized = normalize(batch)
        if (normalized.harvestRecordId.isBlank()) return ""
        return harvestRecords.firstOrNull {
            it.id == normalized.harvestRecordId && it.gardenId.trim() == normalized.gardenId
        }?.id.orEmpty()
    }
}

object PreservationBatchStore {
    const val PREFERENCES_NAME = "dachamate_preservation"
    private const val KEY = "preservation_batches"

    fun load(context: Context): List<PreservationBatch> {
        val raw = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val batch = PreservationBatch(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId", "garden-default"),
                        harvestRecordId = item.optString("harvestRecordId"),
                        cropName = item.optString("cropName"),
                        method = item.optString("method"),
                        quantity = item.optDouble("quantity", 0.0),
                        unit = item.optString("unit", "kg"),
                        preservedEpochDay = item.optLong("preservedEpochDay", LocalDate.now().toEpochDay()),
                        notes = item.optString("notes"),
                    ).let(PreservationBatchRules::normalize)
                    if (batch.cropName.isNotBlank() && batch.method.isNotBlank() && batch.quantity > 0.0) add(batch)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, batches: List<PreservationBatch>) {
        val json = JSONArray()
        batches.forEach { raw ->
            val batch = PreservationBatchRules.normalize(raw)
            if (batch.cropName.isNotBlank() && batch.method.isNotBlank() && batch.quantity > 0.0) {
                json.put(JSONObject()
                    .put("id", batch.id)
                    .put("gardenId", batch.gardenId)
                    .put("harvestRecordId", batch.harvestRecordId)
                    .put("cropName", batch.cropName)
                    .put("method", batch.method)
                    .put("quantity", batch.quantity)
                    .put("unit", batch.unit)
                    .put("preservedEpochDay", batch.preservedEpochDay)
                    .put("notes", batch.notes))
            }
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY, json.toString()).apply()
    }
}
