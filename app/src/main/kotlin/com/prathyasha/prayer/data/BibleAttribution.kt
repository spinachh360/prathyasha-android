package com.prathyasha.prayer.data

/**
 * Attribution and licence metadata for the bundled offline Malayalam Bible text.
 * A later credits screen can display these fields directly.
 */
data class BibleAttribution(
    val translationNameEn: String,
    val translationNameMl: String,
    val copyrightHolder: String,
    val contributor: String,
    val licenceName: String,
    val licenceUrl: String,
    val sourceUrl: String,
    val sourceArchiveUrl: String,
    val attributionNote: String
)

object BibleAttributions {
    val MALAYALAM_IRV = BibleAttribution(
        translationNameEn = "Indian Revised Version (IRV) - Malayalam",
        translationNameMl = "ഇന്ത്യൻ റിവൈസ്ഡ് വേർഷൻ (IRV) - മലയാളം",
        copyrightHolder = "© 2017, 2019 Bridge Connectivity Solutions Pvt. Ltd.",
        contributor = "Bridge Connectivity Solutions Pvt. Ltd.",
        licenceName = "Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)",
        licenceUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
        sourceUrl = "https://ebible.org/mal/",
        sourceArchiveUrl = "https://ebible.org/Scriptures/mal_usfm.zip",
        attributionNote = "Malayalam IRV Bible text converted from USFM without modifying scripture wording; " +
            "footnotes and formatting markers were removed for offline reading."
    )
}
