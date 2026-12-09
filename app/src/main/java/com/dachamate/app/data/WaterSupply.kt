package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class WaterSupplyRecord(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val sourceType: String = "TANK",
    val capacityLitres: Double,
    val currentLitres: Double,
    val location: String = "",
    val notes: String = "",
    val updatedEpochDay: Long = LocalDate.now().toEpochDay(),
)

object WaterSupplyRules {
    val sourceTypes = listOf("WELL", "TANK", "RAINWATER", "MAINS", "POND", "OTHER")

    fun normalize(record: WaterSupplyRecord): WaterSupplyRecord {
        val capacity = record.capacityLitres.takeIf { it.isFinite() && it > 0.0 }
            ?.coerceAtMost(1_000_000_000.0) ?: 1.0
        val current = record.currentLitres.takeIf { it.isFinite() && it >= 0.0 }
            ?.coerceAtMost(capacity) ?: 0.0
        return record.copy(
            id = record.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = record.gardenId.ifBlank { "garden-default" },
            name = record.name.trim().take(80),
            sourceType = record.sourceType.trim().uppercase().takeIf { it in sourceTypes } ?: "OTHER",
            capacityLitres = capacity,
            currentLitres = current,
            location = record.location.trim().take(100),
            notes = record.notes.trim().take(1000),
            updatedEpochDay = record.updatedEpochDay.coerceAtLeast(0L),
        )
    }

    fun remainingPercent(record: WaterSupplyRecord): Int {
        val value = normalize(record)
        return ((value.currentLitres / value.capacityLitres) * 100.0).toInt().coerceIn(0, 100)
    }

    fun isLow(record: WaterSupplyRecord, thresholdPercent: Int = 20): Boolean {
        val value = normalize(record)
        return value.currentLitres / value.capacityLitres <= thresholdPercent.coerceIn(1, 99) / 100.0
    }

    fun updateLevel(record: WaterSupplyRecord, litres: Double, todayEpochDay: Long): WaterSupplyRecord? {
        if (!litres.isFinite() || litres < 0.0 || litres > record.capacityLitres) return null
        return normalize(record.copy(currentLitres = litres, updatedEpochDay = todayEpochDay))
    }

    fun totalCapacity(records: List<WaterSupplyRecord>): Double =
        records.sumOf { normalize(it).capacityLitres }

    fun totalAvailable(records: List<WaterSupplyRecord>): Double =
        records.sumOf { normalize(it).currentLitres }
}

object WaterSupplyStore {
    const val PREFERENCES_NAME = "dachamate_water_supply"
    private const val KEY = "sources"

    fun load(context: Context): List<WaterSupplyRecord> {
        val raw = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val record = WaterSupplyRules.normalize(
                        WaterSupplyRecord(
                            id = item.optString("id"),
                            gardenId = item.optString("gardenId"),
                            name = item.optString("name"),
                            sourceType = item.optString("sourceType"),
                            capacityLitres = item.optDouble("capacityLitres", 1.0),
                            currentLitres = item.optDouble("currentLitres", 0.0),
                            location = item.optString("location"),
                            notes = item.optString("notes"),
                            updatedEpochDay = item.optLong("updatedEpochDay", LocalDate.now().toEpochDay()),
                        ),
                    )
                    if (record.name.isNotBlank()) add(record)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, records: List<WaterSupplyRecord>): List<WaterSupplyRecord> {
        val normalized = records.map(WaterSupplyRules::normalize)
            .filter { it.name.isNotBlank() }
            .distinctBy { it.id }
        val json = JSONArray()
        normalized.forEach { record ->
            json.put(
                JSONObject()
                    .put("id", record.id)
                    .put("gardenId", record.gardenId)
                    .put("name", record.name)
                    .put("sourceType", record.sourceType)
                    .put("capacityLitres", record.capacityLitres)
                    .put("currentLitres", record.currentLitres)
                    .put("location", record.location)
                    .put("notes", record.notes)
                    .put("updatedEpochDay", record.updatedEpochDay),
            )
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY, json.toString()).apply()
        return normalized
    }
}
