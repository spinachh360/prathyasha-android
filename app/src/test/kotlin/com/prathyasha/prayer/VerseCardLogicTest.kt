package com.prathyasha.prayer

import com.prathyasha.prayer.ui.VerseCardContrast
import com.prathyasha.prayer.ui.VerseCardRotation
import com.prathyasha.prayer.ui.VerseCardSpec
import com.prathyasha.prayer.ui.VerseCardTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class VerseCardLogicTest {

    // ------------------------------------------------------------ rotation

    @Test
    fun epochDay_matchesKnownDates() {
        assertEquals(0L, VerseCardRotation.epochDay(1970, 1, 1))
        assertEquals(1L, VerseCardRotation.epochDay(1970, 1, 2))
        assertEquals(-1L, VerseCardRotation.epochDay(1969, 12, 31))
        // 2000-02-29 (leap day) and 2026-12-24, cross-checked against
        // days-since-epoch references.
        assertEquals(11016L, VerseCardRotation.epochDay(2000, 2, 29))
        assertEquals(20811L, VerseCardRotation.epochDay(2026, 12, 24))
    }

    @Test
    fun epochDay_consecutiveDaysAcrossMonthAndYearBoundaries() {
        val dec31 = VerseCardRotation.epochDay(2026, 12, 31)
        assertEquals(dec31 + 1, VerseCardRotation.epochDay(2027, 1, 1))
        val feb28Leap = VerseCardRotation.epochDay(2028, 2, 28)
        assertEquals(feb28Leap + 1, VerseCardRotation.epochDay(2028, 2, 29))
        assertEquals(feb28Leap + 2, VerseCardRotation.epochDay(2028, 3, 1))
        val feb28Common = VerseCardRotation.epochDay(2027, 2, 28)
        assertEquals(feb28Common + 1, VerseCardRotation.epochDay(2027, 3, 1))
    }

    @Test
    fun epochDayToday_readsCalendarFields() {
        val calendar = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, 24, 23, 59, 59)
        }
        assertEquals(
            VerseCardRotation.epochDay(2026, 12, 24),
            VerseCardRotation.epochDayToday(calendar)
        )
    }

    @Test
    fun rotation_isDeterministicForSameDay() {
        val backgrounds = (1..90).map { "card_bg_%02d.webp".format(it) }
        val day = VerseCardRotation.epochDay(2026, 12, 24)
        assertEquals(
            VerseCardRotation.pickForEpochDay(backgrounds, day),
            VerseCardRotation.pickForEpochDay(backgrounds, day)
        )
    }

    @Test
    fun rotation_advancesByOneEachDayAndWraps() {
        val backgrounds = listOf("a.webp", "b.webp", "c.webp")
        val start = VerseCardRotation.epochDay(2026, 12, 24)
        val picks = (0L..6L).map { VerseCardRotation.pickForEpochDay(backgrounds, start + it) }
        // Seven consecutive days over three backgrounds: strict cycle, no repeats
        // within a period, wrapping back to the start after three days.
        assertEquals(picks[0], picks[3])
        assertEquals(picks[1], picks[4])
        assertEquals(picks[2], picks[5])
        assertEquals(picks[0], picks[6])
        assertEquals(3, picks.take(3).toSet().size)
    }

    @Test
    fun rotation_coversAllNinetyBackgroundsBeforeRepeating() {
        val backgrounds = (1..90).map { "card_bg_%02d.webp".format(it) }
        val start = VerseCardRotation.epochDay(2027, 1, 1)
        val picks = (0L until 90L).map {
            VerseCardRotation.pickForEpochDay(backgrounds, start + it)
        }
        assertEquals(90, picks.toSet().size)
        assertEquals(picks[0], VerseCardRotation.pickForEpochDay(backgrounds, start + 90))
    }

    @Test
    fun rotation_withNoBackgroundsReturnsNull() {
        assertEquals(-1, VerseCardRotation.indexForEpochDay(20811L, 0))
        assertNull(VerseCardRotation.pickForEpochDay(emptyList(), 20811L))
    }

    @Test
    fun rotation_singleBackgroundAlwaysPicked() {
        val only = listOf("card_bg_01.webp")
        for (day in listOf(-100L, -1L, 0L, 1L, 20811L)) {
            assertEquals("card_bg_01.webp", VerseCardRotation.pickForEpochDay(only, day))
        }
    }

    @Test
    fun rotation_preEpochDatesStayInRange() {
        for (day in -500L..-1L) {
            val index = VerseCardRotation.indexForEpochDay(day, 90)
            assertTrue("index $index out of range for day $day", index in 0 until 90)
        }
    }

    // ------------------------------------------------- background discovery

    @Test
    fun sortBackgrounds_naturalOrderAndFiltering() {
        val sorted = VerseCardSpec.sortBackgrounds(
            listOf(
                "card_bg_10.webp", "card_bg_2.webp", "card_bg_01.webp",
                "notes.txt", ".hidden.webp", "card_bg_03.JPG", ""
            )
        )
        assertEquals(
            listOf("card_bg_01.webp", "card_bg_2.webp", "card_bg_03.JPG", "card_bg_10.webp"),
            sorted
        )
    }

    @Test
    fun sortBackgrounds_emptyInputStaysEmpty() {
        assertTrue(VerseCardSpec.sortBackgrounds(emptyList()).isEmpty())
        assertTrue(VerseCardSpec.sortBackgrounds(listOf("readme.md")).isEmpty())
    }

    // ------------------------------------------------------------ templates

    @Test
    fun template_fromKeyRoundTripsAndFallsBack() {
        VerseCardTemplate.entries.forEach { template ->
            assertEquals(template, VerseCardTemplate.fromKey(template.key))
        }
        assertEquals(VerseCardTemplate.FULL_ART, VerseCardTemplate.fromKey(null))
        assertEquals(VerseCardTemplate.FULL_ART, VerseCardTemplate.fromKey("nope"))
    }

    // ------------------------------------------------------------- contrast

    @Test
    fun contrast_creamIsLightAndForestIsDark() {
        // Cream #FAF6EE and pastel grounds need dark ink text.
        assertTrue(
            VerseCardContrast.isLightBackground(
                VerseCardContrast.luminance(0xFA, 0xF6, 0xEE)
            )
        )
        assertTrue(
            VerseCardContrast.isLightBackground(
                VerseCardContrast.luminance(0xF3, 0xD9, 0xCF) // soft blush
            )
        )
        // Deep forest #0D2219 and dusk grounds keep white text.
        assertFalse(
            VerseCardContrast.isLightBackground(
                VerseCardContrast.luminance(0x0D, 0x22, 0x19)
            )
        )
        assertFalse(
            VerseCardContrast.isLightBackground(
                VerseCardContrast.luminance(0x3A, 0x4A, 0x6B) // dusk blue
            )
        )
    }

    @Test
    fun template_nextCyclesThroughAllThree() {
        val seen = generateSequence(VerseCardTemplate.FULL_ART) { it.next() }
            .take(4)
            .toList()
        assertEquals(3, seen.take(3).toSet().size)
        assertEquals(VerseCardTemplate.FULL_ART, seen[3])
    }
}
