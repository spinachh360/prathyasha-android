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
/** Why TTS cannot speak; UI localizes so language toggle re-renders it. */
internal enum class TtsUnavailableKind { MISSING_MALAYALAM_VOICE, ENGINE_FAILED }

internal class BibleTtsState {
    var ttsReady by mutableStateOf(false)
    var ttsUnavailableKind by mutableStateOf<TtsUnavailableKind?>(null)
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
        var disposed = false
        engine = TextToSpeech(context.applicationContext) { status ->
            if (disposed) return@TextToSpeech
            if (status == TextToSpeech.SUCCESS) {
                val res = try {
                    engine?.setLanguage(mlLocale)
                } catch (_: Exception) {
                    TextToSpeech.LANG_NOT_SUPPORTED
                }
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    scope.launch {
                        if (!disposed) {
                            state.ttsReady = false
                            state.ttsUnavailableKind = TtsUnavailableKind.MISSING_MALAYALAM_VOICE
                        }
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
                        engine?.setSpeechRate(0.88f)
                        engine?.setPitch(0.98f)
                    } catch (_: Exception) {
                        // Fall back to default engine voice silently
                    }
                    scope.launch {
                        if (!disposed) {
                            state.ttsReady = true
                            state.ttsUnavailableKind = null
                        }
                    }
                }
            } else {
                scope.launch {
                    if (!disposed) {
                        state.ttsReady = false
                        state.ttsUnavailableKind = TtsUnavailableKind.ENGINE_FAILED
                    }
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
            disposed = true
            engine.stop()
            engine.shutdown()
            state.ttsEngine = null
            state.isSpeaking = false
            state.speakingVerseIndex = -1
        }
    }

    return state
}
