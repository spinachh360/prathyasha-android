package com.prathyasha.prayer

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.core.content.ContextCompat
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.LectionaryRepository
import com.prathyasha.prayer.data.PrayerCategory
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.ThemeMode
import com.prathyasha.prayer.notifications.ReminderReceiver
import com.prathyasha.prayer.notifications.ReminderScheduler
import com.prathyasha.prayer.ui.AnimatedSanctuaryNavBar
import com.prathyasha.prayer.ui.AppDestination
import com.prathyasha.prayer.ui.ArtCreditsScreen
import com.prathyasha.prayer.ui.BibleBrowserScreen
import com.prathyasha.prayer.ui.BibleReadingsScreen
import com.prathyasha.prayer.ui.GuidedTourDialog
import com.prathyasha.prayer.ui.HomeScreen
import com.prathyasha.prayer.ui.NavTab
import com.prathyasha.prayer.ui.NotificationPromptDialog
import com.prathyasha.prayer.ui.PrathyashaDrawerSheet
import com.prathyasha.prayer.ui.PrayerDetailScreen
import com.prathyasha.prayer.ui.PrayerNotesScreen
import com.prathyasha.prayer.ui.PrayersScreen
import com.prathyasha.prayer.ui.RosaryScreen
import com.prathyasha.prayer.ui.SanctuaryMotion
import com.prathyasha.prayer.ui.SanctuaryNavigationRail
import com.prathyasha.prayer.ui.SettingsScreen
import com.prathyasha.prayer.ui.VerseCardScreen
import com.prathyasha.prayer.ui.FirstRunLanguageChoice
import com.prathyasha.prayer.ui.SplashScreen
import com.prathyasha.prayer.ui.theme.PrathyashaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = AppPreferences(this)
        ReminderReceiver.ensureChannel(this)
        if (prefs.hasRemindersOptedIn()) {
            ReminderScheduler.syncAll(this)
        }

        setContent {
            PrathyashaApp(
                prefs = prefs,
                onApplySystemBarStyle = { isDark ->
                    val statusStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    val navStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = statusStyle, navigationBarStyle = navStyle)
                }
            )
        }
    }
}

