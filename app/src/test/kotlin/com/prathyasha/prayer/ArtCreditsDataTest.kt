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
    fun sourcesToVerify_isEmpty_allAssetsCreditedOrReplaced() {
        // The 8 previously uncredited assets (splash, Bible banner, rosary
        // guide, launcher art, rosary-hands icon, prayer art) were replaced
        // with credited artwork or original vector/text on 2026-12-23, so
        // nothing may remain pending source verification.
        assertTrue(ArtCreditsData.sourcesToVerify.isEmpty())
    }
}
