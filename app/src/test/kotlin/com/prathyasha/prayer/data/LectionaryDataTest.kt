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
    fun bundledLectionaryAsset_passesStrictAuditInvariants() {
        val assetFile = listOf(
            java.io.File("src/main/assets/lectionary.json"),
            java.io.File("app/src/main/assets/lectionary.json")
        ).first { it.exists() }
        val raw = assetFile.readText(Charsets.UTF_8)
        val parsed = LectionaryRepository.parseJson(raw)
        val gospelBooks = setOf("MAT", "MRK", "LUK", "JHN")

        assertTrue("Expected populated lectionary entries", parsed.size >= 420)

        // Verify exact duplicate-free parsing vs raw array count
        val rawEntryCount = Regex("\"date\"\\s*:").findAll(raw).count()
        assertEquals("Duplicate (date, rite) detected in lectionary.json", rawEntryCount, parsed.size)

        // Verify missing future date returns null (honest empty state)
        assertNull(parsed["2027-08-15" to LiturgicalRite.LATIN])
        assertNull(parsed["2027-08-15" to LiturgicalRite.SYRO_MALABAR])
        // Coverage through June 2027 for both rites
        assertNotNull(parsed["2027-06-30" to LiturgicalRite.LATIN])
        assertNotNull(parsed["2027-06-30" to LiturgicalRite.SYRO_MALABAR])

        // Strict invariants on every entry
        parsed.values.forEach { day ->
            assertFalse(
                "Season contains ':' reference text for ${day.dateKey} (${day.rite}): ${day.season.en}",
                day.season.en.contains(":") || day.season.ml.contains(":")
            )
            assertTrue("Empty readings for ${day.dateKey} (${day.rite})", day.readings.isNotEmpty())
            day.readings.forEach { r ->
                assertTrue(r.bookCode.isNotBlank())
                assertTrue(r.chapter >= 1)
                assertTrue(r.verseFrom >= 1)
                assertTrue(r.verseTo >= r.verseFrom)
                if (r.type == ReadingType.GOSPEL) {
                    assertTrue(
                        "Non-Gospel book ${r.bookCode} in GOSPEL slot on ${day.dateKey} (${day.rite})",
                        r.bookCode in gospelBooks
                    )
                }
            }
        }

        // Verify 2026-12-27 Latin Holy Family (Sirach multi-part deuterocanonical + Col + Lk)
        val holyFamily = parsed["2026-12-27" to LiturgicalRite.LATIN]
        assertNotNull("Missing 2026-12-27 Latin Holy Family", holyFamily)
        assertTrue(holyFamily!!.season.en.contains("HOLY FAMILY", ignoreCase = true))
        assertEquals("SIR", holyFamily.readings.first().bookCode)
        assertTrue(holyFamily.readings.first().isDeuterocanonical)
        assertEquals(2, holyFamily.readings.first().segments.size)
        assertEquals("LUK", holyFamily.readings.last().bookCode)
        assertEquals(ReadingType.GOSPEL, holyFamily.readings.last().type)

        // Verify 2027-02-28 Latin 3rd Sunday of Lent (Ex 20:1-17, 1 Cor 1:22-25, Jn 2:13-25)
        val lent3 = parsed["2027-02-28" to LiturgicalRite.LATIN]
        assertNotNull("Missing 2027-02-28 Latin 3rd Sunday of Lent", lent3)
        assertTrue(lent3!!.season.en.contains("THIRD SUNDAY OF LENT", ignoreCase = true))
        assertEquals(listOf("EXO", "1CO", "JHN"), lent3.readings.map { it.bookCode })
        assertEquals(ReadingType.GOSPEL, lent3.readings.last().type)

        // Verify 2026-12-24 both rites present
        assertNotNull(parsed["2026-12-24" to LiturgicalRite.SYRO_MALABAR])
        assertNotNull(parsed["2026-12-24" to LiturgicalRite.LATIN])

        // Christmas Day Latin is labelled Night Mass, never unlabelled Dawn set
        val christmas = parsed["2026-12-25" to LiturgicalRite.LATIN]
        assertNotNull(christmas)
        assertTrue(christmas!!.season.en.contains("Night Mass"))
        assertEquals("LUK", christmas.readings.last().bookCode)
        assertEquals(14, christmas.readings.last().verseTo)

        // 2026-12-23 Latin Malachi versification: Catholic 3:23-24 = IRV 4:5-6
        val dec23 = parsed["2026-12-23" to LiturgicalRite.LATIN]
        assertNotNull("Missing 2026-12-23 Latin", dec23)
        val malachi = dec23!!.readings.first()
        assertEquals("MAL", malachi.bookCode)
        assertEquals(2, malachi.segments.size)
        assertEquals(4, malachi.segments[1].chapter)
        assertEquals(5, malachi.segments[1].from)

        // Easter 2027 both rites named correctly
        val easterLatin = parsed["2027-03-28" to LiturgicalRite.LATIN]
        assertTrue(easterLatin!!.season.en.contains("EASTER SUNDAY", ignoreCase = true))
        val easterSyro = parsed["2027-03-28" to LiturgicalRite.SYRO_MALABAR]
        assertTrue(easterSyro!!.season.en.contains("Easter Sunday", ignoreCase = true))
        assertNotNull(parsed["2027-03-27" to LiturgicalRite.LATIN])
    }
}
