package com.prathyasha.prayer

import com.prathyasha.prayer.data.ArtCreditsData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtCreditsDataTest {

    @Test
    fun allCreditedEntries_haveValidSourceUrlsAndNonBlankFields() {
        assertEquals(162, ArtCreditsData.entries.size) // 72 prayer art + 90 verse-card backgrounds
        ArtCreditsData.entries.forEach { entry ->
            assertFalse("Blank title for ${entry.prayerId}", entry.title.isBlank())
            assertFalse("Blank author/source for ${entry.prayerId}", entry.authorOrSource.isBlank())
            assertFalse("Blank license for ${entry.prayerId}", entry.license.isBlank())
            assertTrue("Source URL must be https for ${entry.prayerId}", entry.sourceUrl.startsWith("https://"))
        }
    }

    @Test
    fun allCreativeCommonsEntries_haveLicenseUrls() {
        val ccEntries = ArtCreditsData.entries.filter { it.requiresAttribution }
        assertEquals(52, ccEntries.size) // 7 prayer art + 45 verse-card backgrounds (v3)
        ccEntries.forEach { entry ->
            assertNotNull("Missing licence URL for ${entry.prayerId}", entry.licenseUrl)
            assertTrue(
                "Licence URL should point to creativecommons.org for ${entry.prayerId}",
                entry.licenseUrl!!.startsWith("https://creativecommons.org/licenses/")
            )
        }
    }

    @Test
    fun sourcesToVerify_listsRestoredOriginalIconAssets() {
        // Owner restored the original launcher icon, splash and Bible
        // banner artwork on 2026-12-23; those three assets remain pending
        // source verification and must stay honestly listed.
        assertEquals(
            listOf(
                "holy_family_splash.jpg",
                "banner_bible_vayana.jpg",
                "ic_launcher_art.png"
            ),
            ArtCreditsData.sourcesToVerify
        )
    }
}
