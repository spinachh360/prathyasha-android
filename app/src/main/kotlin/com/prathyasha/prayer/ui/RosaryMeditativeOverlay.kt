package com.prathyasha.prayer.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.RosaryMysterySet
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.prathyasha.prayer.ui.theme.GoldBright
import com.prathyasha.prayer.ui.theme.GoldGlow
import com.prathyasha.prayer.ui.theme.GoldPearlCream
import com.prathyasha.prayer.ui.theme.GoldPearlHighlight
import com.prathyasha.prayer.ui.theme.GoldPearlLight
import com.prathyasha.prayer.ui.theme.OverlayOnGold
import com.prathyasha.prayer.ui.theme.OverlayScrimDeep
import com.prathyasha.prayer.ui.theme.OverlaySheet
import com.prathyasha.prayer.ui.theme.WoodCord
import com.prathyasha.prayer.ui.theme.WoodCordDark

@androidx.annotation.DrawableRes
fun RosaryMysterySet.artworkRes(): Int = when (this) {
    RosaryMysterySet.JOYFUL -> R.drawable.rosary_joyful
    RosaryMysterySet.SORROWFUL -> R.drawable.rosary_sorrowful
    RosaryMysterySet.GLORIOUS -> R.drawable.rosary_glorious
    RosaryMysterySet.LUMINOUS -> R.drawable.rosary_luminous
}

/**
 * Full-screen serene Meditative Rosary mode:
 * - Natural teardrop decade rosary: 10-bead loop, crossing cord, Our Father
 *   bead and hanging ornate cross, artwork resting inside the loop.
 * - Golden light trail follows the teardrop path on decade complete.
 * - Real tap ripple FX at finger location + expanding halo burst on each newly prayed bead.
 * - Fixed ring position so prayer text transitions never shift the rosary shape.
 */
