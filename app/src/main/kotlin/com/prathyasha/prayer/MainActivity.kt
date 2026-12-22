package com.prathyasha.prayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.ThemeMode
import com.prathyasha.prayer.notifications.ReminderReceiver
import com.prathyasha.prayer.notifications.ReminderScheduler
import com.prathyasha.prayer.ui.HomeScreen
import com.prathyasha.prayer.ui.PrayerDetailScreen
import com.prathyasha.prayer.ui.PrayersScreen
import com.prathyasha.prayer.ui.RosaryScreen
import com.prathyasha.prayer.ui.SettingsScreen
import com.prathyasha.prayer.ui.theme.PrathyashaTheme

private data class NavTab(
    val mlLabel: String,
    val enLabel: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ReminderReceiver.ensureChannel(this)
        ReminderScheduler.syncAll(this)

        val prefs = AppPreferences(this)

        setContent {
            PrathyashaApp(prefs = prefs)
        }
    }
}

@Composable
private fun PrathyashaApp(prefs: AppPreferences) {
    var language by remember { mutableStateOf(prefs.getLanguage()) }
    var themeMode by remember { mutableStateOf(prefs.getThemeMode()) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFontScale()) }
    var bookmarks by remember { mutableStateOf(prefs.getBookmarks()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var activePrayerId by remember { mutableStateOf<String?>(null) }

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val toggleLanguage: () -> Unit = {
        val next = language.toggle()
        language = next
        prefs.setLanguage(next)
    }

    val tabs = remember {
        listOf(
            NavTab("ഹോം", "Home", Icons.Rounded.Home),
            NavTab("പ്രാർത്ഥനകൾ", "Prayers", Icons.AutoMirrored.Rounded.MenuBook),
            NavTab("ജപമാല", "Rosary", Icons.Rounded.Spa),
            NavTab("ക്രമീകരണം", "Settings", Icons.Rounded.Settings)
        )
    }

    PrathyashaTheme(darkTheme = darkTheme) {
        AnimatedContent(
            targetState = activePrayerId,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally(
                        initialOffsetX = { it / 5 },
                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(240))) togetherWith
                        fadeOut(tween(180))
                } else {
                    fadeIn(tween(220)) togetherWith
                        (slideOutHorizontally(
                            targetOffsetX = { it / 5 },
                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                        ) + fadeOut(tween(180)))
                }
            },
            label = "prayer_detail_transition"
        ) { currentPrayerId ->
            val openedPrayer = currentPrayerId?.let { PrathyashaContent.getPrayerById(it) }

            if (openedPrayer != null) {
                BackHandler { activePrayerId = null }
                PrayerDetailScreen(
                    prayer = openedPrayer,
                    language = language,
                    fontScale = fontScale,
                    isBookmarked = openedPrayer.id in bookmarks,
                    onBack = { activePrayerId = null },
                    onToggleLanguage = toggleLanguage,
                    onToggleBookmark = { bookmarks = prefs.toggleBookmark(openedPrayer.id) },
                    onAdjustFontScale = { scale ->
                        fontScale = scale
                        prefs.setFontScale(scale)
                    }
                )
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = { Icon(tab.icon, contentDescription = tab.enLabel) },
                                    label = {
                                        Text(
                                            text = if (language == AppLanguage.ML) tab.mlLabel else tab.enLabel,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(
                                initialOffsetY = { it / 28 },
                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                            )) togetherWith fadeOut(tween(150))
                        },
                        label = "tab_transition"
                    ) { tabIndex ->
                        when (tabIndex) {
                            0 -> HomeScreen(
                                language = language,
                                bookmarks = bookmarks,
                                onToggleLanguage = toggleLanguage,
                                onOpenPrayer = { activePrayerId = it },
                                onNavigateToPrayers = { selectedTab = 1 },
                                onNavigateToRosary = { selectedTab = 2 },
                                contentPadding = innerPadding
                            )
                            1 -> PrayersScreen(
                                language = language,
                                bookmarks = bookmarks,
                                onToggleLanguage = toggleLanguage,
                                onToggleBookmark = { bookmarks = prefs.toggleBookmark(it) },
                                onOpenPrayer = { activePrayerId = it },
                                contentPadding = innerPadding
                            )
                            2 -> RosaryScreen(
                                language = language,
                                onToggleLanguage = toggleLanguage,
                                contentPadding = innerPadding
                            )
                            3 -> SettingsScreen(
                                language = language,
                                themeMode = themeMode,
                                fontScale = fontScale,
                                prefs = prefs,
                                onSelectLanguage = { next ->
                                    language = next
                                    prefs.setLanguage(next)
                                },
                                onSelectThemeMode = { next ->
                                    themeMode = next
                                    prefs.setThemeMode(next)
                                },
                                onChangeFontScale = { scale ->
                                    fontScale = scale
                                    prefs.setFontScale(scale)
                                },
                                contentPadding = innerPadding
                            )
                        }
                    }
                }
            }
        }
    }
}
