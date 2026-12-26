package com.prathyasha.prayer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.Prayer
import com.prathyasha.prayer.data.PrayerCategory
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.LifeNeeds
import com.prathyasha.prayer.data.PrayerSearch
import com.prathyasha.prayer.ui.theme.ForestBannerScrim
import com.prathyasha.prayer.ui.theme.GoldGlow
import com.prathyasha.prayer.ui.theme.ScrimMedium
import com.prathyasha.prayer.ui.theme.ScrimSoft
import com.prathyasha.prayer.data.LocalizedText

@Composable
fun PrayersScreen(
    language: AppLanguage,
    bookmarks: Set<String>,
    initialCategory: PrayerCategory? = null,
    initialSavedOnly: Boolean = false,
    gridMode: Boolean = false,
    onToggleGridMode: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenPrayer: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    recentPrayerIds: List<String> = emptyList(),
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var searchQuery by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by androidx.compose.runtime.saveable.rememberSaveable(initialCategory) {
        mutableStateOf(initialCategory?.name)
    }
    val selectedCategory = selectedCategoryName?.let { name ->
        PrayerCategory.entries.firstOrNull { it.name == name }
    }
    var onlySaved by androidx.compose.runtime.saveable.rememberSaveable(initialSavedOnly) {
        mutableStateOf(initialSavedOnly)
    }

    var selectedLifeNeedKey by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf<String?>(null)
    }
    val selectedLifeNeed = LifeNeeds.all.firstOrNull { it.key == selectedLifeNeedKey }

    val filteredPrayers = remember(searchQuery, selectedCategory, onlySaved, bookmarks, selectedLifeNeedKey) {
        PrathyashaContent.prayers.filter { prayer ->
            val matchesCategory = selectedCategory == null || prayer.category == selectedCategory
            val matchesSaved = !onlySaved || prayer.id in bookmarks
            val matchesLifeNeed = selectedLifeNeed == null || prayer.id in selectedLifeNeed.prayerIds
            val matchesQuery = PrayerSearch.matches(prayer, searchQuery)
            matchesCategory && matchesSaved && matchesLifeNeed && matchesQuery
        }
    }
    val recentPrayers = remember(recentPrayerIds) {
        recentPrayerIds.mapNotNull { PrathyashaContent.getPrayerById(it) }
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
                    Icon(Icons.Rounded.Menu, contentDescription = LocalizedText("മെനു", "Menu").get(language))
                }
                Spacer(modifier = Modifier.width(2.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.ML) "പ്രാർത്ഥനകൾ" else "Prayers",
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (language == AppLanguage.ML) {
                            "${PrathyashaContent.prayers.size} മലയാളം & ഇംഗ്ലീഷ് ജപങ്ങൾ"
                        } else {
                            "${PrathyashaContent.prayers.size} visual bilingual prayers"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onToggleGridMode,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (gridMode) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = LocalizedText("ഗ്രിഡ് / ലിസ്റ്റ് മാറ്റുക", "Toggle grid/list").get(language),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                LanguageTogglePill(
                    language = language,
                    onToggle = onToggleLanguage,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    activeColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Search box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            placeholder = {
                Text(
                    text = if (language == AppLanguage.ML) "പ്രാർത്ഥന തിരയുക..." else "Search prayers..."
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = LocalizedText("മായ്ക്കുക", "Clear").get(language))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        // Category chips — compact pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CompactPill(
                    text = if (language == AppLanguage.ML) "എല്ലാം" else "All",
                    selected = selectedCategory == null && !onlySaved,
                    onClick = {
                        selectedCategoryName = null
                        onlySaved = false
                    }
                )
            }
            item {
                CompactPill(
                    text = if (language == AppLanguage.ML) "സൂക്ഷിച്ചവ" else "Saved",
                    selected = onlySaved,
                    selectedColor = MaterialTheme.colorScheme.tertiary,
                    selectedContentColor = MaterialTheme.colorScheme.onTertiary,
                    leadingIcon = {
                        Icon(
                            imageVector = if (onlySaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    onClick = { onlySaved = !onlySaved }
                )
            }
            items(PrayerCategory.entries) { category ->
                CompactPill(
                    text = category.title.get(language),
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategoryName = if (selectedCategory == category) null else category.name
                    }
                )
            }
        }

        // Life-need pills (UX: find by need in one tap, Malayalam first)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LifeNeeds.all) { need ->
                CompactPill(
                    text = need.title.get(language),
                    selected = selectedLifeNeedKey == need.key,
                    selectedColor = MaterialTheme.colorScheme.tertiary,
                    selectedContentColor = MaterialTheme.colorScheme.onTertiary,
                    onClick = {
                        selectedLifeNeedKey = if (selectedLifeNeedKey == need.key) null else need.key
                    }
                )
            }
        }

        // Recently opened (prominent, one tap back)
        if (searchQuery.isEmpty() && selectedCategory == null && !onlySaved &&
            selectedLifeNeedKey == null && recentPrayers.isNotEmpty()
        ) {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = if (language == AppLanguage.ML) "അടുത്തിടെ തുറന്നവ" else "Recently opened",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(recentPrayers, key = { it.id }) { prayer ->
                        CompactPill(
                            text = prayer.title.get(language),
                            selected = false,
                            isSelectable = false,
                            maxWidth = 220.dp,
                            onClick = { onOpenPrayer(prayer.id) }
                        )
                    }
                }
            }
        }

        // Empty state / List / Visual Artwork Grid
        if (filteredPrayers.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (language == AppLanguage.ML) {
                        "ഈ തിരച്ചിലിൽ പ്രാർത്ഥനകൾ ലഭ്യമല്ല."
                    } else {
                        "No prayers match your filter yet."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        searchQuery = ""
                        selectedCategoryName = null
                        onlySaved = false
                        selectedLifeNeedKey = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "ഫിൽട്ടറുകൾ മായ്ക്കുക" else "Clear Filters",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else if (gridMode) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPrayers, key = { it.id }) { prayer ->
                    PrayerVisualGridCard(
                        prayer = prayer,
                        language = language,
                        isBookmarked = prayer.id in bookmarks,
                        onToggleBookmark = { onToggleBookmark(prayer.id) },
                        onClick = { onOpenPrayer(prayer.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPrayers, key = { it.id }) { prayer ->
                    PrayerListCard(
                        prayer = prayer,
                        language = language,
                        isBookmarked = prayer.id in bookmarks,
                        onToggleBookmark = { onToggleBookmark(prayer.id) },
                        onClick = { onOpenPrayer(prayer.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}


/** Compact pill chip: 40dp tall, fully rounded, single-line 13.5sp text. */
@Composable
private fun CompactPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelectable: Boolean = true,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    maxWidth: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Unspecified,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val container = if (selected) selectedColor else MaterialTheme.colorScheme.surfaceContainerLowest
    val content = if (selected) selectedContentColor else MaterialTheme.colorScheme.onSurface
    // 48dp touch target; the pill itself stays at its compact 40dp visual height.
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (maxWidth != androidx.compose.ui.unit.Dp.Unspecified) Modifier.widthIn(max = maxWidth) else Modifier)
            .clip(CircleShape)
            .then(
                if (isSelectable) {
                    Modifier.selectable(selected = selected, role = Role.Tab) { onClick() }
                } else {
                    Modifier.clickable(role = Role.Button) { onClick() }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
    Surface(
        modifier = Modifier.height(40.dp),
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.height(40.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(
                text = text,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    }
}

@Composable
private fun PrayerListCard(
    prayer: Prayer,
    language: AppLanguage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbRes = remember(prayer.id, prayer.category) {
        PrayerArtwork.drawableFor(prayer.id, prayer.category)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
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
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sacred thumbnail beside every prayer
            Image(
                painter = painterResource(id = thumbRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = prayer.category.title.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.ML) "${prayer.durationMinutes} മിനിറ്റ്" else "${prayer.durationMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = prayer.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = prayer.subtitle.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isBookmarked) LocalizedText("സൂക്ഷിച്ചത് നീക്കുക", "Remove from saved").get(language) else LocalizedText("പ്രാർത്ഥന സൂക്ഷിക്കുക", "Save prayer").get(language),
                    tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PrayerVisualGridCard(
    prayer: Prayer,
    language: AppLanguage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbRes = remember(prayer.id, prayer.category) {
        PrayerArtwork.drawableFor(prayer.id, prayer.category)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(20.dp))
            .smoothClickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = thumbRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to ScrimSoft,
                            0.45f to ScrimMedium,
                            1.0f to ForestBannerScrim
                        )
                    )
            )
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isBookmarked) LocalizedText("സൂക്ഷിച്ചത് നീക്കുക", "Remove from saved").get(language) else LocalizedText("പ്രാർത്ഥന സൂക്ഷിക്കുക", "Save prayer").get(language),
                    tint = if (isBookmarked) GoldGlow else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = prayer.category.title.get(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldGlow
                )
                Text(
                    text = prayer.title.get(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
