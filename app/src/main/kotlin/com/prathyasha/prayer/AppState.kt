package com.prathyasha.prayer

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import com.prathyasha.prayer.data.AppPreferences

/**
 * Small holder for the preferences-backed UI state that PrathyashaApp
 * used to declare inline (Batch 3 item 15 pure refactor).
 *
 * Each field is the exact same snapshot state object the composable
 * previously created with `remember { mutableStateOf(prefs.…) }`, seeded
 * from the same preference read, so behaviour is unchanged. Navigation,
 * splash, tour and other `rememberSaveable` state intentionally stays in
 * PrathyashaApp: moving saveable state into a plain holder would change
 * its save/restore semantics.
 */
internal class AppState(prefs: AppPreferences) {
    val language = mutableStateOf(prefs.getLanguage())
    val selectedRite = mutableStateOf(prefs.getLiturgicalRite())
    val themeMode = mutableStateOf(prefs.getThemeMode())
    val fontScale = mutableFloatStateOf(prefs.getFontScale())
    val bookmarks = mutableStateOf(prefs.getBookmarks())
    val prayersGridMode = mutableStateOf(prefs.isPrayersGridMode())
    val splashEnabled = mutableStateOf(prefs.isSplashEnabled())
}
