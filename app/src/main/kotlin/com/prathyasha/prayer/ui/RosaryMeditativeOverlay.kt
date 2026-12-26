package com.prathyasha.prayer.ui

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.GoldBright
import com.prathyasha.prayer.ui.theme.GoldDeep
import com.prathyasha.prayer.ui.theme.GoldGlow
import com.prathyasha.prayer.ui.theme.GoldLuminous
import com.prathyasha.prayer.ui.theme.GoldPearlCream
import com.prathyasha.prayer.ui.theme.GoldPearlHighlight
import com.prathyasha.prayer.ui.theme.GoldPearlLight
import com.prathyasha.prayer.ui.theme.GoldRich

@androidx.annotation.DrawableRes
fun RosaryMysterySet.artworkRes(): Int = when (this) {
    RosaryMysterySet.JOYFUL -> R.drawable.rosary_joyful
    RosaryMysterySet.SORROWFUL -> R.drawable.rosary_sorrowful
    RosaryMysterySet.GLORIOUS -> R.drawable.rosary_glorious
    RosaryMysterySet.LUMINOUS -> R.drawable.rosary_luminous
}

/**
 * Full-screen serene Meditative Rosary mode:
 * - Mathematically centered 10-bead circular rosary ring with large, 3D-shaded golden pearl beads.
 * - Glowing golden progress arc connecting prayed beads around the mystery painting.
 * - Real tap ripple FX at finger location + expanding halo burst on each newly prayed bead.
 * - Fixed ring position so prayer text transitions never shift the rosary shape.
 */
