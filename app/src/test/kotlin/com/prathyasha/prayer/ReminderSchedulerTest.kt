package com.prathyasha.prayer

import com.prathyasha.prayer.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ReminderSchedulerTest {

    private fun calAt(year: Int, monthOneBased: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, monthOneBased - 1, day, hour, minute, second)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @Test
    fun futureTimeToday_schedulesForTodayWithZeroSeconds() {
        val now = calAt(2026, 12, 23, 6, 30, 15).timeInMillis
        val trigger = Calendar.getInstance().apply {
            timeInMillis = ReminderScheduler.computeNextTriggerAtMillis(hour = 7, minute = 0, nowMillis = now)
        }
        assertEquals(2026, trigger.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, trigger.get(Calendar.MONTH))
        assertEquals(23, trigger.get(Calendar.DAY_OF_MONTH))
        assertEquals(7, trigger.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, trigger.get(Calendar.MINUTE))
        assertEquals(0, trigger.get(Calendar.SECOND))
        assertEquals(0, trigger.get(Calendar.MILLISECOND))
    }

    @Test
    fun pastTimeToday_rollsOverToTomorrow() {
        val now = calAt(2026, 12, 23, 18, 10, 0).timeInMillis
        val trigger = Calendar.getInstance().apply {
            timeInMillis = ReminderScheduler.computeNextTriggerAtMillis(hour = 7, minute = 0, nowMillis = now)
        }
        assertEquals(2026, trigger.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, trigger.get(Calendar.MONTH))
        assertEquals(24, trigger.get(Calendar.DAY_OF_MONTH))
        assertEquals(7, trigger.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, trigger.get(Calendar.MINUTE))
    }

    @Test
    fun timeWithinFiveSecondGraceWindow_rollsOverToTomorrow() {
        val now = calAt(2026, 12, 23, 11, 59, 57).timeInMillis
        val trigger = Calendar.getInstance().apply {
            timeInMillis = ReminderScheduler.computeNextTriggerAtMillis(hour = 12, minute = 0, nowMillis = now)
        }
        assertEquals(24, trigger.get(Calendar.DAY_OF_MONTH))
        assertEquals(12, trigger.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, trigger.get(Calendar.MINUTE))
    }

    @Test
    fun allReminderSlots_defaultDisabledOnFreshInstall() {
        com.prathyasha.prayer.data.PrathyashaContent.reminderSlots.forEach { slot ->
            org.junit.Assert.assertFalse(
                "Slot ${slot.id} must default to disabled",
                slot.defaultEnabled
            )
        }
    }

    @Test
    fun shouldScheduleSlot_requiresBothOptInAndSlotEnabled() {
        org.junit.Assert.assertFalse(ReminderScheduler.shouldScheduleSlot(optedIn = false, slotEnabled = false))
        org.junit.Assert.assertFalse(ReminderScheduler.shouldScheduleSlot(optedIn = false, slotEnabled = true))
        org.junit.Assert.assertFalse(ReminderScheduler.shouldScheduleSlot(optedIn = true, slotEnabled = false))
        org.junit.Assert.assertTrue(ReminderScheduler.shouldScheduleSlot(optedIn = true, slotEnabled = true))
    }

    @Test
    fun shouldRePromptUpgradedUser_handlesFreshUpgradeAndOptedInCases() {
        // Fresh install: no existing prefs -> do NOT re-prompt
        org.junit.Assert.assertFalse(
            com.prathyasha.prayer.data.AppPreferences.shouldRePromptUpgradedUser(
                hasOptInKey = false,
                hasAnyExistingPrefs = false,
                hasExplicitEnabledSlot = false
            )
        )
        // Simulated v1.1 upgrade: existing prefs, no opt-in record, no explicit slot -> re-prompt once
        org.junit.Assert.assertTrue(
            com.prathyasha.prayer.data.AppPreferences.shouldRePromptUpgradedUser(
                hasOptInKey = false,
                hasAnyExistingPrefs = true,
                hasExplicitEnabledSlot = false
            )
        )
        // Upgraded user who already explicitly enabled a slot -> keep reminders, no re-prompt
        org.junit.Assert.assertFalse(
            com.prathyasha.prayer.data.AppPreferences.shouldRePromptUpgradedUser(
                hasOptInKey = false,
                hasAnyExistingPrefs = true,
                hasExplicitEnabledSlot = true
            )
        )
        // User who already has an explicit opt-in record -> never re-prompt
        org.junit.Assert.assertFalse(
            com.prathyasha.prayer.data.AppPreferences.shouldRePromptUpgradedUser(
                hasOptInKey = true,
                hasAnyExistingPrefs = true,
                hasExplicitEnabledSlot = false
            )
        )
    }

    @Test
    fun computeBookProgressPercent_handlesEmptyPartialFullAndOverflow() {
        assertEquals(0, com.prathyasha.prayer.data.AppPreferences.computeBookProgressPercent(0, 50))
        assertEquals(0, com.prathyasha.prayer.data.AppPreferences.computeBookProgressPercent(5, 0))
        assertEquals(24, com.prathyasha.prayer.data.AppPreferences.computeBookProgressPercent(12, 50))
        assertEquals(100, com.prathyasha.prayer.data.AppPreferences.computeBookProgressPercent(50, 50))
        assertEquals(100, com.prathyasha.prayer.data.AppPreferences.computeBookProgressPercent(60, 50))
    }

    @Test
    fun pickDailyVerseQuote_returnsDistinctMorningAndNightQuotes() {
        val morning = com.prathyasha.prayer.notifications.ReminderReceiver.pickDailyVerseQuote(
            slotId = 1001,
            language = com.prathyasha.prayer.data.AppLanguage.EN,
            dayOfYear = 100
        )
        val night = com.prathyasha.prayer.notifications.ReminderReceiver.pickDailyVerseQuote(
            slotId = 1004,
            language = com.prathyasha.prayer.data.AppLanguage.EN,
            dayOfYear = 100
        )
        org.junit.Assert.assertNotNull(morning)
        org.junit.Assert.assertNotNull(night)
        org.junit.Assert.assertNotEquals(morning, night)
    }
}
