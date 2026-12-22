package com.prathyasha.prayer.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Restores scheduled daily prayer reminders after the device reboots or after
 * the app is updated to a new version.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                ReminderReceiver.ensureChannel(context)
                ReminderScheduler.syncAll(context)
            }
        }
    }
}
