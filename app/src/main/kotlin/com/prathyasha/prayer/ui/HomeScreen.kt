package com.prathyasha.prayer.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.BibleBook
import com.prathyasha.prayer.data.BibleRepository
import com.prathyasha.prayer.data.LectionaryRepository
import com.prathyasha.prayer.data.LiturgicalRite
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.Prayer
import com.prathyasha.prayer.data.ReadingType
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.DarkSacredGold
import com.prathyasha.prayer.ui.theme.ForestMid
import com.prathyasha.prayer.ui.theme.ForestPrimary
import com.prathyasha.prayer.ui.theme.ForestPrimaryContainer
import com.prathyasha.prayer.ui.theme.ForestSurfaceHover
import com.prathyasha.prayer.ui.theme.SacredGoldContainer

@Composable
fun HomeScreen(
    language: AppLanguage,
    bookmarks: Set<String>,
    onToggleLanguage: () -> Unit,
    onOpenPrayer: (String) -> Unit,
    onNavigateToPrayers: () -> Unit,
    onNavigateToBible: () -> Unit,
    onNavigateToRosary: () -> Unit,
    onShareVerseCard: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    selectedRite: LiturgicalRite = LiturgicalRite.SYRO_MALABAR,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    var verseIndex by remember { mutableIntStateOf(PrathyashaContent.getTodayVerseIndex()) }
    val verse = PrathyashaContent.dailyVerses[verseIndex]
    val todayMystery = remember { PrathyashaContent.getTodayMysterySet() }
    val bookmarkedPrayers = remember(bookmarks) {
        PrathyashaContent.prayers.filter { it.id in bookmarks }
    }

    val lectionaryRepo = remember(context) { LectionaryRepository(context) }
    val bibleRepo = remember(context) { BibleRepository(context) }
    DisposableEffect(bibleRepo) {
        onDispose { bibleRepo.close() }
    }
    var bookByCode by remember { mutableStateOf<Map<String, BibleBook>>(emptyMap()) }
    LaunchedEffect(bibleRepo) {
        bookByCode = withContext(Dispatchers.IO) {
            bibleRepo.listBooks().associateBy { it.code.uppercase() }
        }
    }
    val todayDateKey = remember { LectionaryRepository.dateKeyForOffset(0) }
    val todayGospelRef = remember(todayDateKey, selectedRite, language, bookByCode) {
        val day = lectionaryRepo.getDay(todayDateKey, selectedRite)
        val gospel = day?.readings?.firstOrNull { it.type == ReadingType.GOSPEL }
        gospel?.formatReference(language, bookByCode)
    }

    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = remember(hour, language) {
        when (hour) {
            in 4..11 -> if (language == AppLanguage.ML) "ശുഭ പ്രഭാതം" else "Good Morning"
            in 12..16 -> if (language == AppLanguage.ML) "ഉച്ച സമാധാനം" else "Peaceful Afternoon"
            in 17..20 -> if (language == AppLanguage.ML) "ശുഭ സന്ധ്യ" else "Good Evening"
            else -> if (language == AppLanguage.ML) "ശാന്തമായ രാത്രി" else "Peaceful Night"
        }
    }

    val heroGradient = Brush.verticalGradient(
        colors = listOf(
            ForestPrimary,
            ForestSurfaceHover,
            ForestMid
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(heroGradient)
                    .padding(
                        top = contentPadding.calculateTopPadding() + 6.dp,
                        bottom = 20.dp
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(start = 4.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onOpenDrawer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Rounded.Menu,
                                    contentDescription = LocalizedText("മെനു", "Menu").get(language),
                                    tint = CreamBackground
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.ML) "പ്രത്യാശ" else "Prathyasha",
                                    modifier = Modifier.semantics { heading() },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CreamBackground,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (language == AppLanguage.ML) {
                                        "$greeting • ദൈവാനുഗ്രഹമുണ്ടാകട്ടെ"
                                    } else {
                                        "$greeting • Peace be with you"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestPrimaryContainer,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        LanguageTogglePill(
                            language = language,
                            onToggle = onToggleLanguage
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Today's Rosary Mystery chip
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .smoothClickable { onNavigateToRosary() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(DarkSacredGold.copy(alpha = 0.24f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Spa,
                                        contentDescription = null,
                                        tint = SacredGoldContainer,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.ML) "ഇന്നത്തെ ജപമാല" else "Today's Rosary",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SacredGoldContainer
                                    )
                                    Text(
                                        text = todayMystery.title.get(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = ForestPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Daily Verse Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                AnimatedContent(
                    targetState = verse,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = tween(SanctuaryMotion.DurationStandard, easing = SanctuaryMotion.EaseOut)
                        ) { it / 10 } + fadeIn(tween(200, easing = SanctuaryMotion.EaseOut))) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(SanctuaryMotion.DurationQuick, easing = SanctuaryMotion.EaseOut)
                            ) { -it / 10 } + fadeOut(tween(130, easing = SanctuaryMotion.EaseOut))) using
                            SizeTransform(clip = false)
                    },
                    label = "daily_verse"
                ) { currentVerse ->
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (language == AppLanguage.ML) "ഇന്നത്തെ വചനം" else "Daily Reflection",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        verseIndex = (verseIndex + 1) % PrathyashaContent.dailyVerses.size
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = LocalizedText("മറ്റൊരു വചനം", "Another verse").get(language),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    // Opens the verse-card preview; plain-text
                                    // sharing stays available on that screen.
                                    onClick = { onShareVerseCard(verseIndex) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = LocalizedText("വചനം പങ്കുവെക്കുക", "Share verse").get(language),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "“${currentVerse.verse.get(language)}”",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "— ${currentVerse.reference.get(language)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = currentVerse.reflection.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = currentVerse.shortPrayer.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = if (language == AppLanguage.ML) FontStyle.Normal else FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bible Vayana (Daily Readings) shortcut card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .smoothClickable { onNavigateToBible() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.prathyasha.prayer.R.drawable.thumb_bible_light),
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text(
                                text = LocalizedText("പ്രതിദിന ബൈബിൾ വായനകൾ", "Daily Bible Readings").get(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = if (!todayGospelRef.isNullOrBlank()) {
                                    if (language == AppLanguage.ML) {
                                        "ഇന്നത്തെ സുവിശേഷം: $todayGospelRef"
                                    } else {
                                        "Today's Gospel: $todayGospelRef"
                                    }
                                } else {
                                    LocalizedText(
                                        "സീറോ മലബാർ • ലത്തീൻ",
                                        "Syro-Malabar & Latin rites"
                                    ).get(language)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        // Quick Actions Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = if (language == AppLanguage.ML) "പെട്ടെന്നുള്ള പ്രാർത്ഥനകൾ" else "Quick Prayers",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = if (language == AppLanguage.ML) "പ്രഭാത\nപ്രാർത്ഥന" else "Morning\nOffering",
                        icon = Icons.Rounded.WbSunny,
                        tint = MaterialTheme.colorScheme.tertiary,
                        onClick = { onOpenPrayer("morning_offering") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (language == AppLanguage.ML) "ത്രികാല\nജപം" else "The\nAngelus",
                        icon = Icons.Rounded.Church,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenPrayer("angelus") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = if (language == AppLanguage.ML) "വിശുദ്ധ\nഅൽഫോൻസാമ്മ" else "St.\nAlphonsa",
                        icon = Icons.Rounded.Favorite,
                        tint = MaterialTheme.colorScheme.secondary,
                        onClick = { onOpenPrayer("st_alphonsa") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (language == AppLanguage.ML) "രാത്രി\nപ്രാർത്ഥന" else "Night\nPrayer",
                        icon = Icons.Rounded.NightsStay,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenPrayer("night_prayer") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Life-need quick access (one tap from home)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = if (language == AppLanguage.ML) "മരിച്ചവർക്കായി\nപ്രാർത്ഥന" else "For the\nDead",
                        icon = Icons.Rounded.LocalFlorist,
                        tint = MaterialTheme.colorScheme.tertiary,
                        onClick = { onOpenPrayer("departed_souls") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (language == AppLanguage.ML) "രോഗികൾക്കായി\nപ്രാർത്ഥന" else "For the\nSick",
                        icon = Icons.Rounded.Healing,
                        tint = MaterialTheme.colorScheme.secondary,
                        onClick = { onOpenPrayer("healing_prayer") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bookmarks section (if any)
        if (bookmarkedPrayers.isNotEmpty()) {
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (language == AppLanguage.ML) "സൂക്ഷിച്ച പ്രാർത്ഥനകൾ" else "Saved Prayers",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if (language == AppLanguage.ML) "എല്ലാം കാണുക" else "View all",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { onNavigateToPrayers() }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarkedPrayers, key = { it.id }) { prayer ->
                            SavedPrayerChip(
                                prayer = prayer,
                                language = language,
                                onClick = { onOpenPrayer(prayer.id) }
                            )
                        }
                    }
                }
            }
        }

        // Browse All Prayers CTA
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .smoothClickable { onNavigateToPrayers() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (language == AppLanguage.ML) "എല്ലാ പ്രാർത്ഥനകളും" else "Explore Prayer Library",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "${PrathyashaContent.prayers.size} മലയാളം & ഇംഗ്ലീഷ് പ്രാർത്ഥനകൾ"
                                } else {
                                    "${PrathyashaContent.prayers.size} bilingual Catholic prayers"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .smoothClickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SavedPrayerChip(
    prayer: Prayer,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(190.dp)
            .clip(RoundedCornerShape(16.dp))
            .smoothClickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = prayer.category.title.get(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = prayer.title.get(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
