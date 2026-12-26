package com.prathyasha.prayer.ui

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.BibleVerse
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * Bible TextToSpeech state and engine lifecycle, extracted verbatim from
 * the verse reader (Batch 3 item 15 pure refactor). Capture semantics are
 * preserved: [versesProvider] reads the reader's current verses, exactly
 * as the original delegated `verses` property did inside the utterance
 * listener, and the engine is created once per composition context.
 */
internal class BibleTtsState {
    var ttsReady by mutableStateOf(false)
    var ttsUnavailableReason by mutableStateOf<String?>(null)
    var isSpeaking by mutableStateOf(false)
    var speakingVerseIndex by mutableIntStateOf(-1)
    var ttsEngine by mutableStateOf<TextToSpeech?>(null)

    fun stopSpeaking() {
    ttsEngine?.stop()
    isSpeaking = false
    speakingVerseIndex = -1
    }

    fun startSpeaking(verses: List<BibleVerse>) {
    val engine = ttsEngine
    if (engine != null && ttsReady && verses.isNotEmpty()) {
        engine.stop()
        isSpeaking = true
        speakingVerseIndex = 0
        verses.forEachIndexed { idx, v ->
            val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(v.text, queueMode, null, "v_$idx")
            if (idx < verses.lastIndex) {
                // Brief natural breathing pause between verses
                engine.playSilentUtterance(450L, TextToSpeech.QUEUE_ADD, "p_$idx")
            }
        }
    }
    }
}

@Composable
internal fun rememberBibleTts(
    language: AppLanguage,
    versesProvider: () -> List<BibleVerse>
): BibleTtsState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state = remember { BibleTtsState() }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        val mlLocale = Locale.forLanguageTag("ml-IN")
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(mlLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    state.ttsReady = false
                    state.ttsUnavailableReason = if (language == AppLanguage.ML) {
                        "ഈ ഉപകരണത്തിൽ മലയാളം ശബ്ദവായന (ml-IN) ലഭ്യമല്ല. സിസ്റ്റം ക്രമീകരണങ്ങളിൽ Google TTS മലയാളം ശബ്ദം ഡൗൺലോഡ് ചെയ്യുക."
                    } else {
                        "Malayalam (ml-IN) Text-to-Speech voice data is unavailable on this device. Install Malayalam voice data in system TTS settings to listen."
                    }
                } else {
                    // Pick the highest-quality local ml-IN voice installed (preferring offline voices)
                    try {
                        val bestVoice = engine?.voices
                            ?.asSequence()
                            ?.filter { it.locale.language == mlLocale.language }
                            ?.sortedWith(
                                compareByDescending<android.speech.tts.Voice> {
                                    it.locale.country.equals("IN", ignoreCase = true)
                                }
                                    .thenByDescending { !it.isNetworkConnectionRequired }
                                    .thenByDescending { it.quality }
                            )
                            ?.firstOrNull()
                        if (bestVoice != null) {
                            engine?.voice = bestVoice
                        }
                    } catch (_: Exception) {
                        // Fall back to default engine voice silently
                    }
                    engine?.setSpeechRate(0.88f)
                    engine?.setPitch(0.98f)
                    state.ttsReady = true
                    state.ttsUnavailableReason = null
                }
            } else {
                state.ttsReady = false
                state.ttsUnavailableReason = if (language == AppLanguage.ML) {
                    "ശബ്ദവായന (Text-to-Speech) ആരംഭിക്കാൻ കഴിഞ്ഞില്ല."
                } else {
                    "Text-to-Speech could not be initialized on this device."
                }
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val idx = utteranceId?.removePrefix("v_")?.toIntOrNull() ?: return
                scope.launch { state.speakingVerseIndex = idx }
            }

            override fun onDone(utteranceId: String?) {
                val idx = utteranceId?.removePrefix("v_")?.toIntOrNull() ?: return
                scope.launch {
                    if (idx >= versesProvider().lastIndex) {
                        state.isSpeaking = false
                        state.speakingVerseIndex = -1
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                scope.launch {
                    state.isSpeaking = false
                    state.speakingVerseIndex = -1
                }
            }
        })
        state.ttsEngine = engine

        onDispose {
            engine.stop()
            engine.shutdown()
            state.ttsEngine = null
            state.isSpeaking = false
            state.speakingVerseIndex = -1
        }
    }

    return state
}
