package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class HarvestRecord(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val plantId: String = "",
    val plantName: String,
    val quantity: Double,
    val unit: String,
    val remainingQuantity: Double = quantity,
    val storageMethod: String = "",
    val notes: String = "",
    val harvestedEpochDay: Long = LocalDate.now().toEpochDay(),
    val zoneName: String = "",
    val bedName: String = "",
)

object HarvestRecordRules {
    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun normalize(record: HarvestRecord): HarvestRecord {
        val quantity = record.quantity.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000.0) ?: 0.0
        return record.copy(
            id = record.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = record.gardenId.trim().ifBlank { "garden-default" },
            plantName = record.plantName.trim().take(80),
            quantity = quantity,
            unit = record.unit.trim().take(20).ifBlank { "pcs" },
            remainingQuantity = record.remainingQuantity.takeIf { it.isFinite() }?.coerceIn(0.0, quantity) ?: quantity,
            storageMethod = record.storageMethod.trim().take(80),
            notes = record.notes.trim().take(1000),
            harvestedEpochDay = record.harvestedEpochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
            zoneName = record.zoneName.trim().take(80),
            bedName = record.bedName.trim().take(80),
        )
    }

    fun totalsByUnit(records: List<HarvestRecord>): Map<String, Double> =
        records.map(HarvestRecordRules::normalize)
            .filter { it.quantity > 0.0 }
            .groupBy { it.unit }
            .mapValues { (_, items) -> items.sumOf { it.quantity } }
}

object HarvestRecordStore {
    private const val PREFS_NAME = "dachamate_harvest"
    private const val HARVEST_KEY = "harvest_records"

    fun load(context: Context): List<HarvestRecord> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(HARVEST_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val rawRecord = HarvestRecord(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId", "garden-default"),
                        plantId = item.optString("plantId"),
                        plantName = item.optString("plantName"),
                        quantity = item.optDouble("quantity", 0.0),
                        unit = item.optString("unit", "pcs"),
                        remainingQuantity = item.optDouble("remainingQuantity", item.optDouble("quantity", 0.0)),
                        storageMethod = item.optString("storageMethod"),
                        notes = item.optString("notes"),
                        harvestedEpochDay = item.optLong("harvestedEpochDay", LocalDate.now().toEpochDay()),
                        zoneName = item.optString("zoneName"),
                        bedName = item.optString("bedName"),
                    )
                    if (HarvestRecordRules.isValidEpochDay(rawRecord.harvestedEpochDay)) {
                        val record = HarvestRecordRules.normalize(rawRecord)
                        if (record.plantName.isNotBlank() && record.quantity > 0.0) add(record)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, records: List<HarvestRecord>) {
        val json = JSONArray()
        records.forEach { raw ->
            val record = HarvestRecordRules.normalize(raw)
            if (record.plantName.isNotBlank() && record.quantity > 0.0) {
                json.put(
                    JSONObject()
                        .put("id", record.id)
                        .put("gardenId", record.gardenId)
                        .put("plantId", record.plantId)
                        .put("plantName", record.plantName)
                        .put("quantity", record.quantity)
                        .put("unit", record.unit)
                        .put("remainingQuantity", record.remainingQuantity)
                        .put("storageMethod", record.storageMethod)
                        .put("notes", record.notes)
                        .put("harvestedEpochDay", record.harvestedEpochDay)
                        .put("zoneName", record.zoneName)
                        .put("bedName", record.bedName),
                )
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(HARVEST_KEY, json.toString()).apply()
    }
}

data class HarvestSale(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val harvestRecordId: String,
    val cropName: String,
    val quantity: Double,
    val unit: String,
    val amount: Double,
    val currency: String = "INR",
    val soldEpochDay: Long = LocalDate.now().toEpochDay(),
    val notes: String = "",
)
object HarvestSaleRules {
    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun normalize(sale: HarvestSale): HarvestSale = sale.copy(
        id = sale.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = sale.gardenId.trim().ifBlank { "garden-default" },
        harvestRecordId = sale.harvestRecordId.trim().take(80),
        cropName = sale.cropName.trim().take(80),
        quantity = sale.quantity.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000.0) ?: 0.0,
        unit = sale.unit.trim().take(20).ifBlank { "pcs" },
        amount = sale.amount.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
        currency = sale.currency.trim().uppercase().take(3).ifBlank { "INR" },
        soldEpochDay = sale.soldEpochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
        notes = sale.notes.trim().take(500),
    )
}
object HarvestSaleStore {
    private const val PREFS_NAME = "dachamate_harvest"
    private const val SALES_KEY = "harvest_sales"
    fun load(context: Context): List<HarvestSale> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(SALES_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val rawSale = HarvestSale(
                        id = item.optString("id"), gardenId = item.optString("gardenId"),
                        harvestRecordId = item.optString("harvestRecordId"), cropName = item.optString("cropName"),
                        quantity = item.optDouble("quantity", 0.0), unit = item.optString("unit", "pcs"),
                        amount = item.optDouble("amount", 0.0), currency = item.optString("currency", "INR"),
                        soldEpochDay = item.optLong("soldEpochDay", LocalDate.now().toEpochDay()),
                        notes = item.optString("notes"),
                    )
                    if (HarvestSaleRules.isValidEpochDay(rawSale.soldEpochDay)) {
                        val sale = HarvestSaleRules.normalize(rawSale)
                        if (sale.cropName.isNotBlank() && sale.harvestRecordId.isNotBlank() && sale.quantity > 0.0 && sale.amount > 0.0) add(sale)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
    fun save(context: Context, sales: List<HarvestSale>) {
        val json = JSONArray()
        sales.forEach { raw ->
            val sale = HarvestSaleRules.normalize(raw)
            if (sale.cropName.isNotBlank() && sale.harvestRecordId.isNotBlank() && sale.quantity > 0.0 && sale.amount > 0.0) {
                json.put(JSONObject().put("id", sale.id).put("gardenId", sale.gardenId)
                    .put("harvestRecordId", sale.harvestRecordId).put("cropName", sale.cropName)
                    .put("quantity", sale.quantity).put("unit", sale.unit).put("amount", sale.amount)
                    .put("currency", sale.currency).put("soldEpochDay", sale.soldEpochDay).put("notes", sale.notes))
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(SALES_KEY, json.toString()).apply()
    }
}
