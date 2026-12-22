package com.prathyasha.prayer.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prathyasha.prayer.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.RosaryMysterySet

private data class RosaryStepItem(
    val sectionLabel: LocalizedText,
    val beadLabel: LocalizedText,
    val prayerId: String,
    val decadeNumber: Int = 0, // 0 = intro/closing, 1..5 = decade
    val beadInDecade: Int = 0 // 1..10 for Hail Mary
)

private fun buildRosarySteps(): List<RosaryStepItem> {
    val steps = mutableListOf<RosaryStepItem>()
    // Opening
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

    // 5 Decades
    for (decade in 1..5) {
        val label = LocalizedText("ദശകം $decade", "Decade $decade")
        steps.add(RosaryStepItem(label, LocalizedText("സ്വർഗ്ഗസ്ഥനായ പിതാവേ", "Our Father"), "our_father", decade, 0))
        for (hm in 1..10) {
            steps.add(
                RosaryStepItem(
                    label,
                    LocalizedText("നന്മ നിറഞ്ഞ മറിയമേ ($hm/10)", "Hail Mary ($hm/10)"),
                    "hail_mary",
                    decade,
                    hm
                )
            )
        }
        steps.add(RosaryStepItem(label, LocalizedText("ത്രിത്വസ്തുതി", "Glory Be"), "glory_be", decade, 10))
        steps.add(RosaryStepItem(label, LocalizedText("ഫാത്തിമ ജപം", "Fatima Prayer"), "fatima_prayer", decade, 10))
    }

    // Closing
    steps.add(RosaryStepItem(LocalizedText("സമാപനം", "Closing"), LocalizedText("പരിശുദ്ധ രാജ്ഞീ", "Hail, Holy Queen"), "hail_holy_queen"))
    steps.add(RosaryStepItem(LocalizedText("സമാപനം", "Closing"), LocalizedText("കുരിശടയാളം", "Sign of the Cross"), "sign_of_cross"))
    return steps
}