@Composable
private fun PrathyashaApp(
    prefs: AppPreferences,
    onApplySystemBarStyle: (Boolean) -> Unit
) {
    // Preferences-backed UI state lives in AppState (Batch 3 item 15);
    // these delegates keep every call site below unchanged.
    val appState = remember { AppState(prefs) }
    var language by appState.language
    var selectedRite by appState.selectedRite
    var themeMode by appState.themeMode
    var fontScale by appState.fontScale
    var bookmarks by appState.bookmarks
    var prayersGridMode by appState.prayersGridMode
    var splashEnabled by appState.splashEnabled

    // Saveable navigation state survives rotation, folding/unfolding, and process recreation
    var destinationName by rememberSaveable { mutableStateOf(AppDestination.HOME.name) }
    val destination = AppDestination.valueOf(destinationName)
    val setDestination: (AppDestination) -> Unit = { destinationName = it.name }

    var prayerInitialCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val prayerInitialCategory = prayerInitialCategoryName?.let { name ->
        PrayerCategory.entries.firstOrNull { it.name == name }
    }
    val setPrayerInitialCategory: (PrayerCategory?) -> Unit = {
        prayerInitialCategoryName = it?.name
    }

    var prayerInitialSavedOnly by rememberSaveable { mutableStateOf(false) }
    var activePrayerId by rememberSaveable { mutableStateOf<String?>(null) }
    var recentPrayerIds by remember { mutableStateOf(prefs.getRecentPrayerIds()) }
    LaunchedEffect(activePrayerId) {
        activePrayerId?.let { id ->
            prefs.recordRecentPrayer(id)
            recentPrayerIds = prefs.getRecentPrayerIds()
        }
    }
    var cardVerseIndex by rememberSaveable { mutableIntStateOf(0) }

    var bibleTargetBookId by rememberSaveable { mutableStateOf<Int?>(null) }
    var bibleTargetChapter by rememberSaveable { mutableStateOf<Int?>(null) }
    var bibleHighlightFrom by rememberSaveable { mutableStateOf<Int?>(null) }
    var bibleHighlightTo by rememberSaveable { mutableStateOf<Int?>(null) }

    // Splash state: constant Holy Family image with random Bible quote on fresh launch
    var showSplash by rememberSaveable { mutableStateOf(prefs.isSplashEnabled()) }
    var showLanguageChoice by rememberSaveable { mutableStateOf(!prefs.hasChosenLanguage()) }
    val splashVerseIndex by rememberSaveable {
        mutableIntStateOf((PrathyashaContent.dailyVerses.indices).random())
    }
    val splashVerse = PrathyashaContent.dailyVerses[splashVerseIndex]

    val context = LocalContext.current
    var showGuidedTour by rememberSaveable { mutableStateOf(!prefs.hasCompletedGuidedTour()) }
    var showNotificationPrompt by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.optInAndEnableDefaults(context)
            val msg = if (language == AppLanguage.ML) {
                "എല്ലാ പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തലുകളും സജീവമാക്കി"
            } else {
                "All daily reminders enabled"
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        } else {
            prefs.setRemindersOptedIn(false)
            ReminderScheduler.cancelAll(context)
        }
    }

    // Ask about notifications only after the user has opened and closed
    // their first prayer — never on a timer after launch.
    var hasOpenedPrayer by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(activePrayerId) {
        if (activePrayerId != null) {
            hasOpenedPrayer = true
        } else if (hasOpenedPrayer &&
            !showSplash && !showGuidedTour &&
            !prefs.hasAskedNotificationPrompt() && !prefs.hasRemindersOptedIn()
        ) {
            showNotificationPrompt = true
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val closeDrawerAndRun: (() -> Unit) -> Unit = { action ->
        scope.launch {
            drawerState.close()
            action()
        }
    }

    // Light by default; only an explicit user choice enables dark.
    val darkTheme = themeMode == ThemeMode.DARK

    // Keep status bar & navigation bar icon contrast matched to the active in-app theme
    DisposableEffect(darkTheme, showSplash) {
        onApplySystemBarStyle(darkTheme || showSplash)
        onDispose {}
    }

    // Full back navigation: close drawer -> close reader -> return Home
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(enabled = !drawerState.isOpen && activePrayerId == null && destination != AppDestination.HOME) {
        when (destination) {
            AppDestination.ART_CREDITS -> setDestination(AppDestination.SETTINGS)
            AppDestination.BIBLE_READINGS -> setDestination(AppDestination.BIBLE)
            AppDestination.VERSE_CARD -> setDestination(AppDestination.HOME)
            else -> setDestination(AppDestination.HOME)
        }
    }

    val toggleLanguage: () -> Unit = {
        val next = language.toggle()
        language = next
        prefs.setLanguage(next)
    }

    val tabs = remember {
        listOf(
            NavTab("ഹോം", "Home", Icons.Rounded.Home),
            NavTab("ബൈബിൾ", "Bible", Icons.Rounded.AutoStories),
            NavTab("പ്രാർത്ഥന", "Prayers", Icons.AutoMirrored.Rounded.MenuBook),
            NavTab("ജപമാല", "Rosary", Icons.Rounded.Spa, iconRes = R.drawable.ic_rosary_hands)
        )
    }

    val onSelectTab: (Int) -> Unit = { index ->
        when (index) {
            0 -> setDestination(AppDestination.HOME)
            1 -> setDestination(AppDestination.BIBLE)
            2 -> {
                setPrayerInitialCategory(null)
                prayerInitialSavedOnly = false
                setDestination(AppDestination.PRAYERS)
            }
            3 -> setDestination(AppDestination.ROSARY)
        }
    }

    // -1 avoids misleadingly highlighting a bottom tab for drawer-only screens
    val selectedBottomIndex = when (destination) {
        AppDestination.HOME -> 0
        AppDestination.BIBLE -> 1
        AppDestination.BIBLE_READINGS -> 1
        AppDestination.PRAYERS -> 2
        AppDestination.ROSARY -> 3
        AppDestination.SETTINGS -> -1
        AppDestination.ART_CREDITS -> -1
        AppDestination.NOTES -> -1
        AppDestination.VERSE_CARD -> 0
    }

    val isExpandedWidth = LocalConfiguration.current.screenWidthDp >= 600

    PrathyashaTheme(darkTheme = darkTheme, malayalam = language == AppLanguage.ML) {
        // Pre-warm under the splash: parse the lectionary on IO and
        // compose Home underneath, so dismissing the splash reveals a
        // ready screen instead of starting composition from zero.
        LaunchedEffect(Unit) {
            LectionaryRepository.shared(context).preload()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (showSplash) {
                            Modifier.clearAndSetSemantics { }
                        } else {
                            Modifier
                        }
                    )
            ) {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = activePrayerId == null,
                    drawerContent = {
                        PrathyashaDrawerSheet(
                            language = language,
                            currentDestination = destination,
                            selectedRiteTitle = selectedRite.title.get(language),
                            themeMode = themeMode,
                            onSelectThemeMode = { next ->
                                themeMode = next
                                prefs.setThemeMode(next)
                            },
                            onSelectHome = { closeDrawerAndRun { setDestination(AppDestination.HOME) } },
                            onSelectBible = { closeDrawerAndRun { setDestination(AppDestination.BIBLE) } },
                            onSelectBibleReadings = { closeDrawerAndRun { setDestination(AppDestination.BIBLE_READINGS) } },
                            onSelectRosary = { closeDrawerAndRun { setDestination(AppDestination.ROSARY) } },
                            onSelectPrayers = {
                                closeDrawerAndRun {
                                    setPrayerInitialCategory(null)
                                    prayerInitialSavedOnly = false
                                    setDestination(AppDestination.PRAYERS)
                                }
                            },
                            onSelectNovenas = {
                                closeDrawerAndRun {
                                    setPrayerInitialCategory(PrayerCategory.DEVOTIONS)
                                    prayerInitialSavedOnly = false
                                    setDestination(AppDestination.PRAYERS)
                                }
                            },
                            onSelectWayOfCross = {
                                closeDrawerAndRun { activePrayerId = "way_of_the_cross" }
                            },
                            onSelectNotes = { closeDrawerAndRun { setDestination(AppDestination.NOTES) } },
                            onSelectSaved = {
                                closeDrawerAndRun {
                                    setPrayerInitialCategory(null)
                                    prayerInitialSavedOnly = true
                                    setDestination(AppDestination.PRAYERS)
                                }
                            },
                            onSelectSettings = { closeDrawerAndRun { setDestination(AppDestination.SETTINGS) } }
                        )
                    }
                ) {
                    AnimatedContent(
                        targetState = activePrayerId,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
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
                            Row(modifier = Modifier.fillMaxSize()) {
                                if (isExpandedWidth) {
                                    SanctuaryNavigationRail(
                                        tabs = tabs,
                                        selectedIndex = selectedBottomIndex,
                                        language = language,
                                        onSelect = onSelectTab
                                    )
                                }

                                Scaffold(
                                    modifier = Modifier.weight(1f),
                                    containerColor = MaterialTheme.colorScheme.background,
                                    bottomBar = {
                                        if (!isExpandedWidth) {
                                            AnimatedSanctuaryNavBar(
                                                tabs = tabs,
                                                selectedIndex = selectedBottomIndex,
                                                language = language,
                                                onSelect = onSelectTab
                                            )
                                        }
                                    }
                                ) { innerPadding ->
                                    AnimatedContent(
                                        targetState = destination,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.background),
                                        transitionSpec = {
                                            val forward = targetState.ordinal >= initialState.ordinal
                                            val enterSlide = tween<IntOffset>(
                                                durationMillis = SanctuaryMotion.DurationStandard,
                                                easing = SanctuaryMotion.EaseOut
                                            )
                                            val exitSlide = tween<IntOffset>(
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
                                                selectedRite = selectedRite,
                                                bookmarks = bookmarks,
                                                onToggleLanguage = toggleLanguage,
                                                onOpenPrayer = { activePrayerId = it },
                                                onNavigateToPrayers = {
                                                    setPrayerInitialCategory(null)
                                                    prayerInitialSavedOnly = false
                                                    setDestination(AppDestination.PRAYERS)
                                                },
                                                onNavigateToBible = { setDestination(AppDestination.BIBLE_READINGS) },
                                                onNavigateToRosary = { setDestination(AppDestination.ROSARY) },
                                                onShareVerseCard = { index ->
                                                    cardVerseIndex = index
                                                    setDestination(AppDestination.VERSE_CARD)
                                                },
                                                onOpenDrawer = openDrawer,
                                                contentPadding = innerPadding
                                            )
                                            AppDestination.BIBLE -> BibleBrowserScreen(
                                                language = language,
                                                fontScale = fontScale,
                                                onAdjustFontScale = { scale ->
                                                    fontScale = scale
                                                    prefs.setFontScale(scale)
                                                },
                                                onToggleLanguage = toggleLanguage,
                                                onOpenDrawer = openDrawer,
                                                prefs = prefs,
                                                initialBookId = bibleTargetBookId,
                                                initialChapter = bibleTargetChapter,
                                                highlightFrom = bibleHighlightFrom,
                                                highlightTo = bibleHighlightTo,
                                                onClearInitialTarget = {
                                                    bibleTargetBookId = null
                                                    bibleTargetChapter = null
                                                    bibleHighlightFrom = null
                                                    bibleHighlightTo = null
                                                },
                                                onOpenSampleReadings = {
                                                    setDestination(AppDestination.BIBLE_READINGS)
                                                },
                                                contentPadding = innerPadding
                                            )
                                            AppDestination.BIBLE_READINGS -> BibleReadingsScreen(
                                                language = language,
                                                fontScale = fontScale,
                                                selectedRite = selectedRite,
                                                onSelectRite = { rite ->
                                                    selectedRite = rite
                                                    prefs.setLiturgicalRite(rite)
                                                },
                                                onToggleLanguage = toggleLanguage,
                                                onOpenDrawer = openDrawer,
                                                onOpenBiblePassage = { bookId, chapter, verseFrom, verseTo ->
                                                    bibleTargetBookId = bookId
                                                    bibleTargetChapter = chapter
                                                    bibleHighlightFrom = verseFrom
                                                    bibleHighlightTo = verseTo
                                                    setDestination(AppDestination.BIBLE)
                                                },
                                                onOpenNotes = { setDestination(AppDestination.NOTES) },
                                                onOpenBible = { setDestination(AppDestination.BIBLE) },
                                                contentPadding = innerPadding
                                            )
                                            AppDestination.PRAYERS -> PrayersScreen(
                                                language = language,
                                                bookmarks = bookmarks,
                                                initialCategory = prayerInitialCategory,
                                                initialSavedOnly = prayerInitialSavedOnly,
                                                gridMode = prayersGridMode,
                                                onToggleGridMode = {
                                                    prayersGridMode = !prayersGridMode
                                                    prefs.setPrayersGridMode(prayersGridMode)
                                                },
                                                onToggleLanguage = toggleLanguage,
                                                onToggleBookmark = { bookmarks = prefs.toggleBookmark(it) },
                                                onOpenPrayer = { activePrayerId = it },
                                                onOpenDrawer = openDrawer,
                                                recentPrayerIds = recentPrayerIds,
                                                contentPadding = innerPadding
                                            )
                                            AppDestination.ROSARY -> RosaryScreen(
                                                language = language,
                                                fontScale = fontScale,
                                                prefs = prefs,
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
                                                splashEnabled = splashEnabled,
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
                                                onToggleSplashEnabled = { enabled ->
                                                    splashEnabled = enabled
                                                    prefs.setSplashEnabled(enabled)
                                                },
                                                onOpenArtCredits = { setDestination(AppDestination.ART_CREDITS) },
                                                onShowTourAgain = {
                                                    prefs.setGuidedTourCompleted(false)
                                                    showGuidedTour = true
                                                },
                                                onOpenDrawer = openDrawer,
                                                contentPadding = innerPadding
                                            )
                                            AppDestination.VERSE_CARD -> VerseCardScreen(
                                                verse = PrathyashaContent.dailyVerses[
                                                    cardVerseIndex.coerceIn(
                                                        PrathyashaContent.dailyVerses.indices
                                                    )
                                                ],
                                                language = language,
                                                onBack = { setDestination(AppDestination.HOME) },
                                                contentPadding = innerPadding
                                            )
                                            AppDestination.ART_CREDITS -> ArtCreditsScreen(
                                                language = language,
                                                onBack = { setDestination(AppDestination.SETTINGS) },
                                                onToggleLanguage = toggleLanguage,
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
            AnimatedVisibility(
                visible = showSplash && !showLanguageChoice,
                enter = fadeIn(tween(1)),
                exit = fadeOut(tween(420, easing = FastOutSlowInEasing))
            ) {
                SplashScreen(
                    verse = splashVerse,
                    language = language,
                    onDismiss = { showSplash = false }
                )
            }
            if (showLanguageChoice) {
                FirstRunLanguageChoice(
                    onChoose = { chosen ->
                        language = chosen
                        prefs.setLanguage(chosen)
                        showLanguageChoice = false
                    }
                )
            }
        }

        if (!showSplash && !showLanguageChoice && showGuidedTour) {
            GuidedTourDialog(
                language = language,
                onFinish = {
                    showGuidedTour = false
                    prefs.setGuidedTourCompleted(true)
                },
                onDismiss = {
                    // Outside tap: hide for this session only, tour stays
                    // uncompleted and can be reopened from Settings.
                    showGuidedTour = false
                }
            )
        }

        if (showNotificationPrompt) {
            NotificationPromptDialog(
                language = language,
                onEnable = {
                    showNotificationPrompt = false
                    prefs.setNotificationPromptHandled(true)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            prefs.setNotificationPermissionRequested()
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            ReminderScheduler.optInAndEnableDefaults(context)
                        }
                    } else {
                        ReminderScheduler.optInAndEnableDefaults(context)
                        val msg = if (language == AppLanguage.ML) {
                            "പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തലുകൾ സജീവമാക്കി"
                        } else {
                            "Daily prayer reminders enabled"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = {
                    showNotificationPrompt = false
                    prefs.setNotificationPromptHandled(true)
                    prefs.setRemindersOptedIn(false)
                    ReminderScheduler.cancelAll(context)
                }
            )
        }
    }
}
