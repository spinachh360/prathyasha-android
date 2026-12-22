package com.prathyasha.prayer.data

import com.prathyasha.prayer.R

/**
 * Maps every prayer ID to its matching cohesive sacred artwork thumbnail so users can
 * visually recognize each prayer at a glance across lists and grids.
 */
object PrayerArtwork {
    fun drawableFor(prayerId: String, category: PrayerCategory): Int = when (prayerId) {
        // Jesus / Sacred Heart / Eucharistic / Basic Christ prayers
        "sign_of_cross",
        "our_father",
        "glory_be",
        "creed",
        "divine_mercy_short",
        "anima_christi",
        "sacred_heart_consecration" -> R.drawable.thumb_sacred_heart

        // Blessed Mother Mary / Marian prayers & Novenas
        "hail_mary",
        "fatima_prayer",
        "angelus",
        "hail_holy_queen",
        "memorare",
        "marian_litany",
        "novena_perpetual_help",
        "sub_tuum" -> R.drawable.thumb_marian

        // Holy Family & Home prayers
        "family_prayer",
        "married_couples_prayer" -> R.drawable.thumb_holy_family

        // Cross, Healing, Hope, Contrition & Remembrance
        "way_of_the_cross",
        "healing_prayer",
        "prayer_of_hope",
        "act_of_contrition",
        "departed_souls" -> R.drawable.thumb_cross_light

        // St. Joseph, St. Chavara & Work/Fathers
        "st_joseph",
        "st_chavara",
        "work_prayer" -> R.drawable.thumb_saint_joseph

        // Kerala & Beloved Saints / Novenas / Angels
        "st_alphonsa",
        "st_euphrasia",
        "novena_st_jude",
        "novena_st_anthony",
        "guardian_angel",
        "st_michael" -> R.drawable.thumb_saints_candle

        // Bible, Daily Offering, Students, Travel, Meals, Holy Spirit
        "morning_offering",
        "meal_prayer",
        "night_prayer",
        "come_holy_spirit",
        "student_prayer",
        "travel_prayer" -> R.drawable.thumb_bible_light

        else -> when (category) {
            PrayerCategory.MARIAN -> R.drawable.thumb_marian
            PrayerCategory.HEALING -> R.drawable.thumb_cross_light
            PrayerCategory.SAINTS -> R.drawable.thumb_saints_candle
            PrayerCategory.DEVOTIONS -> R.drawable.thumb_marian
            PrayerCategory.DAILY -> R.drawable.thumb_bible_light
            PrayerCategory.ESSENTIAL -> R.drawable.thumb_sacred_heart
        }
    }
}
