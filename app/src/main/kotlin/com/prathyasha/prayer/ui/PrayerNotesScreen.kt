package com.prathyasha.prayer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.PrayerNote
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import com.prathyasha.prayer.data.LocalizedText

@Composable
fun PrayerNotesScreen(
    language: AppLanguage,
    prefs: AppPreferences,
    onOpenDrawer: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(prefs.getPrayerNotes()) }
    var draft by rememberSaveable { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val draftFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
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
                onClick = onOpenDrawer,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Rounded.Menu, contentDescription = LocalizedText("മെനു", "Menu").get(language))
            }
            Spacer(modifier = Modifier.width(2.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (language == AppLanguage.ML) "പ്രാർത്ഥനാ കുറിപ്പുകൾ" else "Prayer Intentions",
                    style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics { heading() },
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = if (language == AppLanguage.ML) {
                        "ഓഫ്‌ലൈനായി നിങ്ങളുടെ ഫോണിൽ മാത്രം സൂക്ഷിക്കുന്നു"
                    } else {
                        "Saved privately offline on your device"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }

        // Input card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth().focusRequester(draftFocusRequester),
                    placeholder = {
                        Text(
                            if (language == AppLanguage.ML) {
                                "നിങ്ങളുടെ പ്രാർത്ഥനാ നിയോഗം ഇവിടെ എഴുതുക..."
                            } else {
                                "Write a prayer intention or gratitude note..."
                            }
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val trimmed = draft.trim()
                        if (trimmed.isNotEmpty()) {
                            val updated = listOf(
                                PrayerNote(
                                    id = UUID.randomUUID().toString(),
                                    text = trimmed,
                                    createdAtMillis = System.currentTimeMillis()
                                )
                            ) + notes
                            notes = updated
                            prefs.savePrayerNotes(updated)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == AppLanguage.ML) "ചേർക്കുക" else "Add Note")
                }
            }
        }

        if (notes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (language == AppLanguage.ML) {
                        "ഇതുവരെ പ്രാർത്ഥനാ കുറിപ്പുകളൊന്നുമില്ല. മുകളിൽ നിങ്ങളുടെ ആദ്യ പ്രാർത്ഥനാ നിയോഗം എഴുതാം — അത് ഈ ഫോണിൽ മാത്രം സൂക്ഷിക്കും."
                    } else {
                        "No prayer intentions saved yet. Write your first one above — it stays privately on this phone."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { draftFocusRequester.requestFocus() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "നിയോഗം എഴുതുക" else "Write an intention",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = contentPadding.calculateBottomPadding() + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    val dateStr = remember(note.createdAtMillis) {
                        SimpleDateFormat("d MMM yyyy • h:mm a", Locale.getDefault())
                            .format(Date(note.createdAtMillis))
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val updated = notes.map {
                                        if (it.id == note.id) it.copy(answered = !it.answered) else it
                                    }
                                    notes = updated
                                    prefs.savePrayerNotes(updated)
                                }
                            ) {
                                Icon(
                                    imageVector = if (note.answered) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.RadioButtonUnchecked
                                    },
                                    contentDescription = LocalizedText("പ്രാർത്ഥന കേട്ടു എന്ന് അടയാളപ്പെടുത്തുക", "Mark answered").get(language),
                                    tint = if (note.answered) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (note.answered) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (note.answered) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val shareTitle = if (language == AppLanguage.ML) {
                                        "പ്രാർത്ഥനാ അഭ്യർത്ഥന"
                                    } else {
                                        "Prayer Request"
                                    }
                                    val body = if (language == AppLanguage.ML) {
                                        "പ്രിയപ്പെട്ടവരേ, താഴെ പറയുന്ന നിയോഗത്തിനായി പ്രാർത്ഥിക്കണമേ:\n\n“${note.text}”\n\nദൈവാനുഗ്രഹമുണ്ടാകട്ടെ."
                                    } else {
                                        "Dear friends, please keep this intention in your prayers:\n\n“${note.text}”\n\nMay God bless you."
                                    }
                                    shareText(context, shareTitle, body)
                                }
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Rounded.Share,
                                    contentDescription = LocalizedText("പ്രാർത്ഥനാ ഗ്രൂപ്പിൽ പങ്കുവെക്കുക", "Share to prayer group").get(language),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    val deletedIndex = notes.indexOfFirst { it.id == note.id }
                                    val updated = notes.filterNot { it.id == note.id }
                                    notes = updated
                                    prefs.savePrayerNotes(updated)
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = if (language == AppLanguage.ML) {
                                                "കുറിപ്പ് മായ്ച്ചു"
                                            } else {
                                                "Note deleted"
                                            },
                                            actionLabel = if (language == AppLanguage.ML) {
                                                "പഴയപടിയാക്കുക"
                                            } else {
                                                "Undo"
                                            },
                                            duration = SnackbarDuration.Long
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            val restored = notes.toMutableList().apply {
                                                add(
                                                    deletedIndex.coerceIn(0, size),
                                                    note
                                                )
                                            }
                                            notes = restored
                                            prefs.savePrayerNotes(restored)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = LocalizedText("കുറിപ്പ് മായ്ക്കുക", "Delete note").get(language),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter)
            .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp)
    )
    }
}
