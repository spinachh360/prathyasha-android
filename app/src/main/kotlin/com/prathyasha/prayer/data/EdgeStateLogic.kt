package com.prathyasha.prayer.data

/**
 * Pure edge-state decisions, kept Android-free so unit tests can pin the
 * "explain why + one clear action, never nag" rules.
 */

/** Why the Prayers list is empty; each reason gets its own message/action. */
enum class PrayersEmptyReason {
    /** Saved-only filter on, but nothing bookmarked yet. */
    NO_BOOKMARKS,

    /** Search text matched nothing. */
    NO_SEARCH_RESULTS,

    /** Category / life-need filter matched nothing. */
    NO_FILTER_RESULTS
}

fun prayersEmptyReason(
    onlySaved: Boolean,
    bookmarkCount: Int,
    searchQuery: String
): PrayersEmptyReason = when {
    onlySaved && bookmarkCount == 0 && searchQuery.isBlank() ->
        PrayersEmptyReason.NO_BOOKMARKS
    searchQuery.isNotBlank() -> PrayersEmptyReason.NO_SEARCH_RESULTS
    else -> PrayersEmptyReason.NO_FILTER_RESULTS
}

/** What the reminders toggle should do when switched on. */
enum class NotificationEnableAction {
    /** Permission already granted (or not required): enable reminders. */
    ENABLE,

    /** Ask the system once via the permission dialog. */
    REQUEST_PERMISSION,

    /**
     * Permanently denied ("don't ask again"): the system dialog would be
     * silently auto-denied, so never re-launch it — explain and offer
     * the app-settings route instead.
     */
    OPEN_APP_SETTINGS
}

fun notificationEnableAction(
    permissionGranted: Boolean,
    permissionRequired: Boolean,
    hasRequestedBefore: Boolean,
    shouldShowRationale: Boolean
): NotificationEnableAction = when {
    !permissionRequired || permissionGranted -> NotificationEnableAction.ENABLE
    hasRequestedBefore && !shouldShowRationale ->
        NotificationEnableAction.OPEN_APP_SETTINGS
    else -> NotificationEnableAction.REQUEST_PERMISSION
}

/** True when notifications are permanently denied and settings is the only route. */
fun isNotificationPermanentlyDenied(
    permissionGranted: Boolean,
    permissionRequired: Boolean,
    hasRequestedBefore: Boolean,
    shouldShowRationale: Boolean
): Boolean =
    notificationEnableAction(
        permissionGranted, permissionRequired, hasRequestedBefore, shouldShowRationale
    ) == NotificationEnableAction.OPEN_APP_SETTINGS

/** The one clear action offered when a lectionary date has no entry. */
enum class LectionaryEmptyAction {
    /** User browsed away from today: offer the way back. */
    BACK_TO_TODAY,

    /** Today itself has no entry: offer the full offline Bible. */
    OPEN_BIBLE
}

fun lectionaryEmptyAction(dayOffset: Int): LectionaryEmptyAction =
    if (dayOffset != 0) LectionaryEmptyAction.BACK_TO_TODAY
    else LectionaryEmptyAction.OPEN_BIBLE
