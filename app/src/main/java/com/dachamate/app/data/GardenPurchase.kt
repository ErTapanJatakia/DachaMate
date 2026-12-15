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

data class GardenRestockPlanItem(
    val itemName: String,
    val category: String,
    val unit: String,
    val currentQuantity: Double,
    val minimumQuantity: Double,
    val suggestedQuantity: Double,
    val affectedLots: Int,
    val expiredLots: Int,
)

data class GardenPurchaseAlert(
    val purchaseId: String,
    val gardenId: String,
    val itemName: String,
    val status: String,
    val remainingQuantity: Double,
    val unit: String,
    val expiryDaysRemaining: Long?,
    val suggestedRestockQuantity: Double,
)

/** Offline stock and expiry triage for one garden; no live supplier or price assumptions. */
object GardenPurchaseRules {
    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun normalize(purchase: GardenPurchase): GardenPurchase {
        val quantity = purchase.quantity.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0
        return purchase.copy(
            id = purchase.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = purchase.gardenId.trim().ifBlank { "garden-default" },
            name = purchase.name.trim().take(100),
            category = purchase.category.trim().uppercase().take(40).ifBlank { "SUPPLIES" },
            plantName = purchase.plantName.trim().take(80),
            quantity = quantity,
            remainingQuantity = purchase.remainingQuantity.takeIf { it.isFinite() }?.coerceIn(0.0, quantity) ?: quantity,
            unit = purchase.unit.trim().take(20).ifBlank { "pcs" },
            totalCost = purchase.totalCost.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
            currency = purchase.currency.trim().uppercase().take(3).ifBlank { "INR" },
            supplier = purchase.supplier.trim().take(100),
            purchasedEpochDay = purchase.purchasedEpochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
            expiryEpochDay = purchase.expiryEpochDay?.takeIf(::isValidEpochDay),
            notes = purchase.notes.trim().take(1000),
        )
    }

    fun updateRemaining(purchase: GardenPurchase, remaining: Double): GardenPurchase? {
        if (!remaining.isFinite() || remaining < 0.0 || remaining > purchase.quantity) return null
        return normalize(purchase.copy(remainingQuantity = remaining))
    }

    fun stockStatus(
        purchase: GardenPurchase,
        todayEpochDay: Long,
        lowStockThreshold: Double = 0.2,
    ): String {
        if (!isValidEpochDay(todayEpochDay) || !lowStockThreshold.isFinite() ||
            lowStockThreshold !in 0.0..1.0 ||
            !purchase.quantity.isFinite() || purchase.quantity <= 0.0 ||
            !purchase.remainingQuantity.isFinite() || purchase.remainingQuantity < 0.0 ||
            purchase.remainingQuantity > purchase.quantity ||
            purchase.expiryEpochDay?.let { !isValidEpochDay(it) } == true
        ) return "UNKNOWN"

        val normalized = normalize(purchase)
        return when {
            normalized.remainingQuantity <= 0.0 -> "DEPLETED"
            normalized.expiryEpochDay != null && normalized.expiryEpochDay < todayEpochDay -> "EXPIRED"
            normalized.remainingQuantity <= normalized.quantity * lowStockThreshold -> "LOW"
            else -> "AVAILABLE"
        }
    }

    fun totalRemaining(records: List<GardenPurchase>, gardenId: String? = null): Map<String, Double> {
        val scope = gardenId?.trim()
        if (gardenId != null && scope.isNullOrBlank()) return emptyMap()
        return records.asSequence().filter { scope == null || it.gardenId.trim() == scope }
            .map(::normalize).filter { it.remainingQuantity > 0.0 }
            .groupBy { it.unit }.toSortedMap()
            .mapValues { (_, items) -> items.sumOf { it.remainingQuantity } }
    }

