package com.prathyasha.prayer.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.prathyasha.prayer.MainActivity
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.PrathyashaContent
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val slotId = intent.getIntExtra(EXTRA_SLOT_ID, -1)
        val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, false)
        val prefs = AppPreferences(context)
        val lang = prefs.getLanguage()

        val slot = PrathyashaContent.reminderSlots.firstOrNull { it.id == slotId }
            ?: PrathyashaContent.reminderSlots.first()

        val quote = pickDailyVerseQuote(slot.id, lang)
        val title = if (isTest) {
            if (lang == AppLanguage.ML) "പ്രത്യാശ • ഇന്നത്തെ വചനം" else "Prathyasha • Daily Word"
        } else {
            "${if (lang == AppLanguage.ML) "പ്രത്യാശ" else "Prathyasha"} • ${slot.title.get(lang)}"
        }
        val message = quote ?: slot.message.get(lang)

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
        private const val ACCENT_FOREST = 0xFF1B4332.toInt()

        internal fun pickDailyVerseQuote(
            slotId: Int,
            language: AppLanguage,
            dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        ): String? {
            val verses = PrathyashaContent.dailyVerses
            if (verses.isEmpty()) return null
            // Offset night/afternoon slots so morning and night show distinct verses
            val offset = if (slotId >= 1003) 1 else 0
            val idx = Math.floorMod(dayOfYear + offset, verses.size)
            val v = verses[idx]
            return "“${v.verse.get(language)}” — ${v.reference.get(language)}"
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Daily Bible & Prayer Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle morning and night Bible quote reminders."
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

            val largeIcon = loadAppIconBitmap(context)

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_prayer)
                .setColor(ACCENT_FOREST)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)

            if (largeIcon != null) {
                builder.setLargeIcon(largeIcon)
            }

            try {
                NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            } catch (_: SecurityException) {
                // Notification permission not granted yet
            }
        }

        /**
         * Renders the real app launcher icon (including Android 8+ adaptive-icon XML)
         * into a crisp bitmap. BitmapFactory.decodeResource() returns null on XML icons.
         */
        private fun loadAppIconBitmap(context: Context): android.graphics.Bitmap? {
            return try {
                val drawable = androidx.core.content.ContextCompat.getDrawable(
                    context,
                    R.mipmap.ic_launcher_round
                ) ?: androidx.core.content.ContextCompat.getDrawable(
                    context,
                    R.mipmap.ic_launcher
                ) ?: return null
                val sizePx = 192
                val bitmap = android.graphics.Bitmap.createBitmap(
                    sizePx,
                    sizePx,
                    android.graphics.Bitmap.Config.ARGB_8888
                )
                val canvas = android.graphics.Canvas(bitmap)
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(canvas)
                bitmap
            } catch (_: Exception) {
                try {
                    BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher_art)
                } catch (_: Exception) {
                    null
                }
            }
        }
    }
}
