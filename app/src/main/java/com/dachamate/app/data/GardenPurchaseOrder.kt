package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class GardenPurchaseOrderLine(
    val id: String = UUID.randomUUID().toString(),
    val itemName: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val currentQuantity: Double,
    val minimumQuantity: Double,
    val affectedLots: Int,
    val expiredLots: Int,
)

data class GardenPurchaseOrder(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val createdEpochDay: Long,
    val supplier: String = "",
    val status: String = "DRAFT",
    val notes: String = "",
    val lines: List<GardenPurchaseOrderLine>,
)

/**
 * Offline purchase-order workflow. Restock suggestions create a local draft only;
 * no supplier is contacted and no stock is changed until the actual purchase is recorded.
 */
object GardenPurchaseOrderRules {
    private val statuses = setOf("DRAFT", "ORDERED", "CANCELLED")

    fun normalizeLine(value: GardenPurchaseOrderLine): GardenPurchaseOrderLine? {
        val name = value.itemName.trim().take(100)
        val quantity = value.quantity.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0
        if (name.isBlank() || quantity <= 0.0) return null
        val current = value.currentQuantity.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0
        val minimum = value.minimumQuantity.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0
        val affected = value.affectedLots.coerceIn(0, 10_000)
        return value.copy(
            id = value.id.trim().ifBlank { UUID.randomUUID().toString() },
            itemName = name,
            category = value.category.trim().uppercase().take(40).ifBlank { "SUPPLIES" },
            quantity = quantity,
            unit = value.unit.trim().take(20).ifBlank { "pcs" },
            currentQuantity = current,
            minimumQuantity = minimum,
            affectedLots = affected,
            expiredLots = value.expiredLots.coerceIn(0, affected),
        )
    }

    fun normalize(value: GardenPurchaseOrder): GardenPurchaseOrder? {
        val garden = value.gardenId.trim()
        if (garden.isBlank() || !GardenPurchaseRules.isValidEpochDay(value.createdEpochDay)) return null
        val status = value.status.trim().uppercase()
        if (status !in statuses) return null
        val lines = value.lines.mapNotNull(::normalizeLine)
            .distinctBy { Triple(it.itemName.lowercase(), it.category, it.unit.lowercase()) }
            .take(100)
        if (lines.isEmpty()) return null
        return value.copy(
            id = value.id.trim().ifBlank { UUID.randomUUID().toString() },
            gardenId = garden,
            supplier = value.supplier.trim().take(100),
            status = status,
            notes = value.notes.trim().take(1000),
            lines = lines,
        )
    }

    fun hasEquivalentOpenOrder(
        existing: List<GardenPurchaseOrder>,
        gardenId: String,
        plan: List<GardenRestockPlanItem>,
    ): Boolean {
        val scope = gardenId.trim()
        if (scope.isBlank() || plan.isEmpty()) return false
        val plannedLines = plan.mapNotNull { item ->
            normalizeLine(
                GardenPurchaseOrderLine(
                    itemName = item.itemName,
                    category = item.category,
                    quantity = item.suggestedQuantity,
                    unit = item.unit,
                    currentQuantity = item.currentQuantity,
                    minimumQuantity = item.minimumQuantity,
                    affectedLots = item.affectedLots,
                    expiredLots = item.expiredLots,
                ),
            )
        }
        if (plannedLines.isEmpty()) return false
        return existing.mapNotNull(::normalize).any { order ->
            order.gardenId == scope && order.status in setOf("DRAFT", "ORDERED") &&
                sameLines(order.lines, plannedLines)
        }
    }

    fun createDraft(
        gardenId: String,
        plan: List<GardenRestockPlanItem>,
        createdEpochDay: Long,
        supplier: String = "",
        notes: String = "",
        existing: List<GardenPurchaseOrder> = emptyList(),
    ): GardenPurchaseOrder? {
        val scope = gardenId.trim()
        if (scope.isBlank() || !GardenPurchaseRules.isValidEpochDay(createdEpochDay) || plan.isEmpty()) return null
        val lines = plan.mapNotNull { item ->
            normalizeLine(
                GardenPurchaseOrderLine(
                    itemName = item.itemName,
                    category = item.category,
                    quantity = item.suggestedQuantity,
                    unit = item.unit,
                    currentQuantity = item.currentQuantity,
                    minimumQuantity = item.minimumQuantity,
                    affectedLots = item.affectedLots,
                    expiredLots = item.expiredLots,
                ),
            )
        }
        if (lines.isEmpty()) return null
        val order = normalize(
            GardenPurchaseOrder(
                gardenId = scope,
                createdEpochDay = createdEpochDay,
                supplier = supplier,
                notes = notes,
                lines = lines,
            ),
        ) ?: return null
        if (hasEquivalentOpenOrder(existing, scope, plan)) return null
        return order
    }

