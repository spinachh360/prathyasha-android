package com.prathyasha.prayer

import com.prathyasha.prayer.data.LectionaryEmptyAction
import com.prathyasha.prayer.data.NotificationEnableAction
import com.prathyasha.prayer.data.PrayersEmptyReason
import com.prathyasha.prayer.data.isNotificationPermanentlyDenied
import com.prathyasha.prayer.data.lectionaryEmptyAction
import com.prathyasha.prayer.data.notificationEnableAction
import com.prathyasha.prayer.data.prayersEmptyReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EdgeStateLogicTest {

    @Test
    fun prayersEmpty_zeroBookmarksSavedOnly_isNoBookmarks() {
        assertEquals(
            PrayersEmptyReason.NO_BOOKMARKS,
            prayersEmptyReason(onlySaved = true, bookmarkCount = 0, searchQuery = "")
        )
    }

    @Test
    fun prayersEmpty_searchWithNoBookmarks_isSearchReason() {
        assertEquals(
            PrayersEmptyReason.NO_SEARCH_RESULTS,
            prayersEmptyReason(onlySaved = true, bookmarkCount = 0, searchQuery = "xyz")
        )
        assertEquals(
            PrayersEmptyReason.NO_SEARCH_RESULTS,
            prayersEmptyReason(onlySaved = false, bookmarkCount = 3, searchQuery = "xyz")
        )
    }

    @Test
    fun prayersEmpty_filterOnly_isFilterReason() {
        assertEquals(
            PrayersEmptyReason.NO_FILTER_RESULTS,
            prayersEmptyReason(onlySaved = true, bookmarkCount = 2, searchQuery = "")
        )
        assertEquals(
            PrayersEmptyReason.NO_FILTER_RESULTS,
            prayersEmptyReason(onlySaved = false, bookmarkCount = 0, searchQuery = "  ")
        )
    }

    @Test
    fun notification_grantedOrNotRequired_enables() {
        assertEquals(
            NotificationEnableAction.ENABLE,
            notificationEnableAction(true, true, hasRequestedBefore = true, shouldShowRationale = false)
        )
        assertEquals(
            NotificationEnableAction.ENABLE,
            notificationEnableAction(false, false, hasRequestedBefore = false, shouldShowRationale = false)
        )
    }

    @Test
    fun notification_firstAsk_requestsPermission() {
        assertEquals(
            NotificationEnableAction.REQUEST_PERMISSION,
            notificationEnableAction(false, true, hasRequestedBefore = false, shouldShowRationale = false)
        )
    }

    @Test
    fun notification_deniedOnceWithRationale_requestsAgain() {
        assertEquals(
            NotificationEnableAction.REQUEST_PERMISSION,
            notificationEnableAction(false, true, hasRequestedBefore = true, shouldShowRationale = true)
        )
        assertFalse(isNotificationPermanentlyDenied(false, true, true, true))
    }

    @Test
    fun notification_permanentlyDenied_opensSettingsNeverReasks() {
        assertEquals(
            NotificationEnableAction.OPEN_APP_SETTINGS,
            notificationEnableAction(false, true, hasRequestedBefore = true, shouldShowRationale = false)
        )
        assertTrue(isNotificationPermanentlyDenied(false, true, true, false))
    }

    @Test
    fun lectionaryEmpty_todayOpensBible_otherDayBackToToday() {
        assertEquals(LectionaryEmptyAction.OPEN_BIBLE, lectionaryEmptyAction(0))
        assertEquals(LectionaryEmptyAction.BACK_TO_TODAY, lectionaryEmptyAction(1))
        assertEquals(LectionaryEmptyAction.BACK_TO_TODAY, lectionaryEmptyAction(-30))
    }
}
