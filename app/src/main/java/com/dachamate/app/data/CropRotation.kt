package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CropRotationRecord(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val zoneId: String,
    val zoneName: String,
    val cropName: String,
    val cropFamily: String,
    val year: Int,
)

object CropRotationRules {
    private val families = mapOf(
        "tomato" to "SOLANACEAE",
        "potato" to "SOLANACEAE",
        "pepper" to "SOLANACEAE",
        "eggplant" to "SOLANACEAE",
        "cabbage" to "BRASSICACEAE",
        "radish" to "BRASSICACEAE",
        "carrot" to "APIACEAE",
        "dill" to "APIACEAE",
        "onion" to "AMARYLLIDACEAE",
        "cucumber" to "CUCURBITACEAE",
        "lettuce" to "ASTERACEAE",
        "beetroot" to "AMARANTHACEAE",
        "beet" to "AMARANTHACEAE",
        "strawberry" to "ROSACEAE",
        "basil" to "LAMIACEAE",
        "beans" to "FABACEAE",
        "peas" to "FABACEAE",
        "pea" to "FABACEAE",
        "zucchini" to "CUCURBITACEAE",
        "courgette" to "CUCURBITACEAE",
        "pumpkin" to "CUCURBITACEAE",
        "garlic" to "AMARYLLIDACEAE",
        "leek" to "AMARYLLIDACEAE",
        "spinach" to "AMARANTHACEAE",
        "parsnip" to "APIACEAE",
        "celery" to "APIACEAE",
        "parsley" to "APIACEAE",
        "turnip" to "BRASSICACEAE",
        "broccoli" to "BRASSICACEAE",
        "cauliflower" to "BRASSICACEAE",
        "raspberry" to "ROSACEAE",
        "blackcurrant" to "GROSSULARIACEAE",
        "black currant" to "GROSSULARIACEAE",
        "corn" to "POACEAE",
        "sweet corn" to "POACEAE",
    )

    fun familyForCrop(name: String): String? {
        val raw = name.trim().lowercase()
        val canonical = PlantingCalendarPlanner.normalizeCropId(name)
        return families[canonical] ?: families[raw]
    }

    fun normalize(record: CropRotationRecord): CropRotationRecord = record.copy(
        id = record.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = record.gardenId.ifBlank { "garden-default" },
        zoneId = record.zoneId.trim(),
        zoneName = record.zoneName.trim().take(40),
        cropName = record.cropName.trim().take(80),
        cropFamily = record.cropFamily.trim().uppercase().take(40)
            .ifBlank { familyForCrop(record.cropName).orEmpty() },
        year = record.year.coerceIn(1900, 2200),
    )

    /** Returns matching prior crops in the same garden zone, newest year first. */
    fun recentFamilyHistory(
        record: CropRotationRecord,
        all: List<CropRotationRecord>,
        lookbackYears: Int = 3,
    ): List<CropRotationRecord> {
        val current = normalize(record)
        if (current.zoneId.isBlank() || current.cropFamily.isBlank()) return emptyList()
        val years = lookbackYears.coerceIn(1, 10)
        return all.asSequence()
            .map(::normalize)
            .filter { previous ->
                previous.id != current.id &&
                    previous.gardenId == current.gardenId &&
                    previous.zoneId == current.zoneId &&
                    previous.cropFamily == current.cropFamily &&
                    previous.year in (current.year - years) until current.year
            }
            .distinctBy { it.id }
            .sortedWith(compareByDescending<CropRotationRecord> { it.year }.thenBy { it.cropName.lowercase() })
            .toList()
    }

    fun hasRecentSameFamily(record: CropRotationRecord, all: List<CropRotationRecord>, lookbackYears: Int = 3): Boolean =
        recentFamilyHistory(record, all, lookbackYears).isNotEmpty()
}

object CropRotationStore {
    private const val PREFS = "dachamate_crop_rotation"
    private const val KEY = "rotation_records"

    fun load(context: Context): List<CropRotationRecord> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val record = CropRotationRules.normalize(
                        CropRotationRecord(
                            id = item.optString("id"),
                            gardenId = item.optString("gardenId"),
                            zoneId = item.optString("zoneId"),
                            zoneName = item.optString("zoneName"),
                            cropName = item.optString("cropName"),
                            cropFamily = item.optString("cropFamily"),
                            year = item.optInt("year"),
                        ),
                    )
                    if (record.cropName.isNotBlank() && record.zoneName.isNotBlank()) add(record)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, records: List<CropRotationRecord>) {
        val json = JSONArray()
        records.forEach { raw ->
            val record = CropRotationRules.normalize(raw)
            if (record.cropName.isNotBlank() && record.zoneName.isNotBlank()) json.put(
                JSONObject().put("id", record.id).put("gardenId", record.gardenId)
                    .put("zoneId", record.zoneId).put("zoneName", record.zoneName)
                    .put("cropName", record.cropName).put("cropFamily", record.cropFamily)
                    .put("year", record.year),
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json.toString()).apply()
    }
}
