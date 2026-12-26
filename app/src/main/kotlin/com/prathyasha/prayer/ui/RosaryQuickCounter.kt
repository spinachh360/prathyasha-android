package com.prathyasha.prayer.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.LocalizedText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun RosaryQuickCounter(
    language: AppLanguage,
    quickCount: Int,
    quickTarget: Int,
    onQuickCountChange: (Int) -> Unit,
    onQuickTargetChange: (Int) -> Unit,
    bottomPadding: Dp
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()

    val safeTarget = quickTarget.coerceAtLeast(1)
    val isGoalReached = quickCount >= safeTarget
    val cycleNumber = if (quickCount == 0) 1 else ((quickCount - 1) / safeTarget) + 1
    val countInCycle = if (quickCount == 0) 0 else ((quickCount - 1) % safeTarget) + 1
    val rawProgress = if (quickCount == 0) 0f else (countInCycle.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val remaining = (safeTarget - quickCount).coerceAtLeast(0)

    // Smooth orbital arc fill
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "quick_counter_progress"
    )

    // Ripple ring fired on every tap
    val rippleProgress = remember { Animatable(1f) }
    // Celebratory pulse fired whenever a cycle target is completed
    val goalBurstProgress = remember { Animatable(1f) }
    // Track subtle orb pop scale on increment
    val orbPop = remember { Animatable(1f) }

    // Inline 2-step reset safety so accidental taps never lose progress
    var confirmReset by remember { mutableStateOf(false) }
    LaunchedEffect(confirmReset) {
        if (confirmReset) {
            delay(3000L)
            confirmReset = false
        }
    }

    // Track last count to drive odometer slide direction
    var previousCount by remember { mutableIntStateOf(quickCount) }
    LaunchedEffect(quickCount) {
        if (quickCount > previousCount && quickCount > 0 && quickCount % safeTarget == 0) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (!reducedMotion) {
                scope.launch {
                    goalBurstProgress.snapTo(0f)
                    goalBurstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
        previousCount = quickCount
    }

    // Calm breathing glow while goal is reached
    val breathScale = if (reducedMotion || !isGoalReached) {
        1f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "goal_breath")
        val value by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = SanctuaryMotion.EaseInOut),
                repeatMode = RepeatMode.Reverse
            ),
            label = "goal_breath_scale"
        )
        value
    }

    // Theme tokens (no hardcoded hex values)
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val surfaceElevated = MaterialTheme.colorScheme.surfaceContainerHigh

    val accentColor by animateColorAsState(
        targetValue = if (isGoalReached) tertiaryColor else primaryColor,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 320, easing = SanctuaryMotion.EaseOut),
        label = "quick_counter_accent"
    )
    val orbTopColor by animateColorAsState(
        targetValue = if (isGoalReached) tertiaryColor else primaryColor,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 360, easing = SanctuaryMotion.EaseOut),
        label = "quick_counter_orb_top"
    )
    val orbBottomColor by animateColorAsState(
        targetValue = if (isGoalReached) primaryColor else primaryColor.copy(alpha = 0.84f),
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 360, easing = SanctuaryMotion.EaseOut),
        label = "quick_counter_orb_bottom"
    )

    val triggerCountTap: () -> Unit = {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        confirmReset = false
        onQuickCountChange(quickCount + 1)
        if (!reducedMotion) {
            scope.launch {
                rippleProgress.snapTo(0f)
                rippleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
                )
            }
            scope.launch {
                orbPop.snapTo(0.93f)
                orbPop.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    val stateDesc = if (language == AppLanguage.ML) {
        "$quickCount / $safeTarget"
    } else {
        "$quickCount of $safeTarget"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 18.dp,
                bottom = bottomPadding + 24.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = if (language == AppLanguage.ML) "ലളിതമായ ജപ കൗണ്ടർ" else "Quick Prayer Counter",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (language == AppLanguage.ML) {
                "ദൈവകരുണ ജപമാല, നൊവേന, അല്ലെങ്കിൽ സ്തുതികൾക്കായി"
            } else {
                "Tap the orb for Divine Mercy, litanies, or daily prayers"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Segmented target selector pill bar
        Surface(
            shape = RoundedCornerShape(50),
            color = surfaceElevated,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(10, 33, 50, 100).forEach { target ->
                    val selected = quickTarget == target
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) primaryColor else Color.Transparent,
                        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 200),
                        label = "preset_bg_$target"
                    )
                    val pillFg by animateColorAsState(
                        targetValue = if (selected) onPrimaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 200),
                        label = "preset_fg_$target"
                    )
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = if (language == AppLanguage.ML) "ലക്ഷ്യം $target" else "Target $target"
                            ) {
                                if (quickTarget != target) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    confirmReset = false
                                    onQuickTargetChange(target)
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$target",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = pillFg,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Centerpiece: orbital progress ring + ripple halo + glowing tactile orb
        Box(
            modifier = Modifier.size(284.dp),
            contentAlignment = Alignment.Center
        ) {
            // Animated ring, tap ripple, completion burst, and leading bead dot
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val ringRadius = (size.minDimension / 2f) - 22.dp.toPx()
                val ringStroke = 10.dp.toPx()

                // Tap ripple expanding outward
                val r = rippleProgress.value
                if (r < 0.999f) {
                    val rippleRadius = ringRadius * (0.86f + 0.19f * r)
                    drawCircle(
                        color = accentColor.copy(alpha = (1f - r) * 0.36f),
                        radius = rippleRadius,
                        center = center,
                        style = Stroke(width = (10f * (1f - r) + 2f).dp.toPx() * 0.35f)
                    )
                }

                // Celebratory golden halo burst on cycle completion
                val g = goalBurstProgress.value
                if (g < 0.999f) {
                    val burstRadius = ringRadius * (0.94f + 0.20f * g)
                    drawCircle(
                        color = tertiaryColor.copy(alpha = (1f - g) * 0.55f),
                        radius = burstRadius,
                        center = center,
                        style = Stroke(width = (14.dp.toPx() * (1f - g)).coerceAtLeast(1f))
                    )
                }

                // Subtle outer track
                drawCircle(
                    color = trackColor,
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = ringStroke)
                )

                // Active progress arc
                val sweep = animatedProgress * 360f
                if (sweep > 0.5f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(primaryColor, accentColor, primaryColor),
                            center = center
                        ),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                        size = Size(ringRadius * 2f, ringRadius * 2f),
                        style = Stroke(width = ringStroke, cap = StrokeCap.Round)
                    )

                    // Leading glowing bead traveling along the arc tip
                    val angleRad = (-90.0 + sweep) * (PI / 180.0)
                    val tip = Offset(
                        x = center.x + (ringRadius * cos(angleRad)).toFloat(),
                        y = center.y + (ringRadius * sin(angleRad)).toFloat()
                    )
                    drawCircle(
                        color = tertiaryContainer.copy(alpha = 0.55f),
                        radius = 12.dp.toPx(),
                        center = tip
                    )
                    drawCircle(
                        color = tertiaryColor,
                        radius = 6.5.dp.toPx(),
                        center = tip
                    )
                    drawCircle(
                        color = onPrimaryColor.copy(alpha = 0.85f),
                        radius = 2.5.dp.toPx(),
                        center = tip
                    )
                }
            }

            // Central tactile tap orb
            Box(
                modifier = Modifier
                    .size(214.dp)
                    .graphicsLayer {
                        val s = orbPop.value * breathScale
                        scaleX = s
                        scaleY = s
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(orbTopColor, orbBottomColor)
                        )
                    )
                    .semantics(mergeDescendants = true) {
                        contentDescription = LocalizedText(
                            "എണ്ണാൻ തൊടുക",
                            "Tap to count prayer"
                        ).get(language)
                        stateDescription = stateDesc
                    }
                    .smoothClickable(pressedScale = 0.94f, onClick = triggerCountTap),
                contentAlignment = Alignment.Center
            ) {
                // Delicate inner rim sheen
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val innerRadius = (size.minDimension / 2f) - 10.dp.toPx()
                    drawCircle(
                        color = onPrimaryColor.copy(alpha = 0.18f),
                        radius = innerRadius,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Subtle rosary icon mark above the number
                    Icon(
                        painter = painterResource(id = R.drawable.ic_rosary_hands),
                        contentDescription = null,
                        tint = tertiaryContainer.copy(alpha = 0.92f),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    // Odometer animated counter number
                    AnimatedContent(
                        targetState = quickCount,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                val up = targetState >= initialState
                                (slideInVertically(tween(170, easing = SanctuaryMotion.EaseOut)) {
                                    if (up) it / 2 else -it / 2
                                } + fadeIn(tween(150)) + scaleIn(initialScale = 0.88f, animationSpec = tween(170))) togetherWith
                                    (slideOutVertically(tween(130, easing = SanctuaryMotion.EaseOut)) {
                                        if (up) -it / 2 else it / 2
                                    } + fadeOut(tween(110)) + scaleOut(targetScale = 0.88f, animationSpec = tween(130))) using
                                    SizeTransform(clip = false)
                            }
                        },
                        label = "quick_counter_digits"
                    ) { count ->
                        val sysScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                        val orbDigitScale = (1.25f / sysScale.coerceAtLeast(1f)).coerceIn(0.65f, 1f)
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = (if (count >= 100) 50f else 58f).sp * orbDigitScale,
                                lineHeight = 62.sp * orbDigitScale
                            ),
                            color = onPrimaryColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    // Target / cycle subtitle
                    Text(
                        text = if (cycleNumber > 1) {
                            if (language == AppLanguage.ML) "ചക്രം $cycleNumber • $countInCycle/$safeTarget"
                            else "Cycle $cycleNumber • $countInCycle/$safeTarget"
                        } else {
                            "/ $safeTarget"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = tertiaryContainer,
                        maxLines = 1
                    )

                    if (androidx.compose.ui.platform.LocalDensity.current.fontScale < 1.3f) {
                        Spacer(modifier = Modifier.height(8.dp))

                        // Compact tap hint pill inside orb
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = onPrimaryColor.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isGoalReached) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = onPrimaryColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when {
                                        isGoalReached && quickCount % safeTarget == 0 ->
                                            if (language == AppLanguage.ML) "പൂർത്തിയായി" else "Done"
                                        else ->
                                            if (language == AppLanguage.ML) "തൊടുക" else "Tap"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onPrimaryColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live status pill below orb
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isGoalReached) {
                tertiaryContainer.copy(alpha = 0.65f)
            } else {
                primaryContainer.copy(alpha = 0.55f)
            }
        ) {
            Text(
                text = when {
                    isGoalReached -> if (language == AppLanguage.ML) {
                        "ലക്ഷ്യം പൂർത്തിയായി ✓ • തുടരാൻ തൊടുക"
                    } else {
                        "Goal reached ✓ • Keep tapping to continue"
                    }
                    quickCount == 0 -> if (language == AppLanguage.ML) {
                        "ആരംഭിക്കാൻ മണിയിൽ തൊടുക"
                    } else {
                        "Tap the orb to begin"
                    }
                    else -> if (language == AppLanguage.ML) {
                        "$remaining ബാക്കി"
                    } else {
                        "$remaining remaining"
                    }
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isGoalReached) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tactile 10-bead decade strip (fills gold 1..10 even on 33/50/100 goals)
        val beadsFilledInDecade = when {
            quickCount == 0 -> 0
            quickCount % 10 == 0 -> 10
            else -> quickCount % 10
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            repeat(10) { idx ->
                val filled = idx < beadsFilledInDecade
                val isCurrent = idx == beadsFilledInDecade - 1 && quickCount > 0
                val beadColor by animateColorAsState(
                    targetValue = when {
                        isCurrent -> tertiaryColor
                        filled -> primaryColor
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    },
                    animationSpec = tween(durationMillis = if (reducedMotion) 0 else 200),
                    label = "bead_color_$idx"
                )
                val beadScale by animateFloatAsState(
                    targetValue = if (isCurrent) 1.32f else if (filled) 1.05f else 0.85f,
                    animationSpec = if (reducedMotion) {
                        tween(0)
                    } else {
                        spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium)
                    },
                    label = "bead_scale_$idx"
                )
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .graphicsLayer {
                            scaleX = beadScale
                            scaleY = beadScale
                        }
                        .clip(CircleShape)
                        .background(beadColor)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Ergonomic Undo (-1) & safe 2-tap Reset row
        Row(
            modifier = Modifier.fillMaxWidth(0.88f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (quickCount > 0) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        confirmReset = false
                        onQuickCountChange(quickCount - 1)
                    }
                },
                enabled = quickCount > 0,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.ML) "ഒന്ന് കുറയ്ക്കുക" else "Undo",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = {
                    if (quickCount == 0) return@OutlinedButton
                    if (quickCount >= 5 && !confirmReset) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        confirmReset = true
                    } else {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        confirmReset = false
                        onQuickCountChange(0)
                    }
                },
                enabled = quickCount > 0,
                shape = RoundedCornerShape(50),
                border = if (confirmReset) {
                    BorderStroke(1.2.dp, MaterialTheme.colorScheme.error)
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = if (confirmReset) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (confirmReset) {
                        if (language == AppLanguage.ML) "ഉറപ്പാണോ?" else "Tap again"
                    } else {
                        if (language == AppLanguage.ML) "റീസെറ്റ്" else "Reset"
                    },
                    color = if (confirmReset) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
