package com.prathyasha.prayer.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.data.AppLanguage
import java.util.Locale

/**
 * Shared motion tokens tuned for calm, immediately responsive tactile feedback.
 * Curves derived from strong custom cubic-bezier standards (fast start, graceful settle).
 */
object SanctuaryMotion {
    /** Strong ease-out for entering, exiting, and state-change UI interactions. */
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** Strong ease-in-out for continuous on-screen repositioning. */
    val EaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

    const val DurationQuick = 150
    const val DurationStandard = 220
    const val DurationEnter = 240
    const val DurationExit = 170
}

/**
 * Adds a gentle tactile spring press scale + ripple feedback for smooth, calm touch feel.
 * Uses asymmetric timing: crisp, non-bouncy press down and calm release back to 1f.
 */
fun Modifier.smoothClickable(
    pressedScale: Float = 0.965f,
    role: Role? = Role.Button,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = if (isPressed) {
            tween(durationMillis = 110, easing = SanctuaryMotion.EaseOut)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "smooth_press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            role = role,
            onClick = onClick
        )
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.22f),
    activeColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    activeContentColor: Color = MaterialTheme.colorScheme.primary,
    inactiveContentColor: Color = Color.White.copy(alpha = 0.85f)
) {
    val languageDescription = if (language == AppLanguage.ML) {
        "ഭാഷ: മലയാളം. English-ലേക്ക് മാറ്റാൻ തൊടുക"
    } else {
        "Language: English. Tap to switch to Malayalam"
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = languageDescription
                role = Role.Button
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false),
                role = Role.Button
            ) { onToggle() },
        contentAlignment = Alignment.Center
    ) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        LanguageChip(
            text = "മ",
            selected = language == AppLanguage.ML,
            activeColor = activeColor,
            activeContentColor = activeContentColor,
            inactiveContentColor = inactiveContentColor
        )
        LanguageChip(
            text = "EN",
            selected = language == AppLanguage.EN,
            activeColor = activeColor,
            activeContentColor = activeContentColor,
            inactiveContentColor = inactiveContentColor
        )
    }
    }
}

@Composable
private fun LanguageChip(
    text: String,
    selected: Boolean,
    activeColor: Color,
    activeContentColor: Color,
    inactiveContentColor: Color
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) activeColor else Color.Transparent,
        animationSpec = tween(durationMillis = 180, easing = SanctuaryMotion.EaseOut),
        label = "lang_chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) activeContentColor else inactiveContentColor,
        animationSpec = tween(durationMillis = 180, easing = SanctuaryMotion.EaseOut),
        label = "lang_chip_fg"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

fun shareText(context: Context, title: String, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "$title\n\n$text\n\n— Prathyasha (പ്രത്യാശ)")
    }
    context.startActivity(Intent.createChooser(sendIntent, title))
}

fun formatTime12h(hour24: Int, minute: Int): String {
    val amPm = if (hour24 < 12) "AM" else "PM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
}

/**
 * Keeps the screen gently awake while the user is reading a prayer or praying the Rosary.
 */
@Composable
fun KeepScreenOn() {
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(view) {
        val previous = view.keepScreenOn
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = previous
        }
    }
}

/**
 * True when the system animator duration scale is 0 (Developer options /
 * accessibility "remove animations"). Decorative infinite motion must
 * stop entirely in that case; state changes snap instead of animating.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
}
