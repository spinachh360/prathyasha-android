package com.prathyasha.prayer.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.RosaryMysterySet
import com.prathyasha.prayer.data.RosaryProgress
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.DarkSacredGold
import com.prathyasha.prayer.ui.theme.ForestBannerDark
import com.prathyasha.prayer.ui.theme.ForestDeep
import com.prathyasha.prayer.ui.theme.ForestMid
import com.prathyasha.prayer.ui.theme.ForestOverlayScrim
import com.prathyasha.prayer.ui.theme.ForestPillDark
import com.prathyasha.prayer.ui.theme.ForestPrimaryContainer
import com.prathyasha.prayer.ui.theme.GoldAmber
import com.prathyasha.prayer.ui.theme.GoldGlow

internal data class RosaryStepItem(
    val sectionLabel: LocalizedText,
    val beadLabel: LocalizedText,
    val prayerId: String,
    val decadeNumber: Int = 0, // 0 = Opening/Closing, 1..5 = Decade
    val beadInDecade: Int = 0  // 1..10 for Hail Mary beads
)

internal fun buildRosarySteps(): List<RosaryStepItem> {
    val steps = mutableListOf<RosaryStepItem>()
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("കുരിശടയാളം", "Sign of the Cross"), "sign_of_cross"))
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("വിശ്വാസപ്രമാണം", "Apostles' Creed"), "creed"))
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("സ്വർഗ്ഗസ്ഥനായ പിതാവേ", "Our Father"), "our_father"))
    for (i in 1..3) {
        steps.add(
            RosaryStepItem(
                LocalizedText("ആരംഭം", "Opening"),
                LocalizedText("നന്മ നിറഞ്ഞ മറിയമേ ($i/3)", "Hail Mary ($i/3)"),
                "hail_mary"
            )
        )
    }
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("ത്രിത്വസ്തുതി", "Glory Be"), "glory_be"))

    for (decade in 1..5) {
        val label = LocalizedText("രഹസ്യം $decade", "Decade $decade")
        steps.add(RosaryStepItem(label, LocalizedText("സ്വർഗ്ഗസ്ഥനായ പിതാവേ", "Our Father"), "our_father", decade, 0))
        for (bead in 1..10) {
            steps.add(
                RosaryStepItem(
                    label,
                    LocalizedText("നന്മ നിറഞ്ഞ മറിയമേ ($bead/10)", "Hail Mary ($bead/10)"),
                    "hail_mary",
                    decade,
                    bead
                )
            )
        }
        steps.add(RosaryStepItem(label, LocalizedText("ത്രിത്വസ്തുതി", "Glory Be"), "glory_be", decade, 10))
        steps.add(RosaryStepItem(label, LocalizedText("ഫാത്തിമ ജപം", "Fatima Prayer"), "fatima_prayer", decade, 10))
    }

    steps.add(RosaryStepItem(LocalizedText("സമാപനം", "Closing"), LocalizedText("പരിശുദ്ധ രാജ്ഞീ", "Hail, Holy Queen"), "hail_holy_queen"))
    steps.add(RosaryStepItem(LocalizedText("സമാപനം", "Closing"), LocalizedText("കുരിശടയാളം", "Sign of the Cross"), "sign_of_cross"))
    return steps
}