    fun markOrdered(order: GardenPurchaseOrder): GardenPurchaseOrder? =
        transition(order, "ORDERED")

    fun cancel(order: GardenPurchaseOrder): GardenPurchaseOrder? =
        transition(order, "CANCELLED")

    private fun transition(order: GardenPurchaseOrder, next: String): GardenPurchaseOrder? {
        val current = normalize(order) ?: return null
        val allowed = when (current.status) {
            "DRAFT" -> setOf("ORDERED", "CANCELLED")
            "ORDERED" -> setOf("CANCELLED")
            else -> emptySet()
        }
        if (next !in allowed) return null
        return current.copy(status = next)
    }

    private fun sameLines(
        first: List<GardenPurchaseOrderLine>,
        second: List<GardenPurchaseOrderLine>,
    ): Boolean {
        if (first.size != second.size) return false
        val key: (GardenPurchaseOrderLine) -> String =
            { "${it.itemName.lowercase()}|${it.category}|${it.unit.lowercase()}" }
        val a = first.associateBy(key)
        val b = second.associateBy(key)
        return a.keys == b.keys && a.all { (lineKey, line) ->
            val other = b[lineKey] ?: return@all false
            kotlin.math.abs(line.quantity - other.quantity) <= 0.0001
        }
    }
}

object GardenPurchaseOrderStore {
    private const val PREFERENCES = "dachamate_finance"
    private const val KEY = "purchase_orders"

    fun load(context: Context): List<GardenPurchaseOrder> {
        val raw = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.optJSONObject(index) ?: continue
                    val lineArray = item.optJSONArray("lines") ?: JSONArray()
                    val lines = buildList {
                        for (lineIndex in 0 until lineArray.length()) {
                            val line = lineArray.optJSONObject(lineIndex) ?: continue
                            add(
                                GardenPurchaseOrderLine(
                                    id = line.optString("id"),
                                    itemName = line.optString("itemName"),
                                    category = line.optString("category", "SUPPLIES"),
                                    quantity = line.optDouble("quantity", 0.0),
                                    unit = line.optString("unit", "pcs"),
                                    currentQuantity = line.optDouble("currentQuantity", 0.0),
                                    minimumQuantity = line.optDouble("minimumQuantity", 0.0),
                                    affectedLots = line.optInt("affectedLots", 0),
                                    expiredLots = line.optInt("expiredLots", 0),
                                ),
                            )
                        }
                    }
                    GardenPurchaseOrderRules.normalize(
                        GardenPurchaseOrder(
                            id = item.optString("id"),
                            gardenId = item.optString("gardenId"),
                            createdEpochDay = item.optLong("createdEpochDay", Long.MIN_VALUE),
                            supplier = item.optString("supplier"),
                            status = item.optString("status", "DRAFT"),
                            notes = item.optString("notes"),
                            lines = lines,
                        ),
                    )?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, records: List<GardenPurchaseOrder>): List<GardenPurchaseOrder> {
        val normalized = records.mapNotNull(GardenPurchaseOrderRules::normalize)
            .distinctBy { it.id }
            .takeLast(500)
        val json = JSONArray()
        normalized.forEach { order ->
            val lines = JSONArray()
            order.lines.forEach { line ->
                lines.put(
                    JSONObject()
                        .put("id", line.id)
                        .put("itemName", line.itemName)
                        .put("category", line.category)
                        .put("quantity", line.quantity)
                        .put("unit", line.unit)
                        .put("currentQuantity", line.currentQuantity)
                        .put("minimumQuantity", line.minimumQuantity)
                        .put("affectedLots", line.affectedLots)
                        .put("expiredLots", line.expiredLots),
                )
            }
            json.put(
                JSONObject()
                    .put("id", order.id)
                    .put("gardenId", order.gardenId)
                    .put("createdEpochDay", order.createdEpochDay)
                    .put("supplier", order.supplier)
                    .put("status", order.status)
                    .put("notes", order.notes)
                    .put("lines", lines),
            )
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, json.toString())
            .apply()
        return normalized
    }
}
