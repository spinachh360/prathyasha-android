package com.prathyasha.prayer.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.DailyVerse
import kotlinx.coroutines.delay
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.CreamTranslucent
import com.prathyasha.prayer.ui.theme.DarkSacredGold
import com.prathyasha.prayer.ui.theme.ForestDeep
import com.prathyasha.prayer.ui.theme.ForestMid
import com.prathyasha.prayer.ui.theme.ForestPrimary
import com.prathyasha.prayer.ui.theme.ForestPrimaryContainer
import com.prathyasha.prayer.ui.theme.GoldWarm
import com.prathyasha.prayer.ui.theme.ForestSplashBg
import com.prathyasha.prayer.ui.theme.ForestSplashOverlayMid
import com.prathyasha.prayer.ui.theme.ForestSplashOverlayTop
import com.prathyasha.prayer.ui.theme.GoldGlow
import com.prathyasha.prayer.ui.theme.MintTranslucent
import com.prathyasha.prayer.data.LocalizedText

@Composable
fun SplashScreen(
    verse: DailyVerse,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val contentAlpha = remember { Animatable(0f) }
    val imageScale = remember { Animatable(if (reducedMotion) 1f else 1.06f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Gentle zoom & fade in
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500, easing = SanctuaryMotion.EaseOut)
        )
    }

    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            imageScale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 2400, easing = SanctuaryMotion.EaseOut)
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
        delay(80)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForestSplashBg)
            .semantics {
                role = Role.Button
                contentDescription = if (language == AppLanguage.ML) {
                    "തുടരാൻ തൊടുക"
                } else {
                    "Tap to continue"
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button
            ) { onDismiss() }
    ) {
        // Constant Holy Family artwork
        Image(
            painter = painterResource(id = R.drawable.holy_family_splash),
            contentDescription = LocalizedText("തിരുക്കുടുംബം", "Holy Family").get(language),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = imageScale.value
                    scaleY = imageScale.value
                }
        )

        // Deep forest gradient overlay at the bottom for crystal-clear quote legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ForestSplashOverlayTop,
                        0.45f to Color.Transparent,
                        0.68f to ForestSplashOverlayMid,
                        1.0f to ForestDeep
                    )
                )
        )

        // App Title at bottom over clean dark green area + Random Bible quote
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .graphicsLayer {
                    alpha = contentAlpha.value
                    translationY = (1f - contentAlpha.value) * 20f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = if (language == AppLanguage.ML) "പ്രത്യാശ" else "Prathyasha",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = GoldGlow.copy(alpha = 0.65f),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )
            Text(
                text = if (language == AppLanguage.ML) "പ്രത്യാശ" else "Prathyasha",
                style = MaterialTheme.typography.headlineMedium,
                color = GoldGlow,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = if (language == AppLanguage.ML) 0.sp else 1.2.sp
            )

            Text(
                text = "“${verse.verse.get(language)}”",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = if (language == AppLanguage.ML) 16.sp else 17.sp,
                    lineHeight = if (language == AppLanguage.ML) 27.sp else 26.sp
                ),
                fontStyle = if (language == AppLanguage.ML) FontStyle.Normal else FontStyle.Italic,
                color = CreamBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = "— ${verse.reference.get(language)}",
                style = MaterialTheme.typography.labelLarge,
                color = ForestPrimaryContainer,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50)),
                color = DarkSacredGold,
                trackColor = CreamTranslucent
            )

            Text(
                text = if (language == AppLanguage.ML) "തുടരാൻ തൊടുക" else "Tap to continue",
                style = MaterialTheme.typography.labelSmall,
                color = MintTranslucent
            )
        }
    }
}

/**
 * First-run language choice, shown once before the splash on a fresh
 * install (existing installs are marked chosen in AppPreferences and
 * never see this). Calm emerald, two large options, no other asks.
 */
@Composable
fun FirstRunLanguageChoice(onChoose: (AppLanguage) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ForestPrimary, ForestSplashBg, ForestDeep)
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = GoldGlow.copy(alpha = 0.65f),
                        shape = CircleShape
                    )
            )
            Text(
                text = "പ്രത്യാശ • Prathyasha",
                style = MaterialTheme.typography.headlineMedium,
                color = GoldGlow,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "ഭാഷ തിരഞ്ഞെടുക്കുക\nChoose your language",
                style = MaterialTheme.typography.bodyLarge,
                color = CreamBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            listOf(
                AppLanguage.ML to "മലയാളം",
                AppLanguage.EN to "English"
            ).forEach { (option, label) ->
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.97f else 1f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                    label = "languagePillPress"
                )
                val isPrimary = option == AppLanguage.ML
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp) // grows at large font scale instead of clipping Malayalam
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .shadow(
                            elevation = if (isPrimary) 10.dp else 4.dp,
                            shape = CircleShape,
                            clip = false
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                if (isPrimary) {
                                    listOf(ForestMid, ForestPrimary, GoldWarm.copy(alpha = 0.55f))
                                } else {
                                    listOf(
                                        CreamBackground.copy(alpha = 0.16f),
                                        CreamBackground.copy(alpha = 0.07f)
                                    )
                                }
                            )
                        )
                        .border(
                            width = if (isPrimary) 1.5.dp else 1.dp,
                            color = GoldGlow.copy(alpha = if (isPrimary) 0.9f else 0.45f),
                            shape = CircleShape
                        )
                        .semantics {
                            role = Role.Button
                            selected = false
                            stateDescription = if (isPrimary) "മലയാളം" else "English"
                            contentDescription = if (isPrimary) {
                                "മലയാളം തിരഞ്ഞെടുക്കുക"
                            } else {
                                "Choose English"
                            }
                        }
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button
                        ) { onChoose(option) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleLarge.copy(lineHeight = 30.sp),
                        color = if (isPrimary) CreamBackground else GoldGlow,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
