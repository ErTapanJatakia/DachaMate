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

    fun load(context: Context): List<GardenPlant> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(PLANTS_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    add(
                        GardenPlant(
                            id = item.optString("id", UUID.randomUUID().toString()),
                            name = item.optString("name"),
                            variety = item.optString("variety"),
                            bed = item.optString("bed"),
                            wateringIntervalDays = item.optInt("interval", 7).coerceIn(1, 60),
                            nextWateringEpochDay = item.optLong("nextWatering", LocalDate.now().toEpochDay()),
                            timesWatered = item.optInt("timesWatered", 0).coerceAtLeast(0),
                        ),
                    )
                }
            }.filter { it.name.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, plants: List<GardenPlant>) {
        val json = JSONArray()
        plants.forEach { plant ->
            json.put(
                JSONObject()
                    .put("id", plant.id)
                    .put("name", plant.name)
                    .put("variety", plant.variety)
                    .put("bed", plant.bed)
                    .put("interval", plant.wateringIntervalDays)
                    .put("nextWatering", plant.nextWateringEpochDay)
                    .put("timesWatered", plant.timesWatered),
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(PLANTS_KEY, json.toString())
            .apply()
    }
}

object LanguageStore {
    private const val PREFS_NAME = "dachamate_settings"
    private const val LANGUAGE_KEY = "language_tag"

    fun getLanguageTag(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(LANGUAGE_KEY, "ru-RU") ?: "ru-RU"

    fun setLanguageTag(context: Context, languageTag: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(LANGUAGE_KEY, languageTag)
            .apply()
    }
}

object WateringSchedule {
    fun nextWateringEpochDay(todayEpochDay: Long, intervalDays: Int): Long =
        todayEpochDay + intervalDays.coerceIn(1, 60)

    fun daysUntilWatering(todayEpochDay: Long, nextWateringEpochDay: Long): Long =
        nextWateringEpochDay - todayEpochDay
}
