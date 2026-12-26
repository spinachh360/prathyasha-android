package com.prathyasha.prayer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.DevotionKind
import com.prathyasha.prayer.data.DevotionRegistry
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.Prayer

/**
 * Guided structure for litany / chaplet / Way of the Cross / novena / sorrows.
 *
 * UX rules (Robin): one primary action, big tap targets, progress always
 * visible ("x of y"), resume where left off, visible Back (never a hidden
 * gesture as the only path).
 *
 * Text rule: only existing app text is shown. Until parish-form text is
 * verified/permitted, this is a counter/tracker over the short prayer below,
 * with an honest notice — never fake completeness.
 */
@Composable
fun StructuredDevotionSection(prayer: Prayer, language: AppLanguage) {
    val devotion = DevotionRegistry.forPrayer(prayer.id) ?: return
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }

    val total = devotion.availableUnits
    var unit by remember(prayer.id) {
        mutableIntStateOf(prefs.getDevotionProgress(prayer.id).coerceIn(1, total))
    }
    // Chaplet sub-counter: bead 0..10 inside the current decade.
    var bead by remember(prayer.id) {
        mutableIntStateOf(prefs.getDevotionBead(prayer.id).coerceIn(0, 10))
    }
    var novenaDone by remember(prayer.id) {
        mutableStateOf(prefs.getNovenaCompletedDays(prayer.id))
    }

    fun setUnit(next: Int) {
        unit = next.coerceIn(1, total)
        prefs.setDevotionProgress(prayer.id, unit)
    }

    val unitLine = existingUnitLine(prayer, devotion.kind, unit, language)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = when (devotion.kind) {
                    DevotionKind.NOVENA ->
                        if (language == AppLanguage.ML) "9 ദിവസത്തെ ട്രാക്കർ" else "9-day tracker"
                    DevotionKind.CHAPLET ->
                        if (language == AppLanguage.ML) "കരുണയുടെ ജപമാല — മണി എണ്ണം" else "Divine Mercy Chaplet — bead counter"
                    DevotionKind.WAY_OF_CROSS ->
                        if (language == AppLanguage.ML) "സ്ഥലം തോറും" else "Station by station"
                    DevotionKind.LITANY ->
                        if (language == AppLanguage.ML) "സ്തുതി തോറും" else "Invocation by invocation"
                    DevotionKind.SEVEN_SORROWS ->
                        if (language == AppLanguage.ML) "ഏഴു വ്യാകുലങ്ങൾ" else "Seven Sorrows"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${devotion.unitLabel.get(language)} $unit / $total" +
                    if (devotion.kind == DevotionKind.CHAPLET) {
                        if (language == AppLanguage.ML) "  •  മണി $bead / 10" else "  •  Bead $bead / 10"
                    } else "",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = {
                    if (devotion.kind == DevotionKind.CHAPLET) {
                        ((unit - 1) * 10 + bead) / (total * 10f)
                    } else {
                        unit / total.toFloat()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )

            if (unitLine != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = unitLine,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            if (devotion.kind == DevotionKind.NOVENA) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (language == AppLanguage.ML) {
                        "പൂർത്തിയായ ദിവസങ്ങൾ: ${novenaDone.size} / 9" +
                            if (novenaDone.isNotEmpty()) "  (${novenaDone.sorted().joinToString(", ")})" else ""
                    } else {
                        "Days completed: ${novenaDone.size} / 9" +
                            if (novenaDone.isNotEmpty()) "  (${novenaDone.sorted().joinToString(", ")})" else ""
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (devotion.kind == DevotionKind.CHAPLET && bead > 0) {
                            bead -= 1
                            prefs.setDevotionBead(prayer.id, bead)
                        } else {
                            setUnit(unit - 1)
                            if (devotion.kind == DevotionKind.CHAPLET) {
                                bead = 10
                                prefs.setDevotionBead(prayer.id, bead)
                            }
                        }
                    },
                    enabled = unit > 1 || bead > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                ) {
                    Text(if (language == AppLanguage.ML) "← പിന്നോട്ട്" else "← Back")
                }
                Button(
                    onClick = {
                        when {
                            devotion.kind == DevotionKind.CHAPLET && bead < 10 -> {
                                bead += 1
                                prefs.setDevotionBead(prayer.id, bead)
                            }
                            unit < total -> {
                                setUnit(unit + 1)
                                if (devotion.kind == DevotionKind.CHAPLET) {
                                    bead = 0
                                    prefs.setDevotionBead(prayer.id, bead)
                                }
                            }
                            else -> {
                                // Finished: reset for next time, stay on screen.
                                setUnit(1)
                                bead = 0
                                prefs.setDevotionBead(prayer.id, bead)
                            }
                        }
                    },
                    modifier = Modifier.weight(1.4f).heightIn(min = 56.dp)
                ) {
                    Text(
                        text = when {
                            devotion.kind == DevotionKind.CHAPLET && bead < 10 ->
                                if (language == AppLanguage.ML) "അടുത്ത മണി →" else "Next bead →"
                            unit < total ->
                                if (language == AppLanguage.ML) "അടുത്തത് →" else "Next →"
                            else ->
                                if (language == AppLanguage.ML) "പൂർത്തിയായി ✓ വീണ്ടും" else "Done ✓ Restart"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (devotion.kind == DevotionKind.NOVENA) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        novenaDone = prefs.toggleNovenaDay(prayer.id, unit)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Text(
                        text = if (unit in novenaDone) {
                            if (language == AppLanguage.ML) "ദിവസം $unit പൂർത്തിയായി ✓ (മാറ്റാൻ തൊടുക)"
                            else "Day $unit completed ✓ (tap to undo)"
                        } else {
                            if (language == AppLanguage.ML) "ദിവസം $unit പൂർത്തിയാക്കി ✓"
                            else "Mark Day $unit completed ✓"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = LocalizedText(
                    "ഇപ്പോൾ ചെറിയ പ്രാർത്ഥനയാണ് താഴെ ഉള്ളത്. സഭാ അധികാരികളുമായി പരിശോധിച്ച ശേഷം പൂർണ്ണമായ ഇടവക രൂപം ചേർക്കും.",
                    "The short prayer is below for now. The full parish form will be added after verification with Church authorities."
                ).get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
            )
        }
    }
}

/**
 * Pulls the current unit's line from the EXISTING prayer body only
 * (litany invocations and Way stations are already line-structured).
 * Returns null for kinds whose per-unit text is not in the app yet.
 */
private fun existingUnitLine(
    prayer: Prayer,
    kind: DevotionKind,
    unit: Int,
    language: AppLanguage
): String? {
    val lines = prayer.body.get(language).lines().map { it.trim() }.filter { it.isNotEmpty() }
    return when (kind) {
        DevotionKind.LITANY ->
            lines.filter { it.contains("—") }.getOrNull(unit - 1)
        DevotionKind.WAY_OF_CROSS ->
            lines.firstOrNull { it.startsWith("$unit.") }
        else -> null
    }
}
