package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class DachaPropertyRecord(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val type: String = "BUILDING",
    val location: String = "",
    val condition: String = "GOOD",
    val notes: String = "",
)

data class HouseholdAsset(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val category: String = "",
    val room: String = "",
    val condition: String = "GOOD",
    val notes: String = "",
    val manufacturer: String = "",
    val model: String = "",
    val serialNumber: String = "",
    val barcode: String = "",
    val photoFileName: String = "",
    val purchaseEpochDay: Long? = null,
    val purchaseCost: Double = 0.0,
    val assetCurrency: String = "INR",
    val expectedUsefulLifeYears: Int = 0,
    val warrantyExpiryEpochDay: Long? = null,
    val maintenanceIntervalDays: Int = 0,
)

data class UtilityReading(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val meterType: String,
    val reading: Double,
    val unit: String,
    val recordedEpochDay: Long = LocalDate.now().toEpochDay(),
    val notes: String = "",
)

data class DachaVisit(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val visitEpochDay: Long = LocalDate.now().toEpochDay(),
    val activities: String = "",
    val notes: String = "",
)

object DachaPropertyRules {
    /** Insert or update a property without changing its stable ID or crossing garden boundaries. */
    fun upsert(entries: List<DachaPropertyRecord>, value: DachaPropertyRecord): List<DachaPropertyRecord> {
        val normalized = DachaRecordRules.property(value)
        if (normalized.name.isBlank()) return entries
        val exists = entries.any { it.id == normalized.id && it.gardenId.trim() == normalized.gardenId }
        return if (exists) entries.map { current ->
            if (current.id == normalized.id && current.gardenId.trim() == normalized.gardenId) normalized else current
        } else entries + normalized
    }

    /** Remove only the matching property in the selected garden. */
    fun remove(entries: List<DachaPropertyRecord>, gardenId: String, propertyId: String): List<DachaPropertyRecord> {
        val scope = gardenId.trim()
        val id = propertyId.trim()
        if (scope.isBlank() || id.isBlank()) return entries
        return entries.filterNot { it.gardenId.trim() == scope && it.id == id }
    }
}

object HouseholdAssetRules {
    /** Replace an existing garden-scoped asset by stable ID, or append a new one. */
    fun upsert(entries: List<HouseholdAsset>, value: HouseholdAsset): List<HouseholdAsset> {
        val normalized = DachaRecordRules.asset(value)
        if (normalized.name.isBlank()) return entries
        val exists = entries.any { it.id == normalized.id && it.gardenId == normalized.gardenId }
        return if (exists) entries.map { current ->
            if (current.id == normalized.id && current.gardenId == normalized.gardenId) normalized else current
        } else entries + normalized
    }

    /** Remove only the matching asset in the selected garden. */
    fun remove(entries: List<HouseholdAsset>, gardenId: String, assetId: String): List<HouseholdAsset> {
        val scope = gardenId.trim()
        val id = assetId.trim()
        if (scope.isBlank() || id.isBlank()) return entries
        return entries.filterNot { it.gardenId == scope && it.id == id }
    }
}

object DachaRecordRules {
    val propertyTypes = listOf("BUILDING", "FENCE", "SHED", "GREENHOUSE", "PATH", "GATE", "WELL", "WATER_TANK", "OTHER")
    val conditions = listOf("EXCELLENT", "GOOD", "FAIR", "POOR", "CRITICAL")

    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun property(value: DachaPropertyRecord) = value.copy(
        id = value.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.trim().ifBlank { "garden-default" },
        name = value.name.trim().take(80),
        type = value.type.trim().uppercase().takeIf { it in propertyTypes } ?: "OTHER",
        location = value.location.trim().take(80),
        condition = value.condition.trim().uppercase().takeIf { it in conditions } ?: "GOOD",
        notes = value.notes.trim().take(1000),
    )

    fun asset(value: HouseholdAsset) = value.copy(
        id = value.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.trim().ifBlank { "garden-default" },
        name = value.name.trim().take(80),
        category = value.category.trim().take(40),
        room = value.room.trim().take(40),
        condition = value.condition.trim().uppercase().takeIf { it in conditions } ?: "GOOD",
        notes = value.notes.trim().take(1000),
        manufacturer = value.manufacturer.trim().take(60),
        model = value.model.trim().take(60),
        serialNumber = value.serialNumber.trim().take(80),
        barcode = value.barcode.trim().filterNot { it.isISOControl() }.take(100),
        photoFileName = PlantPhotoRules.normalizeFileName(value.photoFileName),
        purchaseEpochDay = value.purchaseEpochDay?.takeIf(::isValidEpochDay),
        purchaseCost = value.purchaseCost.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
        assetCurrency = value.assetCurrency.trim().uppercase().takeIf { it.matches(Regex("[A-Z]{3}")) } ?: "INR",
        expectedUsefulLifeYears = value.expectedUsefulLifeYears.takeIf { it in 1..100 } ?: 0,
        warrantyExpiryEpochDay = value.warrantyExpiryEpochDay?.takeIf(::isValidEpochDay),
        maintenanceIntervalDays = value.maintenanceIntervalDays.takeIf { it in 1..36500 } ?: 0,
    )

