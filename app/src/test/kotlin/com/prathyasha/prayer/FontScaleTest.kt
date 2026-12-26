package com.prathyasha.prayer

import com.prathyasha.prayer.data.AppPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FontScaleTest {

    @Test
    fun normalSystemFontPreservesUserScale() {
        assertEquals(1.0f, AppPreferences.effectiveTextScale(1.0f, 1.0f), 0.001f)
        assertEquals(1.45f, AppPreferences.effectiveTextScale(1.45f, 1.0f), 0.001f)
        assertEquals(0.9f, AppPreferences.effectiveTextScale(0.9f, 1.0f), 0.001f)
    }

    @Test
    fun largeSystemFontCapsCombinedScale() {
        val system = 1.5f
        val user = 1.45f
        val effective = AppPreferences.effectiveTextScale(user, system)
        assertEquals(AppPreferences.MAX_COMBINED_FONT_SCALE, effective * system, 0.01f)
        assertTrue(effective < user)
    }

    @Test
    fun extremeSystemFontDoesNotShrinkBelowOneWhenUserWantsLarger() {
        val effective = AppPreferences.effectiveTextScale(1.45f, 2.0f)
        assertEquals(1.0f, effective, 0.001f)
    }

    @Test
    fun userCanStillReduceSlightlyOnLargeSystemFont() {
        val effective = AppPreferences.effectiveTextScale(0.9f, 1.5f)
        assertEquals(0.9f, effective, 0.001f)
    }
}
