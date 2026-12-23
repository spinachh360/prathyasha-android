package com.prathyasha.prayer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LectionaryDataTest {
    @Test
    fun parseJson_returnsEmptyMapForEmptyEntries() {
        val map = LectionaryRepository.parseJson("""{"version":1,"entries":[]}""")
        assertTrue(map.isEmpty())
        assertNull(map["2026-12-25" to LiturgicalRite.LATIN])
    }

    @Test
    fun parseJson_parsesReadingsAndSortsByType() {
        val json = """
            {
              "version": 1,
              "entries": [
                {
                  "date": "2026-12-25",
                  "rite": "latin",
                  "seasonMl": "ക്രിസ്മസ് തിരുനാൾ",
                  "seasonEn": "Nativity of the Lord",
                  "readings": [
                    { "type": "GOSPEL", "book": "JHN", "chapter": 1, "verseFrom": 1, "verseTo": 18 },
                    { "type": "FIRST_READING", "book": "ISA", "chapter": 52, "verseFrom": 7, "verseTo": 10 },
                    { "type": "PSALM", "book": "PSA", "chapter": 98, "verseFrom": 1, "verseTo": 6 }
                  ]
                }
              ]
            }
        """.trimIndent()

        val map = LectionaryRepository.parseJson(json)
        val day = map["2026-12-25" to LiturgicalRite.LATIN]
        assertNotNull(day)
        assertEquals("Nativity of the Lord", day!!.season.en)
        assertEquals(
            listOf(ReadingType.FIRST_READING, ReadingType.PSALM, ReadingType.GOSPEL),
            day.readings.map { it.type }
        )
        assertNull(map["2026-12-25" to LiturgicalRite.SYRO_MALABAR])
        assertNull(map["2026-12-26" to LiturgicalRite.LATIN])
    }

    @Test
    fun deuterocanonicalDetection_matchesExpectedBooks() {
        assertTrue(LectionaryReading(ReadingType.FIRST_READING, "SIR", 3, 2, 6).isDeuterocanonical)
        assertTrue(LectionaryReading(ReadingType.FIRST_READING, "WIS", 7, 7, 11).isDeuterocanonical)
        assertTrue(LectionaryReading(ReadingType.FIRST_READING, "2MA", 12, 43, 45).isDeuterocanonical)
        assertFalse(LectionaryReading(ReadingType.GOSPEL, "JHN", 1, 1, 5).isDeuterocanonical)
    }

    @Test
    fun formatReference_usesDeuterocanonicalNamesWhenAbsentFromDb() {
        val reading = LectionaryReading(ReadingType.FIRST_READING, "SIR", 3, 2, 6)
        assertEquals("Sirach 3:2-6", reading.formatReference(AppLanguage.EN, emptyMap()))
        assertEquals("പ്രഭാഷകൻ 3:2-6", reading.formatReference(AppLanguage.ML, emptyMap()))
    }
}
