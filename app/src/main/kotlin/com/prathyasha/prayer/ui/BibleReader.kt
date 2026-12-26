package com.prathyasha.prayer.ui

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.BibleBook
import com.prathyasha.prayer.data.BibleRepository
import com.prathyasha.prayer.data.BibleVerse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun BibleVerseReaderView(
    language: AppLanguage,
    books: List<BibleBook>,
    book: BibleBook,
    chapter: Int,
    isChapterCompleted: Boolean = false,
    onToggleChapterCompleted: () -> Unit = {},
    onCompleteAndNavigateNext: (bookId: Int, chapter: Int) -> Unit = { _, _ -> },
    highlightFrom: Int?,
    highlightTo: Int?,
    autoStartTts: Boolean,
    onConsumedAutoTts: () -> Unit,
    fontScale: Float,
    onAdjustFontScale: (Float) -> Unit,
    onToggleLanguage: () -> Unit,
    repository: BibleRepository,
    onBack: () -> Unit,
    onNavigateChapter: (bookId: Int, chapter: Int) -> Unit,
    onOpenVerseSearch: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var verses by remember(book.id, chapter) { mutableStateOf<List<BibleVerse>>(emptyList()) }
    var isLoading by remember(book.id, chapter) { mutableStateOf(true) }

    // TextToSpeech state (see BibleTts.kt)
    val tts = rememberBibleTts(language) { verses }
    val ttsReady = tts.ttsReady
    val ttsUnavailableReason = tts.ttsUnavailableReason
    val isSpeaking = tts.isSpeaking
    val speakingVerseIndex = tts.speakingVerseIndex
    val stopSpeaking: () -> Unit = tts::stopSpeaking
    val startSpeaking: () -> Unit = { tts.startSpeaking(verses) }

    // Load chapter verses offline on IO dispatcher
    LaunchedEffect(book.id, chapter, repository) {
        stopSpeaking()
        isLoading = true
        verses = withContext(Dispatchers.IO) { repository.verses(book.id, chapter) }
        isLoading = false
    }

    // Scroll to highlighted verse range when opening from search or daily readings
    LaunchedEffect(verses, highlightFrom) {
        if (verses.isNotEmpty() && highlightFrom != null) {
            val targetIdx = verses.indexOfFirst { it.verse >= highlightFrom }.coerceAtLeast(0)
            listState.scrollToItem(targetIdx)
        } else if (verses.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    // Auto-scroll to currently spoken verse
    LaunchedEffect(speakingVerseIndex) {
        if (isSpeaking && speakingVerseIndex in verses.indices) {
            listState.animateScrollToItem(speakingVerseIndex)
        }
    }

    // Start TTS automatically if user entered via "Listen to the Bible"
    LaunchedEffect(autoStartTts, ttsReady, isLoading) {
        if (autoStartTts && !isLoading) {
            if (ttsReady && verses.isNotEmpty()) {
                startSpeaking()
                onConsumedAutoTts()
            } else if (ttsUnavailableReason != null) {
                onConsumedAutoTts()
            }
        }
    }

    // Previous / Next chapter navigation (crossing book boundaries)
    val bookIndex = books.indexOfFirst { it.id == book.id }
    val prevTarget: Pair<Int, Int>? = when {
        chapter > 1 -> book.id to (chapter - 1)
        bookIndex > 0 -> {
            val prevBook = books[bookIndex - 1]
            prevBook.id to prevBook.chapterCount
        }
        else -> null
    }
    val nextTarget: Pair<Int, Int>? = when {
        chapter < book.chapterCount -> book.id to (chapter + 1)
        bookIndex >= 0 && bookIndex < books.lastIndex -> {
            val nextBook = books[bookIndex + 1]
            nextBook.id to 1
        }
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        // Reader Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    stopSpeaking()
                    onBack()
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (language == AppLanguage.ML) "തിരികെ" else "Back to chapters"
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${book.nameMl} $chapter",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${book.nameEn} $chapter",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onOpenVerseSearch,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = if (language == AppLanguage.ML) "വാക്യങ്ങൾ തിരയുക" else "Search verses"
                )
            }
            IconButton(
                onClick = {
                    if (isSpeaking) stopSpeaking() else startSpeaking()
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isSpeaking) {
                        if (language == AppLanguage.ML) "വായന നിർത്തുക" else "Stop reading"
                    } else {
                        if (language == AppLanguage.ML) "കേൾക്കുക" else "Listen to chapter"
                    },
                    tint = if (isSpeaking) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            }
        }

        // Font-scale & language compact toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onAdjustFontScale((fontScale - 0.1f).coerceAtLeast(com.prathyasha.prayer.data.AppPreferences.FONT_SCALE_MIN)) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextDecrease,
                        contentDescription = if (language == AppLanguage.ML) "അക്ഷരവലിപ്പം കുറയ്ക്കുക" else "Decrease font size",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${(fontScale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = { onAdjustFontScale((fontScale + 0.1f).coerceAtMost(com.prathyasha.prayer.data.AppPreferences.FONT_SCALE_MAX)) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextIncrease,
                        contentDescription = if (language == AppLanguage.ML) "അക്ഷരവലിപ്പം കൂട്ടുക" else "Increase font size",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            LanguageTogglePill(language = language, onToggle = onToggleLanguage)
        }

        // Honest TTS unavailable banner
        AnimatedVisibility(
            visible = ttsUnavailableReason != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ttsUnavailableReason.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                } catch (_: Exception) {
                                    // Settings activity unavailable on this device
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp),
                            modifier = Modifier.heightIn(min = 36.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "വോയ്സ് ക്രമീകരണം തുറക്കുക →"
                                } else {
                                    "Open Voice Settings →"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Verse list
        if (isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics {
                        contentDescription = if (language == AppLanguage.ML) {
                            "അദ്ധ്യായം തുറക്കുന്നു"
                        } else {
                            "Opening chapter"
                        }
                    }
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = verses,
                    key = { "${it.bookId}_${it.chapter}_${it.verse}" }
                ) { verse ->
                    val idx = verses.indexOf(verse)
                    val isHighlighted = highlightFrom != null &&
                        verse.verse in highlightFrom..(highlightTo ?: highlightFrom)
                    val isCurrentSpoken = isSpeaking && idx == speakingVerseIndex

                    val bgColor by animateColorAsState(
                        targetValue = when {
                            isCurrentSpoken -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            isHighlighted -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(220),
                        label = "verse_highlight"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .padding(
                                horizontal = if (isHighlighted || isCurrentSpoken) 10.dp else 4.dp,
                                vertical = 6.dp
                            )
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (language == AppLanguage.ML) {
                                    "വാക്യം ${verse.verseLabel}: ${verse.text}"
                                } else {
                                    "Verse ${verse.verseLabel}: ${verse.text}"
                                }
                            },
                        verticalAlignment = Alignment.Top
                    ) {
                        val effectiveScale = com.prathyasha.prayer.data.AppPreferences.effectiveTextScale(
                            userFontScale = fontScale,
                            systemFontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                        )
                        if (isHighlighted) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .heightIn(min = 22.dp)
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(MaterialTheme.colorScheme.tertiary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = verse.verseLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = (12.5f * effectiveScale).sp
                            ),
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(top = 5.dp, end = 10.dp)
                        )
                        Text(
                            text = verse.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = (18f * effectiveScale).sp,
                                lineHeight = (33f * effectiveScale).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Prev / Next chapter bottom bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        top = 6.dp,
                        bottom = contentPadding.calculateBottomPadding() + 8.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        prevTarget?.let { (bId, ch) ->
                            stopSpeaking()
                            onNavigateChapter(bId, ch)
                        }
                    },
                    enabled = prevTarget != null,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (language == AppLanguage.ML) "മുൻ അദ്ധ്യായം" else "Previous")
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isChapterCompleted) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isChapterCompleted) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggleChapterCompleted() }
                        .semantics {
                            contentDescription = if (isChapterCompleted) {
                                if (language == AppLanguage.ML) "വായിച്ചതായി അടയാളപ്പെടുത്തി" else "Marked as read, tap to undo"
                            } else {
                                if (language == AppLanguage.ML) "വായിച്ചതായി അടയാളപ്പെടുത്തുക" else "Mark chapter as read"
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isChapterCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "$chapter / ${book.chapterCount}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isChapterCompleted) FontWeight.Bold else FontWeight.Medium,
                            color = if (isChapterCompleted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                TextButton(
                    onClick = {
                        nextTarget?.let { (bId, ch) ->
                            stopSpeaking()
                            onCompleteAndNavigateNext(bId, ch)
                        }
                    },
                    enabled = nextTarget != null,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (language == AppLanguage.ML) "അടുത്ത അദ്ധ്യായം" else "Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}
