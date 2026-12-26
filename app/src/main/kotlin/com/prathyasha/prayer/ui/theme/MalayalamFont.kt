package com.prathyasha.prayer.ui.theme

import android.content.Context
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import java.io.File

/**
 * Bundled Malayalam typeface: Noto Sans Malayalam (SIL OFL 1.1, © Google LLC),
 * subset to Malayalam + Latin + punctuation, ~415 KB for four weights.
 *
 * The font files live in `assets/fonts/` because the repository write route
 * used for code cannot carry binary files; the owner uploads the four TTFs
 * once (same pattern as the verse-card backgrounds and rosary music).
 * Until they are present this returns null and the app falls back to the
 * device Malayalam font — no crash, no missing-glyph boxes. Once uploaded,
 * every phone renders identical Malayalam regardless of OEM font variance.
 */
object MalayalamFont {

    private val FILES = listOf(
        "noto_sans_malayalam_regular.ttf" to FontWeight.Normal,
        "noto_sans_malayalam_medium.ttf" to FontWeight.Medium,
        "noto_sans_malayalam_semibold.ttf" to FontWeight.SemiBold,
        "noto_sans_malayalam_bold.ttf" to FontWeight.Bold
    )

    @Volatile
    private var cached: FontFamily? = null

    @Volatile
    private var resolved = false

    fun family(context: Context): FontFamily? {
        if (resolved) return cached
        synchronized(this) {
            if (resolved) return cached
            cached = load(context.applicationContext)
            resolved = true
            return cached
        }
    }

    private fun load(context: Context): FontFamily? {
        return try {
            val dir = File(context.filesDir, "fonts").apply { mkdirs() }
            val fonts = FILES.map { (name, weight) ->
                val target = File(dir, name)
                if (!target.exists() || target.length() == 0L) {
                    val temp = File(dir, "$name.tmp")
                    try {
                        context.assets.open("fonts/$name").use { input ->
                            temp.outputStream().use { input.copyTo(it) }
                        }
                        if (!temp.renameTo(target)) {
                            context.assets.open("fonts/$name").use { input ->
                                target.outputStream().use { input.copyTo(it) }
                            }
                        }
                    } finally {
                        if (temp.exists()) temp.delete()
                    }
                }
                Font(target, weight)
            }
            FontFamily(fonts)
        } catch (e: Exception) {
            // Font pack not uploaded yet (or unreadable): device fallback.
            null
        }
    }
}
