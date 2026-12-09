package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class GardenZone(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val type: String = "BED",
    val createdEpochDay: Long = LocalDate.now().toEpochDay(),
)

object GardenZoneRules {
    val types = listOf("BED", "GREENHOUSE", "ORCHARD", "FLOWER", "OTHER")

    fun normalize(zone: GardenZone): GardenZone {
        val type = zone.type.trim().uppercase().takeIf { it in types } ?: "OTHER"
        return zone.copy(
            id = zone.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = zone.gardenId.ifBlank { "garden-default" },
            name = zone.name.trim().take(40),
            type = type,
            createdEpochDay = zone.createdEpochDay.coerceAtLeast(0L),
        )
    }
}

object GardenZoneStore {
    private const val PREFS_NAME = "dachamate_zones"
    private const val ZONES_KEY = "garden_zones"

    fun load(context: Context): List<GardenZone> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(ZONES_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val zone = GardenZone(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId", "garden-default"),
                        name = item.optString("name"),
                        type = item.optString("type", "BED"),
                        createdEpochDay = item.optLong("createdEpochDay", LocalDate.now().toEpochDay()),
                    ).let(GardenZoneRules::normalize)
                    if (zone.name.isNotBlank()) add(zone)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, zones: List<GardenZone>) {
        val json = JSONArray()
        zones.forEach { raw ->
            val zone = GardenZoneRules.normalize(raw)
            if (zone.name.isNotBlank()) {
                json.put(
                    JSONObject()
                        .put("id", zone.id)
                        .put("gardenId", zone.gardenId)
                        .put("name", zone.name)
                        .put("type", zone.type)
                        .put("createdEpochDay", zone.createdEpochDay),
                )
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(ZONES_KEY, json.toString()).apply()
    }
}
