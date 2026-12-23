package com.prathyasha.prayer.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.prathyasha.prayer.MainActivity
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.PrathyashaContent

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val slotId = intent.getIntExtra(EXTRA_SLOT_ID, -1)
        val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, false)
        val prefs = AppPreferences(context)
        val lang = prefs.getLanguage()

        val slot = PrathyashaContent.reminderSlots.firstOrNull { it.id == slotId }
            ?: PrathyashaContent.reminderSlots.first()

        val title = if (isTest) {
            if (lang.code == "ml") "പ്രത്യാശ • പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തൽ" else "Prathyasha • Prayer Reminder"
        } else {
            slot.title.get(lang)
        }
        val message = slot.message.get(lang)

        showNotification(context, if (isTest) 9999 else slot.id, title, message)

        // Reschedule for the next day only if user opted in and slot remains enabled
        if (!isTest && ReminderScheduler.shouldScheduleSlot(
                optedIn = prefs.hasRemindersOptedIn(),
                slotEnabled = prefs.isReminderEnabled(slot.id, slot.defaultEnabled)
            )
        ) {
            val (hour, minute) = prefs.getReminderTime(slot.id, slot.defaultHour, slot.defaultMinute)
            ReminderScheduler.scheduleDaily(context, slot.id, hour, minute)
        }
    }

    companion object {
        const val CHANNEL_ID = "prathyasha_prayer_reminders"
        const val EXTRA_SLOT_ID = "extra_slot_id"
        const val EXTRA_IS_TEST = "extra_is_test"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Daily Prayer Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle reminders for Morning Prayer, Angelus, Rosary, and Night Prayer."
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun showNotification(context: Context, notificationId: Int, title: String, message: String) {
            ensureChannel(context)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_prayer)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()

            try {
                NotificationManagerCompat.from(context).notify(notificationId, notification)
            } catch (_: SecurityException) {
                // Notification permission not granted yet
            }
        }
    }
}
