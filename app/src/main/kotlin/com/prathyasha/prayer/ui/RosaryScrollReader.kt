package com.prathyasha.prayer.ui

import com.prathyasha.prayer.ui.theme.BeadChain
import com.prathyasha.prayer.ui.theme.BeadLitEdge
import com.prathyasha.prayer.ui.theme.BeadLitHighlight
import com.prathyasha.prayer.ui.theme.BeadLitMid
import com.prathyasha.prayer.ui.theme.BeadPearlEdge
import com.prathyasha.prayer.ui.theme.BeadPearlMid
import com.prathyasha.prayer.ui.theme.BeadPearlStroke
import com.prathyasha.prayer.ui.theme.CrossGold
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.RosaryMysterySet
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Phase 1 scrolling rosary: one continuous scroll
 * Begin -> 5 mysteries -> End, with sticky section pills and an inline
 * bead strip per decade. Tapping a bead moves the shared step index
 * (so progress saving / resume keeps working), and each decade can
 * expand into the immersive bead-ring counter.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RosaryScrollReader(
    language: AppLanguage,
    mysterySet: RosaryMysterySet,
    steps: List<RosaryStepItem>,
    currentStepIndex: Int,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onStepChange: (Int) -> Unit,
    onOpenImmersive: (decadeIndex: Int, phase: Int) -> Unit,
    onComplete: () -> Unit,
    onUseClassicReader: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Item layout: 0 = sticky pills, 1 = intro, 2 = Begin,
    // 3..7 = decades 1..5, 8 = End
    fun sectionOfItem(item: Int): Int = when {
        item <= 2 -> 0
        item in 3..7 -> item - 2
        else -> 6
    }
    fun itemOfSection(section: Int): Int = when (section) {
        0 -> 2
        in 1..5 -> section + 2
        else -> 8
    }

    val activeSection by remember {
        derivedStateOf { sectionOfItem(listState.firstVisibleItemIndex) }
    }

    // Open at the section the saved/current step belongs to.
    LaunchedEffect(Unit) {
        val step = steps.getOrNull(currentStepIndex)
        val section = when {
            step == null -> 0
            step.decadeNumber in 1..5 -> step.decadeNumber
            currentStepIndex >= steps.lastIndex - 1 -> 6
            else -> 0
        }
        if (section > 0) listState.scrollToItem(itemOfSection(section))
    }

    fun stepIndexForOrNull(decade: Int, bead: Int, prayerId: String): Int? =
        steps.indexOfFirst {
            it.decadeNumber == decade && it.beadInDecade == bead && it.prayerId == prayerId
        }.takeIf { it >= 0 }

    fun stepIndexFor(decade: Int, bead: Int, prayerId: String): Int =
        stepIndexForOrNull(decade, bead, prayerId) ?: 0

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 6.dp,
            bottom = bottomPadding + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        stickyHeader {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    val pills = listOf(
                        0 to (if (language == AppLanguage.ML) "ആരംഭം" else "Begin"),
                        1 to "1", 2 to "2", 3 to "3", 4 to "4", 5 to "5",
                        6 to (if (language == AppLanguage.ML) "സമാപനം" else "End")
                    )
                    items(pills.size) { i ->
                        val (secId, label) = pills[i]
                        val selected = activeSection == secId
                        val bg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerLowest,
                            animationSpec = tween(180),
                            label = "scroll_pill_bg_$secId"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(180),
                            label = "scroll_pill_fg_$secId"
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .smoothClickable(pressedScale = 0.94f) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch {
                                        listState.animateScrollToItem(itemOfSection(secId))
                                    }
                                }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fg,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == AppLanguage.ML) {
                        "താഴേക്ക് സ്ക്രോൾ ചെയ്ത് പ്രാർത്ഥിക്കുക"
                    } else {
                        "Scroll down as you pray"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onUseClassicReader,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "പഴയ രീതി" else "Classic",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // ===== BEGIN =====
        item {
            RosarySectionCard(
                title = if (language == AppLanguage.ML) "ആരംഭം" else "Begin"
            ) {
                listOf("sign_of_cross", "creed", "our_father").forEach { id ->
                    PrayerBlock(id, language)
                }
                Text(
                    text = if (language == AppLanguage.ML) {
                        "നന്മ നിറഞ്ഞ മറിയമേ — മൂന്ന് തവണ"
                    } else {
                        "Hail Mary — three times"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                PrayerBlock("hail_mary", language, showTitle = false)
                PrayerBlock("glory_be", language)
            }
        }

        // ===== FIVE DECADES =====
        items(5) { decadeIdx ->
            val decade = decadeIdx + 1
            val mystery = mysterySet.mysteries[decadeIdx]
            val currentStep = steps.getOrNull(currentStepIndex)
            val fatimaIdx = stepIndexForOrNull(decade, 10, "fatima_prayer")
                ?: stepIndexForOrNull(decade, 0, "fatima_prayer")
            val ourFatherIdx = stepIndexForOrNull(decade, 0, "our_father")
            val beadsDone = when {
                currentStep == null -> 0
                currentStep.decadeNumber > decade -> 10
                currentStep.decadeNumber == decade -> currentStep.beadInDecade
                fatimaIdx != null && currentStepIndex > fatimaIdx -> 10
                else -> 0
            }
            val ourFatherDone = currentStep != null &&
                (currentStep.decadeNumber > decade ||
                    (currentStep.decadeNumber == decade &&
                        ourFatherIdx != null && currentStepIndex > ourFatherIdx))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "രഹസ്യം $decade / 5"
                                } else {
                                    "Mystery $decade of 5"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "$decade. ${mystery.title.get(language)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (beadsDone >= 10) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(5.dp).size(16.dp)
                                )
                            }
                        }
                    }

                    Image(
                        painter = painterResource(id = mysterySet.artworkRes()),
                        contentDescription = mystery.title.get(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )

                    Text(
                        text = mystery.reflection.get(language),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = mystery.fruit.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Curved pearl bead arc using theme-aware container colors.
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            BeadArc(
                                beadsDone = beadsDone,
                                ourFatherDone = ourFatherDone,
                                language = language,
                                onBead = { bead ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (bead == 0) {
                                        onStepChange(stepIndexFor(decade, 0, "our_father"))
                                    } else {
                                        onStepChange(stepIndexFor(decade, bead, "hail_mary"))
                                    }
                                }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = "$beadsDone / 10",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (language == AppLanguage.ML) {
                                            "1 സ്വർഗ്ഗസ്ഥനായ പിതാവേ · 10 നന്മ നിറഞ്ഞ മറിയമേ · 1 ത്രിത്വസ്തുതി"
                                        } else {
                                            "1 Our Father · 10 Hail Mary · 1 Glory Be"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .smoothClickable(pressedScale = 0.92f) {
                                            val phase = when {
                                                beadsDone >= 10 -> 12
                                                beadsDone > 0 -> beadsDone + 1
                                                ourFatherDone -> 1
                                                else -> 0
                                            }
                                            onOpenImmersive(decadeIdx, phase)
                                        }
                                        .semantics {
                                            contentDescription = if (language == AppLanguage.ML) {
                                                "ധ്യാന മോഡ് തുറക്കുക"
                                            } else {
                                                "Open Focus Mode"
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.OpenInFull,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (decade < 5) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .smoothClickable(pressedScale = 0.98f) {
                                    scope.launch {
                                        listState.animateScrollToItem(itemOfSection(decade + 1))
                                    }
                                }
                        ) {
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "${decade + 1}. ${mysterySet.mysteries[decade].title.get(language)}  →"
                                } else {
                                    "Next: ${mysterySet.mysteries[decade].title.get(language)}  →"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                            )
                        }
                    }

                        PrayerBlock("our_father", language)
                        PrayerBlock("hail_mary", language)
                        PrayerBlock("glory_be", language)
                        PrayerBlock("fatima_prayer", language)

                        Button(
                            onClick = {
                                val phase = when {
                                    beadsDone >= 10 -> 12
                                    beadsDone > 0 -> beadsDone + 1
                                    ourFatherDone -> 1
                                    else -> 0
                                }
                                onOpenImmersive(decadeIdx, phase)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ധ്യാന മോഡിൽ ഈ ദശകം"
                                } else {
                                    "Pray this decade in Focus Mode"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                }
            }
        }

        // ===== END =====
        item {
            RosarySectionCard(
                title = if (language == AppLanguage.ML) "സമാപനം" else "End"
            ) {
                PrayerBlock("hail_holy_queen", language)
                PrayerBlock("sign_of_cross", language)
                Button(
                    onClick = onComplete,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "ആമ്മേൻ" else "Amen",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RosarySectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@Composable
private fun PrayerBlock(
    prayerId: String,
    language: AppLanguage,
    showTitle: Boolean = true
) {
    val prayer = remember(prayerId) { PrathyashaContent.getPrayerById(prayerId) } ?: return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (showTitle) {
            Text(
                text = prayer.title.get(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = prayer.body.get(language),
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 27.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Curved rosary bead strip: larger Our Father bead, 10 Hail Mary pearls
 * along a gentle arc, small gold cross at the right end. Tap a bead to
 * move the shared step index.
 */
@Composable
private fun BeadArc(
    beadsDone: Int,
    ourFatherDone: Boolean,
    language: AppLanguage,
    onBead: (Int) -> Unit
) {
    val arcLabel = if (language == AppLanguage.ML) {
        "ജപമാല മണികൾ: $beadsDone / 10 പൂർത്തിയായി"
    } else {
        "Rosary beads: $beadsDone of 10 prayed"
    }
    val nextBeadLabel = if (language == AppLanguage.ML) {
        "അടുത്ത മണിയിലേക്ക്"
    } else {
        "Next bead"
    }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .semantics {
                contentDescription = arcLabel
                onClick(label = nextBeadLabel) {
                    val target = when {
                        !ourFatherDone -> 0
                        beadsDone < 10 -> beadsDone + 1
                        else -> 10
                    }
                    onBead(target)
                    true
                }
            }
            .pointerInput(beadsDone, ourFatherDone) {
                detectTapGestures { tap ->
                    val margin = 26.dp.toPx()
                    val usable = size.width - margin * 2f
                    var best = -1
                    var bestDist = Float.MAX_VALUE
                    for (i in 0..10) {
                        val t = i / 10f
                        val x = margin + usable * t
                        val y = 22.dp.toPx() + sin(t * PI).toFloat() * 34.dp.toPx()
                        val d = hypot(tap.x - x, tap.y - y)
                        if (d < bestDist) {
                            bestDist = d
                            best = i
                        }
                    }
                    if (best >= 0 && bestDist < 40.dp.toPx()) onBead(best)
                }
            }
    ) {
        val margin = 26.dp.toPx()
        val usable = size.width - margin * 2f
        fun beadPos(i: Int): Offset {
            val t = i / 10f
            return Offset(
                margin + usable * t,
                22.dp.toPx() + sin(t * PI).toFloat() * 34.dp.toPx()
            )
        }
        // Chain through the beads
        for (i in 0 until 10) {
            drawLine(
                color = BeadChain,
                start = beadPos(i),
                end = beadPos(i + 1),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        for (i in 0..10) {
            val center = beadPos(i)
            val lit = if (i == 0) ourFatherDone else i <= beadsDone
            val radius = if (i == 0) 13.dp.toPx() else 10.5.dp.toPx()
            if (lit) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BeadLitHighlight, BeadLitMid, BeadLitEdge),
                        center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                        radius = radius * 1.35f
                    ),
                    radius = radius,
                    center = center
                )
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, BeadPearlMid, BeadPearlEdge),
                        center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                        radius = radius * 1.35f
                    ),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = BeadPearlStroke,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }
            // Pearl highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = radius * 0.28f,
                center = Offset(center.x - radius * 0.35f, center.y - radius * 0.4f)
            )
        }
        // Small gold cross at the right end of the arc
        val crossCenter = Offset(size.width - 10.dp.toPx(), 20.dp.toPx())
        drawLine(
            color = CrossGold,
            start = Offset(crossCenter.x, crossCenter.y - 9.dp.toPx()),
            end = Offset(crossCenter.x, crossCenter.y + 9.dp.toPx()),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = CrossGold,
            start = Offset(crossCenter.x - 6.dp.toPx(), crossCenter.y - 3.dp.toPx()),
            end = Offset(crossCenter.x + 6.dp.toPx(), crossCenter.y - 3.dp.toPx()),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
