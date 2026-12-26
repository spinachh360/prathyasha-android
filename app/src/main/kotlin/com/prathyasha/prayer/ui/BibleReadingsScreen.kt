package com.prathyasha.prayer.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.BibleBook
import com.prathyasha.prayer.data.BibleRepository
import com.prathyasha.prayer.data.LectionaryDay
import com.prathyasha.prayer.data.LectionaryReading
import com.prathyasha.prayer.data.LectionaryRepository
import com.prathyasha.prayer.data.LiturgicalRite
import com.prathyasha.prayer.data.ReadingType
import com.prathyasha.prayer.data.LectionaryEmptyAction
import com.prathyasha.prayer.data.lectionaryEmptyAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.ForestDeep
import com.prathyasha.prayer.ui.theme.ForestPrimaryContainer
import com.prathyasha.prayer.ui.theme.GoldAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReadingsScreen(
    language: AppLanguage,
    fontScale: Float = 1f,
    selectedRite: LiturgicalRite,
    onSelectRite: (LiturgicalRite) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenBiblePassage: (bookId: Int, chapter: Int, verseFrom: Int, verseTo: Int) -> Unit = { _, _, _, _ -> },
    onOpenNotes: () -> Unit = {},
    onOpenBible: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val lectionaryRepo = remember(context) { LectionaryRepository.shared(context) }
    // First Bible use happens here / in the browser: the shared
    // repository copies the DB lazily on its first query (IO below).
    val bibleRepo = remember(context) { BibleRepository.shared(context) }

    var dayOffset by rememberSaveable { mutableIntStateOf(0) }
    var showRiteSheet by rememberSaveable { mutableStateOf(false) }

    val dateKey = remember(dayOffset) { LectionaryRepository.dateKeyForOffset(dayOffset) }
    val weekdayText = remember(dayOffset, language) {
        LectionaryRepository.weekdayLabel(dayOffset, language)
    }
    val fullDateText = remember(dayOffset, language) {
        LectionaryRepository.fullDateLabel(dayOffset, language)
    }

    // Parsed off the main thread; null + !loaded means "still loading",
    // null + loaded means honestly "no verified entry for this date".
    var lectionaryDay by remember { mutableStateOf<LectionaryDay?>(null) }
    var lectionaryLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(lectionaryRepo, dateKey, selectedRite) {
        lectionaryLoaded = false
        lectionaryDay = lectionaryRepo.getDayAsync(dateKey, selectedRite)
        lectionaryLoaded = true
    }

    var bookByCode by remember { mutableStateOf<Map<String, BibleBook>>(emptyMap()) }
    var previewByKey by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    LaunchedEffect(bibleRepo) {
        bookByCode = withContext(Dispatchers.IO) {
            bibleRepo.listBooks().associateBy { it.code.uppercase() }
        }
    }

    LaunchedEffect(lectionaryDay, bookByCode) {
        val day = lectionaryDay
        if (day == null || bookByCode.isEmpty()) {
            previewByKey = emptyMap()
        } else {
            previewByKey = withContext(Dispatchers.IO) {
                buildMap {
                    day.readings.forEach { r ->
                        if (!r.isDeuterocanonical) {
                            val book = bookByCode[r.bookCode.uppercase()]
                            if (book != null) {
                                val firstLine = bibleRepo
                                    .verseRange(book.id, r.chapter, r.verseFrom, r.verseFrom)
                                    .firstOrNull()
                                    ?.text
                                if (!firstLine.isNullOrBlank()) {
                                    put("${r.type.name}_${r.bookCode}_${r.chapter}_${r.verseFrom}", firstLine)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val currentDay = lectionaryDay
    val seasonTitle = currentDay?.season?.get(language)?.takeIf { it.isNotBlank() }
        ?: if (!lectionaryLoaded) {
            ""
        } else if (language == AppLanguage.ML) {
            "പ്രതിദിന വായനകൾ ലഭ്യമല്ല"
        } else {
            "Calendar readings pending"
        }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Banner Image with Weekday, Full Date, and Season/Feast Overlay
        item(key = "hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.banner_bible_vayana),
                    contentDescription = if (language == AppLanguage.ML) "ബൈബിൾ വായന ബാനർ" else "Daily Bible Readings banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ForestDeep.copy(alpha = 0.65f),
                                    ForestDeep.copy(alpha = 0.30f),
                                    ForestDeep.copy(alpha = 0.88f)
                                )
                            )
                        )
                )

                // Top bar inside hero
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 4.dp,
                            end = 16.dp,
                            top = contentPadding.calculateTopPadding() + 6.dp
                        )
                        .heightIn(min = 56.dp),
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
                                contentDescription = if (language == AppLanguage.ML) "മെനു തുറക്കുക" else "Open menu",
                                tint = CreamBackground
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (language == AppLanguage.ML) "പ്രതിദിന വായനകൾ" else "Daily Readings",
                            style = MaterialTheme.typography.titleLarge,
                            color = CreamBackground,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }

                // Date & liturgical season overlay at bottom
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = weekdayText,
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = fullDateText,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CreamBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = seasonTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestPrimaryContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2. Day Switcher (Left/Right arrows + Yesterday / Today / Tomorrow pills)
        item(key = "day_switcher") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = { dayOffset-- },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = if (language == AppLanguage.ML) "മുൻ ദിവസം" else "Previous day",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                val pills = listOf(
                    -1 to (if (language == AppLanguage.ML) "ഇന്നലെ" else "Yesterday"),
                    0 to (if (language == AppLanguage.ML) "ഇന്ന്" else "Today"),
                    1 to (if (language == AppLanguage.ML) "നാളെ" else "Tomorrow")
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pills.forEach { (offset, label) ->
                        val isSelected = dayOffset == offset
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .selectable(selected = isSelected, role = Role.Tab) { dayOffset = offset }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { dayOffset++ },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = if (language == AppLanguage.ML) "അടുത്ത ദിവസം" else "Next day",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 3. Rite Picker Chip
        item(key = "rite_chip") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "വചനശുശ്രൂഷ" else "Liturgy of the Word",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button) { showRiteSheet = true }
                        .semantics {
                            contentDescription = if (language == AppLanguage.ML) {
                                "റീത്ത് മാറ്റുക: ${selectedRite.title.ml}"
                            } else {
                                "Change liturgical rite: ${selectedRite.title.en}"
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Church,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = selectedRite.title.get(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 4. Readings list, loading state, or honest empty state
        if (!lectionaryLoaded) {
            item(key = "loading_state") {
                SanctuaryLoadingState(
                    label = if (language == AppLanguage.ML) {
                        "വായനകൾ ലോഡ് ചെയ്യുന്നു"
                    } else {
                        "Loading readings"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 32.dp)
                )
            }
        } else if (currentDay == null) {
            item(key = "empty_state") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "ഈ ദിവസത്തെ വായനകൾ ഇതുവരെ ചേർത്തിട്ടില്ല"
                            } else {
                                "Readings for this day are not added yet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "$fullDateText ($dateKey) • ${selectedRite.title.ml}\n\nകലണ്ടർ ഡാറ്റ ലഭ്യമാകുമ്പോൾ ഇവിടെ ദൈനംദിന വായനകൾ കാണാം. അതുവരെ മുഴുവൻ മലയാളം IRV ബൈബിൾ വായിക്കാം."
                            } else {
                                "$fullDateText ($dateKey) • ${selectedRite.title.en}\n\nVerified liturgical calendar entries have not been added for this date yet. You can read the full offline Malayalam IRV Bible anytime."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        // One clear action: back to today when browsing
                        // another date, otherwise into the offline Bible.
                        val emptyAction = lectionaryEmptyAction(dayOffset)
                        Button(
                            onClick = {
                                when (emptyAction) {
                                    LectionaryEmptyAction.BACK_TO_TODAY -> dayOffset = 0
                                    LectionaryEmptyAction.OPEN_BIBLE -> onOpenBible()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = when (emptyAction) {
                                    LectionaryEmptyAction.BACK_TO_TODAY ->
                                        if (language == AppLanguage.ML) "ഇന്നത്തെ വായനകളിലേക്ക് മടങ്ങുക" else "Back to today's readings"
                                    LectionaryEmptyAction.OPEN_BIBLE ->
                                        if (language == AppLanguage.ML) "ബൈബിൾ തുറക്കുക" else "Open the Bible"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = currentDay.readings,
                key = { "${dateKey}_${selectedRite.key}_${it.type.name}_${it.bookCode}_${it.chapter}_${it.verseFrom}" }
            ) { reading ->
                val book = bookByCode[reading.bookCode.uppercase()]
                val refLabel = reading.formatReference(language, bookByCode)
                val previewText = previewByKey["${reading.type.name}_${reading.bookCode}_${reading.chapter}_${reading.verseFrom}"]

                DailyReadingCard(
                    reading = reading,
                    referenceLabel = refLabel,
                    firstLinePreview = previewText,
                    language = language,
                    fontScale = fontScale,
                    onClick = if (!reading.isDeuterocanonical && book != null) {
                        {
                            onOpenBiblePassage(book.id, reading.chapter, reading.verseFrom, reading.verseTo)
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 5. Prayer Intentions Card (links to existing notes feature)
        item(key = "prayer_intentions_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenNotes),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.ML) "പ്രാർത്ഥനാ നിയോഗങ്ങൾ" else "Prayer Intentions",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "ഇന്നത്തെ വചനത്തെക്കുറിച്ചുള്ള കുറിപ്പുകളും പ്രാർത്ഥനകളും എഴുതുക"
                            } else {
                                "Write reflections and private prayer notes offline"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 6. Send Feedback Card (opens email intent)
        item(key = "send_feedback_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:")
                            putExtra(Intent.EXTRA_SUBJECT, "Prathyasha – Daily Bible Readings Feedback")
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Date: $dateKey\nRite: ${selectedRite.title.en}\n\nFeedback:\n"
                            )
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(
                                context,
                                if (language == AppLanguage.ML) {
                                    "ഈ ഉപകരണത്തിൽ ഇമെയിൽ ആപ്പ് കണ്ടെത്തിയില്ല"
                                } else {
                                    "No email app found on this device"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.ML) "അഭിപ്രായം അറിയിക്കുക" else "Send Feedback",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "തിരുത്തലുകളോ നിർദ്ദേശങ്ങളോ ഇമെയിൽ വഴി പങ്കുവെക്കുക"
                            } else {
                                "Report a reading correction or share suggestions by email"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

    if (showRiteSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showRiteSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "റീത്ത് തിരഞ്ഞെടുക്കുക" else "Select Liturgical Rite",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LiturgicalRite.entries.forEach { rite ->
                    val isSelected = rite == selectedRite
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.background
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectRite(rite)
                                showRiteSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rite.title.get(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = rite.subtitle.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (isSelected) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyReadingCard(
    reading: LectionaryReading,
    referenceLabel: String,
    firstLinePreview: String?,
    language: AppLanguage,
    fontScale: Float = 1f,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val isGospel = reading.type == ReadingType.GOSPEL
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isGospel) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = if (isGospel) 1.5.dp else 1.dp,
            color = if (isGospel) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reading.type.label.get(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isGospel) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                val effectiveScale = com.prathyasha.prayer.data.AppPreferences.effectiveTextScale(
                    userFontScale = fontScale,
                    systemFontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                )
                Text(
                    text = referenceLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = MaterialTheme.typography.titleMedium.fontSize * effectiveScale,
                        lineHeight = MaterialTheme.typography.titleMedium.lineHeight * effectiveScale
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                when {
                    reading.isDeuterocanonical -> {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ഈ പുസ്തകം നിലവിലെ മലയാളം IRV പരിഭാഷയിൽ ഉൾപ്പെട്ടിട്ടില്ല."
                                } else {
                                    "This deuterocanonical book is not included in the current Malayalam IRV translation."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = if (language == AppLanguage.ML) FontStyle.Normal else FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    !firstLinePreview.isNullOrBlank() -> {
                        Text(
                            text = firstLinePreview,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = MaterialTheme.typography.bodySmall.fontSize * effectiveScale,
                                lineHeight = MaterialTheme.typography.bodySmall.lineHeight * effectiveScale
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (onClick != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = if (language == AppLanguage.ML) "വായനക്കാരനിൽ തുറക്കുക" else "Open in reader",
                    tint = if (isGospel) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
