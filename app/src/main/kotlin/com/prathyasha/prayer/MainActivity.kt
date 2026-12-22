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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.PrayerCategory
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.ThemeMode
import com.prathyasha.prayer.notifications.ReminderReceiver
import com.prathyasha.prayer.notifications.ReminderScheduler
import com.prathyasha.prayer.ui.BibleReadingsScreen
import com.prathyasha.prayer.ui.HomeScreen
import com.prathyasha.prayer.ui.PrayerDetailScreen
import com.prathyasha.prayer.ui.PrayerNotesScreen
import com.prathyasha.prayer.ui.PrayersScreen
import com.prathyasha.prayer.ui.SanctuaryMotion
import com.prathyasha.prayer.ui.RosaryScreen
import com.prathyasha.prayer.ui.SettingsScreen
import com.prathyasha.prayer.ui.SplashScreen
import com.prathyasha.prayer.ui.theme.PrathyashaTheme
import kotlinx.coroutines.launch

private data class NavTab(
    val mlLabel: String,
    val enLabel: String,
    val icon: ImageVector
)

private enum class AppDestination {
    HOME,
    BIBLE,
    PRAYERS,
    ROSARY,
    SETTINGS,
    NOTES
}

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
    var selectedRite by remember { mutableStateOf(prefs.getLiturgicalRite()) }
    var themeMode by remember { mutableStateOf(prefs.getThemeMode()) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFontScale()) }
    var bookmarks by remember { mutableStateOf(prefs.getBookmarks()) }

    var destination by remember { mutableStateOf(AppDestination.HOME) }
    var prayerInitialCategory by remember { mutableStateOf<PrayerCategory?>(null) }
    var prayerInitialSavedOnly by remember { mutableStateOf(false) }
    var activePrayerId by remember { mutableStateOf<String?>(null) }

    // Splash state: constant Holy Family image with random Bible quote on every launch
    var showSplash by remember { mutableStateOf(true) }
    val splashVerse = remember { PrathyashaContent.dailyVerses.random() }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val closeDrawerAndRun: (() -> Unit) -> Unit = { action ->
        scope.launch {
            drawerState.close()
            action()
        }
    }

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
            NavTab("വായന", "Bible", Icons.Rounded.AutoStories),
            NavTab("പ്രാർത്ഥന", "Prayers", Icons.AutoMirrored.Rounded.MenuBook),
            NavTab("ജപമാല", "Rosary", Icons.Rounded.Spa),
            NavTab("ക്രമീകരണം", "Settings", Icons.Rounded.Settings)
        )
    }

    val selectedBottomIndex = when (destination) {
        AppDestination.HOME -> 0
        AppDestination.BIBLE -> 1
        AppDestination.PRAYERS -> 2
        AppDestination.ROSARY -> 3
        AppDestination.SETTINGS -> 4
        AppDestination.NOTES -> 2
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
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = activePrayerId == null,
                    drawerContent = {
                        PrathyashaDrawerSheet(
                            language = language,
                            currentDestination = destination,
                            selectedRiteTitle = selectedRite.title.get(language),
                            onSelectHome = {
                                closeDrawerAndRun { destination = AppDestination.HOME }
                            },
                            onSelectBible = {
                                closeDrawerAndRun { destination = AppDestination.BIBLE }
                            },
                            onSelectRosary = {
                                closeDrawerAndRun { destination = AppDestination.ROSARY }
                            },
                            onSelectPrayers = {
                                closeDrawerAndRun {
                                    prayerInitialCategory = null
                                    prayerInitialSavedOnly = false
                                    destination = AppDestination.PRAYERS
                                }
                            },
                            onSelectNovenas = {
                                closeDrawerAndRun {
                                    prayerInitialCategory = PrayerCategory.DEVOTIONS
                                    prayerInitialSavedOnly = false
                                    destination = AppDestination.PRAYERS
                                }
                            },
                            onSelectWayOfCross = {
                                closeDrawerAndRun { activePrayerId = "way_of_the_cross" }
                            },
                            onSelectNotes = {
                                closeDrawerAndRun { destination = AppDestination.NOTES }
                            },
                            onSelectSaved = {
                                closeDrawerAndRun {
                                    prayerInitialCategory = null
                                    prayerInitialSavedOnly = true
                                    destination = AppDestination.PRAYERS
                                }
                            },
                            onSelectSettings = {
                                closeDrawerAndRun { destination = AppDestination.SETTINGS }
                            }
                        )
                    }
                ) {
                    AnimatedContent(
                        targetState = activePrayerId,
                        transitionSpec = {
                            if (targetState != null) {
                                (slideInHorizontally(
                                    initialOffsetX = { it / 6 },
                                    animationSpec = tween(
                                        durationMillis = SanctuaryMotion.DurationEnter,
                                        easing = SanctuaryMotion.EaseOut
                                    )
                                ) + fadeIn(tween(200, easing = SanctuaryMotion.EaseOut))) togetherWith
                                    fadeOut(tween(SanctuaryMotion.DurationQuick, easing = SanctuaryMotion.EaseOut))
                            } else {
                                fadeIn(tween(190, easing = SanctuaryMotion.EaseOut)) togetherWith
                                    (slideOutHorizontally(
                                        targetOffsetX = { it / 6 },
                                        animationSpec = tween(
                                            durationMillis = SanctuaryMotion.DurationExit,
                                            easing = SanctuaryMotion.EaseOut
                                        )
                                    ) + fadeOut(tween(140, easing = SanctuaryMotion.EaseOut)))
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
                                        selectedIndex = selectedBottomIndex,
                                        language = language,
                                        onSelect = { index ->
                                            when (index) {
                                                0 -> destination = AppDestination.HOME
                                                1 -> destination = AppDestination.BIBLE
                                                2 -> {
                                                    prayerInitialCategory = null
                                                    prayerInitialSavedOnly = false
                                                    destination = AppDestination.PRAYERS
                                                }
                                                3 -> destination = AppDestination.ROSARY
                                                4 -> destination = AppDestination.SETTINGS
                                            }
                                        }
                                    )
                                }
                            ) { innerPadding ->
                                AnimatedContent(
                                    targetState = destination,
                                    transitionSpec = {
                                        val forward = targetState.ordinal >= initialState.ordinal
                                        val enterSlide = tween<androidx.compose.ui.unit.IntOffset>(
                                            durationMillis = SanctuaryMotion.DurationStandard,
                                            easing = SanctuaryMotion.EaseOut
                                        )
                                        val exitSlide = tween<androidx.compose.ui.unit.IntOffset>(
                                            durationMillis = SanctuaryMotion.DurationQuick,
                                            easing = SanctuaryMotion.EaseOut
                                        )
                                        (slideInHorizontally(enterSlide) { w -> if (forward) w / 18 else -w / 18 } +
                                            fadeIn(tween(190, easing = SanctuaryMotion.EaseOut))) togetherWith
                                            (slideOutHorizontally(exitSlide) { w -> if (forward) -w / 18 else w / 18 } +
                                                fadeOut(tween(130, easing = SanctuaryMotion.EaseOut)))
                                    },
                                    label = "destination_transition"
                                ) { currentDest ->
                                    when (currentDest) {
                                        AppDestination.HOME -> HomeScreen(
                                            language = language,
                                            bookmarks = bookmarks,
                                            onToggleLanguage = toggleLanguage,
                                            onOpenPrayer = { activePrayerId = it },
                                            onNavigateToPrayers = {
                                                prayerInitialCategory = null
                                                prayerInitialSavedOnly = false
                                                destination = AppDestination.PRAYERS
                                            },
                                            onNavigateToBible = { destination = AppDestination.BIBLE },
                                            onNavigateToRosary = { destination = AppDestination.ROSARY },
                                            onOpenDrawer = openDrawer,
                                            contentPadding = innerPadding
                                        )
                                        AppDestination.BIBLE -> BibleReadingsScreen(
                                            language = language,
                                            selectedRite = selectedRite,
                                            onSelectRite = { rite ->
                                                selectedRite = rite
                                                prefs.setLiturgicalRite(rite)
                                            },
                                            onToggleLanguage = toggleLanguage,
                                            onOpenDrawer = openDrawer,
                                            contentPadding = innerPadding
                                        )
                                        AppDestination.PRAYERS -> PrayersScreen(
                                            language = language,
                                            bookmarks = bookmarks,
                                            initialCategory = prayerInitialCategory,
                                            initialSavedOnly = prayerInitialSavedOnly,
                                            onToggleLanguage = toggleLanguage,
                                            onToggleBookmark = { bookmarks = prefs.toggleBookmark(it) },
                                            onOpenPrayer = { activePrayerId = it },
                                            onOpenDrawer = openDrawer,
                                            contentPadding = innerPadding
                                        )
                                        AppDestination.ROSARY -> RosaryScreen(
                                            language = language,
                                            onToggleLanguage = toggleLanguage,
                                            onOpenDrawer = openDrawer,
                                            contentPadding = innerPadding
                                        )
                                        AppDestination.NOTES -> PrayerNotesScreen(
                                            language = language,
                                            prefs = prefs,
                                            onOpenDrawer = openDrawer,
                                            contentPadding = innerPadding
                                        )
                                        AppDestination.SETTINGS -> SettingsScreen(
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
                                            onOpenDrawer = openDrawer,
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
}

@Composable
private fun PrathyashaDrawerSheet(
    language: AppLanguage,
    currentDestination: AppDestination,
    selectedRiteTitle: String,
    onSelectHome: () -> Unit,
    onSelectBible: () -> Unit,
    onSelectRosary: () -> Unit,
    onSelectPrayers: () -> Unit,
    onSelectNovenas: () -> Unit,
    onSelectWayOfCross: () -> Unit,
    onSelectNotes: () -> Unit,
    onSelectSaved: () -> Unit,
    onSelectSettings: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.width(304.dp)
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // Drawer Banner Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1B4332), Color(0xFF2D6A4F))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 28.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.thumb_holy_family),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = if (language == AppLanguage.ML) "പ്രത്യാശ" else "Prathyasha",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFFAF6EE),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "നിത്യപ്രത്യാശയുടെ കൂട്ടാളി"
                            } else {
                                "Ad-free Catholic companion"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFD6EADF)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            DrawerRowItem(
                label = if (language == AppLanguage.ML) "ഇന്നത്തെ വെളിച്ചം (ഹോം)" else "Today's Light (Home)",
                icon = Icons.Rounded.AutoAwesome,
                selected = currentDestination == AppDestination.HOME,
                onClick = onSelectHome
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "ബൈബിൾ വായന ($selectedRiteTitle)" else "Bible Readings ($selectedRiteTitle)",
                icon = Icons.Rounded.AutoStories,
                selected = currentDestination == AppDestination.BIBLE,
                onClick = onSelectBible
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "ജപമാലകൾ" else "Holy Rosary",
                icon = Icons.Rounded.Spa,
                selected = currentDestination == AppDestination.ROSARY,
                onClick = onSelectRosary
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            DrawerRowItem(
                label = if (language == AppLanguage.ML) "എല്ലാ പ്രാർത്ഥനകളും" else "All Prayers",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                selected = currentDestination == AppDestination.PRAYERS,
                onClick = onSelectPrayers
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "നൊവേനകളും ഭക്തികൃത്യങ്ങളും" else "Novenas & Devotions",
                icon = Icons.Rounded.Church,
                selected = false,
                onClick = onSelectNovenas
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "കുരിശിന്റെ വഴി (14 സ്ഥലങ്ങൾ)" else "Way of the Cross",
                icon = Icons.Rounded.Favorite,
                selected = false,
                onClick = onSelectWayOfCross
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            DrawerRowItem(
                label = if (language == AppLanguage.ML) "പ്രാർത്ഥനാ കുറിപ്പ്" else "Prayer Intentions",
                icon = Icons.Rounded.EditNote,
                selected = currentDestination == AppDestination.NOTES,
                onClick = onSelectNotes
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "പ്രിയപ്പെട്ടത്" else "Saved Prayers",
                icon = Icons.Rounded.Bookmark,
                selected = false,
                onClick = onSelectSaved
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "ക്രമീകരണങ്ങൾ" else "Settings",
                icon = Icons.Rounded.Settings,
                selected = currentDestination == AppDestination.SETTINGS,
                onClick = onSelectSettings
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DrawerRowItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp)) },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary
        )
    )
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
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabWidth = maxWidth / tabs.size
                val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }
                val indicatorOffsetPx by animateFloatAsState(
                    targetValue = tabWidthPx * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "nav_sliding_pill"
                )

                // Gliding pill highlight behind active tab icon (GPU translationX — skips relayout)
                Box(
                    modifier = Modifier
                        .graphicsLayer { translationX = indicatorOffsetPx }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(29.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedIndex == index
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 0.96f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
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
                            animationSpec = tween(160, easing = SanctuaryMotion.EaseOut),
                            label = "nav_tint_$index"
                        )
                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(160, easing = SanctuaryMotion.EaseOut),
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
                                modifier = Modifier.height(29.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.enLabel,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(21.dp)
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