    fun utility(value: UtilityReading) = value.copy(
        id = value.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.ifBlank { "garden-default" },
        meterType = value.meterType.trim().uppercase().takeIf { it in listOf("ELECTRICITY", "WATER", "GAS", "OTHER") } ?: "OTHER",
        reading = value.reading.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
        unit = value.unit.trim().take(20).ifBlank { "units" },
        recordedEpochDay = value.recordedEpochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
        notes = value.notes.trim().take(500),
    )

    fun visit(value: DachaVisit) = value.copy(
        id = value.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.ifBlank { "garden-default" },
        visitEpochDay = value.visitEpochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
        activities = value.activities.trim().take(500),
        notes = value.notes.trim().take(1000),
    )
}

/** Condition roll-up for one garden's physical infrastructure register. Latest valid inspection wins. */
data class PropertyConditionSummary(
    val total: Int,
    val excellent: Int,
    val good: Int,
    val fair: Int,
    val poor: Int,
    val critical: Int,
) {
    val attentionRequired: Int get() = poor + critical
}

object PropertyConditionSummaryRules {
    fun summarize(
        properties: List<DachaPropertyRecord>,
        inspections: List<PropertyInspection>,
        gardenId: String,
    ): PropertyConditionSummary {
        val scope = gardenId.trim()
        if (scope.isBlank()) return PropertyConditionSummary(0, 0, 0, 0, 0, 0)
        val latestByProperty = inspections.asSequence()
            .map(PropertyInspectionRules::normalize)
            .filter { it.gardenId == scope && it.propertyId.isNotBlank() && PropertyInspectionRules.isValidEpochDay(it.inspectedEpochDay) }
            .groupBy { it.propertyId }
            .mapValues { (_, history) -> history.maxWithOrNull(compareBy<PropertyInspection> { it.inspectedEpochDay }.thenBy { it.id })!! }
        val conditions = properties.asSequence()
            .map(DachaRecordRules::property)
            .filter { it.gardenId == scope && it.name.isNotBlank() }
            .map { property ->
                (latestByProperty[property.id]?.condition ?: property.condition).trim().uppercase()
                    .takeIf { it in setOf("EXCELLENT", "GOOD", "FAIR", "POOR", "CRITICAL") } ?: "GOOD"
            }.toList()
        return PropertyConditionSummary(
            total = conditions.size,
            excellent = conditions.count { it == "EXCELLENT" },
            good = conditions.count { it == "GOOD" },
            fair = conditions.count { it == "FAIR" },
            poor = conditions.count { it == "POOR" },
            critical = conditions.count { it == "CRITICAL" },
        )
    }
}

object DachaPropertyStore {
    private const val PREFS = "dachamate_property"
    private const val KEY = "records"
    fun load(context: Context): List<DachaPropertyRecord> = read(context, PREFS, KEY) { item ->
        DachaRecordRules.property(DachaPropertyRecord(
            id = item.optString("id"), gardenId = item.optString("gardenId"), name = item.optString("name"),
            type = item.optString("type"), location = item.optString("location"),
            condition = item.optString("condition"), notes = item.optString("notes"),
        ))
    }
    fun save(context: Context, values: List<DachaPropertyRecord>) = write(context, PREFS, KEY, values.map(DachaRecordRules::property)) { value ->
        JSONObject().put("id", value.id).put("gardenId", value.gardenId).put("name", value.name)
            .put("type", value.type).put("location", value.location).put("condition", value.condition).put("notes", value.notes)
    }
}

