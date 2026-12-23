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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.RosaryMysterySet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@androidx.annotation.DrawableRes
fun RosaryMysterySet.artworkRes(): Int = when (this) {
    RosaryMysterySet.JOYFUL -> R.drawable.rosary_joyful
    RosaryMysterySet.SORROWFUL -> R.drawable.rosary_sorrowful
    RosaryMysterySet.GLORIOUS -> R.drawable.rosary_glorious
    RosaryMysterySet.LUMINOUS -> R.drawable.rosary_luminous
}

/**
 * Full-screen serene Meditative Rosary mode:
 * circular ring of 10 glowing golden beads orbiting the sacred mystery artwork.
 * Tap anywhere to advance bead-by-bead through all 5 decades.
 */
@Composable
fun RosaryMeditativeOverlay(
    mysterySet: RosaryMysterySet,
    language: AppLanguage,
    initialDecadeIndex: Int = 0,
    onClose: () -> Unit,
    onCompleteRosary: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var decadeIndex by remember { mutableIntStateOf(initialDecadeIndex.coerceIn(0, 4)) }
    // 0 = Intro reflection, 1 = Our Father, 2..11 = Hail Mary 1..10, 12 = Glory Be & Fatima, 13 = Decade Complete
    var phase by remember { mutableIntStateOf(0) }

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

    val advance: () -> Unit = {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (phase < 13) {
            phase++
        } else if (decadeIndex < 4) {
            decadeIndex++
            phase = 0
        } else {
            onCompleteRosary()
        }
    }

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
                            Color(0xFF0A1E15),
                            Color(0xFF102C20),
                            Color(0xFF07150F)
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = advance
                )
        ) {
            // Subtle warm golden aura behind the bead ring
            val auraAlpha by animateFloatAsState(
                targetValue = if (phase == 13) 0.34f else 0.14f + (completedBeads * 0.014f),
                animationSpec = tween(420, easing = SanctuaryMotion.EaseOut),
                label = "meditative_aura"
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFE9CC87).copy(alpha = auraAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.40f),
                        radius = size.minDimension * 0.62f
                    ),
                    center = Offset(size.width / 2f, size.height * 0.40f),
                    radius = size.minDimension * 0.62f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top minimal header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color(0xFFFAF6EE),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "രഹസ്യം ${decadeIndex + 1} / 5"
                            } else {
                                "Mystery ${decadeIndex + 1} / 5"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE9CC87),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.size(40.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = mystery.title.get(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFAF6EE),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(0.55f))

                // Glowing 10-bead circular rosary ring around mystery artwork
                Box(
                    modifier = Modifier.size(276.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val ringRadius = size.minDimension * 0.44f

                        // Delicate connecting chain circle
                        drawCircle(
                            color = Color(0xFFE9CC87).copy(alpha = 0.28f),
                            radius = ringRadius,
                            center = Offset(cx, cy),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                        )

                        // Tiny glowing cross at top-left position (like traditional visual cue)
                        val crossAngle = (-118.0) * PI / 180.0
                        val crossX = cx + (ringRadius * cos(crossAngle)).toFloat()
                        val crossY = cy + (ringRadius * sin(crossAngle)).toFloat()
                        val crossColor = Color(0xFFE9CC87).copy(alpha = 0.78f)
                        drawLine(
                            color = crossColor,
                            start = Offset(crossX, crossY - 7.dp.toPx()),
                            end = Offset(crossX, crossY + 7.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = crossColor,
                            start = Offset(crossX - 5.dp.toPx(), crossY - 2.dp.toPx()),
                            end = Offset(crossX + 5.dp.toPx(), crossY - 2.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        // 10 circular rosary beads arranged around the ring
                        for (i in 0 until 10) {
                            val angleDeg = -90.0 + (i * 36.0)
                            val rad = angleDeg * PI / 180.0
                            val bx = cx + (ringRadius * cos(rad)).toFloat()
                            val by = cy + (ringRadius * sin(rad)).toFloat()
                            val lit = i < completedBeads
                            val isCurrent = i == completedBeads - 1 && phase in 2..11

                            if (lit) {
                                drawCircle(
                                    color = Color(0xFFF3D58D).copy(alpha = if (isCurrent) 0.42f else 0.20f),
                                    radius = if (isCurrent) 17.dp.toPx() else 12.dp.toPx(),
                                    center = Offset(bx, by)
                                )
                            }

                            drawCircle(
                                color = if (lit) Color(0xFFF5D88A) else Color.White.copy(alpha = 0.22f),
                                radius = if (isCurrent) 8.5.dp.toPx() else if (lit) 7.dp.toPx() else 5.5.dp.toPx(),
                                center = Offset(bx, by)
                            )
                        }
                    }

                    // Mystery artwork framed cleanly in center
                    Image(
                        painter = painterResource(id = mysterySet.artworkRes()),
                        contentDescription = mystery.title.get(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(182.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                color = Color(0xFFE9CC87).copy(alpha = if (phase == 13) 0.85f else 0.42f),
                                shape = CircleShape
                            )
                    )
                }

                Spacer(modifier = Modifier.weight(0.45f))

                // Current prayer text area with smooth animated swap
                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        (slideInVertically(tween(200, easing = SanctuaryMotion.EaseOut)) { it / 8 } +
                            fadeIn(tween(200, easing = SanctuaryMotion.EaseOut))) togetherWith
                            (slideOutVertically(tween(130, easing = SanctuaryMotion.EaseOut)) { -it / 8 } +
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
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFE9CC87),
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = bodyText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 23.sp,
                                fontSize = if (currentPhase == 12) 13.5.sp else 15.sp
                            ),
                            color = Color(0xFFFAF6EE).copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            fontStyle = if (currentPhase == 0 || currentPhase == 13) FontStyle.Italic else FontStyle.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = if (language == AppLanguage.ML) {
                        "മുന്നോട്ട് പോകാൻ സ്ക്രീനിൽ എവിടെയെങ്കിലും തൊടുക"
                    } else {
                        "Tap anywhere on the screen to continue"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD6EADF).copy(alpha = 0.62f),
                    textAlign = TextAlign.Center
                )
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
                    painter = painterResource(id = R.drawable.ic_rosary_hands),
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
