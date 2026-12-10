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
    val gardenId: String = "garden-default",
    val lifecycleStage: String = "SEEDLING",
    val plantedEpochDay: Long = LocalDate.now().toEpochDay(),
    val expectedHarvestEpochDay: Long? = null,
    val zoneId: String = "",
    val positionX: Int = 1,
    val positionY: Int = 1,
    val photoFileName: String = "",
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
                            gardenId = item.optString("gardenId", "garden-default").ifBlank { "garden-default" },
                            lifecycleStage = item.optString("lifecycleStage", "SEEDLING"),
                            plantedEpochDay = item.optLong("plantedEpochDay", LocalDate.now().toEpochDay()),
                            expectedHarvestEpochDay = if (item.has("expectedHarvestEpochDay") && !item.isNull("expectedHarvestEpochDay")) item.optLong("expectedHarvestEpochDay").coerceAtLeast(0L) else null,
                            zoneId = item.optString("zoneId"),
                            positionX = item.optInt("positionX", 1),
                            positionY = item.optInt("positionY", 1),
                            photoFileName = item.optString("photoFileName"),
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
                        gardenId = item.optString("gardenId", "garden-default").ifBlank { "garden-default" },
                        lifecycleStage = item.optString("lifecycleStage", "SEEDLING"),
                        plantedEpochDay = item.optLong("plantedEpochDay", LocalDate.now().toEpochDay()),
                        expectedHarvestEpochDay = if (item.has("expectedHarvestEpochDay") && !item.isNull("expectedHarvestEpochDay")) item.optLong("expectedHarvestEpochDay").coerceAtLeast(0L) else null,
                        zoneId = item.optString("zoneId"),
                        positionX = item.optInt("positionX", 1),
                        positionY = item.optInt("positionY", 1),
                        photoFileName = item.optString("photoFileName"),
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
        GardenOverviewWidgetProvider.refresh(context)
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
                    .put("timesWatered", normalized.timesWatered)
                    .put("gardenId", normalized.gardenId)
                    .put("lifecycleStage", normalized.lifecycleStage)
                    .put("plantedEpochDay", normalized.plantedEpochDay)
                    .put("expectedHarvestEpochDay", normalized.expectedHarvestEpochDay ?: org.json.JSONObject.NULL)
                    .put("zoneId", normalized.zoneId)
                    .put("positionX", normalized.positionX)
                    .put("positionY", normalized.positionY)
                    .put("photoFileName", normalized.photoFileName),
            )
        }
        preferences.edit().putString(PLANTS_KEY, json.toString()).apply()
    }
}

internal fun GardenPlant.normalized(): GardenPlant = copy(
    id = id.ifBlank { UUID.randomUUID().toString() },
    wateringIntervalDays = wateringIntervalDays.coerceIn(1, 60),
    timesWatered = timesWatered.coerceAtLeast(0),
    gardenId = gardenId.ifBlank { "garden-default" },
    lifecycleStage = GardenPlantLifecycle.normalize(lifecycleStage),
    plantedEpochDay = plantedEpochDay.coerceAtLeast(0L),
    expectedHarvestEpochDay = expectedHarvestEpochDay?.coerceAtLeast(plantedEpochDay.coerceAtLeast(0L)),
    zoneId = zoneId.trim(),
    positionX = positionX.coerceIn(1, 10),
    positionY = positionY.coerceIn(1, 10),
    photoFileName = PlantPhotoRules.normalizeFileName(photoFileName),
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

/** Lifecycle stages are deliberately stored as stable identifiers for future localization. */
object GardenPlantLifecycle {
    val stages = listOf("SEEDLING", "GROWING", "FLOWERING", "FRUITING", "HARVEST_READY", "DORMANT")

    fun normalize(value: String): String {
        val normalized = value.trim().uppercase().replace(' ', '_')
        return normalized.takeIf { it in stages } ?: "SEEDLING"
    }

    /** Stores a reversible, stable stage transition in the existing backed-up care journal. */
    fun transitionNote(previousStage: String, nextStage: String): String? {
        fun valid(value: String): String? = value.trim().uppercase().replace(' ', '_').takeIf { it in stages }
        val from = valid(previousStage) ?: return null
        val to = valid(nextStage) ?: return null
        if (from == to) return null
        return "$from->$to"
    }

    /** Reads transition-aware notes while leaving legacy single-stage notes untouched. */
    fun transitionFromNote(note: String): Pair<String, String>? {
        val parts = note.split("->", limit = 2)
        if (parts.size != 2) return null
        fun valid(value: String): String? = value.trim().uppercase().replace(' ', '_').takeIf { it in stages }
        val from = valid(parts[0]) ?: return null
        val to = valid(parts[1]) ?: return null
        return from to to
    }
}

/** A named dacha/garden profile. Existing V1 plants migrate to the default profile. */
data class GardenProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
)

object GardenProfileRules {
    fun normalizeName(value: String): String = value.trim().take(40)
}

object GardenProfileStore {
    private const val PREFS_NAME = "dachamate_gardens"
    private const val GARDENS_KEY = "garden_profiles"
    private const val SELECTED_KEY = "selected_garden_id"
    private fun defaultGarden(context: Context) = GardenProfile(
        id = "garden-default",
        name = if (context.resources.configuration.locales[0].language == "ru") "Мой сад" else "My garden",
    )

    fun load(context: Context): List<GardenProfile> {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = preferences.getString(GARDENS_KEY, null)
        val loaded = runCatching {
            val json = JSONArray(raw ?: "[]")
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val name = GardenProfileRules.normalizeName(item.optString("name"))
                    val id = item.optString("id").ifBlank { UUID.randomUUID().toString() }
                    if (name.isNotBlank()) add(GardenProfile(id = id, name = name))
                }
            }
        }.getOrDefault(emptyList())
        val localizedDefault = defaultGarden(context)
        val profiles = (listOf(localizedDefault) + loaded.filterNot { it.id == localizedDefault.id })
            .distinctBy { it.id }
        if (raw == null || profiles.size != loaded.size) save(context, profiles)
        return profiles
    }

    fun save(context: Context, gardens: List<GardenProfile>) {
        val json = JSONArray()
        gardens.forEach { garden ->
            val name = GardenProfileRules.normalizeName(garden.name)
            if (name.isNotBlank()) {
                json.put(JSONObject().put("id", garden.id).put("name", name))
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(GARDENS_KEY, json.toString()).apply()
    }

    fun getSelectedGardenId(context: Context, gardens: List<GardenProfile>): String {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(SELECTED_KEY, "garden-default")
        return gardens.firstOrNull { it.id == saved }?.id ?: gardens.first().id
    }

    fun setSelectedGardenId(context: Context, id: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(SELECTED_KEY, id).apply()
        GardenOverviewWidgetProvider.refresh(context)
    }
}
