package com.prathyasha.prayer.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.DevotionRegistry
import com.prathyasha.prayer.data.Prayer
import kotlinx.coroutines.launch
import com.prathyasha.prayer.data.LocalizedText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerDetailScreen(
    prayer: Prayer,
    language: AppLanguage,
    fontScale: Float,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAdjustFontScale: (Float) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showBilingual by remember { mutableStateOf(false) }

    KeepScreenOn()

    val detailContext = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(prayer.id) {
        com.prathyasha.prayer.data.AppPreferences(detailContext).recordRecentPrayer(prayer.id)
    }

    val otherLanguage = language.toggle()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = prayer.category.title.get(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = LocalizedText("തിരികെ", "Back").get(language)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) LocalizedText("സൂക്ഷിച്ചത് നീക്കുക", "Remove bookmark").get(language) else LocalizedText("പ്രിയപ്പെട്ടവയിൽ ചേർക്കുക", "Bookmark").get(language),
                            tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText(
                                prayer.title.get(language),
                                "${prayer.title.get(language)}\n\n${prayer.body.get(language)}"
                            )
                            clipboard.setPrimaryClip(clip)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (language == AppLanguage.ML) "പകർത്തി!" else "Prayer copied"
                                )
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = LocalizedText("പകർത്തുക", "Copy").get(language))
                    }
                    IconButton(
                        onClick = {
                            shareText(
                                context,
                                prayer.title.get(language),
                                prayer.body.get(language)
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = LocalizedText("പങ്കുവെക്കുക", "Share").get(language))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = prayer.title.get(language),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = prayer.subtitle.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (DevotionRegistry.forPrayer(prayer.id) != null) {
                StructuredDevotionSection(prayer = prayer, language = language)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Controls bar: language, bilingual toggle, text size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguageTogglePill(
                        language = language,
                        onToggle = onToggleLanguage,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        activeColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilterChip(
                        selected = showBilingual,
                        onClick = { showBilingual = !showBilingual },
                        label = {
                            Text(if (language == AppLanguage.ML) "ഇരുഭാഷ" else "Both")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { onAdjustFontScale((fontScale - 0.1f).coerceAtLeast(com.prathyasha.prayer.data.AppPreferences.FONT_SCALE_MIN)) },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Text("A-", fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = { onAdjustFontScale((fontScale + 0.1f).coerceAtMost(com.prathyasha.prayer.data.AppPreferences.FONT_SCALE_MAX)) },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Text("A+", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    val effectiveScale = com.prathyasha.prayer.data.AppPreferences.effectiveTextScale(
                        userFontScale = fontScale,
                        systemFontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                    )
                    Text(
                        text = prayer.body.get(language),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = (18f * effectiveScale).sp,
                            lineHeight = (31f * effectiveScale).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showBilingual,
                        enter = androidx.compose.animation.expandVertically(
                            animationSpec = androidx.compose.animation.core.tween(
                                durationMillis = SanctuaryMotion.DurationEnter,
                                easing = SanctuaryMotion.EaseOut
                            )
                        ) + androidx.compose.animation.fadeIn(
                            animationSpec = androidx.compose.animation.core.tween(
                                durationMillis = 200,
                                easing = SanctuaryMotion.EaseOut
                            )
                        ),
                        exit = androidx.compose.animation.shrinkVertically(
                            animationSpec = androidx.compose.animation.core.tween(
                                durationMillis = SanctuaryMotion.DurationExit,
                                easing = SanctuaryMotion.EaseOut
                            )
                        ) + androidx.compose.animation.fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(
                                durationMillis = 120,
                                easing = SanctuaryMotion.EaseOut
                            )
                        )
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(20.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = otherLanguage.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = prayer.title.get(otherLanguage),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = prayer.body.get(otherLanguage),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = (16f * effectiveScale).sp,
                                    lineHeight = (27f * effectiveScale).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