@Composable
fun RosaryMeditativeOverlay(
    mysterySet: RosaryMysterySet,
    language: AppLanguage,
    initialDecadeIndex: Int = 0,
    initialPhase: Int = 0,
    onProgressChange: (decadeIndex: Int, phase: Int) -> Unit = { _, _ -> },
    onClose: () -> Unit,
    onCompleteRosary: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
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

    // Slow breathing glow (4s cycle) for a calming, meditative feel.
    val breathing = rememberInfiniteTransition(label = "rosary_breathing")
    val breathScale by breathing.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = SanctuaryMotion.EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rosary_breath_scale"
    )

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
        scope.launch {
            tapRipple.snapTo(0f)
            tapRipple.animateTo(1f, tween(durationMillis = 2000, easing = SanctuaryMotion.EaseInOut))
        }
        scope.launch {
            beadBurst.snapTo(0f)
            beadBurst.animateTo(1f, tween(durationMillis = 2100, easing = SanctuaryMotion.EaseInOut))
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
    // Arch intro (phase 0) morphs into the circular bead ring on first tap.
    val introProgress by animateFloatAsState(
        targetValue = if (phase == 0) 0f else 1f,
        animationSpec = tween(durationMillis = 900, easing = SanctuaryMotion.EaseInOut),
        label = "rosary_arch_morph"
    )
    val completeProgress by animateFloatAsState(
        targetValue = if (phase == 13) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = SanctuaryMotion.EaseInOut),
        label = "rosary_complete_glow"
    )
    // Decade-complete celebration: one slow golden light trail around the
    // ring (~3.2s). Purely decorative; tap-to-advance works throughout.
    val celebration = remember { Animatable(0f) }
    LaunchedEffect(phase, decadeIndex) {
        if (phase == 13) {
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
                        colors = listOf(
                            Color(0xFF071410),
                            Color(0xFF14332A),
                            Color(0xFF0D1712)
                        )
                    )
                )
                .pointerInput(phase, decadeIndex) {
                    detectTapGestures { offset -> advanceAt(offset) }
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
            val auraAlpha by animateFloatAsState(
                targetValue = if (phase == 13) 0.38f else 0.14f + (completedBeads * 0.018f),
                animationSpec = tween(420, easing = SanctuaryMotion.EaseOut),
                label = "meditative_aura"
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.36f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldLuminous.copy(alpha = auraAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.68f
                    ),
                    center = center,
                    radius = size.minDimension * 0.68f
                )

                // Subtle drifting dust motes, synced to the breathing cycle.
                val drift = (breathScale - 1f) / 0.02f
                for (i in 0 until 26) {
                    val fx = ((i * 73) % 100) / 100f
                    val fy = ((i * 37 + 11) % 100) / 100f
                    val mx = size.width * fx
                    val my = size.height * fy - drift * 14.dp.toPx() * ((i % 3) + 1) / 3f
                    drawCircle(
                        color = GoldGlow.copy(alpha = 0.05f + (i % 4) * 0.018f),
                        radius = (1.1f + (i % 3) * 0.7f).dp.toPx(),
                        center = Offset(mx, my)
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
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    letterSpacing = 1.2.sp,
                    color = GoldGlow.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${decadeIndex + 1}. ${mystery.title.get(language)}",
                    fontSize = 27.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Perfectly circular, fixed-position Rosary ring with 10 large 3D golden pearl beads
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    // Arch-shaped intro artwork morphs into the circular ring centre.
                    val artWidthFraction = 0.88f - (0.20f * introProgress)
                    val artAspect = 0.88f + (0.12f * introProgress)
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
                                val shrink = 1f - 0.055f * completeProgress
                                scaleX = shrink
                                scaleY = shrink
                                translationY = 17.dp.toPx() * completeProgress
                            }
                            .scale(breathScale)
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
                                                Color(0xFF071410).copy(alpha = 0.45f * completeProgress),
                                                Color(0xFF071410).copy(alpha = 0.88f * completeProgress)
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
                                    fontStyle = FontStyle.Italic,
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
                            .alpha(introProgress)
                            .graphicsLayer {
                                val shrink = 1f - 0.055f * completeProgress
                                scaleX = shrink
                                scaleY = shrink
                                translationY = 17.dp.toPx() * completeProgress
                            }
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val ringRadius = size.minDimension * 0.44f

                        // Delicate base chain circle
                        drawCircle(
                            color = Color.White.copy(alpha = 0.32f),
                            radius = ringRadius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.1.dp.toPx())
                        )

                        // Decade-complete celebration: halo, gentle rays, one slow
                        // golden light trail around the ring, soft sparkle dust.
                        if (completeProgress > 0.01f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldBright.copy(alpha = (0.34f + 0.16f * sin(celebration.value * 12.56f).toFloat()) * completeProgress),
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
                                    color = GoldGlow.copy(alpha = (0.10f + 0.05f * sin(celebration.value * 12.56f + r).toFloat()) * completeProgress),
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
                            // Light trail: bright head + fading tail, one lap.
                            val cp = celebration.value
                            if (cp > 0f && cp < 1f) {
                                val headDeg = -90f + 720f * cp
                                val envelope = sin(cp * PI).toFloat().coerceIn(0f, 1f)
                                for (k in 80 downTo 0) {
                                    val aDeg = headDeg - k * 2.2f
                                    val a = aDeg * PI / 180.0
                                    val fade = (1f - k / 80f)
                                    drawCircle(
                                        color = GoldBright.copy(
                                            alpha = fade * fade * 0.95f * envelope
                                        ),
                                        radius = (1.4f + fade * 5.2f).dp.toPx(),
                                        center = Offset(
                                            cx + (ringRadius * cos(a)).toFloat(),
                                            cy + (ringRadius * sin(a)).toFloat()
                                        )
                                    )
                                }
                                val ha = headDeg * PI / 180.0
                                val head = Offset(
                                    cx + (ringRadius * cos(ha)).toFloat(),
                                    cy + (ringRadius * sin(ha)).toFloat()
                                )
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

                        // Elegant gold cross on the ring, midway between the Our Father
                        // bead (top) and the last Hail Mary bead, so it never overlaps
                        // a bead outline. No circle around it; the chain is masked
                        // behind it with a soft dark disc matching the background.
                        val crossAngle = (-106.4) * PI / 180.0
                        val crossX = cx + (ringRadius * 0.94f * cos(crossAngle)).toFloat()
                        val crossY = cy + (ringRadius * 0.94f * sin(crossAngle)).toFloat()
                        val crossCenter = Offset(crossX, crossY)
                        // Softly mask the chain behind the cross without a hard OLED seam.
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF0B1C16).copy(alpha = 1f - completeProgress),
                                    Color(0xFF0B1C16).copy(alpha = 0.72f * (1f - completeProgress)),
                                    Color.Transparent
                                ),
                                center = crossCenter,
                                radius = 19.dp.toPx()
                            ),
                            radius = 19.dp.toPx(),
                            center = crossCenter
                        )
                        // Soft radiant glow, strongest when the decade completes.
                        val crossGlow = 0.18f * (1f - completeProgress)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldBright.copy(alpha = crossGlow),
                                    Color.Transparent
                                ),
                                center = crossCenter,
                                radius = 26.dp.toPx()
                            ),
                            radius = 26.dp.toPx(),
                            center = crossCenter
                        )
                        // Ornate flared-end (budded) gold cross, same design as
                        // the large decade-complete cross, scaled down.
                        drawOrnateCross(
                            center = crossCenter,
                            heightPx = 33.dp.toPx(),
                            alpha = 1f - completeProgress
                        )

                        // Larger Our Father bead above the ring, lit once prayed.
                        val ofCenter = Offset(cx, cy - ringRadius)
                        val ofRadius = 15.dp.toPx()
                        val ofAlpha = 1f - completeProgress * 0.88f
                        if (phase >= 1) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(GoldBright.copy(alpha = 0.55f * ofAlpha), Color.Transparent),
                                    center = ofCenter,
                                    radius = ofRadius * 2.2f
                                ),
                                radius = ofRadius * 2.2f,
                                center = ofCenter
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldPearlCream.copy(alpha = ofAlpha),
                                        GoldRich.copy(alpha = ofAlpha),
                                        GoldDeep.copy(alpha = ofAlpha)
                                    ),
                                    center = Offset(ofCenter.x - ofRadius * 0.3f, ofCenter.y - ofRadius * 0.3f),
                                    radius = ofRadius * 1.35f
                                ),
                                radius = ofRadius,
                                center = ofCenter
                            )
                        } else {
                            drawCircle(
                                color = CreamBackground.copy(alpha = 0.22f * ofAlpha),
                                radius = ofRadius,
                                center = ofCenter
                            )
                            drawCircle(
                                color = GoldGlow.copy(alpha = 0.55f * ofAlpha),
                                radius = ofRadius,
                                center = ofCenter,
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }

                        // Beads swell/glow as the celebration light trail passes them.
                        fun trailSwell(beadDeg: Double): Float {
                            if (completeProgress <= 0.01f || celebration.value <= 0f || celebration.value >= 1f) return 0f
                            val head = -90.0 + 720.0 * celebration.value
                            var diff = (head - beadDeg) % 360.0
                            if (diff < 0) diff += 360.0
                            val env = sin(celebration.value * PI).toFloat().coerceIn(0f, 1f)
                            return if (diff < 55.0) ((1.0 - diff / 55.0).toFloat() * env) else 0f
                        }

                        // 10 evenly spaced, LARGE golden pearl beads on the exact circle
                        for (i in 0 until 10) {
                            val angleDeg = -90.0 + ((i + 1) * (360.0 / 11.0))
                            val rad = angleDeg * PI / 180.0
                            val bx = cx + (ringRadius * cos(rad)).toFloat()
                            val by = cy + (ringRadius * sin(rad)).toFloat()
                            val beadCenter = Offset(bx, by)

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
                                lit -> 10.5.dp.toPx() * (1f + 0.38f * trailSwell(angleDeg))
                                else -> 8.5.dp.toPx()
                            }

                            // Soft outer golden glow for lit beads
                            if (lit) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            GoldBright.copy(alpha = if (isCurrent) 0.58f else 0.28f + 0.55f * trailSwell(angleDeg)),
                                            Color.Transparent
                                        ),
                                        center = beadCenter,
                                        radius = beadRadius * 2.15f
                                    ),
                                    radius = beadRadius * 2.15f,
                                    center = beadCenter
                                )
                            }

                            // 3D-shaded bead body (pearl gold when prayed, translucent ivory when waiting)
                            if (lit) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            GoldPearlCream,
                                            GoldRich,
                                            GoldDeep
                                        ),
                                        center = Offset(bx - beadRadius * 0.3f, by - beadRadius * 0.3f),
                                        radius = beadRadius * 1.35f
                                    ),
                                    radius = beadRadius,
                                    center = beadCenter
                                )
                            } else {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.06f),
                                    radius = beadRadius,
                                    center = beadCenter
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.5f),
                                    radius = beadRadius,
                                    center = beadCenter,
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                        }
                    }
                    // Large ornate gold cross, top centre above the ring,
                    // fading/scaling in gently on decade complete. Drawn in
                    // the space freed by the ring shifting down; it never
                    // covers the mystery title above.
                    if (completeProgress > 0.01f) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val crossH = 68.dp.toPx() *
                                (0.82f + 0.18f * completeProgress) *
                                (1f + 0.045f * sin(celebration.value * 12.56f).toFloat() * completeProgress)
                            drawOrnateCross(
                                center = Offset(
                                    size.width / 2f,
                                    size.height * 0.055f
                                ),
                                heightPx = crossH,
                                alpha = completeProgress,
                                glow = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                                color = GoldGlow,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = bodyText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = if (currentPhase == 12) 26.sp else 30.sp,
                                    fontSize = if (currentPhase == 12) 16.sp else 19.sp
                                ),
                                color = Color.White.copy(alpha = 0.95f),
                                textAlign = TextAlign.Center,
                                fontStyle = if (currentPhase == 0 || currentPhase == 13) FontStyle.Italic else FontStyle.Normal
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
                            "ഓരോ മണിയും ചൊല്ലാൻ സ്ക്രീനിൽ തൊടുക"
                        } else {
                            "Tap anywhere to pray the next bead"
                        },
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.45f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Warm, ad-free completion blessing dialog shown when finishing the Holy Rosary.
 */
