package com.prathyasha.prayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.prathyasha.prayer.ui.SplashScreen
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

    // Splash state: picks a random Bible quote every time the app opens
    var showSplash by remember { mutableStateOf(true) }
    val splashVerse = remember { PrathyashaContent.dailyVerses.random() }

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
            targetState = showSplash,
            transitionSpec = {
                fadeIn(tween(420, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(520, easing = FastOutSlowInEasing))
            },
            label = "splash_transition"
        ) { isSplashVisible ->
            if (isSplashVisible) {
                SplashScreen(
                    verse = splashVerse,
                    language = language,
                    onDismiss = { showSplash = false }
                )
            } else {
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
                                AnimatedSanctuaryNavBar(
                                    tabs = tabs,
                                    selectedIndex = selectedTab,
                                    language = language,
                                    onSelect = { selectedTab = it }
                                )
                            }
                        ) { innerPadding ->
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    val forward = targetState > initialState
                                    val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                                        durationMillis = 280,
                                        easing = FastOutSlowInEasing
                                    )
                                    (slideInHorizontally(slideSpec) { w -> if (forward) w / 12 else -w / 12 } +
                                        fadeIn(tween(240))) togetherWith
                                        (slideOutHorizontally(slideSpec) { w -> if (forward) -w / 12 else w / 12 } +
                                            fadeOut(tween(180)))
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
    }
}

@Composable
private fun AnimatedSanctuaryNavBar(
    tabs: List<NavTab>,
    selectedIndex: Int,
    language: AppLanguage,
    onSelect: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                val tabWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "nav_sliding_pill"
                )

                // Gliding pill highlight behind the active tab icon
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(30.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                }

                // Tab items
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedIndex == index
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.12f else 0.96f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "nav_icon_scale_$index"
                        )
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(220),
                            label = "nav_tint_$index"
                        )
                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(220),
                            label = "nav_label_$index"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (!isSelected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelect(index)
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier.height(30.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.enLabel,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (language == AppLanguage.ML) tab.mlLabel else tab.enLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
