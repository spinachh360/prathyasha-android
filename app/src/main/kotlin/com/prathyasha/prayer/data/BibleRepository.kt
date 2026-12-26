package com.prathyasha.prayer.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Offline, read-only repository over the bundled Malayalam IRV SQLite database
 * (`app/src/main/assets/bible_irv_ml.db`).
 *
 * The asset is copied once into [Context.getNoBackupFilesDir] and opened strictly
 * with [SQLiteDatabase.OPEN_READONLY]. No network calls or INTERNET permission are used.
 */
class BibleRepository private constructor(context: Context) : Closeable {
    private val appContext = context.applicationContext
    private val dbLock = Any()

    @Volatile
    private var database: SQLiteDatabase? = null

    val attribution: BibleAttribution = BibleAttributions.MALAYALAM_IRV

    private fun openReadOnly(): SQLiteDatabase {
        database?.let { if (it.isOpen) return it }
        synchronized(dbLock) {
            database?.let { if (it.isOpen) return it }
            val dbFile = ensureDatabaseCopied()
            val opened = SQLiteDatabase.openDatabase(
                dbFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS
            )
            database = opened
            return opened
        }
    }

    /**
     * Copies the bundled DB atomically: stream to a temp file in the same
     * directory while hashing (SHA-256), fsync, then atomic-move over the
     * target — the live file is never deleted or half-written. The version
     * marker stores "<sha256>:<size>" of the asset, so any asset change
     * (not just a manual version bump) triggers a recopy, and a truncated
     * or corrupted copy (size/hash mismatch) is repaired on next open.
     * Throws on failure; callers surface an error state instead of
     * treating it as "no results".
     */
    private fun ensureDatabaseCopied(): File {
        val targetDir = File(appContext.noBackupFilesDir, "bible")
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
        val targetFile = File(targetDir, ASSET_DB_NAME)
        val versionFile = File(targetDir, "$ASSET_DB_NAME.version")
        val storedMarker = versionFile.takeIf { it.exists() }?.readText()?.trim()

        // Hash the bundled asset (once per repository open) to know what
        // the on-disk copy should be.
        val assetDigest = MessageDigest.getInstance("SHA-256")
        var assetSize = 0L
        appContext.assets.open(ASSET_DB_NAME).use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                assetDigest.update(buffer, 0, read)
                assetSize += read
            }
        }
        val assetHash = assetDigest.digest().joinToString("") { "%02x".format(it) }
        val expectedMarker = "$assetHash:$assetSize"

        val copyIsCurrent = targetFile.exists() &&
            targetFile.length() == assetSize &&
            storedMarker == expectedMarker
        if (copyIsCurrent) return targetFile

        val tempFile = File(targetDir, "$ASSET_DB_NAME.tmp")
        try {
            appContext.assets.open(ASSET_DB_NAME).use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                    output.fd.sync()
                }
            }
            check(tempFile.length() == assetSize) {
                "Bible database copy incomplete: ${tempFile.length()} of $assetSize bytes"
            }
            // Same-directory rename(2): atomic replace on Android/Linux,
            // and available on minSdk 24 (java.nio.file.Files needs API 26).
            check(tempFile.renameTo(targetFile)) {
                "Could not install Bible database copy"
            }
            // Marker written last, via its own temp+rename, so a crash
            // mid-copy never leaves a marker claiming a bad file is good.
            val tempMarker = File(targetDir, "$ASSET_DB_NAME.version.tmp")
            tempMarker.writeText(expectedMarker)
            if (!tempMarker.renameTo(versionFile)) {
                versionFile.writeText(expectedMarker)
                tempMarker.delete()
            }
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
        return targetFile
    }

    fun listBooks(): List<BibleBook> {
        val db = openReadOnly()
        val result = ArrayList<BibleBook>(66)
        db.rawQuery(
            """
            SELECT id, code, name_ml, name_en, testament, chapter_count, book_order
            FROM books
            ORDER BY book_order ASC
            """.trimIndent(),
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    BibleBook(
                        id = cursor.getInt(0),
                        code = cursor.getString(1),
                        nameMl = cursor.getString(2),
                        nameEn = cursor.getString(3),
                        testament = BibleTestament.fromCode(cursor.getString(4)),
                        chapterCount = cursor.getInt(5),
                        order = cursor.getInt(6)
                    )
                )
            }
        }
        return result
    }

    fun chapterCount(book: Int): Int {
        val db = openReadOnly()
        db.rawQuery(
            "SELECT chapter_count FROM books WHERE id = ?",
            arrayOf(book.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun verses(book: Int, chapter: Int): List<BibleVerse> {
        val db = openReadOnly()
        val result = mutableListOf<BibleVerse>()
        db.rawQuery(
            """
            SELECT book_id, chapter, verse, verse_label, text
            FROM verses
            WHERE book_id = ? AND chapter = ?
            ORDER BY verse ASC
            """.trimIndent(),
            arrayOf(book.toString(), chapter.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    BibleVerse(
                        bookId = cursor.getInt(0),
                        chapter = cursor.getInt(1),
                        verse = cursor.getInt(2),
                        verseLabel = cursor.getString(3),
                        text = cursor.getString(4)
                    )
                )
            }
        }
        return result
    }

    fun verseRange(book: Int, chapter: Int, from: Int, to: Int): List<BibleVerse> {
        val (start, end) = normalizeVerseRangeBounds(from, to)
        val db = openReadOnly()
        val result = mutableListOf<BibleVerse>()
        db.rawQuery(
            """
            SELECT book_id, chapter, verse, verse_label, text
            FROM verses
            WHERE book_id = ? AND chapter = ? AND verse BETWEEN ? AND ?
            ORDER BY verse ASC
            """.trimIndent(),
            arrayOf(book.toString(), chapter.toString(), start.toString(), end.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    BibleVerse(
                        bookId = cursor.getInt(0),
                        chapter = cursor.getInt(1),
                        verse = cursor.getInt(2),
                        verseLabel = cursor.getString(3),
                        text = cursor.getString(4)
                    )
                )
            }
        }
        return result
    }

    fun searchVerses(query: String, limit: Int = 50): List<BibleVerse> {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || limit <= 0) return emptyList()

        val escaped = escapeLikePattern(trimmed)
        val pattern = "%$escaped%"
        val db = openReadOnly()
        val result = mutableListOf<BibleVerse>()
        db.rawQuery(
            """
            SELECT v.book_id, v.chapter, v.verse, v.verse_label, v.text
            FROM verses v
            JOIN books b ON b.id = v.book_id
            WHERE v.text LIKE ? ESCAPE '\'
            ORDER BY b.book_order ASC, v.chapter ASC, v.verse ASC
            LIMIT ?
            """.trimIndent(),
            arrayOf(pattern, limit.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    BibleVerse(
                        bookId = cursor.getInt(0),
                        chapter = cursor.getInt(1),
                        verse = cursor.getInt(2),
                        verseLabel = cursor.getString(3),
                        text = cursor.getString(4)
                    )
                )
            }
        }
        return result
    }

    override fun close() {
        synchronized(dbLock) {
            database?.close()
            database = null
        }
    }

    companion object {
        const val ASSET_DB_NAME = "bible_irv_ml.db"

        @Volatile
        private var sharedInstance: BibleRepository? = null

        /**
         * One process-wide instance shared by Bible/Readings screens.
         * Constructing it copies nothing: the asset DB is copied lazily
         * on first query (first Bible use), never on Home entry.
         * Screens must not close the shared instance.
         */
        fun shared(context: Context): BibleRepository =
            sharedInstance ?: synchronized(this) {
                sharedInstance ?: BibleRepository(context).also { sharedInstance = it }
            }

        internal fun normalizeVerseRangeBounds(from: Int, to: Int): Pair<Int, Int> {
            return minOf(from, to) to maxOf(from, to)
        }

        internal fun filterVerseRange(
            verses: List<BibleVerse>,
            bookId: Int,
            chapter: Int,
            from: Int,
            to: Int
        ): List<BibleVerse> {
            val (start, end) = normalizeVerseRangeBounds(from, to)
            return verses
                .filter { it.bookId == bookId && it.chapter == chapter && it.verse in start..end }
                .sortedBy { it.verse }
        }

        internal fun filterSearchResults(
            verses: List<BibleVerse>,
            query: String,
            limit: Int
        ): List<BibleVerse> {
            val trimmed = query.trim()
            if (trimmed.isEmpty() || limit <= 0) return emptyList()
            return verses
                .filter { it.text.contains(trimmed, ignoreCase = true) }
                .take(limit)
        }

        internal fun escapeLikePattern(raw: String): String {
            return raw
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_")
        }
    }
}
