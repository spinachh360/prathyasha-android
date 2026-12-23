package com.prathyasha.prayer.ui

import androidx.compose.animation.core.Animatable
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

@Composable
fun SplashScreen(
    verse: DailyVerse,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val contentAlpha = remember { Animatable(0f) }
    val imageScale = remember { Animatable(1.06f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Gentle zoom & fade in
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500, easing = SanctuaryMotion.EaseOut)
        )
    }

    LaunchedEffect(Unit) {
        imageScale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 2400, easing = SanctuaryMotion.EaseOut)
        )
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
            .background(Color(0xFF102A1F))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() }
    ) {
        // Constant Holy Family artwork
        Image(
            painter = painterResource(id = R.drawable.holy_family_splash),
            contentDescription = "Holy Family",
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
                        0.0f to Color(0x280D2118),
                        0.45f to Color.Transparent,
                        0.68f to Color(0xD8112B20),
                        1.0f to Color(0xFF0D2219)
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
                        color = Color(0xFFE9CC87).copy(alpha = 0.65f),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )
            Text(
                text = if (language == AppLanguage.ML) "പ്രത്യാശ" else "Prathyasha",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFE9CC87),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )

            Text(
                text = "“${verse.verse.get(language)}”",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = if (language == AppLanguage.ML) 16.sp else 17.sp,
                    lineHeight = if (language == AppLanguage.ML) 27.sp else 26.sp
                ),
                fontStyle = FontStyle.Italic,
                color = Color(0xFFFAF6EE),
                textAlign = TextAlign.Center
            )

            Text(
                text = "— ${verse.reference.get(language)}",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFD6EADF),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50)),
                color = Color(0xFFE2C07A),
                trackColor = Color(0x33FAF6EE)
            )

            Text(
                text = if (language == AppLanguage.ML) "തുടരാൻ തൊടുക" else "Tap to continue",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xAAD6EADF)
            )
        }
    }
}
