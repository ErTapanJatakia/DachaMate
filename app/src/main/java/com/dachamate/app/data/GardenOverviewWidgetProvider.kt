package com.dachamate.app.data

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.RemoteViews
import com.dachamate.app.MainActivity
import com.dachamate.app.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

class GardenOverviewWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateOne(context, manager, it) }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, GardenOverviewWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) GardenOverviewWidgetProvider().onUpdate(context, manager, ids)
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val languageTag = LanguageStore.getLanguageTag(context)
            val locale = Locale.forLanguageTag(languageTag)
            val configuration = Configuration(context.resources.configuration).apply {
                setLocale(locale)
            }
            val localized = context.createConfigurationContext(configuration)
            val gardens = GardenProfileStore.load(localized)
            val gardenId = GardenProfileStore.getSelectedGardenId(localized, gardens)
            val garden = gardens.firstOrNull { it.id == gardenId }
            val summary = GardenWidgetRules.build(
                gardenName = garden?.name ?: localized.getString(R.string.widget_default_garden),
                gardenId = gardenId,
                plants = GardenStore.load(localized),
                reminders = GardenCareReminderStore.load(localized),
                todayEpochDay = LocalDate.now().toEpochDay(),
            )
            val views = RemoteViews(context.packageName, R.layout.widget_garden_overview).apply {
                setTextViewText(R.id.widget_garden_name, summary.gardenName)
                setTextViewText(
                    R.id.widget_watering_due,
                    localized.getString(R.string.widget_watering_due, summary.wateringDueCount),
                )
                setTextViewText(
                    R.id.widget_care_due,
                    localized.getString(R.string.widget_care_due, summary.careDueCount),
                )
                val nextText = if (summary.nextWateringPlant != null && summary.nextWateringEpochDay != null) {
                    val date = LocalDate.ofEpochDay(summary.nextWateringEpochDay)
                        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
                    localized.getString(R.string.widget_next_watering, summary.nextWateringPlant, date)
                } else {
                    localized.getString(R.string.widget_empty)
                }
                setTextViewText(R.id.widget_next_watering, nextText)
                setContentDescription(
                    R.id.widget_root,
                    localized.getString(
                        R.string.widget_accessibility_description,
                        summary.gardenName,
                        summary.wateringDueCount,
                        summary.careDueCount,
                    ),
                )
                val launch = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                setOnClickPendingIntent(R.id.widget_root, launch)
            }
            manager.updateAppWidget(widgetId, views)
        }
    }
}
