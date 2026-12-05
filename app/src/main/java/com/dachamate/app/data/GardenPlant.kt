package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/** A locally stored garden plant and its next watering date. */
data class GardenPlant(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val variety: String = "",
    val bed: String = "",
    val wateringIntervalDays: Int = 7,
    val nextWateringEpochDay: Long = LocalDate.now().toEpochDay(),
    val timesWatered: Int = 0,
)

object GardenStore {
    private const val PREFS_NAME = "dachamate_garden"
    private const val PLANTS_KEY = "plants_json"
    private const val RECOVERY_KEY = "plants_json_recovery"

    fun load(context: Context): List<GardenPlant> {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = preferences.getString(PLANTS_KEY, null) ?: return emptyList()

        return runCatching {
            val json = JSONArray(raw)
            val decoded = buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    add(
                        GardenPlant(
                            id = item.optString("id").ifBlank { UUID.randomUUID().toString() },
                            name = item.optString("name"),
                            variety = item.optString("variety"),
                            bed = item.optString("bed"),
                            wateringIntervalDays = item.optInt("interval", 7).coerceIn(1, 60),
                            nextWateringEpochDay = item.optLong("nextWatering", LocalDate.now().toEpochDay()),
                            timesWatered = item.optInt("timesWatered", 0).coerceAtLeast(0),
                        ).normalized(),
                    )
                }
            }
            val validPlants = decoded.filter { it.name.isNotBlank() }
            if (validPlants.size != json.length()) {
                preserveRecoveryCopy(preferences, raw)
            }
            validPlants
        }.getOrElse {
            // Never silently discard the only copy of a garden when stored JSON is damaged.
            preserveRecoveryCopy(preferences, raw)
            emptyList()
        }
    }

    private fun preserveRecoveryCopy(
        preferences: android.content.SharedPreferences,
        raw: String,
    ) {
        if (!preferences.contains(RECOVERY_KEY)) {
            preferences.edit().putString(RECOVERY_KEY, raw).apply()
        }
    }
    fun hasRecoveryCopy(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).contains(RECOVERY_KEY)

    /**
     * Restores only a complete, non-empty recovery snapshot. The recovery copy is retained
     * after restoration and is cleared by the next normal garden save, preventing stale restores.
     */
    fun restoreRecoveryCopy(context: Context): List<GardenPlant>? {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = preferences.getString(RECOVERY_KEY, null) ?: return null
        val recovered = runCatching {
            val json = JSONArray(raw)
            require(json.length() > 0) { "Recovery snapshot is empty" }
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val plant = GardenPlant(
                        id = item.optString("id"),
                        name = item.optString("name"),
                        variety = item.optString("variety"),
                        bed = item.optString("bed"),
                        wateringIntervalDays = item.optInt("interval", 7),
                        nextWateringEpochDay = item.optLong("nextWatering", LocalDate.now().toEpochDay()),
                        timesWatered = item.optInt("timesWatered", 0),
                    ).normalized()
                    require(plant.name.isNotBlank()) { "Recovery snapshot contains an unnamed plant" }
                    add(plant)
                }
            }
        }.getOrNull() ?: return null

        // Persist the restored records without clearing the recovery snapshot. The next
        // ordinary save will retire that snapshot once the user has resumed editing.
        persistPlants(preferences, recovered)
        return recovered
    }

    fun save(context: Context, plants: List<GardenPlant>) {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        persistPlants(preferences, plants)
        preferences.edit().remove(RECOVERY_KEY).apply()
    }

    private fun persistPlants(
        preferences: android.content.SharedPreferences,
        plants: List<GardenPlant>,
    ) {
        val json = JSONArray()
        plants.forEach { plant ->
            val normalized = plant.normalized()
            json.put(
                JSONObject()
                    .put("id", normalized.id)
                    .put("name", normalized.name)
                    .put("variety", normalized.variety)
                    .put("bed", normalized.bed)
                    .put("interval", normalized.wateringIntervalDays)
                    .put("nextWatering", normalized.nextWateringEpochDay)
                    .put("timesWatered", normalized.timesWatered),
            )
        }
        preferences.edit().putString(PLANTS_KEY, json.toString()).apply()
    }
}

internal fun GardenPlant.normalized(): GardenPlant = copy(
    id = id.ifBlank { UUID.randomUUID().toString() },
    wateringIntervalDays = wateringIntervalDays.coerceIn(1, 60),
    timesWatered = timesWatered.coerceAtLeast(0),
)

object LanguageRules {
    fun normalize(languageTag: String): String =
        if (languageTag == "en-IN") "en-IN" else "ru-RU"
}

object LanguageStore {
    private const val PREFS_NAME = "dachamate_settings"
    private const val LANGUAGE_KEY = "language_tag"

    fun getLanguageTag(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(LANGUAGE_KEY, "ru-RU") ?: "ru-RU"

    fun setLanguageTag(context: Context, languageTag: String) {
        val supportedTag = LanguageRules.normalize(languageTag)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(LANGUAGE_KEY, supportedTag)
            .apply()
    }
}

object WateringSchedule {
    fun nextWateringEpochDay(todayEpochDay: Long, intervalDays: Int): Long =
        todayEpochDay + intervalDays.coerceIn(1, 60)

    fun daysUntilWatering(todayEpochDay: Long, nextWateringEpochDay: Long): Long =
        nextWateringEpochDay - todayEpochDay
}
