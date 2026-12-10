package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class GreenhouseRecord(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val zoneId: String = "",
    val zoneName: String = "",
    val coveringType: String = "POLYCARBONATE",
    val areaSquareMetres: Double = 0.0,
    val ventilation: String = "MANUAL",
    val heating: String = "NONE",
    val notes: String = "",
)

data class GreenhouseClimateReading(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val greenhouseId: String,
    val recordedEpochDay: Long = LocalDate.now().toEpochDay(),
    val temperatureCelsius: Double,
    val humidityPercent: Int,
    val notes: String = "",
)

object GreenhouseRules {
    val coveringTypes = listOf("GLASS", "POLYCARBONATE", "FILM", "MESH", "OTHER")
    val ventilationTypes = listOf("MANUAL", "AUTOMATIC", "NONE")
    val heatingTypes = listOf("NONE", "ELECTRIC", "GAS", "SOLAR", "WOOD", "OTHER")

    fun normalizeGreenhouse(value: GreenhouseRecord): GreenhouseRecord = value.copy(
        id = value.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.ifBlank { "garden-default" },
        name = value.name.trim().take(80),
        zoneId = value.zoneId.trim(),
        zoneName = value.zoneName.trim().take(80),
        coveringType = value.coveringType.trim().uppercase().takeIf { it in coveringTypes } ?: "OTHER",
        areaSquareMetres = value.areaSquareMetres.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(100_000.0) ?: 0.0,
        ventilation = value.ventilation.trim().uppercase().takeIf { it in ventilationTypes } ?: "NONE",
        heating = value.heating.trim().uppercase().takeIf { it in heatingTypes } ?: "OTHER",
        notes = value.notes.trim().take(1000),
    )

    fun normalizeReading(value: GreenhouseClimateReading): GreenhouseClimateReading? {
        if (!value.temperatureCelsius.isFinite() || value.temperatureCelsius !in -50.0..80.0) return null
        if (value.humidityPercent !in 0..100) return null
        if (!runCatching { LocalDate.ofEpochDay(value.recordedEpochDay) }.isSuccess) return null
        return value.copy(
            id = value.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = value.gardenId.trim().ifBlank { "garden-default" },
            greenhouseId = value.greenhouseId.trim(),
            recordedEpochDay = value.recordedEpochDay,
            notes = value.notes.trim().take(500),
        ).takeIf { it.greenhouseId.isNotBlank() }
    }

    fun highHumidity(reading: GreenhouseClimateReading, thresholdPercent: Int = 85): Boolean =
        reading.humidityPercent >= thresholdPercent.coerceIn(1, 100)

    fun frostRisk(reading: GreenhouseClimateReading): Boolean = reading.temperatureCelsius <= 0.0

    fun latestReadings(readings: List<GreenhouseClimateReading>, greenhouseId: String): List<GreenhouseClimateReading> =
        readings.filter { it.greenhouseId == greenhouseId }.sortedByDescending { it.recordedEpochDay }
}

object GreenhouseStore {
    const val PREFERENCES_NAME = "dachamate_greenhouses"
    private const val STRUCTURES_KEY = "structures"
    private const val READINGS_KEY = "climate_readings"

    fun loadGreenhouses(context: Context): List<GreenhouseRecord> {
        val raw = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(STRUCTURES_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val record = GreenhouseRules.normalizeGreenhouse(
                        GreenhouseRecord(
                            id = item.optString("id"), gardenId = item.optString("gardenId"),
                            name = item.optString("name"), zoneId = item.optString("zoneId"),
                            zoneName = item.optString("zoneName"), coveringType = item.optString("coveringType"),
                            areaSquareMetres = item.optDouble("areaSquareMetres", 0.0),
                            ventilation = item.optString("ventilation"), heating = item.optString("heating"),
                            notes = item.optString("notes"),
                        ),
                    )
                    if (record.name.isNotBlank()) add(record)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveGreenhouses(context: Context, values: List<GreenhouseRecord>): List<GreenhouseRecord> {
        val normalized = values.map(GreenhouseRules::normalizeGreenhouse)
            .filter { it.name.isNotBlank() }.distinctBy { it.id }
        val json = JSONArray()
        normalized.forEach { value ->
            json.put(
                JSONObject().put("id", value.id).put("gardenId", value.gardenId)
                    .put("name", value.name).put("zoneId", value.zoneId).put("zoneName", value.zoneName)
                    .put("coveringType", value.coveringType).put("areaSquareMetres", value.areaSquareMetres)
                    .put("ventilation", value.ventilation).put("heating", value.heating).put("notes", value.notes),
            )
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putString(STRUCTURES_KEY, json.toString()).apply()
        return normalized
    }

    fun loadReadings(context: Context): List<GreenhouseClimateReading> {
        val raw = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(READINGS_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val reading = GreenhouseRules.normalizeReading(
                        GreenhouseClimateReading(
                            id = item.optString("id"), gardenId = item.optString("gardenId"),
                            greenhouseId = item.optString("greenhouseId"),
                            recordedEpochDay = item.optLong("recordedEpochDay", LocalDate.now().toEpochDay()),
                            temperatureCelsius = item.optDouble("temperatureCelsius", Double.NaN),
                            humidityPercent = item.optInt("humidityPercent", -1), notes = item.optString("notes"),
                        ),
                    )
                    if (reading != null) add(reading)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveReadings(context: Context, values: List<GreenhouseClimateReading>): List<GreenhouseClimateReading> {
        val normalized = values.mapNotNull(GreenhouseRules::normalizeReading).distinctBy { it.id }
        val json = JSONArray()
        normalized.forEach { value ->
            json.put(
                JSONObject().put("id", value.id).put("gardenId", value.gardenId)
                    .put("greenhouseId", value.greenhouseId).put("recordedEpochDay", value.recordedEpochDay)
                    .put("temperatureCelsius", value.temperatureCelsius)
                    .put("humidityPercent", value.humidityPercent).put("notes", value.notes),
            )
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putString(READINGS_KEY, json.toString()).apply()
        return normalized
    }
}
