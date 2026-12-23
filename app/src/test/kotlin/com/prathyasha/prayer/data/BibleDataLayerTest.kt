package com.prathyasha.prayer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BibleDataLayerTest {
    @Test
    fun escapeLikePattern_escapesWildcardsAndBackslash() {
        assertEquals("a\\%b\\_c\\\\d", BibleRepository.escapeLikePattern("a%b_c\\d"))
    }

    @Test
    fun attribution_containsRequiredIrVMetadata() {
        val attr = BibleAttributions.MALAYALAM_IRV
        assertTrue(attr.translationNameEn.contains("IRV"))
        assertTrue(attr.copyrightHolder.contains("Bridge Connectivity Solutions"))
        assertEquals("https://creativecommons.org/licenses/by-sa/4.0/", attr.licenceUrl)
        assertEquals("https://ebible.org/mal/", attr.sourceUrl)
    }

    @Test
    fun testament_fromCodeMapsOldAndNew() {
        assertEquals(BibleTestament.OLD, BibleTestament.fromCode("OT"))
        assertEquals(BibleTestament.NEW, BibleTestament.fromCode("NT"))
    }

    @Test
    fun verseRange_normalizesReversedBoundsAndFiltersByBookChapter() {
        val sample = listOf(
            BibleVerse(43, 1, 1, "1", "ആദിയിൽ വചനം ഉണ്ടായിരുന്നു"),
            BibleVerse(43, 1, 2, "2", "അവൻ ആദിയിൽ ദൈവത്തോടുകൂടെ ആയിരുന്നു"),
            BibleVerse(43, 1, 3, "3", "സകലവും അവൻ മുഖാന്തരം ഉളവായി"),
            BibleVerse(43, 1, 4, "4", "അവനിൽ ജീവൻ ഉണ്ടായിരുന്നു"),
            BibleVerse(43, 2, 2, "2", "വേറൊരു അദ്ധ്യായം")
        )
        assertEquals(2 to 3, BibleRepository.normalizeVerseRangeBounds(3, 2))
        val slice = BibleRepository.filterVerseRange(sample, bookId = 43, chapter = 1, from = 3, to = 2)
        assertEquals(listOf(2, 3), slice.map { it.verse })
    }

    @Test
    fun searchResults_trimsQueryRespectsLimitAndIgnoresBlank() {
        val sample = listOf(
            BibleVerse(43, 1, 1, "1", "ആദിയിൽ വചനം ഉണ്ടായിരുന്നു"),
            BibleVerse(43, 1, 2, "2", "അവൻ ആദിയിൽ ദൈവത്തോടുകൂടെ"),
            BibleVerse(1, 1, 1, "1", "ആദിയിൽ ദൈവം ആകാശവും ഭൂമിയും സൃഷ്ടിച്ചു")
        )
        assertTrue(BibleRepository.filterSearchResults(sample, "   ", 10).isEmpty())
        assertTrue(BibleRepository.filterSearchResults(sample, "ആദിയിൽ", 0).isEmpty())
        val limited = BibleRepository.filterSearchResults(sample, "  ആദിയിൽ ", 2)
        assertEquals(2, limited.size)
        assertEquals(listOf(43, 43), limited.map { it.bookId })
    }
}
