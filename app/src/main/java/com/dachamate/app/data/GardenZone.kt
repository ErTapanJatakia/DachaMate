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


/** A visual, garden-scoped infrastructure marker rendered over a zone's 10×10 planner grid. */
data class GardenInfrastructureOverlay(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val zoneId: String,
    val type: String = "PATH",
    val label: String,
    val positionX: Int,
    val positionY: Int,
)

object GardenInfrastructureOverlayRules {
    val types = listOf("PATH", "BED", "FENCE", "SHED", "WATER", "GREENHOUSE", "OTHER")

    fun normalize(value: GardenInfrastructureOverlay): GardenInfrastructureOverlay = value.copy(
        id = value.id.trim().ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.trim().ifBlank { "garden-default" },
        zoneId = value.zoneId.trim().take(80),
        type = value.type.trim().uppercase().takeIf { it in types } ?: "OTHER",
        label = value.label.trim().take(32),
        positionX = value.positionX.coerceIn(1, 10),
        positionY = value.positionY.coerceIn(1, 10),
    )

    fun upsert(
        existing: List<GardenInfrastructureOverlay>,
        value: GardenInfrastructureOverlay,
    ): List<GardenInfrastructureOverlay> {
        val normalized = normalize(value)
        if (normalized.zoneId.isBlank() || normalized.label.isBlank()) return existing
        val retained = existing.filterNot { it.id == normalized.id && it.gardenId == normalized.gardenId }
        return retained + normalized
    }

    fun remove(
        existing: List<GardenInfrastructureOverlay>,
        gardenId: String,
        overlayId: String,
    ): List<GardenInfrastructureOverlay> =
        existing.filterNot { it.gardenId == gardenId && it.id == overlayId }

    fun forZone(
        entries: List<GardenInfrastructureOverlay>,
        gardenId: String,
        zoneId: String,
    ): List<GardenInfrastructureOverlay> =
        entries.map(::normalize)
            .filter { it.gardenId == gardenId && it.zoneId == zoneId && it.label.isNotBlank() }
            .sortedWith(compareBy<GardenInfrastructureOverlay> { it.positionY }.thenBy { it.positionX }.thenBy { it.label })
}

/**
 * Overlay records share the existing zone preference file so current backup/restore allowlisting
 * remains backward-compatible; no additional preference store or schema migration is required.
 */
object GardenInfrastructureOverlayStore {
    private const val PREFS_NAME = "dachamate_zones"
    private const val OVERLAYS_KEY = "garden_infrastructure_overlays"

    fun load(context: Context): List<GardenInfrastructureOverlay> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(OVERLAYS_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val overlay = GardenInfrastructureOverlayRules.normalize(
                        GardenInfrastructureOverlay(
                            id = item.optString("id"),
                            gardenId = item.optString("gardenId"),
                            zoneId = item.optString("zoneId"),
                            type = item.optString("type"),
                            label = item.optString("label"),
                            positionX = item.optInt("positionX", 1),
                            positionY = item.optInt("positionY", 1),
                        ),
                    )
                    if (overlay.zoneId.isNotBlank() && overlay.label.isNotBlank()) add(overlay)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, entries: List<GardenInfrastructureOverlay>) {
        val json = JSONArray()
        entries.map(GardenInfrastructureOverlayRules::normalize)
            .filter { it.zoneId.isNotBlank() && it.label.isNotBlank() }
            .forEach { overlay ->
                json.put(
                    JSONObject()
                        .put("id", overlay.id)
                        .put("gardenId", overlay.gardenId)
                        .put("zoneId", overlay.zoneId)
                        .put("type", overlay.type)
                        .put("label", overlay.label)
                        .put("positionX", overlay.positionX)
                        .put("positionY", overlay.positionY),
                )
            }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(OVERLAYS_KEY, json.toString()).apply()
    }
}
