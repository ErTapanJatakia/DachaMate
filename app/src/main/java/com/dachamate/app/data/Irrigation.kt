package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class IrrigationSystem(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val zoneId: String = "",
    val zoneName: String = "",
    val waterSourceId: String = "",
    val waterSourceName: String = "",
    val method: String = "DRIP",
    val scheduleDays: String = "",
    val startTime: String = "08:00",
    val durationMinutes: Int = 20,
    val flowRateLitresPerMinute: Double = 0.0,
    val enabled: Boolean = true,
    val notes: String = "",
)

data class IrrigationRun(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val systemId: String,
    val recordedEpochDay: Long = LocalDate.now().toEpochDay(),
    val durationMinutes: Int,
    val estimatedLitres: Double,
    val notes: String = "",
)

object IrrigationRules {
    val methods = listOf("DRIP", "SPRINKLER", "SOAKER", "MANUAL", "OTHER")
    val weekdays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

    fun normalizeSystem(value: IrrigationSystem): IrrigationSystem {
        val days = value.scheduleDays.split(',', ';', ' ')
            .map { it.trim().uppercase() }
            .filter { it in weekdays }
            .distinct()
            .sortedBy { weekdays.indexOf(it) }
            .joinToString(",")
        return value.copy(
            id = value.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = value.gardenId.ifBlank { "garden-default" },
            name = value.name.trim().take(80),
            zoneId = value.zoneId.trim(),
            zoneName = value.zoneName.trim().take(80),
            waterSourceId = value.waterSourceId.trim(),
            waterSourceName = value.waterSourceName.trim().take(80),
            method = value.method.trim().uppercase().takeIf { it in methods } ?: "OTHER",
            scheduleDays = days,
            startTime = value.startTime.takeIf { it.matches(Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")) } ?: "08:00",
            durationMinutes = value.durationMinutes.coerceIn(1, 240),
            flowRateLitresPerMinute = value.flowRateLitresPerMinute
                .takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(10_000.0) ?: 0.0,
            notes = value.notes.trim().take(1000),
        )
    }

    fun normalizeRun(value: IrrigationRun): IrrigationRun? {
        if (value.estimatedLitres.isNaN() || value.estimatedLitres.isInfinite() || value.estimatedLitres < 0.0) return null
        if (value.durationMinutes !in 1..600) return null
        if (value.systemId.isBlank()) return null
        return value.copy(
            id = value.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = value.gardenId.ifBlank { "garden-default" },
            systemId = value.systemId.trim(),
            recordedEpochDay = value.recordedEpochDay.coerceAtLeast(0L),
            estimatedLitres = value.estimatedLitres.coerceAtMost(1_000_000.0),
            notes = value.notes.trim().take(500),
        )
    }

    fun estimateLitres(durationMinutes: Int, flowRateLitresPerMinute: Double): Double {
        if (!flowRateLitresPerMinute.isFinite() || flowRateLitresPerMinute < 0.0) return 0.0
        return durationMinutes.coerceIn(1, 600) * flowRateLitresPerMinute.coerceAtMost(10_000.0)
    }

    fun applyRunToWaterSource(source: WaterSupplyRecord, run: IrrigationRun): WaterSupplyRecord? {
        val validRun = normalizeRun(run) ?: return null
        val remaining = (source.currentLitres - validRun.estimatedLitres).coerceAtLeast(0.0)
        return WaterSupplyRules.updateLevel(source, remaining, validRun.recordedEpochDay)
    }

    fun totalWaterUsed(runs: List<IrrigationRun>): Double =
        runs.mapNotNull(::normalizeRun).sumOf { it.estimatedLitres }

    fun runsForSystem(runs: List<IrrigationRun>, systemId: String): List<IrrigationRun> =
        runs.filter { it.systemId == systemId }.sortedByDescending { it.recordedEpochDay }
}

object IrrigationStore {
    const val PREFERENCES_NAME = "dachamate_irrigation"
    private const val SYSTEMS_KEY = "systems"
    private const val RUNS_KEY = "runs"

    fun loadSystems(context: Context): List<IrrigationSystem> {
        val raw = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(SYSTEMS_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val system = IrrigationRules.normalizeSystem(
                        IrrigationSystem(
                            id = item.optString("id"), gardenId = item.optString("gardenId"),
                            name = item.optString("name"), zoneId = item.optString("zoneId"),
                            zoneName = item.optString("zoneName"), waterSourceId = item.optString("waterSourceId"),
                            waterSourceName = item.optString("waterSourceName"), method = item.optString("method"),
                            scheduleDays = item.optString("scheduleDays"), startTime = item.optString("startTime", "08:00"),
                            durationMinutes = item.optInt("durationMinutes", 20),
                            flowRateLitresPerMinute = item.optDouble("flowRateLitresPerMinute", 0.0),
                            enabled = item.optBoolean("enabled", true), notes = item.optString("notes"),
                        ),
                    )
                    if (system.name.isNotBlank()) add(system)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveSystems(context: Context, values: List<IrrigationSystem>): List<IrrigationSystem> {
        val normalized = values.map(IrrigationRules::normalizeSystem)
            .filter { it.name.isNotBlank() }.distinctBy { it.id }
        val json = JSONArray()
        normalized.forEach { value ->
            json.put(
                JSONObject().put("id", value.id).put("gardenId", value.gardenId)
                    .put("name", value.name).put("zoneId", value.zoneId).put("zoneName", value.zoneName)
                    .put("waterSourceId", value.waterSourceId).put("waterSourceName", value.waterSourceName)
                    .put("method", value.method).put("scheduleDays", value.scheduleDays).put("startTime", value.startTime)
                    .put("durationMinutes", value.durationMinutes)
                    .put("flowRateLitresPerMinute", value.flowRateLitresPerMinute)
                    .put("enabled", value.enabled).put("notes", value.notes),
            )
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putString(SYSTEMS_KEY, json.toString()).apply()
        return normalized
    }

    fun loadRuns(context: Context): List<IrrigationRun> {
        val raw = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(RUNS_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val run = IrrigationRules.normalizeRun(
                        IrrigationRun(
                            id = item.optString("id"), gardenId = item.optString("gardenId"),
                            systemId = item.optString("systemId"),
                            recordedEpochDay = item.optLong("recordedEpochDay", LocalDate.now().toEpochDay()),
                            durationMinutes = item.optInt("durationMinutes", 1),
                            estimatedLitres = item.optDouble("estimatedLitres", 0.0),
                            notes = item.optString("notes"),
                        ),
                    )
                    if (run != null) add(run)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveRuns(context: Context, values: List<IrrigationRun>): List<IrrigationRun> {
        val normalized = values.mapNotNull(IrrigationRules::normalizeRun).distinctBy { it.id }
        val json = JSONArray()
        normalized.forEach { value ->
            json.put(
                JSONObject().put("id", value.id).put("gardenId", value.gardenId)
                    .put("systemId", value.systemId).put("recordedEpochDay", value.recordedEpochDay)
                    .put("durationMinutes", value.durationMinutes).put("estimatedLitres", value.estimatedLitres)
                    .put("notes", value.notes),
            )
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putString(RUNS_KEY, json.toString()).apply()
        return normalized
    }
}
