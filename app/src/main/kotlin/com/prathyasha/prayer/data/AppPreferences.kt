package com.prathyasha.prayer.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class RosaryProgress(
    val mysterySetName: String,
    val decadeNumber: Int,
    val beadInDecade: Int,
    val stepIndex: Int,
    val phase: Int = 0,
    val isMeditative: Boolean = false
)

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_SETTINGS_NAME, Context.MODE_PRIVATE)
    private val notesPrefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NOTES_NAME, Context.MODE_PRIVATE)

    init {
        // Capture before any migration writes keys: an install with
        // existing prefs is an upgrade, not a first run, so it must
        // never see the first-run language choice.
        if (!prefs.contains(KEY_LANGUAGE_CHOSEN) && prefs.all.isNotEmpty()) {
            prefs.edit().putBoolean(KEY_LANGUAGE_CHOSEN, true).apply()
        }
        migrateLegacyNotesIfNeeded()
        migrateReminderOptInIfNeeded()
    }

    private fun migrateLegacyNotesIfNeeded() {
        if (prefs.contains(KEY_PRAYER_NOTES)) {
            val legacyRaw = prefs.getString(KEY_PRAYER_NOTES, null)
            if (!legacyRaw.isNullOrEmpty() && !notesPrefs.contains(KEY_PRAYER_NOTES)) {
                notesPrefs.edit().putString(KEY_PRAYER_NOTES, legacyRaw).apply()
            }
            prefs.edit().remove(KEY_PRAYER_NOTES).apply()
        }
    }

    /**
     * One-time migration from v1.1 (where reminders defaulted on) to strictly opt-in:
     * - Existing user with an explicitly enabled slot: preserve reminders (`optedIn = true`).
     * - Existing v1.1 user with stored prefs but no opt-in record: reset prompt flag once so
     *   they are re-prompted on next launch (`optedIn = false` until they accept).
     * - Fresh install (no prior prefs): keep default-off behavior.
     */
    private fun migrateReminderOptInIfNeeded() {
        if (prefs.getBoolean(KEY_REMINDER_OPT_IN_MIGRATION_DONE, false)) return
        val hasOptInKey = prefs.contains(KEY_REMINDERS_OPTED_IN)
        val hasAnyExistingPrefs = prefs.all.keys.any { it != KEY_REMINDER_OPT_IN_MIGRATION_DONE }
        val hasExplicitEnabledSlot = PrathyashaContent.reminderSlots.any { slot ->
            prefs.contains("reminder_enabled_${slot.id}") &&
                prefs.getBoolean("reminder_enabled_${slot.id}", false)
        }
        val editor = prefs.edit()
        if (!hasOptInKey && hasExplicitEnabledSlot) {
            editor.putBoolean(KEY_REMINDERS_OPTED_IN, true)
        } else if (shouldRePromptUpgradedUser(hasOptInKey, hasAnyExistingPrefs, hasExplicitEnabledSlot)) {
            editor.putBoolean(KEY_REMINDERS_OPTED_IN, false)
            editor.putBoolean(KEY_NOTIFICATION_PROMPT_HANDLED, false)
        } else if (!hasOptInKey) {
            editor.putBoolean(KEY_REMINDERS_OPTED_IN, false)
        }
        editor.putBoolean(KEY_REMINDER_OPT_IN_MIGRATION_DONE, true).apply()
    }

    fun getLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE, AppLanguage.ML.code)
        return if (code == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.ML
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit()
            .putString(KEY_LANGUAGE, language.code)
            .putBoolean(KEY_LANGUAGE_CHOSEN, true)
            .apply()
    }

    /** False only on a true first run, before the language choice. */
    fun hasChosenLanguage(): Boolean =
        prefs.getBoolean(KEY_LANGUAGE_CHOSEN, false)

    fun getLiturgicalRite(): LiturgicalRite {
        return LiturgicalRite.fromKey(prefs.getString(KEY_RITE, LiturgicalRite.SYRO_MALABAR.key))
    }

    fun setLiturgicalRite(rite: LiturgicalRite) {
        prefs.edit().putString(KEY_RITE, rite.key).apply()
    }

    fun getThemeMode(): ThemeMode {
        return ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.LIGHT.key))
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
    }

    fun getFontScale(): Float {
        return prefs.getFloat(KEY_FONT_SCALE, 1.0f)
            .coerceIn(FONT_SCALE_MIN, FONT_SCALE_MAX)
    }

    fun setFontScale(scale: Float) {
        prefs.edit()
            .putFloat(KEY_FONT_SCALE, scale.coerceIn(FONT_SCALE_MIN, FONT_SCALE_MAX))
            .apply()
    }

    fun getBookmarks(): Set<String> {
        return prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleBookmark(prayerId: String): Set<String> {
        val updated = getBookmarks().toMutableSet()
        if (!updated.add(prayerId)) {
            updated.remove(prayerId)
        }
        prefs.edit().putStringSet(KEY_BOOKMARKS, updated).apply()
        return updated.toSet()
    }

    /**
     * True when stored notes exist but cannot be parsed. In that state
     * [savePrayerNotes] refuses to overwrite, so a later save cannot
     * silently destroy the original (possibly recoverable) data.
     */
    @Volatile
    private var notesCorrupted: Boolean = false

    fun getPrayerNotes(): List<PrayerNote> {
        val raw = notesPrefs.getString(KEY_PRAYER_NOTES, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        PrayerNote(
                            id = obj.getString("id"),
                            text = obj.getString("text"),
                            createdAtMillis = obj.getLong("createdAt"),
                            answered = obj.optBoolean("answered", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Preserve the raw payload under a backup key (once) and block
            // overwrites until it is dealt with; never return-and-replace.
            notesCorrupted = true
            if (!notesPrefs.contains(KEY_PRAYER_NOTES_CORRUPT_BACKUP)) {
                notesPrefs.edit()
                    .putString(KEY_PRAYER_NOTES_CORRUPT_BACKUP, raw)
                    .apply()
            }
            emptyList()
        }
    }

    fun savePrayerNotes(notes: List<PrayerNote>) {
        if (notesCorrupted) return
        val arr = JSONArray()
        notes.forEach { note ->
            arr.put(
                JSONObject().apply {
                    put("id", note.id)
                    put("text", note.text)
                    put("createdAt", note.createdAtMillis)
                    put("answered", note.answered)
                }
            )
        }
        notesPrefs.edit().putString(KEY_PRAYER_NOTES, arr.toString()).apply()
    }

    fun hasRemindersOptedIn(): Boolean {
        return prefs.getBoolean(KEY_REMINDERS_OPTED_IN, false)
    }

    fun setRemindersOptedIn(optedIn: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDERS_OPTED_IN, optedIn).apply()
    }

    fun isReminderEnabled(slotId: Int, defaultEnabled: Boolean = false): Boolean {
        return prefs.getBoolean("reminder_enabled_$slotId", defaultEnabled)
    }

    fun setReminderEnabled(slotId: Int, enabled: Boolean) {
        prefs.edit().putBoolean("reminder_enabled_$slotId", enabled).apply()
    }

    fun getReminderTime(slotId: Int, defaultHour: Int, defaultMinute: Int): Pair<Int, Int> {
        val hour = prefs.getInt("reminder_hour_$slotId", defaultHour)
        val minute = prefs.getInt("reminder_minute_$slotId", defaultMinute)
        return hour to minute
    }

    fun setReminderTime(slotId: Int, hour: Int, minute: Int) {
        prefs.edit()
            .putInt("reminder_hour_$slotId", hour)
            .putInt("reminder_minute_$slotId", minute)
            .apply()
    }

    fun isPrayersGridMode(): Boolean {
        return prefs.getBoolean(KEY_PRAYERS_GRID_MODE, false)
    }

    fun setPrayersGridMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PRAYERS_GRID_MODE, enabled).apply()
    }

    fun isSplashEnabled(): Boolean {
        return prefs.getBoolean(KEY_SPLASH_ENABLED, true)
    }

    fun setSplashEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SPLASH_ENABLED, enabled).apply()
    }

    fun hasAskedNotificationPrompt(): Boolean {
        return prefs.getBoolean(KEY_NOTIFICATION_PROMPT_HANDLED, false)
    }

    fun setNotificationPromptHandled(handled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATION_PROMPT_HANDLED, handled).apply()
    }

    /** True once the system POST_NOTIFICATIONS dialog has been shown. */
    fun hasRequestedNotificationPermission(): Boolean {
        return prefs.getBoolean(KEY_NOTIFICATION_PERMISSION_REQUESTED, false)
    }

    fun setNotificationPermissionRequested() {
        prefs.edit().putBoolean(KEY_NOTIFICATION_PERMISSION_REQUESTED, true).apply()
    }

    fun hasCompletedGuidedTour(): Boolean {
        return prefs.getBoolean(KEY_GUIDED_TOUR_COMPLETED, false)
    }

    fun setGuidedTourCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_GUIDED_TOUR_COMPLETED, completed).apply()
    }

    private fun todayDateKey(): String {
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        return fmt.format(java.util.Date())
    }

    fun getCompletedRosaryDates(): Set<String> {
        return prefs.getStringSet(KEY_ROSARY_COMPLETED_DATES, emptySet())?.toSet() ?: emptySet()
    }

    fun isRosaryCompletedToday(): Boolean {
        return todayDateKey() in getCompletedRosaryDates()
    }

    fun getRosaryLastCompletedTime(): String? {
        val savedDate = prefs.getString(KEY_ROSARY_LAST_DATE, null)
        return if (savedDate == todayDateKey()) {
            prefs.getString(KEY_ROSARY_LAST_TIME, null)
        } else {
            null
        }
    }

    fun markRosaryCompletedToday(): String {
        val today = todayDateKey()
        val timeText = java.text.SimpleDateFormat("h:mm a", java.util.Locale.US).format(java.util.Date())
        val updated = getCompletedRosaryDates().toMutableSet().apply { add(today) }
        prefs.edit()
            .putStringSet(KEY_ROSARY_COMPLETED_DATES, updated)
            .putString(KEY_ROSARY_LAST_DATE, today)
            .putString(KEY_ROSARY_LAST_TIME, timeText)
            .remove(KEY_ROSARY_IN_PROGRESS_MYSTERY)
            .remove(KEY_ROSARY_IN_PROGRESS_DECADE)
            .remove(KEY_ROSARY_IN_PROGRESS_BEAD)
            .remove(KEY_ROSARY_IN_PROGRESS_STEP)
            .remove(KEY_ROSARY_IN_PROGRESS_PHASE)
            .remove(KEY_ROSARY_IN_PROGRESS_MEDITATIVE)
            .apply()
        return timeText
    }

    fun saveRosaryProgress(
        mysterySetName: String,
        decadeNumber: Int,
        beadInDecade: Int,
        stepIndex: Int,
        phase: Int = 0,
        isMeditative: Boolean = false
    ) {
        prefs.edit()
            .putString(KEY_ROSARY_IN_PROGRESS_MYSTERY, mysterySetName)
            .putInt(KEY_ROSARY_IN_PROGRESS_DECADE, decadeNumber)
            .putInt(KEY_ROSARY_IN_PROGRESS_BEAD, beadInDecade)
            .putInt(KEY_ROSARY_IN_PROGRESS_STEP, stepIndex)
            .putInt(KEY_ROSARY_IN_PROGRESS_PHASE, phase)
            .putBoolean(KEY_ROSARY_IN_PROGRESS_MEDITATIVE, isMeditative)
            .apply()
    }

    fun getRosaryProgress(): RosaryProgress? {
        val mysteryName = prefs.getString(KEY_ROSARY_IN_PROGRESS_MYSTERY, null) ?: return null
        return RosaryProgress(
            mysterySetName = mysteryName,
            decadeNumber = prefs.getInt(KEY_ROSARY_IN_PROGRESS_DECADE, 0),
            beadInDecade = prefs.getInt(KEY_ROSARY_IN_PROGRESS_BEAD, 0),
            stepIndex = prefs.getInt(KEY_ROSARY_IN_PROGRESS_STEP, 0),
            phase = prefs.getInt(KEY_ROSARY_IN_PROGRESS_PHASE, 0),
            isMeditative = prefs.getBoolean(KEY_ROSARY_IN_PROGRESS_MEDITATIVE, false)
        )
    }

    fun clearRosaryProgress() {
        prefs.edit()
            .remove(KEY_ROSARY_IN_PROGRESS_MYSTERY)
            .remove(KEY_ROSARY_IN_PROGRESS_DECADE)
            .remove(KEY_ROSARY_IN_PROGRESS_BEAD)
            .remove(KEY_ROSARY_IN_PROGRESS_STEP)
            .remove(KEY_ROSARY_IN_PROGRESS_PHASE)
            .remove(KEY_ROSARY_IN_PROGRESS_MEDITATIVE)
            .apply()
    }

    fun getCurrentWeekRosaryCompletion(): List<Boolean> {
        return computeWeekCompletion(getCompletedRosaryDates())
    }

    fun getRosaryStreakDays(): Int {
        return computeStreakDays(getCompletedRosaryDates())
    }

    fun saveBibleLastRead(bookId: Int, chapter: Int) {
        prefs.edit()
            .putInt(KEY_BIBLE_LAST_BOOK_ID, bookId)
            .putInt(KEY_BIBLE_LAST_CHAPTER, chapter)
            .apply()
    }

    /**
     * Returns (bookId, chapter) if the user has previously opened a chapter, or null otherwise.
     */
    fun getBibleLastRead(): Pair<Int, Int>? {
        val bookId = prefs.getInt(KEY_BIBLE_LAST_BOOK_ID, -1)
        val chapter = prefs.getInt(KEY_BIBLE_LAST_CHAPTER, -1)
        return if (bookId > 0 && chapter > 0) bookId to chapter else null
    }

    fun getAllCompletedBibleChapters(): Set<String> {
        return prefs.getStringSet(KEY_BIBLE_COMPLETED_CHAPTERS, emptySet())?.toSet() ?: emptySet()
    }

    fun getCompletedBibleChapters(bookId: Int): Set<Int> {
        val prefix = "$bookId:"
        return getAllCompletedBibleChapters()
            .asSequence()
            .filter { it.startsWith(prefix) }
            .mapNotNull { it.removePrefix(prefix).toIntOrNull() }
            .toSet()
    }

    fun markBibleChapterCompleted(bookId: Int, chapter: Int): Set<String> {
        if (bookId <= 0 || chapter <= 0) return getAllCompletedBibleChapters()
        val updated = getAllCompletedBibleChapters().toMutableSet()
        updated.add("$bookId:$chapter")
        prefs.edit().putStringSet(KEY_BIBLE_COMPLETED_CHAPTERS, updated).apply()
        return updated.toSet()
    }

    fun toggleBibleChapterCompleted(bookId: Int, chapter: Int): Set<String> {
        if (bookId <= 0 || chapter <= 0) return getAllCompletedBibleChapters()
        val key = "$bookId:$chapter"
        val updated = getAllCompletedBibleChapters().toMutableSet()
        if (!updated.add(key)) {
            updated.remove(key)
        }
        prefs.edit().putStringSet(KEY_BIBLE_COMPLETED_CHAPTERS, updated).apply()
        return updated.toSet()
    }

    // --- Phase B: devotion progress, novena tracker, recents (UX resume) ---
    fun getDevotionProgress(prayerId: String): Int =
        prefs.getInt(KEY_DEVOTION_PROGRESS_PREFIX + prayerId, 1)

    fun setDevotionProgress(prayerId: String, unit: Int) {
        prefs.edit().putInt(KEY_DEVOTION_PROGRESS_PREFIX + prayerId, unit).apply()
    }

    fun getDevotionBead(prayerId: String): Int =
        prefs.getInt(KEY_DEVOTION_BEAD_PREFIX + prayerId, 0)

    fun setDevotionBead(prayerId: String, bead: Int) {
        prefs.edit().putInt(KEY_DEVOTION_BEAD_PREFIX + prayerId, bead).apply()
    }

    fun getNovenaCompletedDays(prayerId: String): Set<Int> =
        (prefs.getStringSet(KEY_NOVENA_DAYS_PREFIX + prayerId, emptySet()) ?: emptySet())
            .mapNotNull { it.toIntOrNull() }.toSet()

    fun toggleNovenaDay(prayerId: String, day: Int): Set<Int> {
        val updated = getNovenaCompletedDays(prayerId).toMutableSet()
        if (!updated.add(day)) updated.remove(day)
        prefs.edit()
            .putStringSet(KEY_NOVENA_DAYS_PREFIX + prayerId, updated.map { it.toString() }.toSet())
            .apply()
        return updated
    }

    fun getRecentPrayerIds(): List<String> =
        (prefs.getString(KEY_RECENT_PRAYERS, "") ?: "")
            .split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun recordRecentPrayer(prayerId: String) {
        val updated = (listOf(prayerId) + getRecentPrayerIds().filter { it != prayerId }).take(8)
        prefs.edit().putString(KEY_RECENT_PRAYERS, updated.joinToString(",")).apply()
    }

    companion object {
        const val PREFS_SETTINGS_NAME = "prathyasha_prefs"
        const val PREFS_NOTES_NAME = "prathyasha_notes_private"

        /** One text-size range everywhere: Bible, prayer, Rosary, Readings, Settings. */
        const val FONT_SCALE_MIN = 0.9f
        const val FONT_SCALE_MAX = 1.45f
        const val MAX_COMBINED_FONT_SCALE = 1.85f

        /**
         * Caps the in-app multiplier when Android's system fontScale is already large,
         * preventing unreadable 2x+ text while still honoring the user's system setting.
         */
        fun effectiveTextScale(
            userFontScale: Float,
            systemFontScale: Float,
            maxCombinedScale: Float = MAX_COMBINED_FONT_SCALE
        ): Float {
            val safeSystem = systemFontScale.coerceAtLeast(0.8f)
            val maxAllowedUserScale = (maxCombinedScale / safeSystem).coerceAtLeast(1f)
            return userFontScale.coerceIn(FONT_SCALE_MIN, maxAllowedUserScale)
        }

        private const val KEY_LANGUAGE = "language"
        private const val KEY_LANGUAGE_CHOSEN = "language_chosen"
        private const val KEY_RITE = "liturgical_rite"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_BOOKMARKS = "bookmarks"
        private const val KEY_PRAYER_NOTES = "prayer_notes"
        private const val KEY_PRAYER_NOTES_CORRUPT_BACKUP = "prayer_notes_corrupt_backup"
        private const val KEY_PRAYERS_GRID_MODE = "prayers_grid_mode"
        private const val KEY_SPLASH_ENABLED = "splash_enabled"
        private const val KEY_NOTIFICATION_PROMPT_HANDLED = "notification_prompt_handled"
        private const val KEY_NOTIFICATION_PERMISSION_REQUESTED = "notification_permission_requested"
        private const val KEY_GUIDED_TOUR_COMPLETED = "guided_tour_completed"
        private const val KEY_REMINDERS_OPTED_IN = "reminders_opted_in"
        private const val KEY_REMINDER_OPT_IN_MIGRATION_DONE = "reminder_opt_in_migration_v12_done"

        /**
         * Returns true when an upgraded user from a default-on release has stored
         * preferences but no explicit opt-in record or enabled slot, so they should
         * be re-prompted once rather than silently losing reminders.
         */
        internal fun shouldRePromptUpgradedUser(
            hasOptInKey: Boolean,
            hasAnyExistingPrefs: Boolean,
            hasExplicitEnabledSlot: Boolean
        ): Boolean {
            return !hasOptInKey && hasAnyExistingPrefs && !hasExplicitEnabledSlot
        }
        private const val KEY_ROSARY_COMPLETED_DATES = "rosary_completed_dates"
        private const val KEY_ROSARY_LAST_DATE = "rosary_last_date"
        private const val KEY_ROSARY_LAST_TIME = "rosary_last_time"
        private const val KEY_ROSARY_IN_PROGRESS_MYSTERY = "rosary_in_progress_mystery"
        private const val KEY_ROSARY_IN_PROGRESS_DECADE = "rosary_in_progress_decade"
        private const val KEY_ROSARY_IN_PROGRESS_BEAD = "rosary_in_progress_bead"
        private const val KEY_ROSARY_IN_PROGRESS_STEP = "rosary_in_progress_step"
        private const val KEY_ROSARY_IN_PROGRESS_PHASE = "rosary_in_progress_phase"
        private const val KEY_ROSARY_IN_PROGRESS_MEDITATIVE = "rosary_in_progress_meditative"
        private const val KEY_BIBLE_LAST_BOOK_ID = "bible_last_book_id"
        private const val KEY_BIBLE_LAST_CHAPTER = "bible_last_chapter"
        private const val KEY_BIBLE_COMPLETED_CHAPTERS = "bible_completed_chapters"
        private const val KEY_DEVOTION_PROGRESS_PREFIX = "devotion_progress_"
        private const val KEY_DEVOTION_BEAD_PREFIX = "devotion_bead_"
        private const val KEY_NOVENA_DAYS_PREFIX = "novena_days_"
        private const val KEY_RECENT_PRAYERS = "recent_prayers"

        /**
         * Computes 0..100 integer completion percentage for a Bible book.
         */
        internal fun computeBookProgressPercent(completedCount: Int, totalChapters: Int): Int {
            if (totalChapters <= 0 || completedCount <= 0) return 0
            return ((completedCount.coerceAtMost(totalChapters) * 100f) / totalChapters).toInt()
        }

        /**
         * Returns a 7-element Sunday..Saturday completion list for the week containing [referenceTimeMillis].
         */
        internal fun computeWeekCompletion(
            completedDates: Set<String>,
            referenceTimeMillis: Long = System.currentTimeMillis()
        ): List<Boolean> {
            val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val cal = java.util.Calendar.getInstance().apply {
                timeInMillis = referenceTimeMillis
                set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.SUNDAY)
            }
            return (0..6).map {
                val key = fmt.format(cal.time)
                cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
                key in completedDates
            }
        }

        /**
         * Counts consecutive completed days ending today (or yesterday if today is not yet completed).
         */
        internal fun computeStreakDays(
            completedDates: Set<String>,
            referenceTimeMillis: Long = System.currentTimeMillis()
        ): Int {
            if (completedDates.isEmpty()) return 0
            val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val cal = java.util.Calendar.getInstance().apply {
                timeInMillis = referenceTimeMillis
            }
            if (fmt.format(cal.time) !in completedDates) {
                cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            }
            var streak = 0
            while (fmt.format(cal.time) in completedDates) {
                streak++
                cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            }
            return streak
        }
    }
}
