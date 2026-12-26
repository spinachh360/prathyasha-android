package com.prathyasha.prayer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.RosaryMysterySet
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.DarkSacredGold
import com.prathyasha.prayer.ui.theme.ForestMid
import com.prathyasha.prayer.ui.theme.ForestOverlayScrim
import com.prathyasha.prayer.ui.theme.ForestPillDark
import com.prathyasha.prayer.ui.theme.ForestPrimaryContainer

@Composable
internal fun MysteryGridCard(
    mysterySet: RosaryMysterySet,
    language: AppLanguage,
    isToday: Boolean,
    completedToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .smoothClickable(pressedScale = 0.96f, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = if (isToday) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = mysterySet.artworkRes()),
                contentDescription = mysterySet.title.get(language),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.08f),
                                Color.Transparent,
                                ForestOverlayScrim.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            if (isToday) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (completedToday) ForestMid else DarkSacredGold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (completedToday) {
                            if (language == AppLanguage.ML) "ചൊല്ലി" else "Prayed"
                        } else {
                            if (language == AppLanguage.ML) "ഇന്ന്" else "Today"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (completedToday) Color.White else ForestPillDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = mysterySet.title.get(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mysterySet.recommendedDays.get(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestPrimaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun RosaryGuidePopupDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    // Text guide (original wording) replacing an uncredited chart image.
    val steps = listOf(
        LocalizedText(
            "കുരിശിൽ തുടങ്ങുക: കുരിശുവരച്ച് വിശ്വാസപ്രമാണം ചൊല്ലുക.",
            "Begin at the crucifix: make the Sign of the Cross and pray the Apostles' Creed."
        ),
        LocalizedText(
            "ആദ്യത്തെ വലിയ മുത്തിൽ സ്വർഗ്ഗസ്ഥനായ പിതാവേ ചൊല്ലുക.",
            "On the first large bead, pray the Our Father."
        ),
        LocalizedText(
            "അടുത്ത മൂന്ന് ചെറിയ മുത്തുകളിൽ ഓരോന്നിലും നന്മനിറഞ്ഞ മറിയമേ ചൊല്ലുക.",
            "On the next three small beads, pray a Hail Mary on each."
        ),
        LocalizedText(
            "ത്രിത്വസ്തുതി ചൊല്ലി, ആദ്യ രഹസ്യം ധ്യാനിക്കുക.",
            "Pray the Glory Be, then announce and meditate on the first mystery."
        ),
        LocalizedText(
            "ഓരോ ദശകത്തിലും: ഒരു സ്വർഗ്ഗസ്ഥനായ പിതാവേ, പത്ത് നന്മനിറഞ്ഞ മറിയമേ, ഒരു ത്രിത്വസ്തുതി.",
            "For each decade: one Our Father, ten Hail Marys, and one Glory Be."
        ),
        LocalizedText(
            "അഞ്ച് ദശകങ്ങളും പൂർത്തിയാക്കി, സലാം രാജ്ഞി ചൊല്ലി അവസാനിപ്പിക്കുക.",
            "Complete all five decades and finish with the Hail, Holy Queen."
        )
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = SanctuaryElevation.raised
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) {
                            "ജപമാല ചൊല്ലേണ്ട വിധം"
                        } else {
                            "How to Pray the Rosary"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = LocalizedText("അടയ്ക്കുക", "Close").get(language),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CreamBackground)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    steps.forEachIndexed { index, step ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = step.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "മടങ്ങുക" else "Close",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
