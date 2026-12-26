package com.prathyasha.prayer.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real SQLite tests against the bundled Malayalam IRV asset: the copy
 * into noBackupFilesDir, the 66-book table, verse/range/search queries.
 * These only run on a device/emulator (connectedDebugAndroidTest);
 * CI compiles them via compileDebugAndroidTestKotlin until the
 * prepared instrumented workflow is added by the repo owner.
 */
@RunWith(AndroidJUnit4::class)
class BibleRepositoryInstrumentedTest {

    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun shared_returnsSameInstance() {
        assertSame(BibleRepository.shared(context), BibleRepository.shared(context))
    }

    @Test
    fun listBooks_returnsAll66InOrder() {
        val books = BibleRepository.shared(context).listBooks()
        assertEquals(66, books.size)
        assertEquals("GEN", books.first().code)
        assertEquals("REV", books.last().code)
        assertEquals(50, books.first().chapterCount)
    }

    @Test
    fun verses_genesisChapter1_isCompleteAndOrdered() {
        val verses = BibleRepository.shared(context).verses(book = 1, chapter = 1)
        assertEquals(31, verses.size)
        assertEquals(1, verses.first().verse)
        assertTrue(verses.first().text.isNotBlank())
        assertEquals(verses.map { it.verse }.sorted(), verses.map { it.verse })
    }

    @Test
    fun verseRange_isInclusiveAndNormalisesBounds() {
        val repo = BibleRepository.shared(context)
        val forward = repo.verseRange(book = 43, chapter = 1, from = 1, to = 3)
        val reversed = repo.verseRange(book = 43, chapter = 1, from = 3, to = 1)
        assertEquals(3, forward.size)
        assertEquals(forward.map { it.verse }, reversed.map { it.verse })
    }

    @Test
    fun searchVerses_findsRealTextAndEscapesWildcards() {
        val repo = BibleRepository.shared(context)
        val firstVerse = repo.verses(book = 1, chapter = 1).first().text
        val probe = firstVerse.take(6)
        val hits = repo.searchVerses(probe, limit = 5)
        assertTrue("expected hits for a real verse prefix", hits.isNotEmpty())
        // LIKE wildcards in user input must not act as wildcards.
        assertTrue(repo.searchVerses("%", limit = 5).isEmpty())
        assertTrue(repo.searchVerses("   ", limit = 5).isEmpty())
    }

    @Test
    fun databaseCopy_existsWithVersionMarkerAfterFirstUse() {
        BibleRepository.shared(context).listBooks()
        val dir = File(context.noBackupFilesDir, "bible")
        val dbFile = File(dir, BibleRepository.ASSET_DB_NAME)
        val marker = File(dir, "${BibleRepository.ASSET_DB_NAME}.version")
        assertTrue(dbFile.exists() && dbFile.length() > 1_000_000)
        assertTrue(marker.exists() && marker.readText().contains(":"))
    }

    @Test
    fun lectionary_sharedInstanceParsesRealAsset() {
        val repo = LectionaryRepository.shared(context)
        assertSame(repo, LectionaryRepository.shared(context))
        // A date inside the shipped lectionary range (2026-12-01 to
        // 2027-06-30) must resolve; far-future must honestly be null.
        val anyRite = LiturgicalRite.entries.any { repo.getDay("2026-12-26", it) != null }
        assertTrue("expected a lectionary entry for 2026-12-26", anyRite)
        assertEquals(null, repo.getDay("2099-01-01", LiturgicalRite.SYRO_MALABAR))
    }
}
