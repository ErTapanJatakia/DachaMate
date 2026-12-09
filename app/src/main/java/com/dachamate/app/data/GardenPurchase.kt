package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class GardenPurchase(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val category: String = "SUPPLIES",
    val plantName: String = "",
    val quantity: Double,
    val remainingQuantity: Double = quantity,
    val unit: String = "pcs",
    val totalCost: Double = 0.0,
    val currency: String = "INR",
    val supplier: String = "",
    val purchasedEpochDay: Long = LocalDate.now().toEpochDay(),
    val expiryEpochDay: Long? = null,
    val notes: String = "",
)

object GardenPurchaseRules {
    fun normalize(purchase: GardenPurchase): GardenPurchase {
        val quantity = purchase.quantity.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0
        return purchase.copy(
            id = purchase.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = purchase.gardenId.ifBlank { "garden-default" },
            name = purchase.name.trim().take(100),
            category = purchase.category.trim().uppercase().take(40).ifBlank { "SUPPLIES" },
            plantName = purchase.plantName.trim().take(80),
            quantity = quantity,
            remainingQuantity = purchase.remainingQuantity.takeIf { it.isFinite() }?.coerceIn(0.0, quantity) ?: quantity,
            unit = purchase.unit.trim().take(20).ifBlank { "pcs" },
            totalCost = purchase.totalCost.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
            currency = purchase.currency.trim().uppercase().take(3).ifBlank { "INR" },
            supplier = purchase.supplier.trim().take(100),
            purchasedEpochDay = purchase.purchasedEpochDay.coerceAtLeast(0L),
            expiryEpochDay = purchase.expiryEpochDay?.coerceAtLeast(0L),
            notes = purchase.notes.trim().take(1000),
        )
    }

    fun updateRemaining(purchase: GardenPurchase, remaining: Double): GardenPurchase? {
        if (!remaining.isFinite() || remaining < 0.0 || remaining > purchase.quantity) return null
        return normalize(purchase.copy(remainingQuantity = remaining))
    }

    fun stockStatus(purchase: GardenPurchase, todayEpochDay: Long): String = when {
        purchase.remainingQuantity <= 0.0 -> "DEPLETED"
        purchase.expiryEpochDay != null && purchase.expiryEpochDay < todayEpochDay -> "EXPIRED"
        purchase.remainingQuantity <= purchase.quantity * 0.2 -> "LOW"
        else -> "AVAILABLE"
    }

    fun totalRemaining(records: List<GardenPurchase>): Map<String, Double> =
        records.map(::normalize).filter { it.remainingQuantity > 0.0 }
            .groupBy { it.unit }.toSortedMap()
            .mapValues { (_, items) -> items.sumOf { it.remainingQuantity } }
}

/**
 * Purchases share the existing finance preference file. This keeps them inside the
 * already-backed-up finance store and avoids a new backup schema or migration.
 */
object GardenPurchaseStore {
    private const val PREFERENCES = "dachamate_finance"
    private const val KEY = "purchases"

    fun load(context: Context): List<GardenPurchase> {
        val raw = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val purchase = GardenPurchase(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId"),
                        name = item.optString("name"),
                        category = item.optString("category"),
                        plantName = item.optString("plantName"),
                        quantity = item.optDouble("quantity", 0.0),
                        remainingQuantity = item.optDouble("remainingQuantity", item.optDouble("quantity", 0.0)),
                        unit = item.optString("unit", "pcs"),
                        totalCost = item.optDouble("totalCost", 0.0),
                        currency = item.optString("currency", "INR"),
                        supplier = item.optString("supplier"),
                        purchasedEpochDay = item.optLong("purchasedEpochDay", LocalDate.now().toEpochDay()),
                        expiryEpochDay = item.optLong("expiryEpochDay", -1L).takeIf { it >= 0L },
                        notes = item.optString("notes"),
                    ).let(GardenPurchaseRules::normalize)
                    if (purchase.name.isNotBlank() && purchase.quantity > 0.0) add(purchase)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, records: List<GardenPurchase>): List<GardenPurchase> {
        val normalized = records.map(GardenPurchaseRules::normalize).filter { it.name.isNotBlank() && it.quantity > 0.0 }
        val json = JSONArray()
        normalized.forEach { item ->
            json.put(
                JSONObject()
                    .put("id", item.id)
                    .put("gardenId", item.gardenId)
                    .put("name", item.name)
                    .put("category", item.category)
                    .put("plantName", item.plantName)
                    .put("quantity", item.quantity)
                    .put("remainingQuantity", item.remainingQuantity)
                    .put("unit", item.unit)
                    .put("totalCost", item.totalCost)
                    .put("currency", item.currency)
                    .put("supplier", item.supplier)
                    .put("purchasedEpochDay", item.purchasedEpochDay)
                    .put("expiryEpochDay", item.expiryEpochDay ?: -1L)
                    .put("notes", item.notes),
            )
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, json.toString()).apply()
        return normalized
    }
}
