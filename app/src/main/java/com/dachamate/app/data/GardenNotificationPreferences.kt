package com.dachamate.app.data

import android.content.Context

data class GardenNotificationPreferences(
    val watering: Boolean = true,
    val fertilizing: Boolean = true,
    val pruning: Boolean = true,
    val pestChecks: Boolean = true,
    val harvestChecks: Boolean = true,
    val customCare: Boolean = true,
) {
    fun isEnabled(type: String): Boolean = when (type.trim().uppercase()) {
        "WATERING" -> watering
        "FERTILIZE" -> fertilizing
        "PRUNE" -> pruning
        "PEST_CHECK" -> pestChecks
        "HARVEST_CHECK" -> harvestChecks
        "CUSTOM" -> customCare
        else -> customCare
    }
}

object GardenNotificationPreferencesRules {
    fun update(
        current: GardenNotificationPreferences,
        category: String,
        enabled: Boolean,
    ): GardenNotificationPreferences = when (category.trim().uppercase()) {
        "WATERING" -> current.copy(watering = enabled)
        "FERTILIZE" -> current.copy(fertilizing = enabled)
        "PRUNE" -> current.copy(pruning = enabled)
        "PEST_CHECK" -> current.copy(pestChecks = enabled)
        "HARVEST_CHECK" -> current.copy(harvestChecks = enabled)
        "CUSTOM" -> current.copy(customCare = enabled)
        else -> current
    }
}

/** User-controlled local notification categories; all categories remain enabled for existing installs. */
object GardenNotificationPreferencesStore {
    private const val PREFS = "dachamate_settings"

    fun load(context: Context): GardenNotificationPreferences {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return GardenNotificationPreferences(
            watering = prefs.getBoolean("notify_watering", true),
            fertilizing = prefs.getBoolean("notify_fertilizing", true),
            pruning = prefs.getBoolean("notify_pruning", true),
            pestChecks = prefs.getBoolean("notify_pest_checks", true),
            harvestChecks = prefs.getBoolean("notify_harvest_checks", true),
            customCare = prefs.getBoolean("notify_custom_care", true),
        )
    }

    fun save(context: Context, value: GardenNotificationPreferences): GardenNotificationPreferences {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("notify_watering", value.watering)
            .putBoolean("notify_fertilizing", value.fertilizing)
            .putBoolean("notify_pruning", value.pruning)
            .putBoolean("notify_pest_checks", value.pestChecks)
            .putBoolean("notify_harvest_checks", value.harvestChecks)
            .putBoolean("notify_custom_care", value.customCare)
            .apply()
        return value
    }
}
