package com.prathyasha.prayer.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class VerseSegment(
    val from: Int,
    val to: Int,
    /** Set when the segment lies in a different chapter than the reading
     *  (e.g. Catholic Mal 3:23-24 = IRV Mal 4:5-6). */
    val chapter: Int? = null
)

data class LectionaryReading(
    val type: ReadingType,
    val bookCode: String,
    val chapter: Int,
    val verseFrom: Int,
    val verseTo: Int,
    val segments: List<VerseSegment> = emptyList(),
    val deuterocanonicalFlag: Boolean = false,
    val alternatives: List<LectionaryReading> = emptyList()
) {
    val isDeuterocanonical: Boolean
        get() = deuterocanonicalFlag || bookCode.uppercase(Locale.US) in DEUTEROCANONICAL_BOOKS

    fun formatReference(
        language: AppLanguage,
        bookByCode: Map<String, BibleBook>
    ): String {
        val code = bookCode.uppercase(Locale.US)
        val bookName = bookByCode[code]?.let {
            if (language == AppLanguage.ML) it.nameMl else it.nameEn
        } ?: DEUTEROCANONICAL_BOOKS[code]?.get(language)
            ?: GOSPEL_BOOK_NAMES[code]?.get(language) ?: code

        val versePart = when {
            segments.isNotEmpty() -> segments.joinToString(", ") { seg ->
                val range = if (seg.from == seg.to) "${seg.from}" else "${seg.from}-${seg.to}"
                if (seg.chapter != null && seg.chapter != chapter) "${seg.chapter}:$range" else range
            }
            verseFrom == verseTo -> "$verseFrom"
            else -> "$verseFrom-$verseTo"
        }
        // Greek additions to Esther are cited by letter (Est C:12, ...);
        // chapter stores the letter position (A=1 .. F=6).
        if (code == "EST_ADD") {
            val letter = ('A' + (chapter - 1).coerceIn(0, 5))
            return "$bookName $letter:$versePart"
        }
        return "$bookName $chapter:$versePart"
    }

    companion object {
        val DEUTEROCANONICAL_BOOKS: Map<String, LocalizedText> = mapOf(
            "TOB" to LocalizedText("തോബിത്", "Tobit"),
            "JDT" to LocalizedText("യൂദിത്", "Judith"),
            "WIS" to LocalizedText("ജ്ഞാനം", "Wisdom"),
            "SIR" to LocalizedText("പ്രഭാഷകൻ", "Sirach"),
            "BAR" to LocalizedText("ബാറൂക്ക്", "Baruch"),
            "1MA" to LocalizedText("1 മക്കബായർ", "1 Maccabees"),
            "2MA" to LocalizedText("2 മക്കബായർ", "2 Maccabees"),
            "EST_ADD" to LocalizedText("എസ്തേർ (ഗ്രീക്ക് കൂട്ടിച്ചേർക്കലുകൾ)", "Esther (Greek additions)")
        )

        /**
         * Gospel book names copied exactly from the bundled IRV database,
         * so Home can label today's Gospel without opening (or copying)
         * the Bible database. The DB copy is deferred to first Bible use.
         */
        val GOSPEL_BOOK_NAMES: Map<String, LocalizedText> = mapOf(
            "MAT" to LocalizedText("\u0d2e\u0d24\u0d4d\u0d24\u0d3e\u0d2f\u0d3f", "Matthew"),
            "MRK" to LocalizedText("\u0d2e\u0d7c\u0d15\u0d4d\u0d15\u0d4a\u0d38\u0d4d", "Mark"),
            "LUK" to LocalizedText("\u0d32\u0d42\u0d15\u0d4d\u0d15\u0d4b\u0d38\u0d4d", "Luke"),
            "JHN" to LocalizedText("\u0d2f\u0d4b\u0d39\u0d28\u0d4d\u0d28\u0d3e\u0d28\u0d4d\u200d", "John")
        )
    }
}

data class LectionaryDay(
    val dateKey: String, // ISO "YYYY-MM-DD"
    val rite: LiturgicalRite,
    val season: LocalizedText,
    val readings: List<LectionaryReading>
)

/**
 * Offline lectionary repository backed by `app/src/main/assets/lectionary.json`.
 *
 * Adding a full year of verified readings is a pure data file drop in
 * `app/src/main/assets/lectionary.json` without changing Kotlin code.
 *
 * [getDay] intentionally returns null when no verified entry exists for a date/rite
 * so the UI never displays another day's readings under the wrong date.
 */