@Composable
fun RosaryScreen(
    language: AppLanguage,
    fontScale: Float = 1f,
    onToggleLanguage: () -> Unit,
    onOpenDrawer: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    prefs: AppPreferences? = null
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val resolvedPrefs = remember(prefs, context) { prefs ?: AppPreferences(context) }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Rosary Hub/Guided, 1 = Quick Counter
    var inGuidedReader by rememberSaveable { mutableStateOf(false) }
    var showMeditativeOverlay by rememberSaveable { mutableStateOf(false) }
    var showGuidePopup by rememberSaveable { mutableStateOf(false) }
    var showCompletedDialog by rememberSaveable { mutableStateOf(false) }
    var useScrollReader by rememberSaveable { mutableStateOf(true) }

    val todayMystery = remember { PrathyashaContent.getTodayMysterySet() }
    var mysterySet by rememberSaveable { mutableStateOf(todayMystery) }
    val steps = remember { buildRosarySteps() }
    var currentStepIndex by rememberSaveable { mutableIntStateOf(0) }
    var meditativeInitialDecade by rememberSaveable { mutableIntStateOf(0) }
    var meditativeInitialPhase by rememberSaveable { mutableIntStateOf(0) }
    var savedProgress by remember { mutableStateOf(resolvedPrefs.getRosaryProgress()) }

    // Streak & completion state
    var completedToday by remember { mutableStateOf(resolvedPrefs.isRosaryCompletedToday()) }
    var lastCompletedTime by remember { mutableStateOf(resolvedPrefs.getRosaryLastCompletedTime()) }
    var weekCompletion by remember { mutableStateOf(resolvedPrefs.getCurrentWeekRosaryCompletion()) }
    var streakDays by remember { mutableIntStateOf(resolvedPrefs.getRosaryStreakDays()) }

    var quickCount by rememberSaveable { mutableIntStateOf(0) }
    var quickTarget by rememberSaveable { mutableIntStateOf(10) }

    KeepScreenOn()

    LaunchedEffect(inGuidedReader, currentStepIndex, mysterySet, showMeditativeOverlay) {
        if (inGuidedReader && !showMeditativeOverlay && currentStepIndex > 0) {
            val step = steps[currentStepIndex]
            resolvedPrefs.saveRosaryProgress(
                mysterySetName = mysterySet.name,
                decadeNumber = step.decadeNumber,
                beadInDecade = step.beadInDecade,
                stepIndex = currentStepIndex,
                phase = 0,
                isMeditative = false
            )
            savedProgress = RosaryProgress(
                mysterySetName = mysterySet.name,
                decadeNumber = step.decadeNumber,
                beadInDecade = step.beadInDecade,
                stepIndex = currentStepIndex,
                phase = 0,
                isMeditative = false
            )
        }
    }

    val markCompletedAndCelebrate: () -> Unit = {
        val timeText = resolvedPrefs.markRosaryCompletedToday()
        completedToday = true
        lastCompletedTime = timeText
        weekCompletion = resolvedPrefs.getCurrentWeekRosaryCompletion()
        streakDays = resolvedPrefs.getRosaryStreakDays()
        savedProgress = null
        meditativeInitialDecade = 0
        meditativeInitialPhase = 0
        showMeditativeOverlay = false
        showCompletedDialog = true
    }

    val jumpToSection: (Int) -> Unit = { section ->
        // 0 = Begin, 1..5 = Decade, 6 = End
        val targetIndex = when (section) {
            0 -> 0
            in 1..5 -> steps.indexOfFirst { it.decadeNumber == section }.coerceAtLeast(0)
            else -> steps.indexOfFirst { it.prayerId == "hail_holy_queen" }.coerceAtLeast(0)
        }
        currentStepIndex = targetIndex
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (selectedTab == 0 && inGuidedReader) {
                    IconButton(
                        onClick = { inGuidedReader = false },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = LocalizedText("ജപമാല ഹബ്ബിലേക്ക് മടങ്ങുക", "Back to Rosary Hub").get(language)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = LocalizedText("മെനു", "Menu").get(language)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(2.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.ML) "ജപമാല" else "Holy Rosary",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics { heading() },
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mysterySet.title.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            LanguageTogglePill(
                language = language,
                onToggle = onToggleLanguage,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                activeColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Tabs (hidden only while reading inside guided stepper so reader has maximum calm space)
        if (!inGuidedReader) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(if (language == AppLanguage.ML) "ജപമാല" else "Guided Rosary") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(if (language == AppLanguage.ML) "കൗണ്ടർ" else "Quick Counter") }
                )
            }
        }

        if (selectedTab == 0 && !inGuidedReader) {
            // ===== ROSARY HUB =====
            val todayDateLabel = remember(language) {
                val pattern = if (language == AppLanguage.ML) "EEEE, dd MMM" else "EEEE, MMM d"
                SimpleDateFormat(pattern, Locale.ENGLISH).format(Date())
            }
            val weekDoneCount = weekCompletion.count { it }
            val todayWeekdayIndex = remember {
                (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Resume in-progress Rosary card (after process death or leaving mid-prayer)
                val progress = savedProgress
                if (progress != null) {
                    val resumeSet = RosaryMysterySet.entries.firstOrNull { it.name == progress.mysterySetName }
                    if (resumeSet != null) {
                        val positionLabel = when {
                            progress.decadeNumber in 1..5 && progress.beadInDecade in 1..10 -> {
                                if (language == AppLanguage.ML) {
                                    "രഹസ്യം ${progress.decadeNumber} • മണി ${progress.beadInDecade}/10"
                                } else {
                                    "Decade ${progress.decadeNumber} • Bead ${progress.beadInDecade}/10"
                                }
                            }
                            progress.decadeNumber in 1..5 -> {
                                if (language == AppLanguage.ML) {
                                    "രഹസ്യം ${progress.decadeNumber}"
                                } else {
                                    "Decade ${progress.decadeNumber}"
                                }
                            }
                            progress.stepIndex >= steps.indexOfFirst { it.prayerId == "hail_holy_queen" }.coerceAtLeast(0) -> {
                                if (language == AppLanguage.ML) "സമാപന പ്രാർത്ഥനകൾ" else "Closing Prayers"
                            }
                            else -> {
                                if (language == AppLanguage.ML) "ആരംഭ പ്രാർത്ഥനകൾ" else "Opening Prayers"
                            }
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (language == AppLanguage.ML) {
                                        "തുടരാൻ ബാക്കിയുള്ള ജപമാല"
                                    } else {
                                        "Resume Rosary"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = resumeSet.title.get(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = positionLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {
                                            mysterySet = resumeSet
                                            currentStepIndex = progress.stepIndex.coerceIn(0, steps.lastIndex)
                                            if (progress.isMeditative) {
                                                meditativeInitialDecade = (progress.decadeNumber - 1).coerceIn(0, 4)
                                                meditativeInitialPhase = progress.phase.coerceIn(0, 13)
                                                showMeditativeOverlay = true
                                            } else {
                                                inGuidedReader = true
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.ML) "തുടരുക" else "Resume",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            resolvedPrefs.clearRosaryProgress()
                                            savedProgress = null
                                        }
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.ML) "ഒഴിവാക്കുക" else "Dismiss",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Today's Mystery Hero Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                        ) {
                            Image(
                                painter = painterResource(id = todayMystery.artworkRes()),
                                contentDescription = todayMystery.title.get(language),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.25f),
                                                Color.Transparent,
                                                ForestDeep.copy(alpha = 0.65f)
                                            )
                                        )
                                    )
                            )

                            // Status pill (top-left)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (completedToday) ForestMid else Color.Black.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (completedToday) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = if (completedToday) {
                                            val suffix = lastCompletedTime?.let { " • $it" }.orEmpty()
                                            if (language == AppLanguage.ML) "ചൊല്ലി$suffix" else "Prayed$suffix"
                                        } else {
                                            if (language == AppLanguage.ML) "ഇന്ന് ചൊല്ലിയിട്ടില്ല" else "Not prayed yet"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Streak badge (top-right)
                            if (streakDays > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = GoldAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "$streakDays",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Text(
                                text = todayDateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = CreamBackground.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            )
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (language == AppLanguage.ML) "ഇന്നത്തെ രഹസ്യങ്ങൾ" else "Today's Mysteries",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = todayMystery.title.get(language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        mysterySet = todayMystery
                                        currentStepIndex = 0
                                        inGuidedReader = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.ML) {
                                            if (completedToday) "വീണ്ടും ചൊല്ലുക" else "ജപമാല ചൊല്ലുക"
                                        } else {
                                            if (completedToday) "Pray Again" else "Pray Rosary"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        mysterySet = todayMystery
                                        meditativeInitialDecade = 0
                                        meditativeInitialPhase = 0
                                        showMeditativeOverlay = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (language == AppLanguage.ML) "ധ്യാന മോഡ്" else "Focus Mode",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Weekly Rosary Streak Tracker Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ഈ ആഴ്ച: $weekDoneCount / 7"
                                } else {
                                    "This week: $weekDoneCount of 7"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (language == AppLanguage.ML) "ദൈനംദിന പതിവ്" else "Weekly Tracker",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        val dayLetters = listOf("S", "M", "T", "W", "T", "F", "S")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            dayLetters.forEachIndexed { idx, letter ->
                                val done = weekCompletion.getOrElse(idx) { false }
                                val isToday = idx == todayWeekdayIndex
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (done) MaterialTheme.colorScheme.primary else Color.Transparent
                                            )
                                            .border(
                                                width = if (isToday) 2.dp else 1.2.dp,
                                                color = when {
                                                    done -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                                    else -> MaterialTheme.colorScheme.outlineVariant
                                                },
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (done) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2x2 Sacred Artwork Mystery Grid
                Text(
                    text = if (language == AppLanguage.ML) "രഹസ്യങ്ങൾ തിരഞ്ഞെടുക്കുക" else "Choose Mysteries",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                val sets = RosaryMysterySet.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (col in 0..1) {
                                val set = sets[row * 2 + col]
                                val isTodaySet = set == todayMystery
                                MysteryGridCard(
                                    mysterySet = set,
                                    language = language,
                                    isToday = isTodaySet,
                                    completedToday = isTodaySet && completedToday,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        mysterySet = set
                                        currentStepIndex = 0
                                        inGuidedReader = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Compact tap card: How to use Rosary / Japamala properly
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .smoothClickable(pressedScale = 0.975f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showGuidePopup = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ജപമാല ചൊല്ലേണ്ട വിധം"
                                } else {
                                    "How to Use Rosary Properly"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ഈശോയുടെ തിരുമുഖ ജപമാല"
                                } else {
                                    "Holy Face Rosary / Japamala guide"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (language == AppLanguage.ML) "കാണാൻ തൊടുക" else "Tap to see",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 0 && inGuidedReader) {
            // ===== GUIDED ROSARY READER WITH BEGIN · 1–5 · END STEPPER =====
            val currentStep = steps[currentStepIndex]
            val activePrayer = remember(currentStep.prayerId) {
                PrathyashaContent.getPrayerById(currentStep.prayerId)
            }
            val activeMystery = if (currentStep.decadeNumber in 1..5) {
                mysterySet.mysteries[currentStep.decadeNumber - 1]
            } else null

            val activeSectionIndex = when {
                currentStep.prayerId == "hail_holy_queen" || (currentStepIndex == steps.lastIndex) -> 6
                currentStep.decadeNumber in 1..5 -> currentStep.decadeNumber
                else -> 0
            }

            val animatedProgress by animateFloatAsState(
                targetValue = (currentStepIndex + 1).toFloat() / steps.size.toFloat(),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "rosary_progress"
            )

            if (useScrollReader) {
                RosaryScrollReader(
                    language = language,
                    mysterySet = mysterySet,
                    steps = steps,
                    currentStepIndex = currentStepIndex,
                    bottomPadding = contentPadding.calculateBottomPadding(),
                    onStepChange = { currentStepIndex = it },
                    onOpenImmersive = { decadeIdx, phase ->
                        meditativeInitialDecade = decadeIdx
                        meditativeInitialPhase = phase
                        showMeditativeOverlay = true
                    },
                    onComplete = markCompletedAndCelebrate,
                    onUseClassicReader = { useScrollReader = false }
                )
            } else Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Begin · 1 · 2 · 3 · 4 · 5 · End pill stepper
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val items = listOf(
                        0 to (if (language == AppLanguage.ML) "ആരംഭം" else "Begin"),
                        1 to "1",
                        2 to "2",
                        3 to "3",
                        4 to "4",
                        5 to "5",
                        6 to (if (language == AppLanguage.ML) "സമാപനം" else "End")
                    )
                    items(items.size) { i ->
                        val (secId, label) = items[i]
                        val selected = activeSectionIndex == secId
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                            animationSpec = tween(180, easing = SanctuaryMotion.EaseOut),
                            label = "stepper_bg_$secId"
                        )
                        val fgColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(180, easing = SanctuaryMotion.EaseOut),
                            label = "stepper_fg_$secId"
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = bgColor,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .smoothClickable(pressedScale = 0.94f) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    jumpToSection(secId)
                                }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fgColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Focus / Meditative Mode banner button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ForestBannerDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .smoothClickable(pressedScale = 0.975f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            meditativeInitialDecade = (steps[currentStepIndex].decadeNumber - 1).coerceIn(0, 4)
                            meditativeInitialPhase = 0
                            showMeditativeOverlay = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GoldGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ധ്യാനാത്മകമായി ജപമാല പ്രാർത്ഥിക്കുക"
                                } else {
                                    "Open Meditative Bead Ring Mode"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = CreamBackground,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.OpenInFull,
                            contentDescription = null,
                            tint = GoldGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Tactile Bead Circle with custom praying-hands rosary icon + golden tap ripple FX
                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val goldColor = MaterialTheme.colorScheme.tertiary
                val ringRipple = remember { Animatable(1f) }
                val ringScope = androidx.compose.runtime.rememberCoroutineScope()

                Box(
                    modifier = Modifier
                        .size(212.dp)
                        .clip(CircleShape)
                        .smoothClickable(pressedScale = 0.93f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ringScope.launch {
                                ringRipple.snapTo(0f)
                                ringRipple.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(480, easing = SanctuaryMotion.EaseOut)
                                )
                            }
                            if (currentStepIndex < steps.lastIndex) {
                                currentStepIndex++
                            } else {
                                markCompletedAndCelebrate()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(212.dp)) {
                        val ringInset = 10.dp.toPx()
                        val ringSize = size.minDimension - (ringInset * 2f)
                        val rRadius = ringSize / 2f
                        val cx = size.width / 2f
                        val cy = size.height / 2f

                        // Tap ripple halo expanding outward on each bead prayed
                        if (ringRipple.value < 1f) {
                            val p = ringRipple.value
                            drawCircle(
                                color = goldColor.copy(alpha = (1f - p) * 0.45f),
                                radius = rRadius * (0.85f + p * 0.24f),
                                center = Offset(cx, cy),
                                style = Stroke(width = (3.5.dp.toPx() * (1f - p * 0.6f)).coerceAtLeast(1f))
                            )
                        }

                        drawCircle(
                            color = trackColor,
                            radius = rRadius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (currentStep.beadInDecade == 10) goldColor else primaryColor,
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            topLeft = Offset(cx - rRadius, cy - rRadius),
                            size = androidx.compose.ui.geometry.Size(ringSize, ringSize),
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = goldColor,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AnimatedContent(
                            targetState = currentStepIndex + 1,
                            transitionSpec = {
                                val up = targetState >= initialState
                                (slideInVertically(tween(150, easing = SanctuaryMotion.EaseOut)) { if (up) it / 2 else -it / 2 } +
                                    fadeIn(tween(150, easing = SanctuaryMotion.EaseOut))) togetherWith
                                    (slideOutVertically(tween(110, easing = SanctuaryMotion.EaseOut)) { if (up) -it / 2 else it / 2 } +
                                        fadeOut(tween(100, easing = SanctuaryMotion.EaseOut)))
                            },
                            label = "rosary_step_number"
                        ) { stepNum ->
                            Text(
                                text = "$stepNum / ${steps.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = currentStep.beadLabel.get(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.ML) "മുന്നോട്ട് പോകാൻ തൊടുക" else "Tap bead to continue",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Prev / Reset / Next or Amen controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            if (currentStepIndex > 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentStepIndex--
                            }
                        },
                        enabled = currentStepIndex > 0
                    ) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = LocalizedText("മുൻപത്തേത്", "Previous").get(language)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            currentStepIndex = 0
                            meditativeInitialDecade = 0
                            meditativeInitialPhase = 0
                            resolvedPrefs.clearRosaryProgress()
                            savedProgress = null
                        }
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (language == AppLanguage.ML) "പുനരാരംഭം" else "Restart")
                    }
                    if (currentStepIndex == steps.lastIndex) {
                        Button(
                            onClick = markCompletedAndCelebrate,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        ) {
                            Text(
                                text = if (language == AppLanguage.ML) "ആമ്മേൻ" else "Amen",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        FilledTonalIconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentStepIndex++
                            }
                        ) {
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = LocalizedText("അടുത്തത്", "Next").get(language)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Active mystery reflection card
                if (activeMystery != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = mysterySet.artworkRes()),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activeMystery.number}. ${activeMystery.title.get(language)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeMystery.reflection.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${if (language == AppLanguage.ML) "ഫലം:" else "Fruit:"} ${activeMystery.fruit.get(language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontStyle = if (language == AppLanguage.ML) FontStyle.Normal else FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Current bead prayer card
                if (activePrayer != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = activePrayer.title.get(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = activePrayer.body.get(language),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = MaterialTheme.typography.bodyLarge.fontSize * fontScale,
                                    lineHeight = 28.sp * fontScale
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        } else {
            // ===== QUICK COUNTER TAB =====
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 24.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "ലളിതമായ ജപ കൗണ്ടർ" else "Simple Prayer Counter",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (language == AppLanguage.ML) {
                        "ദൈവകരുണ ജപമാല, നൊവേന, അല്ലെങ്കിൽ സ്തുതികൾക്കായി"
                    } else {
                        "Ideal for Divine Mercy Chaplet, litanies, or daily aspirations"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 33, 50, 100).forEach { target ->
                        FilterChip(
                            selected = quickTarget == target,
                            onClick = { quickTarget = target },
                            label = { Text("$target") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .smoothClickable(pressedScale = 0.92f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            quickCount++
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$quickCount",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "/ $quickTarget",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = LocalizedText("എണ്ണുക", "Count").get(language),
                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                OutlinedButton(onClick = { quickCount = 0 }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == AppLanguage.ML) "പുനഃസജ്ജമാക്കുക" else "Reset Counter")
                }
            }
        }
    }

    if (showMeditativeOverlay) {
        RosaryMeditativeOverlay(
            mysterySet = mysterySet,
            language = language,
            fontScale = fontScale,
            initialDecadeIndex = meditativeInitialDecade,
            initialPhase = meditativeInitialPhase,
            onProgressChange = { decadeIdx, phase ->
                meditativeInitialDecade = decadeIdx
                meditativeInitialPhase = phase
                val decadeNum = decadeIdx + 1
                val beadNum = (phase - 1).coerceIn(0, 10)
                val mappedStep = steps.indexOfFirst {
                    it.decadeNumber == decadeNum && it.beadInDecade == beadNum
                }.coerceAtLeast(0)
                currentStepIndex = mappedStep
                resolvedPrefs.saveRosaryProgress(
                    mysterySetName = mysterySet.name,
                    decadeNumber = decadeNum,
                    beadInDecade = beadNum,
                    stepIndex = mappedStep,
                    phase = phase,
                    isMeditative = true
                )
                savedProgress = RosaryProgress(
                    mysterySetName = mysterySet.name,
                    decadeNumber = decadeNum,
                    beadInDecade = beadNum,
                    stepIndex = mappedStep,
                    phase = phase,
                    isMeditative = true
                )
            },
            onClose = { showMeditativeOverlay = false },
            onCompleteRosary = markCompletedAndCelebrate
        )
    }

    if (showCompletedDialog) {
        RosaryCompletedDialog(
            language = language,
            streakDays = streakDays,
            onShareBlessing = {
                shareText(
                    context = context,
                    title = if (language == AppLanguage.ML) "ജപമാല പൂർത്തിയായി" else "Holy Rosary Completed",
                    text = if (language == AppLanguage.ML) {
                        "ഇന്ന് പ്രത്യാശ ആപ്പിൽ ${mysterySet.title.ml} ചൊല്ലി പ്രാർത്ഥിച്ചു. ദൈവാനുഗ്രഹം എല്ലാവർക്കും ഉണ്ടാകട്ടെ."
                    } else {
                        "I just prayed the ${mysterySet.title.en} in Prathyasha. May God bless you and your family with peace."
                    }
                )
            },
            onDismiss = {
                showCompletedDialog = false
                inGuidedReader = false
            }
        )
    }

    if (showGuidePopup) {
        RosaryGuidePopupDialog(
            language = language,
            onDismiss = { showGuidePopup = false }
        )
    }
}

@Composable
private fun MysteryGridCard(
    mysterySet: RosaryMysterySet,
    language: AppLanguage,
    isToday: Boolean,
    completedToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .smoothClickable(pressedScale = 0.96f, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = if (isToday) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = mysterySet.artworkRes()),
                contentDescription = mysterySet.title.get(language),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.08f),
                                Color.Transparent,
                                ForestOverlayScrim.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            if (isToday) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (completedToday) ForestMid else DarkSacredGold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (completedToday) {
                            if (language == AppLanguage.ML) "ചൊല്ലി" else "Prayed"
                        } else {
                            if (language == AppLanguage.ML) "ഇന്ന്" else "Today"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (completedToday) Color.White else ForestPillDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = mysterySet.title.get(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mysterySet.recommendedDays.get(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestPrimaryContainer,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun RosaryGuidePopupDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    // Text guide (original wording) replacing an uncredited chart image.
    val steps = listOf(
        LocalizedText(
            "കുരിശിൽ തുടങ്ങുക: കുരിശുവരച്ച് വിശ്വാസപ്രമാണം ചൊല്ലുക.",
            "Begin at the crucifix: make the Sign of the Cross and pray the Apostles' Creed."
        ),
        LocalizedText(
            "ആദ്യത്തെ വലിയ മുത്തിൽ സ്വർഗ്ഗസ്ഥനായ പിതാവേ ചൊല്ലുക.",
            "On the first large bead, pray the Our Father."
        ),
        LocalizedText(
            "അടുത്ത മൂന്ന് ചെറിയ മുത്തുകളിൽ ഓരോന്നിലും നന്മനിറഞ്ഞ മറിയമേ ചൊല്ലുക.",
            "On the next three small beads, pray a Hail Mary on each."
        ),
        LocalizedText(
            "ത്രിത്വസ്തുതി ചൊല്ലി, ആദ്യ രഹസ്യം ധ്യാനിക്കുക.",
            "Pray the Glory Be, then announce and meditate on the first mystery."
        ),
        LocalizedText(
            "ഓരോ ദശകത്തിലും: ഒരു സ്വർഗ്ഗസ്ഥനായ പിതാവേ, പത്ത് നന്മനിറഞ്ഞ മറിയമേ, ഒരു ത്രിത്വസ്തുതി.",
            "For each decade: one Our Father, ten Hail Marys, and one Glory Be."
        ),
        LocalizedText(
            "അഞ്ച് ദശകങ്ങളും പൂർത്തിയാക്കി, സലാം രാജ്ഞി ചൊല്ലി അവസാനിപ്പിക്കുക.",
            "Complete all five decades and finish with the Hail, Holy Queen."
        )
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) {
                            "ജപമാല ചൊല്ലേണ്ട വിധം"
                        } else {
                            "How to Pray the Rosary"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = LocalizedText("അടയ്ക്കുക", "Close").get(language),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CreamBackground)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    steps.forEachIndexed { index, step ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = step.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "മടങ്ങുക" else "Close",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
