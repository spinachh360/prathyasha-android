package com.prathyasha.prayer.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.RosaryMysterySet
import kotlinx.coroutines.launch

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

    fun stepIndexFor(decade: Int, bead: Int, prayerId: String): Int =
        steps.indexOfFirst {
            it.decadeNumber == decade && it.beadInDecade == bead && it.prayerId == prayerId
        }.coerceAtLeast(0)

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
            val beadsDone = when {
                currentStep == null -> 0
                currentStep.decadeNumber > decade -> 10
                currentStep.decadeNumber == decade -> currentStep.beadInDecade
                currentStepIndex > stepIndexFor(decade, 10, "fatima_prayer") -> 10
                else -> 0
            }
            val ourFatherDone = currentStep != null &&
                (currentStep.decadeNumber > decade ||
                    (currentStep.decadeNumber == decade &&
                        currentStepIndex > stepIndexFor(decade, 0, "our_father")))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        Image(
                            painter = painterResource(id = mysterySet.artworkRes()),
                            contentDescription = mystery.title.get(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.55f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "രഹസ്യം $decade / 5"
                                } else {
                                    "Mystery $decade of 5"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = mystery.title.get(language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                        if (beadsDone >= 10) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .padding(5.dp)
                                        .size(16.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = mystery.reflection.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = mystery.fruit.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Inline bead strip: larger Our Father bead + 10 Hail Mary beads.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BeadDot(
                                lit = ourFatherDone,
                                large = true,
                                label = if (language == AppLanguage.ML) {
                                    "സ്വർഗ്ഗസ്ഥനായ പിതാവേ"
                                } else {
                                    "Our Father"
                                }
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStepChange(stepIndexFor(decade, 0, "our_father"))
                            }
                            for (bead in 1..10) {
                                BeadDot(
                                    lit = bead <= beadsDone,
                                    large = false,
                                    label = if (language == AppLanguage.ML) {
                                        "നന്മ നിറഞ്ഞ മറിയമേ $bead/10"
                                    } else {
                                        "Hail Mary $bead of 10"
                                    }
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStepChange(stepIndexFor(decade, bead, "hail_mary"))
                                }
                            }
                        }
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "1 സ്വർഗ്ഗസ്ഥനായ പിതാവേ · 10 നന്മ നിറഞ്ഞ മറിയമേ · 1 ത്രിത്വസ്തുതി · ഫാത്തിമ ജപം"
                            } else {
                                "1 Our Father · 10 Hail Mary · 1 Glory Be · Fatima Prayer"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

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
                                .height(46.dp)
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

@Composable
private fun BeadDot(
    lit: Boolean,
    large: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val size = if (large) 26.dp else 20.dp
    val bg by animateColorAsState(
        targetValue = if (lit) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(220),
        label = "bead_dot"
    )
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .semantics { contentDescription = label }
            .smoothClickable(pressedScale = 0.88f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(bg)
                .border(
                    width = 1.dp,
                    color = if (lit) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape
                )
        )
    }
}
