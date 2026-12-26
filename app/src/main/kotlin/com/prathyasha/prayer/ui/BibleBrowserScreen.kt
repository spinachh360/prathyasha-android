package com.prathyasha.prayer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.BibleAttributions
import com.prathyasha.prayer.data.BibleBook
import com.prathyasha.prayer.data.BibleRepository
import com.prathyasha.prayer.data.BibleTestament
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.ForestInk
import com.prathyasha.prayer.ui.theme.ForestMid
import com.prathyasha.prayer.ui.theme.ForestPrimary
import com.prathyasha.prayer.ui.theme.ForestPrimaryContainer
import com.prathyasha.prayer.ui.theme.GoldWarm

private enum class BibleViewMode {
    HOME,
    CHAPTERS,
    READER
}

/**
 * Full offline Bible browser built on [BibleRepository] (Malayalam IRV, CC BY-SA 4.0).
 *
 * Supports opening directly into a highlighted verse range via
 * [initialBookId], [initialChapter], [highlightFrom], and [highlightTo]
 * so the daily readings screen can link directly to a passage.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleBrowserScreen(
    language: AppLanguage,
    fontScale: Float,
    onAdjustFontScale: (Float) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenDrawer: () -> Unit,
    prefs: AppPreferences? = null,
    initialBookId: Int? = null,
    initialChapter: Int? = null,
    highlightFrom: Int? = null,
    highlightTo: Int? = null,
    onClearInitialTarget: () -> Unit = {},
    onOpenSampleReadings: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val resolvedPrefs = remember(prefs, context) { prefs ?: AppPreferences(context) }
    // Shared process-wide repository; do not close it per screen.
    val repository = remember(context) { BibleRepository.shared(context) }

    var books by remember { mutableStateOf<List<BibleBook>>(emptyList()) }
    var isLoadingBooks by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableIntStateOf(0) }
    var viewMode by rememberSaveable { mutableStateOf(BibleViewMode.HOME) }
    var selectedBookId by rememberSaveable { mutableIntStateOf(1) }
    var selectedChapter by rememberSaveable { mutableIntStateOf(1) }
    var activeHighlightFrom by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeHighlightTo by rememberSaveable { mutableStateOf<Int?>(null) }
    var autoStartTts by rememberSaveable { mutableStateOf(false) }

    var lastRead by remember { mutableStateOf(resolvedPrefs.getBibleLastRead()) }
    var completedChaptersRaw by remember { mutableStateOf(resolvedPrefs.getAllCompletedBibleChapters()) }
    val completedByBook = remember(completedChaptersRaw) {
        buildMap<Int, MutableSet<Int>> {
            completedChaptersRaw.forEach { key ->
                val parts = key.split(':')
                if (parts.size == 2) {
                    val bId = parts[0].toIntOrNull()
                    val ch = parts[1].toIntOrNull()
                    if (bId != null && ch != null) {
                        getOrPut(bId) { mutableSetOf() }.add(ch)
                    }
                }
            }
        }
    }
    var bookSearchQuery by rememberSaveable { mutableStateOf("") }
    var showVerseSearchSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(repository, loadAttempt) {
        isLoadingBooks = true
        loadFailed = false
        try {
            books = withContext(Dispatchers.IO) { repository.listBooks() }
        } catch (_: Exception) {
            // DB copy/open failure is an error state, not an empty library.
            books = emptyList()
            loadFailed = true
        }
        isLoadingBooks = false
    }

    // Apply external jump target (e.g., from Daily Readings screen)
    LaunchedEffect(initialBookId, initialChapter, highlightFrom, highlightTo) {
        if (initialBookId != null && initialChapter != null) {
            selectedBookId = initialBookId
            selectedChapter = initialChapter
            activeHighlightFrom = highlightFrom
            activeHighlightTo = highlightTo ?: highlightFrom
            autoStartTts = false
            viewMode = BibleViewMode.READER
            onClearInitialTarget()
        }
    }

    BackHandler(enabled = viewMode != BibleViewMode.HOME) {
        viewMode = when (viewMode) {
            BibleViewMode.READER -> BibleViewMode.CHAPTERS
            BibleViewMode.CHAPTERS -> BibleViewMode.HOME
            BibleViewMode.HOME -> BibleViewMode.HOME
        }
        autoStartTts = false
    }

    val openReader: (Int, Int, Int?, Int?, Boolean) -> Unit = { bookId, chapter, from, to, startTts ->
        selectedBookId = bookId
        selectedChapter = chapter
        activeHighlightFrom = from
        activeHighlightTo = to ?: from
        autoStartTts = startTts
        resolvedPrefs.saveBibleLastRead(bookId, chapter)
        lastRead = bookId to chapter
        viewMode = BibleViewMode.READER
    }

    val activeBook = books.firstOrNull { it.id == selectedBookId } ?: books.firstOrNull()

    AnimatedContent(
        targetState = viewMode,
        transitionSpec = {
            fadeIn(tween(180, easing = SanctuaryMotion.EaseOut)) togetherWith
                fadeOut(tween(130, easing = SanctuaryMotion.EaseOut))
        },
        label = "bible_view_transition"
    ) { mode ->
        when (mode) {
            BibleViewMode.HOME -> BibleHomeView(
                language = language,
                books = books,
                isLoading = isLoadingBooks,
                loadFailed = loadFailed,
                onRetryLoad = { loadAttempt++ },
                searchQuery = bookSearchQuery,
                onSearchQueryChange = { bookSearchQuery = it },
                lastRead = lastRead,
                completedCounts = completedByBook.mapValues { it.value.size },
                onOpenDrawer = onOpenDrawer,
                onToggleLanguage = onToggleLanguage,
                onListenClick = {
                    val target = lastRead ?: (1 to 1)
                    openReader(target.first, target.second, null, null, true)
                },
                onContinueReading = {
                    val target = lastRead ?: (1 to 1)
                    openReader(target.first, target.second, null, null, false)
                },
                onSelectBook = { book ->
                    selectedBookId = book.id
                    val lr = lastRead
                    selectedChapter = if (lr != null && lr.first == book.id) {
                        lr.second.coerceIn(1, book.chapterCount)
                    } else {
                        1
                    }
                    viewMode = BibleViewMode.CHAPTERS
                },
                onOpenVerseSearch = { showVerseSearchSheet = true },
                onOpenSampleReadings = onOpenSampleReadings,
                contentPadding = contentPadding
            )

            BibleViewMode.CHAPTERS -> {
                if (activeBook != null) {
                    BibleChapterPickerView(
                        language = language,
                        book = activeBook,
                        highlightedChapter = if (lastRead?.first == activeBook.id) lastRead?.second else null,
                        completedChapters = completedByBook[activeBook.id].orEmpty(),
                        onBack = { viewMode = BibleViewMode.HOME },
                        onSelectChapter = { ch ->
                            openReader(activeBook.id, ch, null, null, false)
                        },
                        contentPadding = contentPadding
                    )
                }
            }

            BibleViewMode.READER -> {
                if (activeBook != null) {
                    val isCurrentChapterCompleted = selectedChapter in completedByBook[activeBook.id].orEmpty()
                    BibleVerseReaderView(
                        language = language,
                        books = books,
                        book = activeBook,
                        chapter = selectedChapter,
                        isChapterCompleted = isCurrentChapterCompleted,
                        onToggleChapterCompleted = {
                            completedChaptersRaw = resolvedPrefs.toggleBibleChapterCompleted(activeBook.id, selectedChapter)
                        },
                        onCompleteAndNavigateNext = { newBookId, newChapter ->
                            completedChaptersRaw = resolvedPrefs.markBibleChapterCompleted(activeBook.id, selectedChapter)
                            openReader(newBookId, newChapter, null, null, false)
                        },
                        highlightFrom = activeHighlightFrom,
                        highlightTo = activeHighlightTo,
                        autoStartTts = autoStartTts,
                        onConsumedAutoTts = { autoStartTts = false },
                        fontScale = fontScale,
                        onAdjustFontScale = onAdjustFontScale,
                        onToggleLanguage = onToggleLanguage,
                        repository = repository,
                        onBack = {
                            autoStartTts = false
                            viewMode = BibleViewMode.CHAPTERS
                        },
                        onNavigateChapter = { newBookId, newChapter ->
                            openReader(newBookId, newChapter, null, null, false)
                        },
                        onOpenVerseSearch = { showVerseSearchSheet = true },
                        contentPadding = contentPadding
                    )
                }
            }
        }
    }

    if (showVerseSearchSheet) {
        BibleVerseSearchSheet(
            language = language,
            books = books,
            repository = repository,
            onDismiss = { showVerseSearchSheet = false },
            onSelectVerse = { verse ->
                showVerseSearchSheet = false
                openReader(verse.bookId, verse.chapter, verse.verse, verse.verse, false)
            }
        )
    }
}

@Composable
private fun BibleHomeView(
    language: AppLanguage,
    books: List<BibleBook>,
    isLoading: Boolean,
    loadFailed: Boolean = false,
    onRetryLoad: () -> Unit = {},
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    lastRead: Pair<Int, Int>?,
    completedCounts: Map<Int, Int>,
    onOpenDrawer: () -> Unit,
    onToggleLanguage: () -> Unit,
    onListenClick: () -> Unit,
    onContinueReading: () -> Unit,
    onSelectBook: (BibleBook) -> Unit,
    onOpenVerseSearch: () -> Unit,
    onOpenSampleReadings: (() -> Unit)?,
    contentPadding: PaddingValues
) {
    val filteredBooks = remember(books, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) books
        else {
            books.filter {
                it.nameMl.contains(q, ignoreCase = true) ||
                    it.nameEn.contains(q, ignoreCase = true) ||
                    it.code.contains(q, ignoreCase = true)
            }
        }
    }
    val otBooks = remember(filteredBooks) { filteredBooks.filter { it.testament == BibleTestament.OLD } }
    val ntBooks = remember(filteredBooks) { filteredBooks.filter { it.testament == BibleTestament.NEW } }
    val lastReadBook = remember(books, lastRead) {
        lastRead?.let { (bId, _) -> books.firstOrNull { it.id == bId } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = if (language == AppLanguage.ML) "മെനു തുറക്കുക" else "Open menu"
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.ML) "വിശുദ്ധ ബൈബിൾ" else "Holy Bible",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics { heading() },
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (language == AppLanguage.ML) "മലയാളം IRV • 66 പുസ്തകങ്ങൾ" else "Malayalam IRV • 66 books",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = onOpenVerseSearch,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = if (language == AppLanguage.ML) "വാക്യങ്ങൾ തിരയുക" else "Search Bible verses"
                    )
                }
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }
        }

        // Honest canon note: bundled IRV Malayalam (ebible.org, CC BY-SA)
        // is the 66-book canon; the 7 Catholic deuterocanonical books are
        // not in this source. Never present this as the full 73.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (language == AppLanguage.ML) {
                    "ഈ IRV പതിപ്പിൽ 66 പുസ്തകങ്ങളാണ് ഉള്ളത്. തോബിത്ത്, യൂദിത്ത്, മക്കബായർ തുടങ്ങിയ 7 കത്തോലിക്കാ പുസ്തകങ്ങൾ ഇതിൽ ഉൾപ്പെട്ടിട്ടില്ല."
                } else {
                    "This IRV edition has 66 books. The 7 Catholic deuterocanonical books (Tobit, Judith, Maccabees…) are not included."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics {
                        contentDescription = if (language == AppLanguage.ML) {
                            "ബൈബിൾ തുറക്കുന്നു"
                        } else {
                            "Opening the Bible"
                        }
                    }
                )
            }
            return@Column
        }

        if (loadFailed) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (language == AppLanguage.ML) {
                        "ബൈബിൾ തുറക്കാൻ കഴിഞ്ഞില്ല. വീണ്ടും ശ്രമിക്കുക."
                    } else {
                        "The Bible could not be opened. Please try again."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRetryLoad,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "വീണ്ടും ശ്രമിക്കുക" else "Try again",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Listen to the Bible banner card
            item(key = "listen_banner") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onListenClick)
                        .semantics(mergeDescendants = true) {
                            contentDescription = if (language == AppLanguage.ML) {
                                "ബൈബിൾ കേൾക്കുക, വായനക്കാരൻ തുറന്ന് ഓഡിയോ വായനയ്ക്ക് തയ്യാറാകുക"
                            } else {
                                "Listen to the Bible, opens reader ready for audio playback"
                            }
                        },
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = SanctuaryElevation.cardRaised)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(ForestPrimary, ForestMid)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.ML) {
                                        "ബൈബിൾ കേൾക്കുക"
                                    } else {
                                        "Listen to the Bible"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CreamBackground,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (language == AppLanguage.ML) {
                                        "മലയാളം ശബ്ദവായന (Text-to-Speech)"
                                    } else {
                                        "Offline Malayalam audio reading"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(GoldWarm),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = ForestInk,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Continue reading card
            if (lastRead != null && lastReadBook != null) {
                item(key = "continue_reading") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onContinueReading)
                            .semantics(mergeDescendants = true) {},
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.ML) "വായന തുടരുക" else "Continue reading",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${lastReadBook.nameMl} • ${if (language == AppLanguage.ML) "അദ്ധ്യായം" else "Chapter"} ${lastRead.second}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            // Optional link to Sample Readings
            if (onOpenSampleReadings != null) {
                item(key = "sample_readings_link") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSampleReadings)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (language == AppLanguage.ML) {
                                        "പ്രതിദിന വായനകൾ"
                                    } else {
                                        "Daily Readings"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Search book name (Malayalam + English)
            item(key = "book_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = {
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "പുസ്തകത്തിന്റെ പേര് തിരയുക (മലയാളം / English)"
                            } else {
                                "Search book name (Malayalam / English)"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (language == AppLanguage.ML) "മായ്ക്കുക" else "Clear search"
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            }

            if (filteredBooks.isEmpty()) {
                item(key = "no_books") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "പുസ്തകങ്ങൾ കണ്ടെത്തിയില്ല"
                            } else {
                                "No books found"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "മറ്റൊരു പേര് ശ്രമിച്ചുനോക്കൂ"
                            } else {
                                "Try searching in Malayalam or English"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onSearchQueryChange("") },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.ML) "തിരച്ചിൽ മായ്ക്കുക" else "Clear search",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                if (otBooks.isNotEmpty()) {
                    item(key = "ot_header") {
                        TestamentSectionHeader(
                            title = if (language == AppLanguage.ML) {
                                "പഴയ നിയമം (${otBooks.size})"
                            } else {
                                "Old Testament (${otBooks.size})"
                            }
                        )
                    }
                    items(otBooks, key = { "book_${it.id}" }) { book ->
                        BibleBookRow(
                            book = book,
                            language = language,
                            completedCount = completedCounts[book.id] ?: 0,
                            onClick = { onSelectBook(book) }
                        )
                    }
                }
                if (ntBooks.isNotEmpty()) {
                    item(key = "nt_header") {
                        Spacer(modifier = Modifier.height(4.dp))
                        TestamentSectionHeader(
                            title = if (language == AppLanguage.ML) {
                                "പുതിയ നിയമം (${ntBooks.size})"
                            } else {
                                "New Testament (${ntBooks.size})"
                            }
                        )
                    }
                    items(ntBooks, key = { "book_${it.id}" }) { book ->
                        BibleBookRow(
                            book = book,
                            language = language,
                            completedCount = completedCounts[book.id] ?: 0,
                            onClick = { onSelectBook(book) }
                        )
                    }
                }
            }

            item(key = "attribution_footer") {
                val attr = BibleAttributions.MALAYALAM_IRV
                Text(
                    text = "${attr.translationNameEn} • ${attr.copyrightHolder} • CC BY-SA 4.0",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun TestamentSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
            .semantics { heading() }
    )
}

@Composable
private fun BibleBookRow(
    book: BibleBook,
    language: AppLanguage,
    completedCount: Int = 0,
    onClick: () -> Unit
) {
    val clampedCompleted = completedCount.coerceIn(0, book.chapterCount)
    val percent = AppPreferences.computeBookProgressPercent(clampedCompleted, book.chapterCount)
    val isFinished = clampedCompleted >= book.chapterCount && book.chapterCount > 0
    val chapterSubtitle = if (clampedCompleted > 0) {
        if (language == AppLanguage.ML) {
            "$clampedCompleted/${book.chapterCount} അദ്ധ്യായങ്ങൾ വായിച്ചു"
        } else {
            "$clampedCompleted/${book.chapterCount} read • ${book.nameEn}"
        }
    } else if (language == AppLanguage.ML) {
        "${book.chapterCount} അദ്ധ്യായങ്ങൾ"
    } else {
        "${book.chapterCount} ${if (book.chapterCount == 1) "chapter" else "chapters"} • ${book.nameEn}"
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFinished) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.nameMl,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = chapterSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (clampedCompleted > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { clampedCompleted.toFloat() / book.chapterCount.coerceAtLeast(1) },
                        color = if (isFinished) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
            if (clampedCompleted > 0) {
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isFinished) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isFinished) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFinished) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BibleChapterPickerView(
    language: AppLanguage,
    book: BibleBook,
    highlightedChapter: Int?,
    completedChapters: Set<Int> = emptySet(),
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    contentPadding: PaddingValues
) {
    val chapters = remember(book.id, book.chapterCount) { (1..book.chapterCount).toList() }
    val completedCount = completedChapters.count { it in 1..book.chapterCount }
    val progressPercent = AppPreferences.computeBookProgressPercent(completedCount, book.chapterCount)
    val isBookFinished = completedCount >= book.chapterCount && book.chapterCount > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (language == AppLanguage.ML) "തിരികെ" else "Back"
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.nameMl,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (language == AppLanguage.ML) {
                        "${book.chapterCount} അദ്ധ്യായങ്ങൾ • തിരഞ്ഞെടുക്കുക"
                    } else {
                        "${book.nameEn} • ${book.chapterCount} chapters"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (completedCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isBookFinished) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isBookFinished) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isBookFinished) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }
                }
            }
        }

        // Clean reading progress strip for the book
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBookFinished) {
                        if (language == AppLanguage.ML) "പുസ്തകം പൂർത്തിയാക്കി" else "Book completed"
                    } else if (language == AppLanguage.ML) {
                        "$completedCount / ${book.chapterCount} അദ്ധ്യായങ്ങൾ വായിച്ചു"
                    } else {
                        "$completedCount of ${book.chapterCount} chapters read"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBookFinished) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isBookFinished) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(
                    text = "$progressPercent%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isBookFinished) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            LinearProgressIndicator(
                progress = { completedCount.toFloat() / book.chapterCount.coerceAtLeast(1) },
                color = if (isBookFinished) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 60.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(chapters, key = { it }) { ch ->
                val isCurrent = highlightedChapter == ch
                val isCompleted = ch in completedChapters
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        isCompleted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surfaceContainerLowest
                    },
                    border = BorderStroke(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = when {
                            isCurrent -> MaterialTheme.colorScheme.tertiary
                            isCompleted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .aspectRatio(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectChapter(ch) }
                        .semantics {
                            contentDescription = if (language == AppLanguage.ML) {
                                "${book.nameMl} അദ്ധ്യായം $ch" + if (isCompleted) " വായിച്ചു" else ""
                            } else {
                                "${book.nameEn} chapter $ch" + if (isCompleted) ", completed" else ""
                            }
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "$ch",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.onPrimary
                                isCompleted -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.align(Alignment.Center)
                        )
                        if (isCompleted) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(5.dp)
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCurrent) MaterialTheme.colorScheme.tertiary
                                        else MaterialTheme.colorScheme.primary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
