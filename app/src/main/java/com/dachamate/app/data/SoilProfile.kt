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
    fun upsert(entries: List<SoilProfile>, value: SoilProfile): List<SoilProfile> {
        val normalized = normalize(value)
        val exists = entries.any { it.id == normalized.id && it.gardenId.trim() == normalized.gardenId }
        return if (exists) entries.map { current ->
            if (current.id == normalized.id && current.gardenId.trim() == normalized.gardenId) normalized else current
        } else entries + normalized
    }

    fun remove(entries: List<SoilProfile>, gardenId: String, profileId: String): List<SoilProfile> {
        val scope = gardenId.trim()
        val id = profileId.trim()
        if (scope.isBlank() || id.isBlank()) return entries
        return entries.filterNot { it.gardenId.trim() == scope && it.id == id }
    }

    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun hasMeaningfulData(profile: SoilProfile): Boolean =
        profile.zoneId.isNotBlank() ||
            profile.zoneName.isNotBlank() ||
            profile.ph != null ||
            profile.texture.isNotBlank() ||
            profile.organicMatter.isNotBlank() ||
            profile.notes.isNotBlank()

    fun normalize(profile: SoilProfile): SoilProfile = profile.copy(
        id = profile.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = profile.gardenId.trim().ifBlank { "garden-default" },
        zoneId = profile.zoneId.trim().take(80),
        zoneName = profile.zoneName.trim().take(40),
        ph = profile.ph?.takeIf { it.isFinite() && it in 0.0..14.0 },
        texture = profile.texture.trim().take(80),
        organicMatter = profile.organicMatter.trim().take(120),
        notes = profile.notes.trim().take(1000),
        testedEpochDay = profile.testedEpochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
    )
}


data class SoilPhAssessment(
    val band: String,
    val titleEn: String,
    val titleRu: String,
    val guidanceEn: String,
    val guidanceRu: String,
    val cautionEn: String,
    val cautionRu: String,
)

/** Broad pH interpretation only; it does not prescribe amendment rates or replace a lab test. */
object SoilAssessmentRules {
    fun assessPh(ph: Double?): SoilPhAssessment? {
        val value = ph?.takeIf { it.isFinite() && it in 0.0..14.0 } ?: return null
        return when {
            value < 5.5 -> SoilPhAssessment(
                "strongly-acidic",
                "Strongly acidic",
                "Сильно кислая",
                "Check which crops suit acidic soil and review a recent soil test before considering amendments.",
                "Проверьте, какие культуры подходят для кислой почвы, и изучите свежий анализ перед внесением добавок.",
                "Do not apply lime by guesswork; rates depend on soil type and a laboratory recommendation.",
                "Не вносите известь наугад: нормы зависят от типа почвы и лабораторных рекомендаций.",
            )
            value < 6.0 -> SoilPhAssessment(
                "acidic",
                "Acidic",
                "Кислая",
                "Compare the reading with the preferred range of the crops planned for this bed.",
                "Сравните показатель с предпочтительным диапазоном культур, запланированных для этой грядки.",
                "A single reading is not enough to calculate a safe lime application rate.",
                "Одного измерения недостаточно, чтобы рассчитать безопасную норму известкования.",
            )
            value <= 7.5 -> SoilPhAssessment(
                "near-neutral",
                "Near neutral",
                "Близкая к нейтральной",
                "This range suits many common garden crops; continue monitoring crop response and soil structure.",
                "Этот диапазон подходит многим распространённым огородным культурам; наблюдайте за растениями и структурой почвы.",
                "Crop preferences differ; blueberries and some other plants need more acidic conditions.",
                "Предпочтения культур различаются: голубике и некоторым другим растениям нужна более кислая среда.",
            )
            value <= 8.5 -> SoilPhAssessment(
                "alkaline",
                "Alkaline",
                "Щелочная",
                "Check crop tolerance and watch for signs of nutrient availability issues, especially iron chlorosis.",
                "Учитывайте переносимость культур и следите за признаками дефицита доступных элементов, особенно железного хлороза.",
                "Avoid acidifying products without confirming the result with a reliable test and local advice.",
                "Не применяйте подкислители без подтверждения результата надёжным анализом и местной консультацией.",
            )
            else -> SoilPhAssessment(
                "strongly-alkaline",
                "Strongly alkaline",
                "Сильно щелочная",
                "Arrange a laboratory soil test, including salinity where relevant, before changing soil chemistry.",
                "Перед изменением химических свойств почвы проведите лабораторный анализ, при необходимости включая засолённость.",
                "Do not try to correct strongly alkaline soil with improvised doses of acidifying materials.",
                "Не пытайтесь исправлять сильно щелочную почву самодельными дозами подкисляющих материалов.",
            )
        }
    }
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
                    val rawProfile = SoilProfile(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId", "garden-default"),
                        zoneId = item.optString("zoneId"),
                        zoneName = item.optString("zoneName"),
                        ph = rawPh.takeIf { it.isFinite() },
                        texture = item.optString("texture"),
                        organicMatter = item.optString("organicMatter"),
                        notes = item.optString("notes"),
                        testedEpochDay = item.optLong("testedEpochDay", LocalDate.now().toEpochDay()),
                    )
                    // Persisted invalid dates are discarded, not silently rewritten as today's test.
                    if (SoilProfileRules.isValidEpochDay(rawProfile.testedEpochDay)) {
                        val profile = SoilProfileRules.normalize(rawProfile)
                        if (SoilProfileRules.hasMeaningfulData(profile)) add(profile)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, profiles: List<SoilProfile>) {
        val json = JSONArray()
        profiles.forEach { raw ->
            val profile = SoilProfileRules.normalize(raw)
            if (SoilProfileRules.hasMeaningfulData(profile)) {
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


/** Compares successive recorded pH readings for the same garden zone; it does not infer a cause. */
data class SoilPhTrend(
    val previousEpochDay: Long,
    val currentEpochDay: Long,
    val previousPh: Double,
    val currentPh: Double,
) {
    val delta: Double get() = currentPh - previousPh
    val direction: String get() = when {
        delta > 0.05 -> "INCREASED"
        delta < -0.05 -> "DECREASED"
        else -> "STABLE"
    }
}

object SoilProfileTrendRules {
    fun compare(profiles: List<SoilProfile>, current: SoilProfile): SoilPhTrend? {
        val latest = SoilProfileRules.normalize(current)
        if (!SoilProfileRules.isValidEpochDay(latest.testedEpochDay)) return null
        val zoneKey = latest.zoneId.ifBlank { latest.zoneName }.trim().lowercase()
        if (zoneKey.isBlank() || latest.ph == null) return null
        val previous = profiles.asSequence()
            .map(SoilProfileRules::normalize)
            .filter {
                it.id != latest.id && it.gardenId == latest.gardenId &&
                    it.zoneId.ifBlank { it.zoneName }.trim().lowercase() == zoneKey &&
                    it.ph != null && it.testedEpochDay < latest.testedEpochDay &&
                    SoilProfileRules.isValidEpochDay(it.testedEpochDay)
            }
            .maxWithOrNull(compareBy<SoilProfile> { it.testedEpochDay }.thenBy { it.id }) ?: return null
        return SoilPhTrend(previous.testedEpochDay, latest.testedEpochDay, previous.ph!!, latest.ph!!)
    }
}
