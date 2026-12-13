package com.dachamate.app.data

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.dachamate.app.R
import java.time.LocalDate

object GardenReminderScheduler {
    const val ACTION_REMIND = "com.dachamate.app.action.WATERING_REMINDER"
    const val ACTION_RESCHEDULE = "com.dachamate.app.action.RESCHEDULE_WATERING"
    const val ACTION_CARE_REMIND = "com.dachamate.app.action.CARE_REMINDER"
    private const val CHANNEL_ID = "watering_reminders"
    private const val CARE_CHANNEL_ID = "care_reminders"

    fun canPostNotifications(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun scheduleAll(context: Context, plants: List<GardenPlant>) {
        if (!canPostNotifications(context)) return
        ensureChannel(context)
        val preferences = GardenNotificationPreferencesStore.load(context)
        plants.forEach { plant ->
            if (preferences.watering) schedule(context, plant) else cancel(context, plant.id)
        }
        scheduleCareReminders(context, GardenCareReminderStore.load(context))
    }

    fun schedule(context: Context, plant: GardenPlant) {
        if (!canPostNotifications(context)) return
        val dueAt = runCatching {
            GardenReminderRules.triggerEpochMillis(
                LocalDate.ofEpochDay(plant.nextWateringEpochDay),
                java.time.ZoneId.systemDefault(),
            )
        }.getOrNull() ?: return
        val pendingIntent = reminderPendingIntent(context, plant.id, plant.name)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (GardenReminderRules.shouldSchedule(dueAt, System.currentTimeMillis())) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, pendingIntent)
        } else {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun scheduleCareReminders(context: Context, reminders: List<GardenCareReminder>) {
        if (!canPostNotifications(context)) return
        ensureCareChannel(context)
        val preferences = GardenNotificationPreferencesStore.load(context)
        reminders.forEach { reminder ->
            if (reminder.enabled && preferences.isEnabled(reminder.type)) {
                scheduleCareReminder(context, reminder)
            } else {
                cancelCareReminder(context, reminder.id)
            }
        }
    }

    fun scheduleCareReminder(context: Context, reminder: GardenCareReminder) {
        if (!reminder.enabled || !GardenNotificationPreferencesStore.load(context).isEnabled(reminder.type) || !canPostNotifications(context)) {
            cancelCareReminder(context, reminder.id)
            return
        }
        val dueAt = runCatching {
            LocalDate.ofEpochDay(reminder.dueEpochDay)
                .atTime(9, 0)
                .atZone(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.getOrNull() ?: return
        val intent = Intent(context, GardenReminderReceiver::class.java).apply {
            action = ACTION_CARE_REMIND
            putExtra("reminderId", reminder.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = maxOf(dueAt, System.currentTimeMillis() + 60_000L)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    fun cancelCareReminder(context: Context, reminderId: String) {
        val intent = Intent(context, GardenReminderReceiver::class.java).apply { action = ACTION_CARE_REMIND }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun ensureCareChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(
                    CARE_CHANNEL_ID,
                    context.getString(R.string.notification_care_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        }
    }

    fun showCareReminderForReceiver(context: Context, reminder: GardenCareReminder) {
        if (!canPostNotifications(context) || !GardenNotificationPreferencesStore.load(context).isEnabled(reminder.type)) return
        ensureCareChannel(context)
        val detail = listOf(reminder.plantName, reminder.note).filter { it.isNotBlank() }.joinToString(" · ")
        val body = detail.ifBlank { context.getString(R.string.notification_care_default_text) }
        val notification = NotificationCompat.Builder(context, CARE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(reminder.title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        postNotification(context, reminder.id.hashCode(), notification)
    }

    private fun postNotification(context: Context, notificationId: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission can be revoked between the check and notify; reminders must fail safely.
        }
    }

    fun cancel(context: Context, plantId: String) {
        val intent = Intent(context, GardenReminderReceiver::class.java).apply { action = ACTION_REMIND }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            plantId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun reminderPendingIntent(context: Context, plantId: String, plantName: String): PendingIntent {
        val intent = Intent(context, GardenReminderReceiver::class.java).apply {
            action = ACTION_REMIND
            putExtra("plantId", plantId)
            putExtra("plantName", plantName)
        }
        return PendingIntent.getBroadcast(
            context,
            plantId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            manager.createNotificationChannel(channel)
        }
    }

    fun showReminder(context: Context, plantId: String, plantName: String) {
        if (!canPostNotifications(context) || !GardenNotificationPreferencesStore.load(context).watering) return
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.notification_watering_title))
            .setContentText(context.getString(R.string.notification_watering_text, plantName))
            .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(R.string.notification_watering_text, plantName)))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        postNotification(context, plantId.hashCode(), notification)
    }
}

class GardenReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            GardenReminderScheduler.ACTION_RESCHEDULE -> {
                GardenReminderScheduler.scheduleAll(context, GardenStore.load(context))
            }
            GardenReminderScheduler.ACTION_CARE_REMIND -> {
                val reminderId = intent.getStringExtra("reminderId").orEmpty()
                if (reminderId.isNotBlank()) {
                    val reminder = GardenCareReminderStore.find(context, reminderId)
                    if (reminder != null && reminder.enabled && GardenNotificationPreferencesStore.load(context).isEnabled(reminder.type)) {
                        GardenReminderScheduler.showCareReminderForReceiver(context, reminder)
                        val updated = GardenCareReminderStore.advanceAfterTrigger(
                            context,
                            reminderId,
                            LocalDate.now().toEpochDay(),
                        )
                        if (updated != null && updated.enabled) {
                            GardenReminderScheduler.scheduleCareReminder(context, updated)
                        }
                    }
                }
            }
            GardenReminderScheduler.ACTION_REMIND -> {
                val plantId = intent.getStringExtra("plantId").orEmpty()
                val plantName = intent.getStringExtra("plantName").orEmpty()
                if (plantId.isNotBlank() && plantName.isNotBlank()) {
                    GardenReminderScheduler.showReminder(context, plantId, plantName)
                }
            }
        }
    }
}
