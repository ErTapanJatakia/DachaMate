package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/** A locally tracked seed lot and its germination-test results. */
data class SeedBatch(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val plantName: String,
    val variety: String = "",
    val supplier: String = "",
    val quantity: Int = 0,
    val sownCount: Int = 0,
    val germinatedCount: Int = 0,
    val expiryEpochDay: Long? = null,
    /** Date this lot was added; null for legacy records with unknown acquisition date. */
    val acquiredEpochDay: Long? = null,
)

object SeedBatchRules {
    fun normalize(batch: SeedBatch): SeedBatch {
        val sown = batch.sownCount.coerceIn(0, 100000)
        return batch.copy(
            id = batch.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = batch.gardenId.ifBlank { "garden-default" },
            plantName = batch.plantName.trim().take(80),
            variety = batch.variety.trim().take(80),
            supplier = batch.supplier.trim().take(80),
            quantity = batch.quantity.coerceIn(0, 100000),
            sownCount = sown,
            germinatedCount = batch.germinatedCount.coerceIn(0, sown),
            expiryEpochDay = batch.expiryEpochDay?.takeIf { runCatching { LocalDate.ofEpochDay(it) }.isSuccess },
            acquiredEpochDay = batch.acquiredEpochDay?.takeIf { runCatching { LocalDate.ofEpochDay(it) }.isSuccess },
        )
    }

    fun germinationPercent(batch: SeedBatch): Int =
        if (batch.sownCount <= 0) 0 else (batch.germinatedCount * 100 / batch.sownCount).coerceIn(0, 100)
}

object SeedBatchStore {
    private const val PREFS_NAME = "dachamate_seed_bank"
    private const val SEEDS_KEY = "seed_batches"

    fun load(context: Context): List<SeedBatch> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(SEEDS_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val expiry = item.optLong("expiryEpochDay", -1L).takeIf { it >= 0L }
                    val batch = SeedBatch(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId", "garden-default"),
                        plantName = item.optString("plantName"),
                        variety = item.optString("variety"),
                        supplier = item.optString("supplier"),
                        quantity = item.optInt("quantity", 0),
                        sownCount = item.optInt("sownCount", 0),
                        germinatedCount = item.optInt("germinatedCount", 0),
                        expiryEpochDay = expiry,
                        acquiredEpochDay = item.optLong("acquiredEpochDay", -1L).takeIf { it >= 0L },
                    )
                    val normalized = SeedBatchRules.normalize(batch)
                    if (normalized.plantName.isNotBlank()) add(normalized)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, batches: List<SeedBatch>) {
        val json = JSONArray()
        batches.forEach { raw ->
            val batch = SeedBatchRules.normalize(raw)
            if (batch.plantName.isNotBlank()) {
                json.put(
                    JSONObject()
                        .put("id", batch.id)
                        .put("gardenId", batch.gardenId)
                        .put("plantName", batch.plantName)
                        .put("variety", batch.variety)
                        .put("supplier", batch.supplier)
                        .put("quantity", batch.quantity)
                        .put("sownCount", batch.sownCount)
                        .put("germinatedCount", batch.germinatedCount)
                        .put("expiryEpochDay", batch.expiryEpochDay ?: -1L)
                        .put("acquiredEpochDay", batch.acquiredEpochDay ?: -1L),
                )
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(SEEDS_KEY, json.toString()).apply()
    }
}