@Composable
fun RosaryMeditativeOverlay(
    mysterySet: RosaryMysterySet,
    language: AppLanguage,
    fontScale: Float = 1f,
    initialDecadeIndex: Int = 0,
    initialPhase: Int = 0,
    onProgressChange: (decadeIndex: Int, phase: Int) -> Unit = { _, _ -> },
    onClose: () -> Unit,
    onCompleteRosary: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val effectiveFontScale = com.prathyasha.prayer.data.AppPreferences.effectiveTextScale(
        userFontScale = fontScale,
        systemFontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    )
    // Phase 3: calming instrumental music (plays assets/music/rosary_ambient.ogg if present)
    val music = rememberRosaryAmbientMusic()

    var decadeIndex by androidx.compose.runtime.saveable.rememberSaveable(mysterySet) {
        mutableIntStateOf(initialDecadeIndex.coerceIn(0, 4))
    }
    // 0 = Intro reflection, 1 = Our Father, 2..11 = Hail Mary 1..10, 12 = Glory Be & Fatima, 13 = Decade Complete
    var phase by androidx.compose.runtime.saveable.rememberSaveable(mysterySet) {
        mutableIntStateOf(initialPhase.coerceIn(0, 13))
    }

    // Tap ripple FX (screen touch + newly-prayed bead burst)
    var lastTapOffset by remember { mutableStateOf(Offset.Unspecified) }
    val tapRipple = remember { Animatable(1f) }
    val beadBurst = remember { Animatable(1f) }

    // Reduced motion (system animator scale = 0): all decorative
    // infinite motion stops; finite transitions snap.
    val reducedMotion = rememberReducedMotion()

    // Slow breathing glow (4s cycle) for a calming, meditative feel.
    // Kept as State and read only in draw/graphicsLayer phases, so the
    // infinite animation never recomposes the overlay.
    val breathing = rememberInfiniteTransition(label = "rosary_breathing")
    val breathScaleState = if (reducedMotion) {
        remember { mutableStateOf(1f) }
    } else {
        breathing.animateFloat(
            initialValue = 1f,
            targetValue = 1.02f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4000, easing = SanctuaryMotion.EaseInOut),
                repeatMode = RepeatMode.Reverse
            ),
            label = "rosary_breath_scale"
        )
    }

    val mystery = mysterySet.mysteries[decadeIndex]
    val completedBeads = when {
        phase <= 1 -> 0
        phase in 2..11 -> phase - 1
        else -> 10
    }

    val ourFather = remember { PrathyashaContent.getPrayerById("our_father") }
    val hailMary = remember { PrathyashaContent.getPrayerById("hail_mary") }
    val gloryBe = remember { PrathyashaContent.getPrayerById("glory_be") }
    val fatima = remember { PrathyashaContent.getPrayerById("fatima_prayer") }

    val advanceAt: (Offset) -> Unit = { touchPos ->
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        lastTapOffset = touchPos
        if (reducedMotion) {
            scope.launch { tapRipple.snapTo(1f) }
            scope.launch { beadBurst.snapTo(1f) }
        } else {
            scope.launch {
                tapRipple.snapTo(0f)
                tapRipple.animateTo(1f, tween(durationMillis = 2000, easing = SanctuaryMotion.EaseInOut))
            }
            scope.launch {
                beadBurst.snapTo(0f)
                beadBurst.animateTo(1f, tween(durationMillis = 2100, easing = SanctuaryMotion.EaseInOut))
            }
        }

        if (phase < 13) {
            phase++
            onProgressChange(decadeIndex, phase)
        } else if (decadeIndex < 4) {
            decadeIndex++
            phase = 0
            onProgressChange(decadeIndex, phase)
        } else {
            onCompleteRosary()
        }
    }

    var showPrayerText by remember { mutableStateOf(true) }

    // Per-decade theme, smoothly cross-faded (~1.4s) between mysteries.
    val theme = DecadeThemes[decadeIndex]
    val themeAccent by animateColorAsState(theme.accent, tween(if (reducedMotion) 0 else 1400), label = "decade_accent")
    val themeBgTop by animateColorAsState(theme.bgTop, tween(if (reducedMotion) 0 else 1400), label = "decade_bg_top")
    val themeBgMid by animateColorAsState(theme.bgMid, tween(if (reducedMotion) 0 else 1400), label = "decade_bg_mid")
    val themeBgBottom by animateColorAsState(theme.bgBottom, tween(if (reducedMotion) 0 else 1400), label = "decade_bg_bottom")

    // Mystery selector + meditation drawers.
    var showMysteryDrawer by remember { mutableStateOf(false) }
    var showMeditationDrawer by remember { mutableStateOf(false) }
    var completedDecades by androidx.compose.runtime.saveable.rememberSaveable(mysterySet) {
        mutableStateOf(IntArray(0))
    }
    LaunchedEffect(phase, decadeIndex) {
        if (phase == 13 && decadeIndex !in completedDecades) {
            completedDecades = (completedDecades.toSet() + decadeIndex).toIntArray()
        }
    }

    // Slow sway for god rays + continuous drift clock for embers.
    val ambient = rememberInfiniteTransition(label = "rosary_ambient")
    // State objects, read only inside Canvas draw blocks below.
    val raySwayState = if (reducedMotion) {
        remember { mutableStateOf(0f) }
    } else {
        ambient.animateFloat(
            initialValue = -4f, targetValue = 4f,
            animationSpec = infiniteRepeatable(tween(14000, easing = SanctuaryMotion.EaseInOut), RepeatMode.Reverse),
            label = "god_ray_sway"
        )
    }
    val emberClockState = if (reducedMotion) {
        remember { mutableStateOf(0f) }
    } else {
        ambient.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(60000, easing = LinearEasing), RepeatMode.Restart),
            label = "ember_clock"
        )
    }
    val nextHintPulseState = if (reducedMotion) {
        remember { mutableStateOf(0.5f) }
    } else {
        ambient.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = SanctuaryMotion.EaseInOut), RepeatMode.Reverse),
            label = "next_bead_hint"
        )
    }
    val progressFractionState = animateFloatAsState(
        targetValue = completedBeads / 10f,
        animationSpec = tween(if (reducedMotion) 0 else 650, easing = SanctuaryMotion.EaseOut),
        label = "decade_progress"
    )
    // Arch intro (phase 0) morphs into the circular bead ring on first tap.
    val introProgress by animateFloatAsState(
        targetValue = if (phase == 0) 0f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 900, easing = SanctuaryMotion.EaseInOut),
        label = "rosary_arch_morph"
    )
    val completeProgress by animateFloatAsState(
        targetValue = if (phase == 13) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 1200, easing = SanctuaryMotion.EaseInOut),
        label = "rosary_complete_glow"
    )
    // Decade-complete celebration: one slow golden light trail around the
    // ring (~3.2s). Purely decorative; tap-to-advance works throughout.
    val celebration = remember { Animatable(0f) }
    LaunchedEffect(phase, decadeIndex) {
        if (phase == 13 && reducedMotion) {
            celebration.snapTo(1f)
        } else if (phase == 13) {
            celebration.snapTo(0f)
            celebration.animateTo(
                1f,
                tween(durationMillis = 4800, easing = SanctuaryMotion.EaseInOut)
            )
        } else {
            celebration.snapTo(0f)
        }
    }
    val canStepBack = decadeIndex > 0 || phase > 0
    val stepBack: () -> Unit = {
        if (canStepBack) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (phase > 0) {
                phase--
            } else if (decadeIndex > 0) {
                decadeIndex--
                phase = 13
            }
            onProgressChange(decadeIndex, phase)
        }
    }

    val nextActionLabel = when (phase) {
        0 -> LocalizedText(
            "അടുത്ത മണി — സ്വർഗ്ഗസ്ഥനായ പിതാവേ",
            "Next bead — Our Father"
        )
        in 1..10 -> LocalizedText(
            "അടുത്ത മണി — നന്മ നിറഞ്ഞ മറിയമേ $phase/10",
            "Next bead — Hail Mary $phase of 10"
        )
        11 -> LocalizedText(
            "അടുത്ത മണി — ത്രിത്വസ്തുതി, ഫാത്തിമ ജപം",
            "Next bead — Glory Be and Fatima Prayer"
        )
        12 -> LocalizedText(
            "ദശകം പൂർത്തിയാക്കുക",
            "Complete decade"
        )
        else -> if (decadeIndex < 4) {
            LocalizedText(
                "അടുത്ത രഹസ്യം ആരംഭിക്കുക",
                "Start next mystery"
            )
        } else {
            LocalizedText(
                "ജപമാല പൂർത്തിയാക്കുക",
                "Finish Rosary"
            )
        }
    }.get(language)

    val previousBeadLabel = LocalizedText("മുൻ മണി", "Previous bead").get(language)

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(themeBgTop, themeBgMid, themeBgBottom)
                    )
                )
                .pointerInput(phase, decadeIndex) {
                    // Tap advances; long-press steps back one bead
                    // (detectTapGestures guarantees they never both fire).
                    detectTapGestures(
                        onTap = { offset -> advanceAt(offset) },
                        onLongPress = { stepBack() }
                    )
                }
                .semantics {
                    onClick(label = nextActionLabel) {
                        advanceAt(Offset.Unspecified)
                        true
                    }
                    if (canStepBack) {
                        customActions = listOf(
                            CustomAccessibilityAction(label = previousBeadLabel) {
                                stepBack()
                                true
                            }
                        )
                    }
                }
        ) {
            // Ambient aura + subtle stardust + finger-tap ripple ring
            val auraAlphaState = animateFloatAsState(
                targetValue = if (phase == 13) 0.38f else 0.14f + (completedBeads * 0.018f),
                animationSpec = tween(if (reducedMotion) 0 else 420, easing = SanctuaryMotion.EaseOut),
                label = "meditative_aura"
            )
            // Ambient layer: brushes/ember params cached with
            // drawWithCache (rebuilt only on size/accent change);
            // animated values are read in the draw phase only.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val rayBrush = Brush.verticalGradient(
                            colors = listOf(
                                themeAccent.copy(alpha = 0.075f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.78f
                        )
                        onDrawBehind {
                // God rays from top centre, slow sway, very subtle.
                val rayOrigin = Offset(size.width / 2f, -size.height * 0.06f)
                for (r in 0 until 5) {
                    val baseAngle = -26f + r * 13f + raySwayState.value
                    val spread = 4.5f
                    val len = size.height * 0.78f
                    fun rayPoint(deg: Float): Offset {
                        val rad = deg * PI / 180.0
                        return Offset(
                            rayOrigin.x + (len * sin(rad)).toFloat(),
                            rayOrigin.y + (len * cos(rad)).toFloat()
                        )
                    }
                    val wedge = Path().apply {
                        moveTo(rayOrigin.x, rayOrigin.y)
                        lineTo(rayPoint(baseAngle - spread).x, rayPoint(baseAngle - spread).y)
                        lineTo(rayPoint(baseAngle + spread).x, rayPoint(baseAngle + spread).y)
                        close()
                    }
                    drawPath(path = wedge, brush = rayBrush)
                }

                val center = Offset(size.width / 2f, size.height * 0.36f)
                val auraRadius = size.minDimension * 0.68f *
                    breathScaleState.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeAccent.copy(alpha = auraAlphaState.value),
                            Color.Transparent
                        ),
                        center = center,
                        radius = auraRadius
                    ),
                    center = center,
                    radius = auraRadius
                )

                // Drifting golden embers with depth (enhanced dust motes):
                // nearer embers are larger, brighter and rise faster.
                for (i in 0 until 42) {
                    val depth = 0.25f + ((i * 29) % 10) / 10f * 0.75f
                    val fx = ((i * 73 + 13) % 100) / 100f
                    val fy0 = ((i * 37 + 11) % 100) / 100f
                    val rise = (emberClockState.value * (0.25f + depth * 0.55f)) % 1f
                    var fy = fy0 - rise
                    if (fy < 0f) fy += 1f
                    val sway = sin((emberClockState.value * 6.28f + i * 1.3f).toDouble()).toFloat() *
                        6.dp.toPx() * depth
                    val twinkle = 0.6f + 0.4f *
                        sin((emberClockState.value * 25f + i * 2.1f).toDouble()).toFloat()
                    drawCircle(
                        color = themeAccent.copy(
                            alpha = (0.04f + depth * 0.13f) * twinkle
                        ),
                        radius = (0.8f + depth * 1.7f).dp.toPx(),
                        center = Offset(size.width * fx + sway, size.height * fy)
                    )
                }

                // Faint decorative rings clipped at bottom-right, as in the reference.
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = size.minDimension * 0.34f,
                    center = Offset(size.width * 1.02f, size.height * 0.86f),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = size.minDimension * 0.24f,
                    center = Offset(size.width * 1.02f, size.height * 0.86f),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Expanding luminous ripple right where the user tapped
                if (lastTapOffset != Offset.Unspecified && tapRipple.value < 1f) {
                    val p = tapRipple.value
                    // One soft, slow ring + a faint inner wash; alpha eases out gently.
                    val fade = (1f - p) * (1f - p)
                    drawCircle(
                        color = GoldBright.copy(alpha = fade * 0.26f),
                        radius = (14.dp.toPx()) + (p * 96.dp.toPx()),
                        center = lastTapOffset,
                        style = Stroke(width = (2.dp.toPx() * (1f - p * 0.5f)).coerceAtLeast(0.8f))
                    )
                    drawCircle(
                        color = GoldPearlHighlight.copy(alpha = fade * 0.08f),
                        radius = p * 52.dp.toPx(),
                        center = lastTapOffset
                    )
                }
                        }
                    }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar: frosted close left, music + quote slots right (reference layout)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = LocalizedText("അടയ്ക്കുക", "Close").get(language),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { showMysteryDrawer = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = LocalizedText("രഹസ്യങ്ങൾ", "Mysteries").get(language),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Meditation drawer (reflection + fruit).
                        IconButton(
                            onClick = { showMeditationDrawer = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = LocalizedText(
                                    "ധ്യാനവാക്യം", "Meditation"
                                ).get(language),
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        // Phase 3: calming instrumental music toggle (no vocals).
                        IconButton(
                            onClick = {
                                if (music.available) {
                                    music.toggle()
                                } else {
                                    android.widget.Toast.makeText(
                                        context,
                                        LocalizedText("സംഗീതം ഉടൻ വരുന്നു", "Music coming soon").get(language),
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (music.playing) 0.28f else 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (music.available && !music.playing) {
                                    Icons.Rounded.MusicOff
                                } else {
                                    Icons.Rounded.MusicNote
                                },
                                contentDescription = LocalizedText(
                                    if (music.playing) "സംഗീതം നിർത്തുക" else "സംഗീതം",
                                    if (music.playing) "Stop music" else "Music"
                                ).get(language),
                                tint = when {
                                    !music.available -> Color.White.copy(alpha = 0.4f)
                                    music.playing -> GoldBright
                                    else -> Color.White.copy(alpha = 0.75f)
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { showPrayerText = !showPrayerText },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (showPrayerText) 0.14f else 0.28f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = LocalizedText("പ്രാർത്ഥനാ വാചകം", "Toggle prayer text").get(language),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = if (language == AppLanguage.ML) {
                        "രഹസ്യം ${decadeIndex + 1} / 5"
                    } else {
                        "Mystery ${decadeIndex + 1} / 5"
                    },
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    letterSpacing = if (language == AppLanguage.ML) 0.sp else 1.2.sp, // tracking breaks Malayalam conjuncts
                    color = themeAccent.copy(alpha = 0.95f),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${decadeIndex + 1}. ${mystery.title.get(language)}",
                    fontSize = 27.sp * effectiveFontScale,
                    lineHeight = 40.sp * effectiveFontScale, // 1.48x for Malayalam title glyphs
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Natural teardrop decade rosary (loop + crossing cord +
                // Our Father bead + hanging cross), fixed position.
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .aspectRatio(0.82f),
                    contentAlignment = Alignment.Center
                ) {
                    // Arch-shaped intro artwork morphs into the circular ring centre.
                    val artWidthFraction = 0.88f - (0.30f * introProgress)
                    val artAspect = 0.88f - (0.10f * introProgress)
                    val archTopPercent = (50f * introProgress).toInt().coerceIn(0, 50)
                    val archShape = RoundedCornerShape(
                        topStartPercent = 50,
                        topEndPercent = 50,
                        bottomStartPercent = archTopPercent,
                        bottomEndPercent = archTopPercent
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(artWidthFraction)
                            .aspectRatio(artAspect)
                            .graphicsLayer {
                                // Draw-phase reads: breathing scale
                                // never recomposes the overlay.
                                val breath = breathScaleState.value
                                scaleX = breath
                                scaleY = breath
                                translationY = (-58f * introProgress).dp.toPx()
                            }
                            .clip(archShape)
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.16f + completeProgress * 0.4f),
                                shape = archShape
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Image(
                            painter = painterResource(id = mysterySet.artworkRes()),
                            contentDescription = mystery.title.get(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Decade complete: crossfade to Jesus face (existing Divine Mercy art).
                        if (completeProgress > 0.01f) {
                            Image(
                                painter = painterResource(id = R.drawable.art_divine_mercy_short),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alpha = completeProgress,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                GoldBright.copy(alpha = 0.28f * completeProgress)
                                            )
                                        )
                                    )
                            )
                            // Quote inside the bottom of the circle like the
                            // reference, but guaranteed readable: strong dark
                            // scrim, heavy shadow, width constrained well
                            // inside the circle so nothing clips at the edges.
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.52f)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                OverlayScrimDeep.copy(alpha = 0.45f * completeProgress),
                                                OverlayScrimDeep.copy(alpha = 0.88f * completeProgress)
                                            )
                                        )
                                    )
                            )
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "\u201cഞാൻ നിന്നെ സ്നേഹിക്കുന്നു\u201d"
                                } else {
                                    "\u201cI love you\u201d"
                                },
                                style = TextStyle(
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    fontStyle = if (language == AppLanguage.ML) FontStyle.Normal else FontStyle.Italic,
                                    fontWeight = FontWeight.SemiBold,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.95f * completeProgress),
                                        offset = Offset(0f, 2f),
                                        blurRadius = 10f
                                    )
                                ),
                                color = GoldPearlCream.copy(alpha = completeProgress),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(0.72f)
                                    .padding(bottom = 30.dp)
                            )
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = introProgress }
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.34f
                        val ringRadius = size.width * 0.38f

                        // Natural teardrop loop: bead centres clockwise from
                        // the top, bottom beads drawing inward like a real
                        // decade rosary resting in the hand.
                        val beadOffsets = listOf(
                            Offset(0.13f, -0.30f), Offset(0.30f, -0.22f),
                            Offset(0.37f, -0.08f), Offset(0.36f, 0.07f),
                            Offset(0.28f, 0.20f), Offset(-0.28f, 0.20f),
                            Offset(-0.36f, 0.07f), Offset(-0.37f, -0.08f),
                            Offset(-0.30f, -0.22f), Offset(-0.13f, -0.30f)
                        )
                        val beadCenters = beadOffsets.map {
                            Offset(cx + it.x * size.width, cy + it.y * size.height)
                        }
                        val crossPoint = Offset(cx, size.height * 0.62f)
                        val knotPoint = Offset(cx, size.height * 0.68f)
                        val ofCenter = Offset(cx, size.height * 0.74f)
                        val hangingCrossCenter = Offset(cx, size.height * 0.90f)

                        // Cord: smooth loop through the beads, dipping to the
                        // crossing point between the two bottom beads.
                        val cordPath = Path()
                        val loopPts = listOf(crossPoint) + beadCenters.subList(5, 10) +
                            beadCenters.subList(0, 5)
                        cordPath.moveTo(loopPts[0].x, loopPts[0].y)
                        for (i in loopPts.indices) {
                            val cur = loopPts[i]
                            val next = loopPts[(i + 1) % loopPts.size]
                            val mid = Offset((cur.x + next.x) / 2f, (cur.y + next.y) / 2f)
                            cordPath.quadraticTo(cur.x, cur.y, mid.x, mid.y)
                        }
                        cordPath.close()
                        // Braided cord to suit wooden beads: dark brown
                        // base with a dashed gold thread over it.
                        drawPath(
                            path = cordPath,
                            color = WoodCordDark.copy(alpha = 0.85f),
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = cordPath,
                            color = GoldGlow.copy(alpha = 0.55f),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(5.dp.toPx(), 5.dp.toPx())
                                )
                            )
                        )
                        // Progress arc following the teardrop cord.
                        if (progressFractionState.value > 0.001f) {
                            val measure = PathMeasure()
                            measure.setPath(cordPath, false)
                            val segment = Path()
                            measure.getSegment(
                                0f,
                                measure.length * progressFractionState.value,
                                segment,
                                true
                            )
                            drawPath(
                                path = segment,
                                color = themeAccent.copy(alpha = 0.18f),
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = segment,
                                color = themeAccent.copy(alpha = 0.90f),
                                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        // Crossing cords from the bottom beads to the knot,
                        // then down through the Our Father bead to the cross.
                        val cordColor = WoodCord.copy(alpha = 0.85f)
                        drawLine(cordColor, beadCenters[4], Offset(cx - size.width * 0.045f, size.height * 0.675f), 1.4.dp.toPx(), StrokeCap.Round)
                        drawLine(cordColor, beadCenters[5], Offset(cx + size.width * 0.045f, size.height * 0.675f), 1.4.dp.toPx(), StrokeCap.Round)
                        drawLine(cordColor, knotPoint, ofCenter, 1.4.dp.toPx(), StrokeCap.Round)
                        drawLine(cordColor, ofCenter, Offset(cx, size.height * 0.845f), 1.4.dp.toPx(), StrokeCap.Round)

                        // Point along the teardrop path (t in 0..1, starting
                        // at the crossing, travelling clockwise up the right
                        // side) for the celebration light trail.
                        val trailPts = listOf(crossPoint) + beadCenters.subList(5, 10) +
                            beadCenters.subList(0, 5)
                        fun trailPoint(t: Float): Offset {
                            val wrapped = t - kotlin.math.floor(t)
                            val segFloat = wrapped * trailPts.size
                            val idx = segFloat.toInt() % trailPts.size
                            val frac = segFloat - segFloat.toInt()
                            val a = trailPts[idx]
                            val b = trailPts[(idx + 1) % trailPts.size]
                            return Offset(a.x + (b.x - a.x) * frac, a.y + (b.y - a.y) * frac)
                        }

                        // Decade-complete celebration: halo, gentle rays, one slow
                        // golden light trail around the ring, soft sparkle dust.
                        if (completeProgress > 0.01f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldBright.copy(alpha = (0.34f + 0.16f * sin(celebration.value * 12.56f)) * completeProgress),
                                        Color.Transparent
                                    ),
                                    center = Offset(cx, cy),
                                    radius = ringRadius * 1.12f
                                ),
                                radius = ringRadius * 1.12f,
                                center = Offset(cx, cy)
                            )
                            // Slow, faint rays behind the ring.
                            val rayTurn = celebration.value * 14f
                            for (r in 0 until 12) {
                                val a = (r * 30f + rayTurn) * PI / 180.0
                                drawLine(
                                    color = GoldGlow.copy(alpha = (0.10f + 0.05f * sin(celebration.value * 12.56f + r)) * completeProgress),
                                    start = Offset(
                                        cx + (ringRadius * 0.55f * cos(a)).toFloat(),
                                        cy + (ringRadius * 0.55f * sin(a)).toFloat()
                                    ),
                                    end = Offset(
                                        cx + (ringRadius * 1.22f * cos(a)).toFloat(),
                                        cy + (ringRadius * 1.22f * sin(a)).toFloat()
                                    ),
                                    strokeWidth = 9.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            // Light trail: comet head + fading tail following
                            // the teardrop path, two laps.
                            val cp = celebration.value
                            if (cp > 0f && cp < 1f) {
                                val headT = cp * 2f
                                val envelope = sin(cp * PI).toFloat().coerceIn(0f, 1f)
                                for (k in 80 downTo 0) {
                                    val fade = (1f - k / 80f)
                                    drawCircle(
                                        color = GoldBright.copy(
                                            alpha = fade * fade * 0.95f * envelope
                                        ),
                                        radius = (1.4f + fade * 5.2f).dp.toPx(),
                                        center = trailPoint(headT - k * 0.0045f)
                                    )
                                }
                                val head = trailPoint(headT)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            GoldPearlCream.copy(alpha = 0.98f * envelope),
                                            Color.Transparent
                                        ),
                                        center = head,
                                        radius = 36.dp.toPx()
                                    ),
                                    radius = 36.dp.toPx(),
                                    center = head
                                )
                            }
                            // Soft sparkle dust, strongest mid-celebration.
                            val sparkleEnvelope =
                                (0.35f + 0.65f * sin(celebration.value * PI).toFloat()) *
                                    completeProgress
                            for (i in 0 until 110) {
                                val fx = ((i * 61 + 17) % 100) / 100f
                                val fy = (((i * 43 + 7) % 100) / 100f - celebration.value * (0.06f + (i % 5) * 0.025f)).let { it - kotlin.math.floor(it) }
                                val twinkle = 0.5f + 0.5f * sin(
                                    (celebration.value * 6.28f + i * 1.7f).toDouble()
                                ).toFloat()
                                drawCircle(
                                    color = GoldPearlHighlight.copy(
                                        alpha = (0.12f + 0.73f * twinkle * twinkle) * sparkleEnvelope
                                    ),
                                    radius = (0.9f + (i % 4) * 0.7f).dp.toPx(),
                                    center = Offset(size.width * fx, size.height * fy)
                                )
                            }
                        }

                        // Hanging ornate cross at the bottom centre — the
                        // only cross; it glows and swells gently when the
                        // decade completes (never a second cross).
                        val crossPulse = 1f + 0.045f *
                            sin(celebration.value * 12.56f) * completeProgress
                        drawOrnateCross(
                            center = hangingCrossCenter,
                            heightPx = (56f + 16f * completeProgress).dp.toPx() * crossPulse,
                            alpha = 1f,
                            glow = completeProgress > 0.01f
                        )

                        // Larger wooden Our Father bead on the cord below
                        // the loop, carved groove, warmed once prayed.
                        drawWoodenBead(
                            center = ofCenter,
                            radius = 15.dp.toPx(),
                            index = 10,
                            lit = phase >= 1,
                            groove = true
                        )

                        // Beads swell/glow as the celebration light trail
                        // passes them along the teardrop path (trail order:
                        // crossing, beads 5-9 up the left, beads 0-4 down
                        // the right — clockwise, matching bead lighting).
                        fun trailSwell(beadIndex: Int): Float {
                            if (completeProgress <= 0.01f || celebration.value <= 0f || celebration.value >= 1f) return 0f
                            val headT = (celebration.value * 2f) % 1f
                            val beadT = (if (beadIndex < 5) beadIndex + 6 else beadIndex - 4) / 11f
                            var diff = headT - beadT
                            if (diff < 0f) diff += 1f
                            val env = sin(celebration.value * PI).toFloat().coerceIn(0f, 1f)
                            return if (diff < 0.14f) ((1f - diff / 0.14f) * env) else 0f
                        }

                        // 10 large golden pearl beads on the teardrop loop
                        for (i in 0 until 10) {
                            val beadCenter = beadCenters[i]
                            val bx = beadCenter.x
                            val by = beadCenter.y

                            val lit = i < completedBeads
                            val isCurrent = i == completedBeads - 1 && phase in 2..11

                            // Dynamic burst halo on the bead just prayed
                            if (isCurrent && beadBurst.value < 1f) {
                                val b = beadBurst.value
                                val burstFade = (1f - b) * (1f - b)
                                drawCircle(
                                    color = GoldPearlLight.copy(alpha = burstFade * 0.42f),
                                    radius = 16.dp.toPx() + (b * 30.dp.toPx()),
                                    center = beadCenter,
                                    style = Stroke(width = (2.dp.toPx() * (1f - b * 0.5f)).coerceAtLeast(0.8f))
                                )
                                drawCircle(
                                    color = GoldBright.copy(alpha = burstFade * 0.20f),
                                    radius = 12.dp.toPx() + (b * 48.dp.toPx()),
                                    center = beadCenter,
                                    style = Stroke(width = (1.2.dp.toPx() * (1f - b * 0.5f)).coerceAtLeast(0.6f))
                                )
                            }

                            // Gentle swell only in the first moments of the long,
                            // slow ripple, then the bead settles back to rest.
                            val popScale = if (isCurrent && beadBurst.value < 0.35f) {
                                1f + ((0.35f - beadBurst.value) / 0.35f * 0.14f)
                            } else 1f

                            val beadRadius = when {
                                isCurrent -> 11.5.dp.toPx() * popScale
                                lit -> 10.5.dp.toPx() * (1f + 0.38f * trailSwell(i))
                                else -> 8.5.dp.toPx()
                            }

                            // Soft outer golden glow for lit beads
                            if (lit) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            themeAccent.copy(alpha = if (isCurrent) 0.50f else 0.24f + 0.50f * trailSwell(i)),
                                            Color.Transparent
                                        ),
                                        center = beadCenter,
                                        radius = beadRadius * 2.15f
                                    ),
                                    radius = beadRadius * 2.15f,
                                    center = beadCenter
                                )
                            }

                            // Next-bead hint: gentle pulsing accent ring
                            // around the bead to pray next (visible on wood).
                            val isNext = i == completedBeads && phase in 1..10
                            if (isNext) {
                                drawCircle(
                                    color = themeAccent.copy(
                                        alpha = 0.35f + 0.40f * nextHintPulseState.value
                                    ),
                                    radius = beadRadius * (1.45f + 0.22f * nextHintPulseState.value),
                                    center = beadCenter,
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                            }
                            // Solid wooden bead (warmed honey-amber when prayed).
                            drawWoodenBead(
                                center = beadCenter,
                                radius = beadRadius,
                                index = i,
                                lit = lit
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Fixed-height scrollable prayer text box so the Rosary ring NEVER shifts vertically
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (showPrayerText) AnimatedContent(
                        targetState = phase,
                        transitionSpec = {
                            (slideInVertically(tween(200, easing = SanctuaryMotion.EaseOut)) { it / 10 } +
                                fadeIn(tween(200, easing = SanctuaryMotion.EaseOut))) togetherWith
                                (slideOutVertically(tween(130, easing = SanctuaryMotion.EaseOut)) { -it / 10 } +
                                    fadeOut(tween(110, easing = SanctuaryMotion.EaseOut)))
                        },
                        label = "meditative_prayer_text"
                    ) { currentPhase ->
                        val label: String
                        val bodyText: String
                        when {
                            currentPhase == 0 -> {
                                label = if (language == AppLanguage.ML) "ധ്യാനചിന്ത" else "Reflection"
                                bodyText = mystery.reflection.get(language)
                            }
                            currentPhase == 1 -> {
                                label = if (language == AppLanguage.ML) "സ്വർഗ്ഗസ്ഥനായ പിതാവേ" else "Our Father"
                                bodyText = ourFather?.body?.get(language).orEmpty()
                            }
                            currentPhase in 2..11 -> {
                                val beadNum = currentPhase - 1
                                label = if (language == AppLanguage.ML) {
                                    "നന്മ നിറഞ്ഞ മറിയമേ • $beadNum / 10"
                                } else {
                                    "Hail Mary • $beadNum / 10"
                                }
                                bodyText = hailMary?.body?.get(language).orEmpty()
                            }
                            currentPhase == 12 -> {
                                label = if (language == AppLanguage.ML) {
                                    "ത്രിത്വസ്തുതി • ഫാത്തിമ ജപം"
                                } else {
                                    "Glory Be • Fatima Prayer"
                                }
                                bodyText = "${gloryBe?.body?.get(language).orEmpty()}\n\n${fatima?.body?.get(language).orEmpty()}"
                            }
                            else -> {
                                label = if (language == AppLanguage.ML) "ദശകം പൂർത്തിയായി" else "Decade Complete"
                                bodyText = if (decadeIndex < 4) {
                                    if (language == AppLanguage.ML) {
                                        "ഒരു നിമിഷം നിശബ്ദമായി ധ്യാനിക്കുക. അടുത്ത രഹസ്യത്തിലേക്ക് കടക്കാൻ സ്ക്രീനിൽ തൊടുക."
                                    } else {
                                        "Rest for a quiet moment in prayer. Tap anywhere when you are ready for the next mystery."
                                    }
                                } else {
                                    if (language == AppLanguage.ML) {
                                        "അഞ്ച് ദശകങ്ങളും പൂർത്തിയായി. ജപമാല സമർപ്പിക്കാൻ സ്ക്രീനിൽ തൊടുക."
                                    } else {
                                        "All five decades are complete. Tap anywhere to finish and receive a closing blessing."
                                    }
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                color = themeAccent,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = bodyText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = (if (currentPhase == 12) 24.sp else 27.sp) * effectiveFontScale,
                                    fontSize = (if (currentPhase == 12) 15.sp else 17.sp) * effectiveFontScale
                                ),
                                color = Color.White.copy(alpha = 0.95f),
                                textAlign = TextAlign.Center,
                                fontStyle = if (language != AppLanguage.ML && (currentPhase == 0 || currentPhase == 13)) FontStyle.Italic else FontStyle.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = stepBack,
                        enabled = canStepBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (canStepBack) 0.12f else 0.04f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = previousBeadLabel,
                            tint = GoldGlow.copy(alpha = if (canStepBack) 0.92f else 0.30f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.ML) {
                            "തൊടുക: അടുത്ത മണി • അമർത്തിപ്പിടിക്കുക: മുൻ മണി"
                        } else {
                            "Tap: next bead • Long-press: previous bead"
                        },
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = Color.White.copy(alpha = 0.70f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ---- Frosted glass drawers (emerald) ----
            if (showMysteryDrawer || showMeditationDrawer) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable {
                            showMysteryDrawer = false
                            showMeditationDrawer = false
                        }
                )
            }
            AnimatedVisibility(
                visible = showMysteryDrawer,
                enter = slideInVertically(tween(320, easing = SanctuaryMotion.EaseOut)) { it },
                exit = slideOutVertically(tween(220, easing = SanctuaryMotion.EaseOut)) { it },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(OverlaySheet.copy(alpha = 0.97f))
                        .border(
                            1.dp, themeAccent.copy(alpha = 0.25f),
                            RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                        )
                        .pointerInput(Unit) { detectTapGestures { } }
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(40.dp).height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.25f))
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = mysterySet.title.get(language),
                        fontSize = 17.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    mysterySet.mysteries.forEachIndexed { idx, m ->
                        val isActive = idx == decadeIndex
                        val isDone = idx in completedDecades
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isActive) Color.White.copy(alpha = 0.10f)
                                    else Color.White.copy(alpha = 0.03f)
                                )
                                .border(
                                    1.dp,
                                    if (isActive) themeAccent.copy(alpha = 0.55f)
                                    else Color.White.copy(alpha = 0.07f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    decadeIndex = idx
                                    phase = 0
                                    onProgressChange(idx, 0)
                                    showMysteryDrawer = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${idx + 1}. ${m.title.get(language)}",
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            if (isDone) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(themeAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = OverlayOnGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            AnimatedVisibility(
                visible = showMeditationDrawer,
                enter = slideInVertically(tween(320, easing = SanctuaryMotion.EaseOut)) { it },
                exit = slideOutVertically(tween(220, easing = SanctuaryMotion.EaseOut)) { it },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(OverlaySheet.copy(alpha = 0.97f))
                        .border(
                            1.dp, themeAccent.copy(alpha = 0.25f),
                            RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                        )
                        .pointerInput(Unit) { detectTapGestures { } }
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp).height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.25f))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "${decadeIndex + 1}. ${mystery.title.get(language)}",
                        fontSize = 17.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = themeAccent,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // Reflection + fruit come from existing app data only.
                    Text(
                        text = mystery.reflection.get(language),
                        fontSize = 16.sp,
                        lineHeight = 26.sp,
                        fontStyle = if (language == AppLanguage.ML) FontStyle.Normal else FontStyle.Italic,
                        color = Color.White.copy(alpha = 0.95f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = mystery.fruit.get(language),
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = themeAccent.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = { showMeditationDrawer = false },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeAccent,
                            contentColor = OverlayOnGold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = LocalizedText("ധ്യാനം തുടരുക", "Continue meditation")
                                .get(language),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