@Composable
fun RosaryScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onOpenDrawer: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Guided Rosary, 1 = Quick Counter
    val steps = remember { buildRosarySteps() }
    var currentStepIndex by remember { mutableIntStateOf(0) }

    KeepScreenOn()
    var mysterySet by remember { mutableStateOf(PrathyashaContent.getTodayMysterySet()) }
    var quickCount by remember { mutableIntStateOf(0) }
    var quickTarget by remember { mutableIntStateOf(10) }
    var showGuidePopup by remember { mutableStateOf(false) }

    val haptics = LocalHapticFeedback.current
    val currentStep = steps[currentStepIndex]
    val activePrayer = remember(currentStep.prayerId) {
        PrathyashaContent.getPrayerById(currentStep.prayerId)
    }
    val activeMystery = if (currentStep.decadeNumber in 1..5) {
        mysterySet.mysteries[currentStep.decadeNumber - 1]
    } else null

    val animatedProgress by animateFloatAsState(
        targetValue = (currentStepIndex + 1).toFloat() / steps.size.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "rosary_progress"
    )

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
                .padding(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.IconButton(onClick = onOpenDrawer) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Rounded.Menu,
                        contentDescription = "Menu"
                    )
                }
                Column {
                    Text(
                        text = if (language == AppLanguage.ML) "ജപമാല" else "Holy Rosary",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = mysterySet.title.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            LanguageTogglePill(
                language = language,
                onToggle = onToggleLanguage,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                activeColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Tabs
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

        if (selectedTab == 0) {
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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Mystery set picker
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(RosaryMysterySet.entries) { set ->
                        FilterChip(
                            selected = set == mysterySet,
                            onClick = { mysterySet = set },
                            label = {
                                Text(
                                    text = "${set.title.get(language)} (${set.recommendedDays.get(language)})",
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                                painter = painterResource(id = R.drawable.ic_rosary_hands),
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

                Spacer(modifier = Modifier.height(14.dp))

                // Decade indicator dots (GPU scale + color crossfade)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (d in 1..5) {
                        val completed = currentStep.decadeNumber > d || currentStepIndex == steps.lastIndex
                        val active = currentStep.decadeNumber == d
                        val dotScale by animateFloatAsState(
                            targetValue = if (active) 1.25f else 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "decade_dot_scale_$d"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = when {
                                active -> MaterialTheme.colorScheme.primary
                                completed -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            animationSpec = tween(200, easing = SanctuaryMotion.EaseOut),
                            label = "decade_dot_color_$d"
                        )
                        val dotTextColor by animateColorAsState(
                            targetValue = if (active || completed) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(200, easing = SanctuaryMotion.EaseOut),
                            label = "decade_dot_text_$d"
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .clip(CircleShape)
                                .background(dotColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$d",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = dotTextColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Tactile Bead Circle
                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val goldColor = MaterialTheme.colorScheme.tertiary

                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .clip(CircleShape)
                        .smoothClickable(pressedScale = 0.93f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (currentStepIndex < steps.lastIndex) {
                                currentStepIndex++
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(196.dp)) {
                        drawCircle(
                            color = trackColor,
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (currentStep.beadInDecade == 10) goldColor else primaryColor,
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(
                                id = com.prathyasha.prayer.R.drawable.ic_rosary_hands
                            ),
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
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.ML) "മുന്നോട്ട് തൊടുക" else "Tap to advance",
                            style = MaterialTheme.typography.labelSmall,
                            color = goldColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Prev / Reset / Next controls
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
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous bead")
                    }
                    OutlinedButton(
                        onClick = { currentStepIndex = 0 }
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (language == AppLanguage.ML) "ആദ്യം മുതൽ" else "Reset")
                    }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (currentStepIndex < steps.lastIndex) {
                                currentStepIndex++
                            }
                        },
                        enabled = currentStepIndex < steps.lastIndex,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(if (language == AppLanguage.ML) "അടുത്തത്" else "Next")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Active Mystery card
                if (activeMystery != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${currentStep.sectionLabel.get(language)} • ${activeMystery.title.get(language)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activeMystery.reflection.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activeMystery.fruit.get(language),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Current Bead Prayer Text
                if (activePrayer != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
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
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        } else {
            // Quick tactile prayer counter (for Novenas, Divine Mercy, etc.)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "പ്രാർത്ഥനാ കൗണ്ടർ" else "Prayer Counter",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (language == AppLanguage.ML) {
                        "ദൈവകരുണ ജപമാല, നൊവേന, അല്ലെങ്കിൽ സ്തുതികൾക്കായി"
                    } else {
                        "Great for Divine Mercy, Novenas, or short aspirations"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 33, 50, 100).forEach { target ->
                        FilterChip(
                            selected = quickTarget == target,
                            onClick = { quickTarget = target },
                            label = { Text("$target") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .size(210.dp)
                        .clip(CircleShape)
                        .smoothClickable(pressedScale = 0.92f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            quickCount++
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$quickCount",
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 52.sp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "/ $quickTarget",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Count",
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

    if (showGuidePopup) {
        RosaryGuidePopupDialog(
            language = language,
            onDismiss = { showGuidePopup = false }
        )
    }
}

@Composable
private fun RosaryGuidePopupDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "ജപമാല ചൊല്ലേണ്ട വിധം"
                            } else {
                                "How to Use Rosary Properly"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "വലുതാക്കാൻ പിഞ്ച് ചെയ്യുക"
                            } else {
                                "Pinch to zoom • Drag to inspect"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(androidx.compose.ui.graphics.Color(0xFFFAF6EE))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 3.2f)
                                scale = nextScale
                                offset = if (nextScale > 1.01f) {
                                    val maxX = (size.width * (nextScale - 1f)) / 2f
                                    val maxY = (size.height * (nextScale - 1f)) / 2f
                                    Offset(
                                        x = (offset.x + pan.x).coerceIn(-maxX, maxX),
                                        y = (offset.y + pan.y).coerceIn(-maxY, maxY)
                                    )
                                } else {
                                    Offset.Zero
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.rosary_guide_holy_face),
                        contentDescription = "How to pray the Holy Face Rosary",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            }
                    )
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

