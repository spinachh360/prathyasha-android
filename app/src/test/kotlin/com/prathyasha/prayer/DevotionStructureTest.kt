package com.prathyasha.prayer

import com.prathyasha.prayer.data.DevotionKind
import com.prathyasha.prayer.data.DevotionRegistry
import com.prathyasha.prayer.data.LifeNeeds
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.PrayerSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DevotionStructureTest {

    @Test
    fun allRegisteredDevotionIdsExistInPrathyashaContent() {
        val knownIds = PrathyashaContent.prayers.map { it.id }.toSet()
        for (devotion in DevotionRegistry.devotions) {
            assertTrue(
                "DevotionRegistry references unknown prayerId: ${devotion.prayerId}",
                devotion.prayerId in knownIds
            )
            assertTrue(
                "Devotion ${devotion.prayerId} must have at least 1 available unit",
                devotion.availableUnits >= 1
            )
            assertTrue(
                "Devotion ${devotion.prayerId} parishFormUnits must be >= availableUnits",
                devotion.parishFormUnits >= devotion.availableUnits
            )
        }
    }

    @Test
    fun allLifeNeedPrayerIdsExistInPrathyashaContent() {
        val knownIds = PrathyashaContent.prayers.map { it.id }.toSet()
        for (need in LifeNeeds.all) {
            assertTrue("LifeNeed ${need.key} should not be empty", need.prayerIds.isNotEmpty())
            for (prayerId in need.prayerIds) {
                assertTrue(
                    "LifeNeed '${need.key}' references unknown prayerId: $prayerId",
                    prayerId in knownIds
                )
            }
        }
    }

    @Test
    fun devotionRegistryLookupReturnsExpectedDevotionOrNull() {
        val novena = DevotionRegistry.forPrayer("novena_st_jude")
        assertNotNull(novena)
        assertEquals(DevotionKind.NOVENA, novena!!.kind)
        assertEquals(9, novena.availableUnits)

        val chaplet = DevotionRegistry.forPrayer("divine_mercy_short")
        assertNotNull(chaplet)
        assertEquals(DevotionKind.CHAPLET, chaplet!!.kind)
        assertEquals(5, chaplet.availableUnits)

        assertNull(DevotionRegistry.forPrayer("morning_prayer"))
        assertNull(DevotionRegistry.forPrayer("non_existent_id"))
    }

    @Test
    fun singleLetterQueryDoesNotTriggerSynonymExpansion() {
        val prayer = PrathyashaContent.getPrayerById("departed_souls")!!
        // "x" is not in departed_souls text or tags and shouldn't match via synonym expansion.
        assertFalse(PrayerSearch.matches(prayer, "x"))

        // "z" is absent from gulf_expats_prayer; synonym "gulf"/"pravasi" should not expand on "p" alone.
        val gulfPrayer = PrathyashaContent.getPrayerById("gulf_expats_prayer")!!
        assertFalse(PrayerSearch.matches(gulfPrayer, "z"))

        // Full synonym query must still match.
        assertTrue(PrayerSearch.matches(prayer, "funeral"))
        assertTrue(PrayerSearch.matches(prayer, "dead"))
        assertTrue(PrayerSearch.matches(gulfPrayer, "pravasi"))
    }

    @Test
    fun emptyQueryMatchesAllPrayers() {
        val sample = PrathyashaContent.prayers.first()
        assertTrue(PrayerSearch.matches(sample, ""))
        assertTrue(PrayerSearch.matches(sample, "   "))
    }
}
