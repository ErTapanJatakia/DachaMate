package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/** A durable, offline record of a completed care action or plant-health observation. */
data class GardenCareEvent(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val plantId: String = "",
    val plantName: String,
    val type: String,
    val note: String = "",
    val epochDay: Long = LocalDate.now().toEpochDay(),
)

object GardenCareEventRules {
    val types = listOf("WATERED", "HEALTH_NOTE", "FERTILIZED", "PRUNED", "PEST_TREATMENT", "HARVESTED", "LIFECYCLE_STAGE", "OTHER")

    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun normalizeType(value: String): String {
        val normalized = value.trim().uppercase().replace(' ', '_')
        return normalized.takeIf { it in types } ?: "OTHER"
    }

    fun normalize(event: GardenCareEvent): GardenCareEvent = event.copy(
        id = event.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = event.gardenId.trim().ifBlank { "garden-default" },
        plantName = event.plantName.trim().take(80),
        type = normalizeType(event.type),
        note = event.note.trim().take(1000),
        epochDay = event.epochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
    )
}

/** Stores a bounded event journal separately so plant records remain lightweight. */
object GardenCareStore {
    private const val PREFS_NAME = "dachamate_care_journal"
    private const val EVENTS_KEY = "care_events"
    private const val MAX_EVENTS = 2000

    fun load(context: Context): List<GardenCareEvent> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(EVENTS_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val event = GardenCareEvent(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId", "garden-default"),
                        plantId = item.optString("plantId"),
                        plantName = item.optString("plantName"),
                        type = item.optString("type", "OTHER"),
                        note = item.optString("note"),
                        epochDay = item.optLong("epochDay", LocalDate.now().toEpochDay()),
                    )
                    // Do not silently rewrite malformed historical journal dates to today.
                    if (GardenCareEventRules.isValidEpochDay(event.epochDay)) {
                        val normalized = GardenCareEventRules.normalize(event)
                        if (normalized.plantName.isNotBlank()) add(normalized)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun append(context: Context, event: GardenCareEvent): List<GardenCareEvent> {
        if (!GardenCareEventRules.isValidEpochDay(event.epochDay)) return load(context)
        val normalized = GardenCareEventRules.normalize(event)
        if (normalized.plantName.isBlank()) return load(context)
        val updated = (load(context) + normalized).takeLast(MAX_EVENTS)
        val json = JSONArray()
        updated.forEach { item ->
            json.put(
                JSONObject()
                    .put("id", item.id)
                    .put("gardenId", item.gardenId)
                    .put("plantId", item.plantId)
                    .put("plantName", item.plantName)
                    .put("type", item.type)
                    .put("note", item.note)
                    .put("epochDay", item.epochDay),
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(EVENTS_KEY, json.toString()).apply()
        return updated
    }
}
