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
        assertEquals(72, ArtCreditsData.entries.size)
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
        assertEquals(7, ccEntries.size)
        ccEntries.forEach { entry ->
            assertNotNull("Missing licence URL for ${entry.prayerId}", entry.licenseUrl)
            assertTrue(
                "Licence URL should point to creativecommons.org for ${entry.prayerId}",
                entry.licenseUrl!!.startsWith("https://creativecommons.org/licenses/")
            )
        }
    }

    @Test
    fun sourcesToVerify_listsAllUncreditedAssets() {
        assertEquals(8, ArtCreditsData.sourcesToVerify.size)
        assertTrue(ArtCreditsData.sourcesToVerify.contains("holy_family_splash.jpg"))
        assertTrue(ArtCreditsData.sourcesToVerify.contains("banner_bible_vayana.jpg"))
        assertTrue(ArtCreditsData.sourcesToVerify.contains("rosary_guide_holy_face.jpg"))
        assertTrue(ArtCreditsData.sourcesToVerify.contains("ic_launcher_art.png"))
        assertTrue(ArtCreditsData.sourcesToVerify.contains("ic_rosary_hands.png"))
    }
}
