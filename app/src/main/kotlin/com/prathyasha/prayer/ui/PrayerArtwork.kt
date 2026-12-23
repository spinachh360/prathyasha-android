package com.prathyasha.prayer.ui

import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.PrayerCategory

/**
 * Every single prayer ID maps 1-to-1 to its own UNIQUE artwork drawable —
 * combining bespoke AI oil paintings for flagship portraits/saints with
 * refined 3x supersampled sanctuary emblems for thematic prayers.
 */
object PrayerArtwork {
    fun drawableFor(prayerId: String, category: PrayerCategory): Int = when (prayerId) {
        // 13 Bespoke AI oil paintings (unique 1-to-1 mappings)
        "sacred_heart_consecration" -> R.drawable.thumb_sacred_heart
        "hail_mary" -> R.drawable.thumb_marian
        "sign_of_cross" -> R.drawable.thumb_cross_light
        "st_joseph" -> R.drawable.thumb_saint_joseph
        "family_prayer" -> R.drawable.thumb_holy_family
        "souls_purgatory" -> R.drawable.thumb_saints_candle
        "morning_offering" -> R.drawable.thumb_bible_light
        "st_sebastian" -> R.drawable.art_st_sebastian
        "st_george" -> R.drawable.art_st_george
        "st_benedict" -> R.drawable.art_st_benedict
        "st_martin_de_porres" -> R.drawable.art_st_martin
        "st_alphonsa" -> R.drawable.art_st_alphonsa
        "st_euphrasia" -> R.drawable.art_st_euphrasia

        // Essential & Daily
        "our_father" -> R.drawable.art_our_father
        "glory_be" -> R.drawable.art_glory_be
        "fatima_prayer" -> R.drawable.art_fatima_prayer
        "creed" -> R.drawable.art_creed
        "angelus" -> R.drawable.art_angelus
        "meal_prayer" -> R.drawable.art_meal_prayer
        "night_prayer" -> R.drawable.art_night_prayer
        "guardian_angel" -> R.drawable.art_guardian_angel
        "come_holy_spirit" -> R.drawable.art_come_holy_spirit
        "student_prayer" -> R.drawable.art_student_prayer
        "travel_prayer" -> R.drawable.art_travel_prayer
        "work_prayer" -> R.drawable.art_work_prayer

        // Marian & Devotions
        "hail_holy_queen" -> R.drawable.art_hail_holy_queen
        "memorare" -> R.drawable.art_memorare
        "sub_tuum" -> R.drawable.art_sub_tuum
        "marian_litany" -> R.drawable.art_marian_litany
        "way_of_the_cross" -> R.drawable.art_way_of_the_cross
        "undoer_of_knots" -> R.drawable.art_undoer_of_knots
        "immaculate_conception" -> R.drawable.art_immaculate_conception
        "seven_sorrows" -> R.drawable.art_seven_sorrows
        "our_lady_of_tears" -> R.drawable.art_our_lady_of_tears

        // Novenas
        "novena_perpetual_help" -> R.drawable.art_perpetual_help
        "novena_st_jude" -> R.drawable.art_st_jude
        "novena_st_anthony" -> R.drawable.art_st_anthony
        "lourdes_novena" -> R.drawable.art_lourdes_novena
        "infant_jesus_novena" -> R.drawable.art_infant_jesus_novena
        "divine_mercy_novena" -> R.drawable.art_divine_mercy_novena
        "sacred_heart_novena" -> R.drawable.art_sacred_heart_novena

        // Healing, Saints & Mercy
        "healing_prayer" -> R.drawable.art_healing_prayer
        "prayer_of_hope" -> R.drawable.art_prayer_of_hope
        "act_of_contrition" -> R.drawable.art_act_of_contrition
        "divine_mercy_short" -> R.drawable.art_divine_mercy_short
        "anima_christi" -> R.drawable.art_anima_christi
        "st_michael" -> R.drawable.art_st_michael
        "st_chavara" -> R.drawable.art_st_chavara
        "married_couples_prayer" -> R.drawable.art_married_couples
        "departed_souls" -> R.drawable.art_departed_souls

        // Life & Special Intentions
        "overcoming_hardships" -> R.drawable.art_overcoming_hardships
        "debt_relief" -> R.drawable.art_debt_relief
        "financial_security" -> R.drawable.art_financial_security
        "natural_disasters" -> R.drawable.art_natural_disasters
        "peace_prayer" -> R.drawable.art_peace_prayer
        "reparation_prayer" -> R.drawable.art_reparation_prayer
        "vocation_prayer" -> R.drawable.art_vocation_prayer
        "childless_couples" -> R.drawable.art_childless_couples
        "unborn_children" -> R.drawable.art_unborn_children
        "parents_for_children" -> R.drawable.art_parents_for_children
        "elderly_prayer" -> R.drawable.art_elderly_prayer
        "marriage_spouse" -> R.drawable.art_marriage_spouse
        "chastity_prayer" -> R.drawable.art_chastity_prayer
        "generational_healing" -> R.drawable.art_generational_healing
        "overcoming_hopelessness" -> R.drawable.art_overcoming_hopelessness
        "gulf_expats_prayer" -> R.drawable.art_gulf_expats

        // Happy Death & Departed
        "dying_today" -> R.drawable.art_dying_today
        "happy_death" -> R.drawable.art_happy_death
        "last_sacraments" -> R.drawable.art_last_sacraments
        "tomb_prayer" -> R.drawable.art_tomb_prayer

        else -> when (category) {
            PrayerCategory.MARIAN -> R.drawable.thumb_marian
            PrayerCategory.NOVENAS -> R.drawable.art_lourdes_novena
            PrayerCategory.DEVOTIONS -> R.drawable.art_marian_litany
            PrayerCategory.INTENTIONS -> R.drawable.art_prayer_of_hope
            PrayerCategory.HEALING -> R.drawable.art_healing_prayer
            PrayerCategory.HAPPY_DEATH -> R.drawable.art_happy_death
            PrayerCategory.SAINTS -> R.drawable.art_st_sebastian
            PrayerCategory.DAILY -> R.drawable.art_morning_offering
            PrayerCategory.ESSENTIAL -> R.drawable.thumb_sacred_heart
        }
    }
}