    /**
     * Consolidates lot-level replenishment needs for a single garden.
     * Expired stock is treated as unusable; custom minimums may be supplied per lot.
     * Items are grouped only when normalized name, category and unit match.
     */
    fun replenishmentPlan(
        records: List<GardenPurchase>,
        gardenId: String,
        todayEpochDay: Long,
        minimumByPurchaseId: Map<String, Double> = emptyMap(),
        defaultMinimumFraction: Double = 0.2,
    ): List<GardenRestockPlanItem> {
        val scope = gardenId.trim()
        if (scope.isBlank() || !isValidEpochDay(todayEpochDay) ||
            !defaultMinimumFraction.isFinite() || defaultMinimumFraction !in 0.0..1.0
        ) return emptyList()
        val eligible = records.asSequence().map(::normalize)
            .filter { it.gardenId == scope && it.name.isNotBlank() && it.quantity > 0.0 }
            .map { purchase ->
                val expired = purchase.expiryEpochDay?.let { it < todayEpochDay } == true
                val usable = if (expired) 0.0 else purchase.remainingQuantity
                val configured = minimumByPurchaseId[purchase.id]
                    ?.takeIf { it.isFinite() && it >= 0.0 }
                val minimum = (configured ?: purchase.quantity * defaultMinimumFraction)
                    .coerceAtMost(1_000_000_000.0)
                Triple(purchase, usable, minimum)
            }.toList()
        return eligible.groupBy {
            Triple(it.first.name.trim().lowercase(), it.first.category, it.first.unit)
        }.mapNotNull { (_, lots) ->
            val first = lots.first().first
            val current = lots.sumOf { it.second }
            val minimum = lots.sumOf { it.third }
            val suggested = (minimum - current).coerceAtLeast(0.0)
            if (suggested <= 0.0) return@mapNotNull null
            GardenRestockPlanItem(
                itemName = first.name,
                category = first.category,
                unit = first.unit,
                currentQuantity = current,
                minimumQuantity = minimum,
                suggestedQuantity = suggested,
                affectedLots = lots.size,
                expiredLots = lots.count { it.first.expiryEpochDay?.let { day -> day < todayEpochDay } == true },
            )
        }.sortedWith(compareByDescending<GardenRestockPlanItem> { it.suggestedQuantity }
            .thenBy { it.itemName.lowercase() }.thenBy { it.unit })
    }

    fun alerts(
        records: List<GardenPurchase>,
        gardenId: String,
        todayEpochDay: Long,
        expiryWindowDays: Long = 30L,
        lowStockThreshold: Double = 0.2,
    ): List<GardenPurchaseAlert> {
        val scope = gardenId.trim()
        if (scope.isBlank() || !isValidEpochDay(todayEpochDay) ||
            expiryWindowDays !in 0L..365L || !lowStockThreshold.isFinite() ||
            lowStockThreshold !in 0.0..1.0
        ) return emptyList()
        return records.asSequence().map(::normalize)
            .filter { it.gardenId == scope && it.name.isNotBlank() && it.quantity > 0.0 }
            .mapNotNull { purchase ->
                val expiryDays = purchase.expiryEpochDay?.minus(todayEpochDay)
                val status = when {
                    purchase.remainingQuantity <= 0.0 -> "DEPLETED"
                    expiryDays != null && expiryDays < 0L -> "EXPIRED"
                    purchase.remainingQuantity <= purchase.quantity * lowStockThreshold -> "LOW"
                    expiryDays != null && expiryDays <= expiryWindowDays -> "EXPIRING_SOON"
                    else -> return@mapNotNull null
                }
                GardenPurchaseAlert(
                    purchaseId = purchase.id, gardenId = purchase.gardenId, itemName = purchase.name,
                    status = status, remainingQuantity = purchase.remainingQuantity, unit = purchase.unit,
                    expiryDaysRemaining = expiryDays,
                    suggestedRestockQuantity = if (status == "LOW" || status == "DEPLETED")
                        (purchase.quantity - purchase.remainingQuantity).coerceAtLeast(0.0) else 0.0,
                )
            }
            .sortedWith(compareBy<GardenPurchaseAlert> {
                when (it.status) { "EXPIRED" -> 0; "DEPLETED" -> 1; "LOW" -> 2; else -> 3 }
            }.thenBy { it.expiryDaysRemaining ?: Long.MAX_VALUE }
                .thenBy { it.itemName.lowercase() }.thenBy { it.purchaseId })
            .toList()
    }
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
                    val rawPurchase = GardenPurchase(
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
                        expiryEpochDay = if (item.optBoolean("expiryDatePresent", false)) item.optLong("expiryEpochDay", 0L).takeIf(GardenPurchaseRules::isValidEpochDay) else item.optLong("expiryEpochDay", -1L).takeIf { it >= 0L && GardenPurchaseRules.isValidEpochDay(it) },
                        notes = item.optString("notes"),
                    )
                    // Historical records with unsupported dates are discarded, not rewritten as today's purchase.
                    if (GardenPurchaseRules.isValidEpochDay(rawPurchase.purchasedEpochDay)) {
                        val purchase = GardenPurchaseRules.normalize(rawPurchase)
                        if (purchase.name.isNotBlank() && purchase.quantity > 0.0) add(purchase)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, records: List<GardenPurchase>): List<GardenPurchase> {
        val normalized = records.filter { GardenPurchaseRules.isValidEpochDay(it.purchasedEpochDay) }
            .map(GardenPurchaseRules::normalize).filter { it.name.isNotBlank() && it.quantity > 0.0 }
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
                    .put("expiryDatePresent", item.expiryEpochDay != null)
                    .put("notes", item.notes),
            )
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, json.toString()).apply()
        return normalized
    }
}


