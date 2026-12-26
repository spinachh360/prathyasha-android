package com.prathyasha.prayer.ui

import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.DailyVerse
import com.prathyasha.prayer.data.LocalizedText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PREFS_NAME = "verse_card"
private const val PREF_FORMAT_KEY = "format_key"

/**
 * Verse-card preview: today's verse rendered as a shareable image in the
 * chosen format (Status 9:16 / Feed 4:5 / Wide 1.91:1; last choice is
 * remembered). Background defaults to the deterministic daily rotation over
 * `assets/cards/`; format, picker grid and the three templates re-render
 * live, and the picked background survives format switches. With no
 * background assets present the templates use brand colours and the picker
 * is replaced by a short note — the feature still fully works.
 */
@Composable
fun VerseCardScreen(
    verse: DailyVerse,
    language: AppLanguage,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val backgrounds by produceState<List<String>?>(initialValue = null, context) {
        // Asset-list failure degrades to the brand-colour note, not a crash.
        value = withContext(Dispatchers.IO) {
            runCatching { VerseCardRenderer.listBackgrounds(context) }.getOrDefault(emptyList())
        }
    }
    // null until the asset list loads / when no backgrounds exist. Once the
    // user picks one manually their choice wins over the daily default.
    var pickedBackground by rememberSaveable { mutableStateOf<String?>(null) }
    var userPickedBackground by rememberSaveable { mutableStateOf(false) }
    val selectedBackground = if (userPickedBackground) {
        pickedBackground
    } else {
        VerseCardRotation.pickForEpochDay(backgrounds.orEmpty(), VerseCardRotation.epochDayToday())
    }
    var templateKey by rememberSaveable { mutableStateOf(VerseCardTemplate.FULL_ART.key) }
    val template = VerseCardTemplate.fromKey(templateKey)

    // Format choice persists across visits (SharedPreferences, offline).
    val prefs = remember(context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    var formatKey by rememberSaveable {
        mutableStateOf(prefs.getString(PREF_FORMAT_KEY, VerseCardFormat.FEED.key))
    }
    val format = VerseCardFormat.fromKey(formatKey)

    var sharing by remember { mutableStateOf(false) }

    // Guards against sharing the previous render while a format/template/
    // background change is still rendering (produceState keeps the old
    // bitmap visible).
    val renderKey = "${verse.id}|$language|$template|$format|$selectedBackground"
    var renderedKey by remember { mutableStateOf<String?>(null) }
    var previewFailed by remember { mutableStateOf(false) }
    var previewAttempt by remember { mutableIntStateOf(0) }
    val preview by produceState<Bitmap?>(
        initialValue = null,
        verse, language, template, format, selectedBackground, previewAttempt
    ) {
        previewFailed = false
        val bitmap = withContext(Dispatchers.Default) {
            runCatching {
                VerseCardRenderer.renderPreview(context, verse, language, template, selectedBackground, format)
            }.getOrNull()
        }
        if (bitmap == null) {
            previewFailed = true
        } else {
            value = bitmap
            renderedKey = renderKey
        }
    }
    val previewIsCurrent = preview != null && renderedKey == renderKey

    val title = LocalizedText("വചന കാർഡ്", "Verse Card").get(language)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding() + 12.dp
            )
    ) {
        SanctuaryHeader(
            title = title,
            leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            leadingContentDescription = LocalizedText("തിരികെ", "Back").get(language),
            onLeadingClick = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Format segmented pill: Status | Feed | Wide, remembered.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VerseCardFormat.entries.forEach { option ->
                val isSelected = format == option
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .semantics { selected = isSelected; role = Role.Tab }
                        .clickable(role = Role.Tab) {
                            formatKey = option.key
                            prefs.edit().putString(PREF_FORMAT_KEY, option.key).apply()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.title.get(language),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Preview keeps the chosen format's shape and shrinks on short screens.
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val bitmap = preview
            if (bitmap != null) {
                // Largest card of this format that fits the available space.
                val cardWidth = minOf(maxWidth, maxHeight * format.aspectRatio)
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(cardWidth)
                        .aspectRatio(format.aspectRatio)
                        .clip(RoundedCornerShape(16.dp))
                )
            } else if (previewFailed) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = LocalizedText(
                            "വചന കാർഡ് ഉണ്ടാക്കാൻ കഴിഞ്ഞില്ല. വീണ്ടും ശ്രമിക്കുക.",
                            "The verse card could not be made. Please try again."
                        ).get(language),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { previewAttempt++ },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(LocalizedText("വീണ്ടും ശ്രമിക്കുക", "Try again").get(language))
                    }
                }
            } else {
                SanctuaryLoadingState(
                    label = if (language == AppLanguage.ML) {
                        "വചന കാർഡ് തയ്യാറാക്കുന്നു"
                    } else {
                        "Preparing verse card"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VerseCardTemplate.entries.forEach { option ->
                FilterChip(
                    selected = template == option,
                    onClick = { templateKey = option.key },
                    label = {
                        Text(
                            text = option.title.get(language),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (backgrounds == null) {
            // Asset list still loading; reserve the picker height to avoid a jump.
            Spacer(modifier = Modifier.height(132.dp))
        } else if (backgrounds.isNullOrEmpty()) {
            Text(
                text = LocalizedText(
                    "പശ്ചാത്തല ചിത്രങ്ങൾ ഉടൻ വരുന്നു — ഇപ്പോൾ ബ്രാൻഡ് നിറങ്ങളിൽ കാർഡ് ഉണ്ടാക്കാം.",
                    "Background photos are coming soon — cards use brand colours for now."
                ).get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(backgrounds.orEmpty(), key = { _, name -> name }) { index, fileName ->
                    BackgroundThumbnail(
                        fileName = fileName,
                        label = LocalizedText(
                            "പശ്ചാത്തലം ${index + 1}",
                            "Background ${index + 1}"
                        ).get(language),
                        selected = fileName == selectedBackground,
                        onClick = {
                            pickedBackground = fileName
                            userPickedBackground = true
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (preview == null) return@Button
                    if (sharing) return@Button
                    sharing = true
                    scope.launch {
                        try {
                            // Preview is display-size; export renders
                            // full-size only now, on share.
                            val bitmap = withContext(Dispatchers.Default) {
                                VerseCardRenderer.render(
                                    context, verse, language, template,
                                    selectedBackground, format
                                )
                            }
                            // Short caption only — no link; image is the branding.
                            val caption = VerseCardSpec.shareCaption(
                                verse.verse.get(language),
                                verse.reference.get(language)
                            )
                            val file = withContext(Dispatchers.IO) {
                                VerseCardRenderer.writeCardJpeg(context, bitmap)
                            }
                            VerseCardRenderer.shareCardFile(context, file, caption, title)
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                LocalizedText(
                                    "കാർഡ് പങ്കുവെക്കാൻ കഴിഞ്ഞില്ല",
                                    "Couldn't share the card"
                                ).get(language),
                                Toast.LENGTH_SHORT
                            ).show()
                        } finally {
                            sharing = false
                        }
                    }
                },
                enabled = previewIsCurrent && !sharing,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = LocalizedText("പങ്കുവെക്കുക", "Share card").get(language),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = {
                    val shareBody = buildString {
                        append("\"${verse.verse.get(language)}\"\n")
                        append("— ${verse.reference.get(language)}\n\n")
                        append(verse.reflection.get(language))
                    }
                    shareText(
                        context,
                        if (language == AppLanguage.ML) "ഇന്നത്തെ വചനം" else "Daily Reflection",
                        shareBody
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = LocalizedText("വാചകമായി", "Share as text").get(language),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        }
    }
}

@Composable
private fun BackgroundThumbnail(
    fileName: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val thumbnail by produceState<Bitmap?>(initialValue = null, fileName) {
        value = withContext(Dispatchers.IO) {
            val px = VerseCardRenderer.thumbnailRequestPx()
            VerseCardRenderer.decodeBackground(context, fileName, px, px)
        }
    }
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .aspectRatio(4f / 5f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .then(
                if (selected) {
                    Modifier.border(
                        BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
                        shape
                    )
                } else {
                    Modifier
                }
            )
            .semantics { this.selected = selected; role = Role.Tab; contentDescription = label }
            .clickable(role = Role.Tab) { onClick() }
    ) {
        thumbnail?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
