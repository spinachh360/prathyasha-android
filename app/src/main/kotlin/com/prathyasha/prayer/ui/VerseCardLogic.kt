package com.prathyasha.prayer.ui

import com.prathyasha.prayer.data.LocalizedText
import java.util.Calendar

/**
 * Pure (Android-free) logic for shareable verse cards, kept separate from the
 * Canvas renderer so rotation, format and template selection are unit-testable.
 *
 * Card background artwork is NOT bundled as drawable resources. Robin uploads
 * `card_bg_01.webp` … `card_bg_90.webp` into `app/src/main/assets/cards/`;
 * the app discovers whatever is present there at runtime. When the folder is
 * absent or empty every template falls back to brand-colour backgrounds.
 */
object VerseCardSpec {
    const val WIDTH_PX = 1080
    const val HEIGHT_PX = 1350
    const val ASSETS_DIR = "cards"

    /** Tiny footer printed on every card format. Correct (renamed) domain. */
    const val FOOTER = "പ്രത്യാശ Prathyasha • prathyasha-app.netlify.app"

    private val IMAGE_EXTENSIONS = setOf("webp", "jpg", "jpeg", "png")

    /**
     * Short share caption: verse + reference + brand sign-off.
     * Deliberately NO link — the image carries the branding, and a long URL
     * in the caption kills WhatsApp forwarding.
     */
    fun shareCaption(verse: String, reference: String): String =
        "\"$verse\"\n— $reference\n🙏 പ്രത്യാശ"

    /** True for files we can use as card backgrounds (e.g. `card_bg_07.webp`). */
    fun isBackgroundFile(fileName: String): Boolean {
        if (fileName.isBlank() || fileName.startsWith(".")) return false
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return ext in IMAGE_EXTENSIONS
    }

    /**
     * Filters [fileNames] to usable backgrounds and sorts them in natural
     * order, so `card_bg_2.webp` comes before `card_bg_10.webp` even if the
     * upload ever loses zero-padding. Deterministic for a given input set,
     * which the daily rotation relies on.
     */
    fun sortBackgrounds(fileNames: Collection<String>): List<String> =
        fileNames.filter(::isBackgroundFile)
            .sortedWith(compareBy({ naturalKey(it) }, { it }))

    private fun naturalKey(name: String): String {
        // Zero-pad every run of digits so lexicographic order == numeric order.
        val sb = StringBuilder(name.length + 8)
        var i = 0
        while (i < name.length) {
            val c = name[i]
            if (c.isDigit()) {
                var j = i
                while (j < name.length && name[j].isDigit()) j++
                sb.append(name.substring(i, j).padStart(8, '0'))
                i = j
            } else {
                sb.append(c.lowercaseChar())
                i++
            }
        }
        return sb.toString()
    }
}

/**
 * Export shapes, one per sharing channel. The same portrait background is
 * crop-filled into each shape at render time; originals are never modified.
 *
 * [cropAnchorY] is the v1 focal anchor (0 = top of the spare crop range,
 * 1 = bottom): wide/status take an upper-middle band so subjects/horizons
 * near the top of the portrait art survive. Per-image focal points are v2.
 */
enum class VerseCardFormat(
    val key: String,
    val title: LocalizedText,
    val widthPx: Int,
    val heightPx: Int,
    val maxVerseLines: Int,
    val cropAnchorY: Float
) {
    /** WhatsApp Status / Story, full-screen 9:16. */
    STATUS(
        "status", LocalizedText("സ്റ്റാറ്റസ്", "Status"),
        widthPx = 1080, heightPx = 1920, maxVerseLines = 6, cropAnchorY = 0.42f
    ),

    /** Chat / feed 4:5 — the original card shape, default. */
    FEED(
        "feed", LocalizedText("ഫീഡ്", "Feed"),
        widthPx = VerseCardSpec.WIDTH_PX, heightPx = VerseCardSpec.HEIGHT_PX,
        maxVerseLines = 6, cropAnchorY = 0.5f
    ),

    /** Landscape 1.91:1 for link previews / Facebook / wide chat cards. */
    WIDE(
        "wide", LocalizedText("വൈഡ്", "Wide"),
        widthPx = 1200, heightPx = 630, maxVerseLines = 4, cropAnchorY = 0.38f
    );

    val aspectRatio: Float get() = widthPx.toFloat() / heightPx.toFloat()
    val isWide: Boolean get() = widthPx > heightPx

    companion object {
        /** Unknown/absent keys fall back to [FEED] instead of crashing. */
        fun fromKey(key: String?): VerseCardFormat =
            entries.firstOrNull { it.key == key } ?: FEED
    }
}