data class GardenStockMovement(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val purchaseId: String,
    val itemName: String,
    val movementType: String,
    /** Positive adds stock; negative removes stock. */
    val quantityChange: Double,
    val unit: String,
    val occurredEpochDay: Long = LocalDate.now().toEpochDay(),
    val cropName: String = "",
    val unitCost: Double = 0.0,
    val currency: String = "INR",
    val notes: String = "",
)

data class GardenStockConsumptionResult(
    val updatedPurchase: GardenPurchase,
    val movement: GardenStockMovement,
)

data class GardenStockConsumptionSummary(
    val crop: String,
    val currency: String,
    val consumedValue: Double,
    val movementCount: Int,
)

object GardenStockMovementRules {
    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun normalize(movement: GardenStockMovement): GardenStockMovement? {
        if (!movement.quantityChange.isFinite() || movement.quantityChange == 0.0 || !isValidEpochDay(movement.occurredEpochDay)) return null
        return movement.copy(
            id = movement.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = movement.gardenId.trim().ifBlank { "garden-default" },
            purchaseId = movement.purchaseId.trim().take(80),
            itemName = movement.itemName.trim().take(100),
            movementType = movement.movementType.trim().uppercase().take(30).ifBlank { "ADJUSTMENT" },
            quantityChange = movement.quantityChange.coerceIn(-1_000_000_000.0, 1_000_000_000.0),
            unit = movement.unit.trim().take(20).ifBlank { "pcs" },
            occurredEpochDay = movement.occurredEpochDay,
            cropName = movement.cropName.trim().take(80),
            unitCost = movement.unitCost.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
            currency = movement.currency.trim().uppercase().take(3).ifBlank { "INR" },
            notes = movement.notes.trim().take(1000),
        ).takeIf { it.itemName.isNotBlank() && it.purchaseId.isNotBlank() }
    }

    fun purchaseEntry(purchase: GardenPurchase): GardenStockMovement = GardenStockMovement(
        gardenId = purchase.gardenId,
        purchaseId = purchase.id,
        itemName = purchase.name,
        movementType = "PURCHASE",
        quantityChange = purchase.quantity,
        unit = purchase.unit,
        occurredEpochDay = purchase.purchasedEpochDay,
        cropName = purchase.plantName,
        unitCost = if (purchase.quantity > 0.0) purchase.totalCost / purchase.quantity else 0.0,
        currency = purchase.currency,
        notes = "Initial purchase",
    )

    fun openingBalance(purchase: GardenPurchase): GardenStockMovement? =
        purchase.remainingQuantity.takeIf { it > 0.0 }?.let { remaining ->
            GardenStockMovement(
                gardenId = purchase.gardenId,
                purchaseId = purchase.id,
                itemName = purchase.name,
                movementType = "OPENING_BALANCE",
                quantityChange = remaining,
                unit = purchase.unit,
                occurredEpochDay = LocalDate.now().toEpochDay(),
                cropName = purchase.plantName,
                unitCost = if (purchase.quantity > 0.0) purchase.totalCost / purchase.quantity else 0.0,
                currency = purchase.currency,
                notes = "Opening balance when stock history was introduced",
            )
        }

    fun consume(
        purchase: GardenPurchase,
        quantity: Double,
        cropName: String = purchase.plantName,
        notes: String = "",
        occurredEpochDay: Long = LocalDate.now().toEpochDay(),
    ): GardenStockConsumptionResult? {
        val current = GardenPurchaseRules.normalize(purchase)
        if (!quantity.isFinite() || quantity <= 0.0 || quantity > current.remainingQuantity ||
            !GardenPurchaseRules.isValidEpochDay(occurredEpochDay) ||
            current.expiryEpochDay?.let { it < occurredEpochDay } == true
        ) return null
        val updated = GardenPurchaseRules.updateRemaining(current, current.remainingQuantity - quantity) ?: return null
        val movement = normalize(
            GardenStockMovement(
                gardenId = current.gardenId,
                purchaseId = current.id,
                itemName = current.name,
                movementType = "CONSUMPTION",
                quantityChange = -quantity,
                unit = current.unit,
                occurredEpochDay = occurredEpochDay,
                cropName = cropName.ifBlank { current.plantName },
                unitCost = if (current.quantity > 0.0) current.totalCost / current.quantity else 0.0,
                currency = current.currency,
                notes = notes,
            ),
        ) ?: return null
        return GardenStockConsumptionResult(updated, movement)
    }

