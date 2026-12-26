package com.prathyasha.prayer.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real SharedPreferences migration tests: legacy notes move, reminder
 * opt-in migration, first-run language flag, notes corruption guard,
 * and the unified text-size clamp. Each test starts from wiped prefs
 * files and restores a clean state afterwards.
 */
@RunWith(AndroidJUnit4::class)
class AppPreferencesInstrumentedTest {

    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    private fun wipe() {
        context.deleteSharedPreferences(AppPreferences.PREFS_SETTINGS_NAME)
        context.deleteSharedPreferences(AppPreferences.PREFS_NOTES_NAME)
    }

    @Before fun setUp() = wipe()

    @After fun tearDown() = wipe()

    private fun settings() =
        context.getSharedPreferences(AppPreferences.PREFS_SETTINGS_NAME, Context.MODE_PRIVATE)

    private fun notes() =
        context.getSharedPreferences(AppPreferences.PREFS_NOTES_NAME, Context.MODE_PRIVATE)

    @Test
    fun freshInstall_hasNotChosenLanguage_untilSet() {
        val prefs = AppPreferences(context)
        assertFalse(prefs.hasChosenLanguage())
        prefs.setLanguage(AppLanguage.EN)
        assertTrue(prefs.hasChosenLanguage())
        assertEquals(AppLanguage.EN, AppPreferences(context).getLanguage())
    }

    @Test
    fun upgradeWithExistingPrefs_neverSeesLanguageChoice() {
        settings().edit().putString("language", "ml").commit()
        assertTrue(AppPreferences(context).hasChosenLanguage())
    }

    @Test
    fun legacyNotes_migrateToPrivateNotesFile() {
        val legacy = """[{"id":"1","text":"pray","createdAt":123,"answered":false}]"""
        settings().edit().putString("prayer_notes", legacy).commit()
        val prefs = AppPreferences(context)
        assertFalse(settings().contains("prayer_notes"))
        val loaded = prefs.getPrayerNotes()
        assertEquals(1, loaded.size)
        assertEquals("pray", loaded.first().text)
    }

    @Test
    fun corruptNotes_areBackedUpAndNeverOverwritten() {
        notes().edit().putString("prayer_notes", "{not json").commit()
        val prefs = AppPreferences(context)
        assertTrue(prefs.getPrayerNotes().isEmpty())
        assertEquals("{not json", notes().getString("prayer_notes_corrupt_backup", null))
        prefs.savePrayerNotes(
            listOf(PrayerNote(id = "2", text = "new", createdAtMillis = 1L))
        )
        // Original payload survives the refused overwrite.
        assertEquals("{not json", notes().getString("prayer_notes", null))
    }

    @Test
    fun reminderMigration_preservesExplicitlyEnabledSlot() {
        val slotId = PrathyashaContent.reminderSlots.first().id
        settings().edit().putBoolean("reminder_enabled_$slotId", true).commit()
        assertTrue(AppPreferences(context).hasRemindersOptedIn())
    }

    @Test
    fun reminderMigration_freshInstallDefaultsOff() {
        assertFalse(AppPreferences(context).hasRemindersOptedIn())
    }

    @Test
    fun fontScale_clampsToUnifiedRange() {
        val prefs = AppPreferences(context)
        prefs.setFontScale(3f)
        assertEquals(AppPreferences.FONT_SCALE_MAX, prefs.getFontScale(), 0.001f)
        prefs.setFontScale(0.1f)
        assertEquals(AppPreferences.FONT_SCALE_MIN, prefs.getFontScale(), 0.001f)
    }

    @Test
    fun notes_roundTrip() {
        val prefs = AppPreferences(context)
        prefs.savePrayerNotes(
            listOf(
                PrayerNote(id = "a", text = "one", createdAtMillis = 10L, answered = true),
                PrayerNote(id = "b", text = "two", createdAtMillis = 20L)
            )
        )
        val loaded = AppPreferences(context).getPrayerNotes()
        assertEquals(listOf("a", "b"), loaded.map { it.id })
        assertTrue(loaded.first().answered)
    }
}