@Composable
fun RosaryCompletedDialog(
    language: AppLanguage,
    streakDays: Int,
    onShareBlessing: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Spa,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(40.dp)
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "ജപമാല പൂർത്തിയായി • ദൈവാനുഗ്രഹം"
                            } else {
                                "Rosary Completed • God Bless You"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (language == AppLanguage.ML) {
                        "നിങ്ങൾക്ക് സമാധാനവും അനുഗ്രഹവും"
                    } else {
                        "Blessings and Prayers to You"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Text(
                text = if (language == AppLanguage.ML) {
                    "ഇന്നത്തെ പ്രാർത്ഥന നിങ്ങളുടെ കുടുംബത്തിന് സമാധാനവും ശക്തിയും നൽകട്ടെ." +
                        if (streakDays > 0) "\n\nതുടർച്ചയായി $streakDays ദിവസം ജപമാല ചൊല്ലി." else ""
                } else {
                    "May this time in prayer bring quiet peace and blessing to you and your loved ones." +
                        if (streakDays > 0) "\n\nCurrent prayer streak: $streakDays day${if (streakDays == 1) "" else "s"}." else ""
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "ആമ്മേൻ" else "Amen",
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onShareBlessing) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.ML) "പങ്കിടുക" else "Share",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}

/**
 * Ornate gold cross with flared, budded (trefoil-style) ends, matching the
 * reference design Robin chose: tall vertical, crossbar above centre, every
 * arm widening into a rounded flare at its tip. Drawn as a single Path with
 * a vertical gold gradient and a deep-gold outline.
 */
private fun DrawScope.drawOrnateCross(
    center: Offset,
    heightPx: Float,
    alpha: Float,
    glow: Boolean = false
) {
    if (alpha <= 0.01f || heightPx <= 0f) return
    val h = heightPx
    val shaft = 0.072f * h      // half-width of the narrow shaft
    val flare = 0.142f * h      // half-width at the flared tips
    val arm = 0.295f * h        // half-length of the crossbar
    val armHalf = 0.072f * h    // half-thickness of the crossbar shaft
    val armFlare = 0.132f * h   // half-thickness at crossbar tips
    val barY = -0.17f * h       // crossbar centre, above middle
    val top = -0.5f * h
    val bottom = 0.5f * h

    val path = Path().apply {
        // Top tip (flared), left to right with a gently domed top edge.
        moveTo(-flare, top + 0.03f * h)
        quadraticBezierTo(-flare, top, -flare * 0.45f, top)
        quadraticBezierTo(0f, top - 0.018f * h, flare * 0.45f, top)
        quadraticBezierTo(flare, top, flare, top + 0.03f * h)
        // Concave neck into the right side of the shaft.
        quadraticBezierTo(flare * 0.92f, top + 0.10f * h, shaft, top + 0.14f * h)
        lineTo(shaft, barY - armHalf)
        // Out along the top of the crossbar, flaring at the right tip.
        quadraticBezierTo(arm * 0.72f, barY - armHalf, arm - 0.03f * h, barY - armFlare)
        quadraticBezierTo(arm, barY - armFlare, arm, barY - armFlare * 0.45f)
        quadraticBezierTo(arm + 0.018f * h, barY, arm, barY + armFlare * 0.45f)
        quadraticBezierTo(arm, barY + armFlare, arm - 0.03f * h, barY + armFlare)
        quadraticBezierTo(arm * 0.72f, barY + armHalf, shaft, barY + armHalf)
        // Down the shaft, flaring into the bottom tip.
        lineTo(shaft, bottom - 0.14f * h)
        quadraticBezierTo(flare * 0.92f, bottom - 0.10f * h, flare, bottom - 0.03f * h)
        quadraticBezierTo(flare, bottom, flare * 0.45f, bottom)
        quadraticBezierTo(0f, bottom + 0.018f * h, -flare * 0.45f, bottom)
        quadraticBezierTo(-flare, bottom, -flare, bottom - 0.03f * h)
        quadraticBezierTo(-flare * 0.92f, bottom - 0.10f * h, -shaft, bottom - 0.14f * h)
        lineTo(-shaft, barY + armHalf)
        // Left crossbar tip, mirrored.
        quadraticBezierTo(-arm * 0.72f, barY + armHalf, -arm + 0.03f * h, barY + armFlare)
        quadraticBezierTo(-arm, barY + armFlare, -arm, barY + armFlare * 0.45f)
        quadraticBezierTo(-arm - 0.018f * h, barY, -arm, barY - armFlare * 0.45f)
        quadraticBezierTo(-arm, barY - armFlare, -arm + 0.03f * h, barY - armFlare)
        quadraticBezierTo(-arm * 0.72f, barY - armHalf, -shaft, barY - armHalf)
        lineTo(-shaft, top + 0.14f * h)
        quadraticBezierTo(-flare * 0.92f, top + 0.10f * h, -flare, top + 0.03f * h)
        close()
    }

    withTransform({ translate(center.x, center.y) }) {
        if (glow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldBright.copy(alpha = 0.45f * alpha),
                        Color.Transparent
                    ),
                    center = Offset(0f, -0.05f * h),
                    radius = 0.85f * h
                ),
                radius = 0.85f * h,
                center = Offset(0f, -0.05f * h)
            )
            // Soft halo copies of the cross itself for a radiant edge.
            for (scale in listOf(1.14f, 1.07f)) {
                withTransform({ scale(scale, scale, Offset(0f, 0f)) }) {
                    drawPath(
                        path = path,
                        color = GoldBright.copy(alpha = 0.16f * alpha)
                    )
                }
            }
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    GoldPearlCream.copy(alpha = alpha),
                    GoldBright.copy(alpha = alpha),
                    GoldRich.copy(alpha = alpha),
                    GoldDeep.copy(alpha = alpha)
                ),
                startY = top,
                endY = bottom
            )
        )
        drawPath(
            path = path,
            color = GoldDeep.copy(alpha = 0.85f * alpha),
            style = Stroke(width = (h * 0.016f).coerceAtLeast(1f), join = StrokeJoin.Round)
        )
        // Bright centre ridge for a polished-metal feel.
        drawLine(
            color = GoldPearlHighlight.copy(alpha = 0.55f * alpha),
            start = Offset(0f, top + 0.05f * h),
            end = Offset(0f, bottom - 0.05f * h),
            strokeWidth = (h * 0.02f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }
}
