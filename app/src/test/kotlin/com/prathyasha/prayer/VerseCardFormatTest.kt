package com.prathyasha.prayer

import com.prathyasha.prayer.ui.VerseCardFormat
import com.prathyasha.prayer.ui.VerseCardSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VerseCardFormatTest {

    @Test
    fun formats_haveExpectedDimensions() {
        assertEquals(1080, VerseCardFormat.STATUS.widthPx)
        assertEquals(1920, VerseCardFormat.STATUS.heightPx)
        assertEquals(1080, VerseCardFormat.FEED.widthPx)
        assertEquals(1350, VerseCardFormat.FEED.heightPx)
        assertEquals(1200, VerseCardFormat.WIDE.widthPx)
        assertEquals(630, VerseCardFormat.WIDE.heightPx)
        assertTrue(VerseCardFormat.WIDE.isWide)
        assertFalse(VerseCardFormat.STATUS.isWide)
        assertFalse(VerseCardFormat.FEED.isWide)
    }

    @Test
    fun format_fromKeyRoundTripsAndFallsBackToFeed() {
        VerseCardFormat.entries.forEach { format ->
            assertEquals(format, VerseCardFormat.fromKey(format.key))
        }
        assertEquals(VerseCardFormat.FEED, VerseCardFormat.fromKey(null))
        assertEquals(VerseCardFormat.FEED, VerseCardFormat.fromKey("nope"))
    }

    @Test
    fun footer_usesCorrectDomain() {
        assertTrue(VerseCardSpec.FOOTER.contains("prathyasha-app.netlify.app"))
        assertFalse(VerseCardSpec.FOOTER.contains("prathyash-app"))
    }

    @Test
    fun shareCaption_isShortAndHasNoLink() {
        val caption = VerseCardSpec.shareCaption("verse text", "John 3:16")
        assertEquals("\"verse text\"\n— John 3:16\n🙏 പ്രത്യാശ", caption)
        assertFalse(caption.contains("http"))
        assertFalse(caption.contains("netlify"))
    }
}