/**
 * Light/dark background classification for verse-card text contrast.
 *
 * The v3 background pack is mostly soft pastel / cream (Canva-template
 * style), so the full-art template must switch to dark ink text on light
 * backgrounds instead of always using white text over a dark scrim.
 */
object VerseCardContrast {

    /** Relative luminance (0..1) of an sRGB colour, Rec. 709 coefficients. */
    fun luminance(red: Int, green: Int, blue: Int): Double {
        fun linear(channel: Int): Double {
            val c = channel / 255.0
            return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * linear(red) + 0.7152 * linear(green) + 0.0722 * linear(blue)
    }

    /**
     * True when a background with this average luminance reads as light and
     * needs dark text. Threshold sits between pastel/cream grounds
     * (typically > 0.45) and dusk/photo grounds (typically < 0.25).
     */
    fun isLightBackground(averageLuminance: Double): Boolean = averageLuminance > 0.35
}

/** The three verse-card layouts the user can switch between. */
enum class VerseCardTemplate(val key: String, val title: LocalizedText) {
    /** Full-bleed artwork, dark scrim, white verse text. */
    FULL_ART("full_art", LocalizedText("ചിത്രം", "Photo")),

    /** Cream background, artwork as a top band, dark verse text. */
    CREAM_MINIMAL("cream_minimal", LocalizedText("ക്രീം", "Cream")),

    /** Deep green with a gold frame; artwork dimmed behind the text. */
    DARK_GREEN_GOLD("dark_green_gold", LocalizedText("പച്ച • സ്വർണ്ണം", "Green & Gold"));

    fun next(): VerseCardTemplate = entries[(ordinal + 1) % entries.size]

    companion object {
        /** Unknown/absent keys fall back to [FULL_ART] instead of crashing. */
        fun fromKey(key: String?): VerseCardTemplate =
            entries.firstOrNull { it.key == key } ?: FULL_ART
    }
}

/**
 * Deterministic daily background rotation: the same calendar date always
 * picks the same background on every device, advancing by one each day and
 * wrapping around the available set.
 */
object VerseCardRotation {

    /**
     * Days since 1970-01-01 for a civil date (Howard Hinnant's algorithm).
     * Pure arithmetic, so it works on minSdk 24 where `java.time` is absent.
     */
    fun epochDay(year: Int, month: Int, dayOfMonth: Int): Long {
        val y = if (month <= 2) year - 1 else year
        val era = Math.floorDiv(y, 400)
        val yoe = y - era * 400 // [0, 399]
        val mp = (month + 9) % 12 // Mar=0 … Feb=11
        val doy = (153 * mp + 2) / 5 + dayOfMonth - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    fun epochDayToday(calendar: Calendar = Calendar.getInstance()): Long = epochDay(
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    /**
     * Index into a background list of [count] items for [epochDay], or -1
     * when there are no backgrounds (caller renders the brand fallback).
     * floorMod keeps pre-1970 dates inside range too.
     */
    fun indexForEpochDay(epochDay: Long, count: Int): Int {
        if (count <= 0) return -1
        return Math.floorMod(epochDay, count.toLong()).toInt()
    }

    /** Today's background file name from an already-sorted list, or null. */
    fun pickForEpochDay(sortedBackgrounds: List<String>, epochDay: Long): String? {
        val index = indexForEpochDay(epochDay, sortedBackgrounds.size)
        return if (index < 0) null else sortedBackgrounds[index]
    }
}