class LectionaryRepository private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val loadLock = Any()

    @Volatile
    private var cachedEntries: Map<Pair<String, LiturgicalRite>, LectionaryDay>? = null

    private fun entries(): Map<Pair<String, LiturgicalRite>, LectionaryDay> {
        cachedEntries?.let { return it }
        return synchronized(loadLock) {
            cachedEntries ?: run {
                val raw = runCatching {
                    appContext.assets.open(ASSET_NAME)
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                }.getOrDefault("{}")
                parseJson(raw).also { cachedEntries = it }
            }
        }
    }

    /**
     * Synchronous lookup; the first call parses the asset, so callers on
     * the main thread must use [getDayAsync] / [preload] instead.
     */
    fun getDay(dateKey: String, rite: LiturgicalRite): LectionaryDay? {
        return entries()[dateKey to rite]
    }

    /** Parses (once) and looks up off the main thread. */
    suspend fun getDayAsync(dateKey: String, rite: LiturgicalRite): LectionaryDay? =
        withContext(Dispatchers.IO) { getDay(dateKey, rite) }

    /** Warms the parse cache off the main thread (e.g. under the splash). */
    suspend fun preload() {
        withContext(Dispatchers.IO) { entries() }
    }

    companion object {
        const val ASSET_NAME = "lectionary.json"

        @Volatile
        private var sharedInstance: LectionaryRepository? = null

        /** One process-wide instance, so the asset is parsed at most once. */
        fun shared(context: Context): LectionaryRepository =
            sharedInstance ?: synchronized(this) {
                sharedInstance ?: LectionaryRepository(context).also { sharedInstance = it }
            }

        internal fun dateKeyForOffset(dayOffset: Int, referenceTimeMillis: Long = System.currentTimeMillis()): String {
            val cal = Calendar.getInstance().apply {
                timeInMillis = referenceTimeMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        internal fun weekdayLabel(
            dayOffset: Int,
            language: AppLanguage,
            referenceTimeMillis: Long = System.currentTimeMillis()
        ): String {
            val cal = Calendar.getInstance().apply {
                timeInMillis = referenceTimeMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val locale = if (language == AppLanguage.ML) Locale.forLanguageTag("ml-IN") else Locale.ENGLISH
            return SimpleDateFormat("EEEE", locale).format(cal.time)
        }

        internal fun fullDateLabel(
            dayOffset: Int,
            language: AppLanguage,
            referenceTimeMillis: Long = System.currentTimeMillis()
        ): String {
            val cal = Calendar.getInstance().apply {
                timeInMillis = referenceTimeMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val locale = if (language == AppLanguage.ML) Locale.forLanguageTag("ml-IN") else Locale.ENGLISH
            return SimpleDateFormat("d MMMM yyyy", locale).format(cal.time)
        }

        internal fun parseJson(raw: String): Map<Pair<String, LiturgicalRite>, LectionaryDay> {
            if (raw.isBlank()) return emptyMap()
            @Suppress("UNCHECKED_CAST")
            val root = runCatching { LectionaryJsonParser(raw).parseValue() as? Map<String, Any?> }.getOrNull()
                ?: return emptyMap()
            val arr = root["entries"] as? List<*> ?: return emptyMap()
            val result = mutableMapOf<Pair<String, LiturgicalRite>, LectionaryDay>()

            for (item in arr) {
                val obj = item as? Map<*, *> ?: continue
                val dateKey = (obj["date"] as? String)?.trim().orEmpty()
                if (dateKey.isEmpty()) continue
                val rite = LiturgicalRite.fromKey((obj["rite"] as? String)?.trim()?.lowercase(Locale.US))
                val season = LocalizedText(
                    ml = (obj["seasonMl"] as? String).orEmpty(),
                    en = (obj["seasonEn"] as? String).orEmpty()
                )
                val readingsArr = obj["readings"] as? List<*> ?: continue
                val readings = buildList {
                    for (rItem in readingsArr) {
                        val rObj = rItem as? Map<*, *> ?: continue
                        val typeName = (rObj["type"] as? String)?.trim()?.uppercase(Locale.US).orEmpty()
                        val type = ReadingType.entries.firstOrNull { it.name == typeName } ?: continue
                        val bookCode = (rObj["book"] as? String)?.trim()?.uppercase(Locale.US).orEmpty()
                        val chapter = (rObj["chapter"] as? Number)?.toInt() ?: -1
                        val verseFrom = (rObj["verseFrom"] as? Number)?.toInt() ?: -1
                        val verseTo = (rObj["verseTo"] as? Number)?.toInt() ?: verseFrom
                        if (bookCode.isEmpty() || chapter <= 0 || verseFrom <= 0) continue
                        val segments = parseSegments(rObj["segments"])
                        val deutFlag = (rObj["deuterocanonical"] as? Boolean) ?: false
                        val alts = (rObj["alternatives"] as? List<*>)?.mapNotNull { altItem ->
                            val aObj = altItem as? Map<*, *> ?: return@mapNotNull null
                            val aCode = (aObj["book"] as? String)?.trim()?.uppercase(Locale.US).orEmpty()
                            val aCh = (aObj["chapter"] as? Number)?.toInt() ?: -1
                            val aVf = (aObj["verseFrom"] as? Number)?.toInt() ?: -1
                            val aVt = (aObj["verseTo"] as? Number)?.toInt() ?: aVf
                            if (aCode.isEmpty() || aCh <= 0 || aVf <= 0) return@mapNotNull null
                            LectionaryReading(
                                type = type,
                                bookCode = aCode,
                                chapter = aCh,
                                verseFrom = aVf,
                                verseTo = aVt.coerceAtLeast(aVf),
                                segments = parseSegments(aObj["segments"]),
                                deuterocanonicalFlag = (aObj["deuterocanonical"] as? Boolean) ?: false
                            )
                        } ?: emptyList()
                        add(
                            LectionaryReading(
                                type = type,
                                bookCode = bookCode,
                                chapter = chapter,
                                verseFrom = verseFrom,
                                verseTo = verseTo.coerceAtLeast(verseFrom),
                                segments = segments,
                                deuterocanonicalFlag = deutFlag,
                                alternatives = alts
                            )
                        )
                    }
                }.sortedBy { it.type.ordinal }

                if (readings.isNotEmpty()) {
                    result[dateKey to rite] = LectionaryDay(
                        dateKey = dateKey,
                        rite = rite,
                        season = season,
                        readings = readings
                    )
                }
            }
            return result
        }

        private fun parseSegments(raw: Any?): List<VerseSegment> {
            val list = raw as? List<*> ?: return emptyList()
            return list.mapNotNull { item ->
                val obj = item as? Map<*, *> ?: return@mapNotNull null
                val f = (obj["from"] as? Number)?.toInt() ?: return@mapNotNull null
                val t = (obj["to"] as? Number)?.toInt() ?: f
                if (f <= 0) {
                    null
                } else {
                    VerseSegment(f, t.coerceAtLeast(f), (obj["chapter"] as? Number)?.toInt())
                }
            }
        }
    }
}

private class LectionaryJsonParser(private val src: String) {
    private var idx = 0

    fun parseValue(): Any? {
        skipWs()
        if (idx >= src.length) return null
        return when (src[idx]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> consume("true", true)
            'f' -> consume("false", false)
            'n' -> consume("null", null)
            else -> parseNumber()
        }
    }

    private fun parseObject(): Map<String, Any?> {
        idx++ // '{'
        val map = LinkedHashMap<String, Any?>()
        skipWs()
        if (idx < src.length && src[idx] == '}') {
            idx++
            return map
        }
        while (idx < src.length) {
            skipWs()
            val key = parseString()
            skipWs()
            if (idx < src.length && src[idx] == ':') idx++
            map[key] = parseValue()
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else if (idx < src.length && src[idx] == '}') {
                idx++
                break
            } else {
                break
            }
        }
        return map
    }

    private fun parseArray(): List<Any?> {
        idx++ // '['
        val list = ArrayList<Any?>()
        skipWs()
        if (idx < src.length && src[idx] == ']') {
            idx++
            return list
        }
        while (idx < src.length) {
            list.add(parseValue())
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else if (idx < src.length && src[idx] == ']') {
                idx++
                break
            } else {
                break
            }
        }
        return list
    }

    private fun parseString(): String {
        idx++ // opening '"'
        val sb = StringBuilder()
        while (idx < src.length) {
            val ch = src[idx++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (idx >= src.length) return sb.toString()
                    when (val esc = src[idx++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000c')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (idx + 4 <= src.length) {
                                val hex = src.substring(idx, idx + 4)
                                sb.append(hex.toInt(16).toChar())
                                idx += 4
                            }
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun parseNumber(): Number {
        val start = idx
        while (idx < src.length && src[idx] in "-+0123456789.eE") idx++
        val token = src.substring(start, idx)
        return token.toLongOrNull() ?: token.toDoubleOrNull() ?: 0
    }

    private fun consume(literal: String, value: Any?): Any? {
        if (src.startsWith(literal, idx)) {
            idx += literal.length
        }
        return value
    }

    private fun skipWs() {
        while (idx < src.length && src[idx].isWhitespace()) idx++
    }
}
