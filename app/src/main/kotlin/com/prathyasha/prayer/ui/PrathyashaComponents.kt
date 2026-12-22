package com.prathyasha.prayer.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.data.AppLanguage
import java.util.Locale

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
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable { onToggle() }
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

@Composable
private fun LanguageChip(
    text: String,
    selected: Boolean,
    activeColor: Color,
    activeContentColor: Color,
    inactiveContentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) activeColor else Color.Transparent)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) activeContentColor else inactiveContentColor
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
