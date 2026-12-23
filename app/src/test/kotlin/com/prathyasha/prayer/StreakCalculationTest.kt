package com.prathyasha.prayer

import com.prathyasha.prayer.data.AppPreferences
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class StreakCalculationTest {

    private fun millisFor(year: Int, monthOneBased: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            clear()
            set(year, monthOneBased - 1, day, 12, 0, 0)
        }.timeInMillis
    }

    @Test
    fun streak_isZeroWhenNoDatesCompleted() {
        val ref = millisFor(2026, 12, 23) // Wednesday
        assertEquals(0, AppPreferences.computeStreakDays(emptySet(), ref))
    }

    @Test
    fun streak_countsConsecutiveDaysEndingToday() {
        val ref = millisFor(2026, 12, 23)
        val dates = setOf("2026-12-21", "2026-12-22", "2026-12-23")
        assertEquals(3, AppPreferences.computeStreakDays(dates, ref))
    }

    @Test
    fun streak_countsConsecutiveDaysEndingYesterdayWhenTodayIncomplete() {
        val ref = millisFor(2026, 12, 23)
        val dates = setOf("2026-12-20", "2026-12-21", "2026-12-22")
        assertEquals(3, AppPreferences.computeStreakDays(dates, ref))
    }

    @Test
    fun streak_stopsAtGap() {
        val ref = millisFor(2026, 12, 23)
        val dates = setOf("2026-12-19", "2026-12-20", "2026-12-22", "2026-12-23")
        assertEquals(2, AppPreferences.computeStreakDays(dates, ref))
    }

    @Test
    fun streak_isZeroWhenLastCompletionWasTwoDaysAgo() {
        val ref = millisFor(2026, 12, 23)
        val dates = setOf("2026-12-21")
        assertEquals(0, AppPreferences.computeStreakDays(dates, ref))
    }

    @Test
    fun weekCompletion_mapsSundayThroughSaturdayCorrectly() {
        // 2026-12-23 is a Wednesday; week is Sun Dec 20 .. Sat Dec 26
        val ref = millisFor(2026, 12, 23)
        val dates = setOf("2026-12-20", "2026-12-22", "2026-12-23", "2026-12-26")
        val week = AppPreferences.computeWeekCompletion(dates, ref)
        assertEquals(
            listOf(true, false, true, true, false, false, true),
            week
        )
    }
}
