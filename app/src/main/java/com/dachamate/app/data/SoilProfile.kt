package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class SoilProfile(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val zoneId: String = "",
    val zoneName: String = "",
    val ph: Double? = null,
    val texture: String = "",
    val organicMatter: String = "",
    val notes: String = "",
    val testedEpochDay: Long = LocalDate.now().toEpochDay(),
)

object SoilProfileRules {
    fun normalize(profile: SoilProfile): SoilProfile = profile.copy(
        id = profile.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = profile.gardenId.ifBlank { "garden-default" },
        zoneId = profile.zoneId.trim(),
        zoneName = profile.zoneName.trim().take(40),
        ph = profile.ph?.takeIf { it.isFinite() && it in 0.0..14.0 },
        texture = profile.texture.trim().take(80),
        organicMatter = profile.organicMatter.trim().take(120),
        notes = profile.notes.trim().take(1000),
        testedEpochDay = profile.testedEpochDay.takeIf { runCatching { LocalDate.ofEpochDay(it) }.isSuccess } ?: LocalDate.now().toEpochDay(),
    )
}

object SoilProfileStore {
    private const val PREFS_NAME = "dachamate_soil_profiles"
    private const val SOIL_KEY = "soil_profiles"

    fun load(context: Context): List<SoilProfile> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(SOIL_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val rawPh = item.optDouble("ph", Double.NaN)
                    val profile = SoilProfile(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId", "garden-default"),
                        zoneId = item.optString("zoneId"),
                        zoneName = item.optString("zoneName"),
                        ph = rawPh.takeIf { it.isFinite() },
                        texture = item.optString("texture"),
                        organicMatter = item.optString("organicMatter"),
                        notes = item.optString("notes"),
                        testedEpochDay = item.optLong("testedEpochDay", LocalDate.now().toEpochDay()),
                    ).let(SoilProfileRules::normalize)
                    if (profile.zoneName.isNotBlank() || profile.texture.isNotBlank() || profile.notes.isNotBlank()) add(profile)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, profiles: List<SoilProfile>) {
        val json = JSONArray()
        profiles.forEach { raw ->
            val profile = SoilProfileRules.normalize(raw)
            if (profile.zoneName.isNotBlank() || profile.texture.isNotBlank() || profile.notes.isNotBlank()) {
                json.put(
                    JSONObject()
                        .put("id", profile.id)
                        .put("gardenId", profile.gardenId)
                        .put("zoneId", profile.zoneId)
                        .put("zoneName", profile.zoneName)
                        .put("ph", profile.ph ?: JSONObject.NULL)
                        .put("texture", profile.texture)
                        .put("organicMatter", profile.organicMatter)
                        .put("notes", profile.notes)
                        .put("testedEpochDay", profile.testedEpochDay),
                )
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(SOIL_KEY, json.toString()).apply()
    }
}
