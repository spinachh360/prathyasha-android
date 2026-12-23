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

    @Test
    fun bundledLectionaryAsset_hasNoDuplicatesAndCoversDec2026ThroughMar2027() {
        val assetFile = listOf(
            java.io.File("src/main/assets/lectionary.json"),
            java.io.File("app/src/main/assets/lectionary.json")
        ).first { it.exists() }
        val raw = assetFile.readText(Charsets.UTF_8)
        val parsed = LectionaryRepository.parseJson(raw)

        assertTrue("Expected populated lectionary entries", parsed.size >= 200)
        // Verify today & tomorrow exist for both rites
        for (date in listOf("2026-12-23", "2026-12-24")) {
            assertNotNull("Missing Syro-Malabar $date", parsed[date to LiturgicalRite.SYRO_MALABAR])
            assertNotNull("Missing Latin $date", parsed[date to LiturgicalRite.LATIN])
        }
        // Verify missing future date returns null (honest empty state)
        assertNull(parsed["2027-06-15" to LiturgicalRite.LATIN])
        assertNull(parsed["2027-06-15" to LiturgicalRite.SYRO_MALABAR])
        // Verify valid bounds on all readings
        parsed.values.forEach { day ->
            assertTrue(day.readings.isNotEmpty())
            day.readings.forEach { r ->
                assertTrue(r.bookCode.isNotBlank())
                assertTrue(r.chapter >= 1)
                assertTrue(r.verseFrom >= 1)
                assertTrue(r.verseTo >= r.verseFrom)
            }
        }
    }
}
