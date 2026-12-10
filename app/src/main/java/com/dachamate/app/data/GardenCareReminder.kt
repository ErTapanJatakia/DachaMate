package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class GardenCareReminder(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val title: String,
    val plantName: String = "",
    val type: String = "CUSTOM",
    val dueEpochDay: Long,
    val repeatIntervalDays: Int = 0,
    val note: String = "",
    val enabled: Boolean = true,
)

object GardenCareReminderRules {
    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    val types = listOf("FERTILIZE", "PRUNE", "PEST_CHECK", "HARVEST_CHECK", "CUSTOM")

    fun normalize(reminder: GardenCareReminder): GardenCareReminder {
        val type = reminder.type.trim().uppercase().takeIf { it in types } ?: "CUSTOM"
        return reminder.copy(
            id = reminder.id.ifBlank { UUID.randomUUID().toString() },
            gardenId = reminder.gardenId.trim().ifBlank { "garden-default" },
            title = reminder.title.trim().take(80),
            plantName = reminder.plantName.trim().take(80),
            type = type,
            dueEpochDay = reminder.dueEpochDay.takeIf(::isValidEpochDay) ?: LocalDate.now().toEpochDay(),
            repeatIntervalDays = reminder.repeatIntervalDays.coerceIn(0, 365),
            note = reminder.note.trim().take(500),
        )
    }

    fun nextDueEpochDay(reminder: GardenCareReminder, todayEpochDay: Long): Long? {
        val interval = reminder.repeatIntervalDays.coerceIn(0, 365)
        if (!reminder.enabled || interval == 0 || !isValidEpochDay(reminder.dueEpochDay) || !isValidEpochDay(todayEpochDay)) return null
        val daysBehind = (todayEpochDay - reminder.dueEpochDay).coerceAtLeast(0L)
        val intervalsToAdvance = daysBehind / interval + 1L
        val next = runCatching { Math.addExact(reminder.dueEpochDay, Math.multiplyExact(intervalsToAdvance, interval.toLong())) }.getOrNull()
            ?: return null
        return next.takeIf(::isValidEpochDay)
    }

    fun dueToday(reminders: List<GardenCareReminder>, gardenId: String, todayEpochDay: Long): List<GardenCareReminder> {
        if (!isValidEpochDay(todayEpochDay)) return emptyList()
        return reminders.filter {
            it.enabled && it.gardenId.trim() == gardenId.trim() && isValidEpochDay(it.dueEpochDay) && it.dueEpochDay <= todayEpochDay
        }.sortedBy { it.dueEpochDay }
    }
}

object GardenCareReminderStore {
    private const val PREFS = "dachamate_care_reminders"
    private const val KEY = "reminders"

    fun load(context: Context): List<GardenCareReminder> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val reminder = GardenCareReminder(
                        id = item.optString("id"),
                        gardenId = item.optString("gardenId"),
                        title = item.optString("title"),
                        plantName = item.optString("plantName"),
                        type = item.optString("type"),
                        dueEpochDay = item.optLong("dueEpochDay", LocalDate.now().toEpochDay()),
                        repeatIntervalDays = item.optInt("repeatIntervalDays", 0),
                        note = item.optString("note"),
                        enabled = item.optBoolean("enabled", true),
                    )
                    if (GardenCareReminderRules.isValidEpochDay(reminder.dueEpochDay)) {
                        val normalized = GardenCareReminderRules.normalize(reminder)
                        if (normalized.title.isNotBlank()) add(normalized)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, reminders: List<GardenCareReminder>): List<GardenCareReminder> {
        val normalized = reminders.filter { GardenCareReminderRules.isValidEpochDay(it.dueEpochDay) }
            .map(GardenCareReminderRules::normalize)
            .filter { it.title.isNotBlank() }
            .distinctBy { it.id }
        val json = JSONArray()
        normalized.forEach { reminder ->
            json.put(
                JSONObject()
                    .put("id", reminder.id)
                    .put("gardenId", reminder.gardenId)
                    .put("title", reminder.title)
                    .put("plantName", reminder.plantName)
                    .put("type", reminder.type)
                    .put("dueEpochDay", reminder.dueEpochDay)
                    .put("repeatIntervalDays", reminder.repeatIntervalDays)
                    .put("note", reminder.note)
                    .put("enabled", reminder.enabled),
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json.toString()).apply()
        GardenOverviewWidgetProvider.refresh(context)
        return normalized
    }

    fun find(context: Context, id: String): GardenCareReminder? = load(context).firstOrNull { it.id == id }

    fun advanceAfterTrigger(context: Context, id: String, todayEpochDay: Long): GardenCareReminder? {
        val current = find(context, id) ?: return null
        val next = GardenCareReminderRules.nextDueEpochDay(current, todayEpochDay)
        val updated = if (next == null) current.copy(enabled = false) else current.copy(dueEpochDay = next)
        save(context, load(context).map { if (it.id == id) updated else it })
        return updated
    }
}
