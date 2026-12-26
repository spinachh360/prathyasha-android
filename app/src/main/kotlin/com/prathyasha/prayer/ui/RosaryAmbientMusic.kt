package com.prathyasha.prayer.ui

import android.content.Context
import android.content.ContextWrapper
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Phase 3: calming instrumental music for rosary Focus Mode.
 *
 * Plays `assets/music/rosary_ambient.ogg` when present (Robin uploads the
 * track binary to the repo; code must build and run fine without it).
 * - Loops seamlessly, low volume, gentle fade in/out.
 * - Toggle preference is remembered across sessions.
 * - Auto-start only when the preference is on AND the phone is not in
 *   silent/vibrate mode; an explicit tap always plays.
 * - Stops when Focus Mode exits or the app is backgrounded.
 */
class RosaryAmbientMusicState internal constructor(
    val available: Boolean,
    private val onToggle: () -> Unit,
    private val playingState: () -> Boolean
) {
    val playing: Boolean get() = playingState()
    fun toggle() = onToggle()
}

private const val MUSIC_PREFS = "prathyasha_prefs"
private const val KEY_MUSIC_ENABLED = "rosary_music_enabled"
private const val MUSIC_ASSET = "music/rosary_ambient.ogg"
private const val MUSIC_ASSET_MP3 = "music/rosary_ambient.mp3"
private const val TARGET_VOLUME = 0.35f

@Composable
fun rememberRosaryAmbientMusic(): RosaryAmbientMusicState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val assetPath = remember {
        listOf(MUSIC_ASSET, MUSIC_ASSET_MP3).firstOrNull { path ->
            try {
                context.assets.openFd(path).close()
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf(false) }
    var fadeJob by remember { mutableStateOf<Job?>(null) }
    var resumeOnForeground by remember { mutableStateOf(false) }
    val currentVolume = remember { floatArrayOf(0f) }

    fun prefs() = context.getSharedPreferences(MUSIC_PREFS, Context.MODE_PRIVATE)

    fun fadeTo(target: Float, durationMs: Long, thenPause: Boolean = false) {
        val mp = player ?: return
        fadeJob?.cancel()
        fadeJob = scope.launch {
            val steps = 25
            val startVolume = currentVolume[0]
            for (i in 1..steps) {
                val v = startVolume + (target - startVolume) * i / steps
                currentVolume[0] = v
                try {
                    mp.setVolume(v, v)
                } catch (e: Exception) {
                    break
                }
                delay(durationMs / steps)
            }
            if (thenPause) {
                try {
                    if (mp.isPlaying) mp.pause()
                } catch (e: Exception) {
                    // Player already released; nothing to pause.
                }
            }
        }
    }

    fun startPlayback() {
        val path = assetPath ?: return
        var candidate: MediaPlayer? = null
        try {
            if (player == null) {
                candidate = MediaPlayer()
                candidate.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                context.assets.openFd(path).use { afd ->
                    candidate.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                candidate.isLooping = true
                candidate.prepare()
                player = candidate
                candidate = null
            }
            currentVolume[0] = 0f
            player?.setVolume(0f, 0f)
            player?.start()
            playing = true
            fadeTo(TARGET_VOLUME, durationMs = 2500)
        } catch (e: Exception) {
            candidate?.release()
            playing = false
        }
    }

    fun stopPlayback() {
        playing = false
        fadeTo(0f, durationMs = 1200, thenPause = true)
    }

    fun pauseImmediately() {
        playing = false
        fadeJob?.cancel()
        currentVolume[0] = 0f
        try {
            if (player?.isPlaying == true) player?.pause()
        } catch (_: Exception) {
            // Player already released; nothing to pause.
        }
    }

    // Auto-start if the remembered preference is on and phone is not silent.
    DisposableEffect(Unit) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerNormal = audioManager?.ringerMode == AudioManager.RINGER_MODE_NORMAL
        if (assetPath != null && ringerNormal &&
            prefs().getBoolean(KEY_MUSIC_ENABLED, false)
        ) {
            startPlayback()
        }

        val activity = context.findComponentActivity()
        val observer = object : DefaultLifecycleObserver {
            override fun onPause(owner: LifecycleOwner) {
                if (playing) {
                    resumeOnForeground = true
                    pauseImmediately()
                }
            }

            override fun onResume(owner: LifecycleOwner) {
                if (resumeOnForeground) {
                    resumeOnForeground = false
                    startPlayback()
                }
            }
        }
        activity?.lifecycle?.addObserver(observer)

        onDispose {
            activity?.lifecycle?.removeObserver(observer)
            fadeJob?.cancel()
            try {
                player?.stop()
            } catch (e: Exception) {
                // Already stopped/released.
            }
            player?.release()
            player = null
            playing = false
        }
    }

    return remember(assetPath) {
        RosaryAmbientMusicState(
            available = assetPath != null,
            onToggle = {
                if (assetPath != null) {
                if (playing) {
                    prefs().edit().putBoolean(KEY_MUSIC_ENABLED, false).apply()
                    stopPlayback()
                } else {
                    prefs().edit().putBoolean(KEY_MUSIC_ENABLED, true).apply()
                    startPlayback()
                }
                }
            },
            playingState = { playing }
        )
    }
}

private fun Context.findComponentActivity(): ComponentActivity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is ComponentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
