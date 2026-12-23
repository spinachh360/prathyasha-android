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
}