object HouseholdAssetStore {
    private const val PREFS = "dachamate_household_assets"
    private const val KEY = "assets"
    fun load(context: Context): List<HouseholdAsset> = read(context, PREFS, KEY) { item ->
        DachaRecordRules.asset(HouseholdAsset(
            id = item.optString("id"), gardenId = item.optString("gardenId"), name = item.optString("name"),
            category = item.optString("category"), room = item.optString("room"),
            condition = item.optString("condition"), notes = item.optString("notes"),
            manufacturer = item.optString("manufacturer"), model = item.optString("model"),
            serialNumber = item.optString("serialNumber"), barcode = item.optString("barcode"),
            photoFileName = item.optString("photoFileName"),
            purchaseEpochDay = if (!item.isNull("purchaseEpochDay")) item.optLong("purchaseEpochDay").takeIf(DachaRecordRules::isValidEpochDay) else null,
            purchaseCost = item.optDouble("purchaseCost", 0.0), assetCurrency = item.optString("assetCurrency", "INR"),
            expectedUsefulLifeYears = item.optInt("expectedUsefulLifeYears", 0),
            warrantyExpiryEpochDay = if (!item.isNull("warrantyExpiryEpochDay")) item.optLong("warrantyExpiryEpochDay").takeIf(DachaRecordRules::isValidEpochDay) else null,
            maintenanceIntervalDays = item.optInt("maintenanceIntervalDays", 0),
        ))
    }
    fun save(context: Context, values: List<HouseholdAsset>) = write(context, PREFS, KEY, values.map(DachaRecordRules::asset)) { value ->
        JSONObject().put("id", value.id).put("gardenId", value.gardenId).put("name", value.name)
            .put("category", value.category).put("room", value.room).put("condition", value.condition).put("notes", value.notes)
            .put("manufacturer", value.manufacturer).put("model", value.model).put("serialNumber", value.serialNumber)
            .put("barcode", value.barcode).put("photoFileName", value.photoFileName)
            .put("purchaseEpochDay", value.purchaseEpochDay ?: JSONObject.NULL).put("purchaseCost", value.purchaseCost)
            .put("assetCurrency", value.assetCurrency).put("expectedUsefulLifeYears", value.expectedUsefulLifeYears)
            .put("warrantyExpiryEpochDay", value.warrantyExpiryEpochDay ?: JSONObject.NULL)
            .put("maintenanceIntervalDays", value.maintenanceIntervalDays)
    }
}

object UtilityReadingStore {
    private const val PREFS = "dachamate_utility_readings"
    private const val KEY = "readings"
    fun load(context: Context): List<UtilityReading> = read(context, PREFS, KEY) { item ->
        DachaRecordRules.utility(UtilityReading(
            id = item.optString("id"), gardenId = item.optString("gardenId"), meterType = item.optString("meterType"),
            reading = item.optDouble("reading", 0.0), unit = item.optString("unit"),
            recordedEpochDay = item.optLong("recordedEpochDay", LocalDate.now().toEpochDay()), notes = item.optString("notes"),
        ))
    }
    fun save(context: Context, values: List<UtilityReading>) = write(context, PREFS, KEY, values.map(DachaRecordRules::utility)) { value ->
        JSONObject().put("id", value.id).put("gardenId", value.gardenId).put("meterType", value.meterType)
            .put("reading", value.reading).put("unit", value.unit).put("recordedEpochDay", value.recordedEpochDay).put("notes", value.notes)
    }
}

object DachaVisitStore {
    private const val PREFS = "dachamate_visits"
    private const val KEY = "visits"
    fun load(context: Context): List<DachaVisit> = read(context, PREFS, KEY) { item ->
        DachaRecordRules.visit(DachaVisit(
            id = item.optString("id"), gardenId = item.optString("gardenId"),
            visitEpochDay = item.optLong("visitEpochDay", LocalDate.now().toEpochDay()),
            activities = item.optString("activities"), notes = item.optString("notes"),
        ))
    }
    fun save(context: Context, values: List<DachaVisit>) = write(context, PREFS, KEY, values.map(DachaRecordRules::visit)) { value ->
        JSONObject().put("id", value.id).put("gardenId", value.gardenId).put("visitEpochDay", value.visitEpochDay)
            .put("activities", value.activities).put("notes", value.notes)
    }
}

private fun <T> read(
    context: Context,
    prefsName: String,
    key: String,
    decode: (JSONObject) -> T,
): List<T> {
    val raw = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).getString(key, null) ?: return emptyList()
    return runCatching {
        val json = JSONArray(raw)
        buildList { for (index in 0 until json.length()) add(decode(json.getJSONObject(index))) }
    }.getOrDefault(emptyList())
}

private fun <T> write(
    context: Context,
    prefsName: String,
    key: String,
    values: List<T>,
    encode: (T) -> JSONObject,
) {
    val json = JSONArray()
    values.forEach { json.put(encode(it)) }
    context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().putString(key, json.toString()).apply()
}
