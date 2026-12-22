# Keep BroadcastReceivers used for daily prayer reminders & reboot rescheduling
-keep class com.prathyasha.prayer.notifications.ReminderReceiver { *; }
-keep class com.prathyasha.prayer.notifications.BootReceiver { *; }

# Keep data models cleanly for potential future serialization
-keep class com.prathyasha.prayer.data.** { *; }
