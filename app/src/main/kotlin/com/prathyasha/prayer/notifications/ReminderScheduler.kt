package com.prathyasha.prayer.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.PrathyashaContent
import java.util.Calendar

object ReminderScheduler {

    fun scheduleDaily(context: Context, slotId: Int, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_SLOT_ID, slotId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            slotId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = computeNextTriggerAtMillis(hour, minute)

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            pendingIntent
        )
    }

    /**
     * Computes the next alarm timestamp for [hour]:[minute] relative to [nowMillis].
     * Zeroes seconds/millis and advances to the next day if the time is past or within 5 seconds.
     */
    internal fun computeNextTriggerAtMillis(
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis
    }

    fun cancel(context: Context, slotId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            slotId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancelAll(context: Context) {
        PrathyashaContent.reminderSlots.forEach { slot ->
            cancel(context, slot.id)
        }
    }

    fun optInAndEnableDefaults(context: Context) {
        val prefs = AppPreferences(context)
        prefs.setRemindersOptedIn(true)
        val anyEnabled = PrathyashaContent.reminderSlots.any {
            prefs.isReminderEnabled(it.id, false)
        }
        if (!anyEnabled) {
            // Enable the three primary daytime prayer reminders once the user opts in
            listOf(1001, 1002, 1003).forEach { slotId ->
                prefs.setReminderEnabled(slotId, true)
            }
        }
        syncAll(context)
    }

    internal fun shouldScheduleSlot(optedIn: Boolean, slotEnabled: Boolean): Boolean {
        return optedIn && slotEnabled
    }

    fun syncAll(context: Context) {
        val prefs = AppPreferences(context)
        val optedIn = prefs.hasRemindersOptedIn()
        PrathyashaContent.reminderSlots.forEach { slot ->
            val enabled = prefs.isReminderEnabled(slot.id, slot.defaultEnabled)
            if (shouldScheduleSlot(optedIn, enabled)) {
                val (hour, minute) = prefs.getReminderTime(slot.id, slot.defaultHour, slot.defaultMinute)
                scheduleDaily(context, slot.id, hour, minute)
            } else {
                cancel(context, slot.id)
            }
        }
    }

    fun sendTestNotification(context: Context) {
        val lang = AppPreferences(context).getLanguage()
        val title = if (lang.code == "ml") "പ്രത്യാശ • സമാധാന ആശംസ" else "Prathyasha • Prayer Reminder"
        val body = if (lang.code == "ml") {
            "നിങ്ങളുടെ ദൈനംദിന പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തലുകൾ സജീവമാണ്. ദൈവാനുഗ്രഹം ഉണ്ടാകട്ടെ."
        } else {
            "Your daily prayer reminders are active. May God bless your day with peace."
        }
        ReminderReceiver.showNotification(context, 9999, title, body)
    }
}