    fun adjustment(purchase: GardenPurchase, updated: GardenPurchase, notes: String = ""): GardenStockMovement? {
        val delta = updated.remainingQuantity - purchase.remainingQuantity
        if (delta == 0.0) return null
        return normalize(
            GardenStockMovement(
                gardenId = purchase.gardenId,
                purchaseId = purchase.id,
                itemName = purchase.name,
                movementType = "ADJUSTMENT",
                quantityChange = delta,
                unit = purchase.unit,
                cropName = purchase.plantName,
                unitCost = if (purchase.quantity > 0.0) purchase.totalCost / purchase.quantity else 0.0,
                currency = purchase.currency,
                notes = notes.ifBlank { "Manual stock balance adjustment" },
            ),
        )
    }

    fun consumptionByCrop(
        movements: List<GardenStockMovement>, gardenId: String? = null,
    ): List<GardenStockConsumptionSummary> {
        val scope = gardenId?.trim()
        if (gardenId != null && scope.isNullOrBlank()) return emptyList()
        return movements.asSequence()
            .filter { scope == null || it.gardenId.trim() == scope }
            .mapNotNull(::normalize)
            .filter { it.movementType == "CONSUMPTION" && it.quantityChange < 0.0 && it.cropName.isNotBlank() && it.unitCost > 0.0 }
            .toList()
            .groupBy { it.cropName.trim().lowercase() to it.currency }
            .map { (key, entries) ->
                GardenStockConsumptionSummary(
                    crop = entries.first().cropName.trim(),
                    currency = key.second,
                    consumedValue = entries.sumOf { -it.quantityChange * it.unitCost },
                    movementCount = entries.size,
                )
            }
            .sortedWith(compareBy<GardenStockConsumptionSummary> { it.crop.lowercase() }.thenBy { it.currency })
    }
}

/**
 * Movement history shares the existing finance preference store, already covered by
 * backup schema 5. No new preference store or backup migration is required.
 */
object GardenStockMovementStore {
    private const val PREFERENCES = "dachamate_finance"
    private const val KEY = "stock_movements"

    fun load(context: Context): List<GardenStockMovement> {
        val raw = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    GardenStockMovementRules.normalize(
                        GardenStockMovement(
                            id = item.optString("id"),
                            gardenId = item.optString("gardenId"),
                            purchaseId = item.optString("purchaseId"),
                            itemName = item.optString("itemName"),
                            movementType = item.optString("movementType"),
                            quantityChange = item.optDouble("quantityChange", 0.0),
                            unit = item.optString("unit", "pcs"),
                            occurredEpochDay = item.optLong("occurredEpochDay", LocalDate.now().toEpochDay()),
                            cropName = item.optString("cropName"),
                            unitCost = item.optDouble("unitCost", 0.0),
                            currency = item.optString("currency", "INR"),
                            notes = item.optString("notes"),
                        ),
                    )?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, movements: List<GardenStockMovement>): List<GardenStockMovement> {
        val normalized = movements.mapNotNull(GardenStockMovementRules::normalize)
            .distinctBy { it.id }
            .takeLast(10_000)
        val json = JSONArray()
        normalized.forEach { item ->
            json.put(
                JSONObject()
                    .put("id", item.id)
                    .put("gardenId", item.gardenId)
                    .put("purchaseId", item.purchaseId)
                    .put("itemName", item.itemName)
                    .put("movementType", item.movementType)
                    .put("quantityChange", item.quantityChange)
                    .put("unit", item.unit)
                    .put("occurredEpochDay", item.occurredEpochDay)
                    .put("cropName", item.cropName)
                    .put("unitCost", item.unitCost)
                    .put("currency", item.currency)
                    .put("notes", item.notes),
            )
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, json.toString()).apply()
        return normalized
    }

    fun ensureOpeningBalances(context: Context, purchases: List<GardenPurchase>): List<GardenStockMovement> {
        val existing = load(context)
        val knownPurchaseIds = existing.map { it.purchaseId }.toSet()
        val openingEntries = purchases.filter { it.id !in knownPurchaseIds }
            .mapNotNull(GardenStockMovementRules::openingBalance)
        return if (openingEntries.isEmpty()) existing else save(context, existing + openingEntries)
    }
}
