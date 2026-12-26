package com.prathyasha.prayer.data

enum class AppLanguage(val code: String, val label: String) {
    ML("ml", "മലയാളം"),
    EN("en", "English");

    fun toggle(): AppLanguage = if (this == ML) EN else ML
}

enum class ThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark");

    companion object {
        // Light is the default start mode. A stored legacy "system"
        // preference (option removed 2026-12-26) migrates to LIGHT;
        // an explicit stored DARK choice is respected.
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

data class LocalizedText(
    val ml: String,
    val en: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ML -> ml
        AppLanguage.EN -> en
    }
}

enum class PrayerCategory(val title: LocalizedText) {
    ESSENTIAL(LocalizedText("അടിസ്ഥാന പ്രാർത്ഥനകൾ", "Essential")),
    DAILY(LocalizedText("ദിവസപ്രാർത്ഥനകൾ", "Daily")),
    MARIAN(LocalizedText("മരിയൻ", "Marian")),
    NOVENAS(LocalizedText("നൊവേനകൾ", "Novenas")),
    DEVOTIONS(LocalizedText("ഭക്തികൃത്യങ്ങൾ", "Devotions")),
    INTENTIONS(LocalizedText("പ്രത്യേക നിയോഗങ്ങൾ", "Life Intentions")),
    HEALING(LocalizedText("സൗഖ്യവും ആശ്വാസവും", "Healing")),
    HAPPY_DEATH(LocalizedText("മരിച്ചവർക്കും നല്ല മരണത്തിനും", "For the Dead & Happy Death")),
    SAINTS(LocalizedText("വിശുദ്ധരും മാലാഖമാരും", "Saints & Angels"))
}

enum class LiturgicalRite(
    val key: String,
    val title: LocalizedText,
    val subtitle: LocalizedText
) {
    SYRO_MALABAR(
        key = "syro_malabar",
        title = LocalizedText("സീറോ മലബാർ", "Syro-Malabar Rite"),
        subtitle = LocalizedText("Syro-Malabar Rite", "East Syriac Kerala Tradition")
    ),
    LATIN(
        key = "latin",
        title = LocalizedText("ലത്തീൻ", "Latin Rite"),
        subtitle = LocalizedText("Latin Rite", "Roman Catholic Tradition")
    );

    companion object {
        fun fromKey(key: String?): LiturgicalRite =
            entries.firstOrNull { it.key == key } ?: SYRO_MALABAR
    }
}

enum class ReadingType(val label: LocalizedText) {
    FIRST_READING(LocalizedText("ഒന്നാം വായന", "First Reading")),
    PSALM(LocalizedText("പ്രതിവചന സങ്കീർത്തനം", "Responsorial Psalm")),
    SECOND_READING(LocalizedText("രണ്ടാം വായന", "Second Reading")),
    GOSPEL(LocalizedText("വിശുദ്ധ സുവിശേഷം", "Holy Gospel"))
}

data class ReadingEntry(
    val type: ReadingType,
    val reference: LocalizedText,
    val summary: LocalizedText,
    val reflection: LocalizedText,
    val prayer: LocalizedText
)

data class BibleReadingDay(
    val dayOffset: Int, // 0, 1, 2 for sample entries
    val liturgicalSeason: LocalizedText,
    val readings: List<ReadingEntry>,
    val dateKey: String? = null, // ISO "YYYY-MM-DD" when tied to a real calendar date
    val isSample: Boolean = dateKey == null
)

data class PrayerNote(
    val id: String,
    val text: String,
    val createdAtMillis: Long,
    val answered: Boolean = false
)

data class Prayer(
    val id: String,
    val category: PrayerCategory,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val body: LocalizedText,
    val durationMinutes: Int = 1,
    val tags: List<String> = emptyList()
)

data class DailyVerse(
    val id: String,
    val reference: LocalizedText,
    val verse: LocalizedText,
    val reflection: LocalizedText,
    val shortPrayer: LocalizedText
)

enum class RosaryMysterySet(
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val recommendedDays: LocalizedText,
    val mysteries: List<RosaryMystery>
) {
    JOYFUL(
        title = LocalizedText("സന്തോഷത്തിന്റെ രഹസ്യങ്ങൾ", "Joyful Mysteries"),
        subtitle = LocalizedText("തിങ്കൾ, ശനി", "Monday & Saturday"),
        recommendedDays = LocalizedText("തിങ്കൾ, ശനി", "Mon & Sat"),
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = LocalizedText("മംഗളവാർത്ത", "The Annunciation"),
                reflection = LocalizedText(
                    "ദൈവത്തിന്റെ തിരുഹിതത്തിന് വിനയത്തോടെ 'ആമ്മേൻ' പറഞ്ഞ പരിശുദ്ധ മറിയത്തെ നമുക്ക് ധ്യാനിക്കാം.",
                    "Let us meditate on Mary's humble 'Yes' to the Archangel Gabriel's message."
                ),
                fruit = LocalizedText("ഫലം: വിനയം", "Fruit: Humility")
            ),
            RosaryMystery(
                number = 2,
                title = LocalizedText("സന്ദർശനം", "The Visitation"),
                reflection = LocalizedText(
                    "ഏലിശബത്തിനെ സന്ദർശിച്ച് സഹായവും സന്തോഷവും പകർന്ന മറിയത്തിന്റെ സ്നേഹം നമുക്ക് അനുകരിക്കാം.",
                    "Mary hastens to serve Elizabeth, bringing the joy of Christ to her home."
                ),
                fruit = LocalizedText("ഫലം: പരസ്നേഹം", "Fruit: Love of Neighbor")
            ),
            RosaryMystery(
                number = 3,
                title = LocalizedText("തിരുജനനം", "The Nativity"),
                reflection = LocalizedText(
                    "ബെത്ലഹേമിലെ എളിയ കാലിത്തൊഴുത്തിൽ ലോകരക്ഷകനായ ഈശോ ജനിച്ച നിമിഷത്തെ ധ്യാനിക്കാം.",
                    "The Savior of the world is born in humility in Bethlehem."
                ),
                fruit = LocalizedText("ഫലം: ദൈവത്തിലുള്ള ആശ്രയം", "Fruit: Poverty of Spirit")
            ),
            RosaryMystery(
                number = 4,
                title = LocalizedText("കാഴ്ചവയ്പ്പ്", "The Presentation"),
                reflection = LocalizedText(
                    "ഉണ്ണീശോയെ ദേവാലയത്തിൽ ദൈവത്തിന് സമർപ്പിച്ച മറിയത്തെയും യൗസേപ്പിതാവിനെയും ധ്യാനിക്കാം.",
                    "Mary and Joseph offer the Child Jesus in the temple in obedience to the law."
                ),
                fruit = LocalizedText("ഫലം: അനുസരണവും വിശുദ്ധിയും", "Fruit: Obedience & Purity")
            ),
            RosaryMystery(
                number = 5,
                title = LocalizedText("ദേവാലയത്തിൽ കണ്ടെത്തൽ", "Finding Jesus in the Temple"),
                reflection = LocalizedText(
                    "മൂന്നു ദിവസങ്ങൾക്ക് ശേഷം പിതാവിന്റെ ഭവനത്തിൽ ഈശോയെ കണ്ടെത്തിയ ആനന്ദത്തെ ധ്യാനിക്കാം.",
                    "After three days of sorrowful searching, Mary and Joseph find Jesus in the Temple."
                ),
                fruit = LocalizedText("ഫലം: ഈശോയോടുള്ള ഭക്തി", "Fruit: Joy in Finding Jesus")
            )
        )
    ),
    SORROWFUL(
        title = LocalizedText("ദുഃഖത്തിന്റെ രഹസ്യങ്ങൾ", "Sorrowful Mysteries"),
        subtitle = LocalizedText("ചൊവ്വ, വെള്ളി", "Tuesday & Friday"),
        recommendedDays = LocalizedText("ചൊവ്വ, വെള്ളി", "Tue & Fri"),
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = LocalizedText("ഗദ്സെമെനിയിലെ പ്രാർത്ഥന", "The Agony in the Garden"),
                reflection = LocalizedText(
                    "വേദനയിലും 'എന്റെ ഇഷ്ടമല്ല, നിന്റെ ഇഷ്ടം' എന്ന് പ്രാർത്ഥിച്ച ഈശോയെ നമുക്ക് ധ്യാനിക്കാം.",
                    "In deep anguish, Jesus prays: 'Not my will, but yours be done.'"
                ),
                fruit = LocalizedText("ഫലം: അനുതാപം", "Fruit: Sorrow for Sin")
            ),
            RosaryMystery(
                number = 2,
                title = LocalizedText("ചമ്മട്ടിയടി", "The Scourging at the Pillar"),
                reflection = LocalizedText(
                    "നമ്മുടെ പാപങ്ങൾക്ക് പരിഹാരമായി കഠിനമായ ചമ്മട്ടിയടി സഹിച്ച കർത്താവിനെ ധ്യാനിക്കാം.",
                    "Jesus endures cruel scourging silently out of love for humanity."
                ),
                fruit = LocalizedText("ഫലം: ആത്മനിയന്ത്രണം", "Fruit: Purity & Self-control")
            ),
            RosaryMystery(
                number = 3,
                title = LocalizedText("മുൾക്കിരീടധാരണം", "The Crowning with Thorns"),
                reflection = LocalizedText(
                    "പരിഹാസവും മുൾക്കിരീടവും ക്ഷമയോടെ സഹിച്ച നിത്യരാജാവായ ഈശോയെ നമുക്ക് ധ്യാനിക്കാം.",
                    "The King of Kings accepts humiliation and a crown of thorns with meekness."
                ),
                fruit = LocalizedText("ഫലം: ധൈര്യവും ക്ഷമയും", "Fruit: Moral Courage")
            ),
            RosaryMystery(
                number = 4,
                title = LocalizedText("കുരിശുവഹനം", "The Carrying of the Cross"),
                reflection = LocalizedText(
                    "കാൽവരിയിലേക്കുള്ള വഴിയിൽ നമുക്കായി കുരിശ് വഹിച്ച കർത്താവിനെ അനുഗമിക്കാം.",
                    "Jesus carries the heavy cross up Calvary to save us all."
                ),
                fruit = LocalizedText("ഫലം: ക്ഷമ", "Fruit: Patience")
            ),
            RosaryMystery(
                number = 5,
                title = LocalizedText("കുരിശുമരണം", "The Crucifixion"),
                reflection = LocalizedText(
                    "കുരിശിൽ നിന്ന് നമ്മെ ക്ഷമിക്കുകയും തന്റെ അമ്മയെ നമുക്ക് നൽകുകയും ചെയ്ത ഈശോയെ ധ്യാനിക്കാം.",
                    "Jesus pours out His life on the Cross, forgiving His persecutors and giving us His Mother."
                ),
                fruit = LocalizedText("ഫലം: ക്ഷമയും സ്ഥിരതയും", "Fruit: Perseverance & Forgiveness")
            )
        )
    ),
    GLORIOUS(
        title = LocalizedText("മഹത്വത്തിന്റെ രഹസ്യങ്ങൾ", "Glorious Mysteries"),
        subtitle = LocalizedText("ബുധൻ, ഞായർ", "Wednesday & Sunday"),
        recommendedDays = LocalizedText("ബുധൻ, ഞായർ", "Wed & Sun"),
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = LocalizedText("ഉത്ഥാനം", "The Resurrection"),
                reflection = LocalizedText(
                    "മരണത്തെ ജയിച്ച് പ്രത്യാശയുടെ പ്രഭാതമായി ഉത്ഥാനം ചെയ്ത ഈശോയെ നമുക്ക് ധ്യാനിക്കാം.",
                    "Jesus rises gloriously from the dead, bringing hope and new life to all."
                ),
                fruit = LocalizedText("ഫലം: ദൃഢവിശ്വാസം", "Fruit: Faith")
            ),
            RosaryMystery(
                number = 2,
                title = LocalizedText("സ്വർഗ്ഗാരോഹണം", "The Ascension"),
                reflection = LocalizedText(
                    "സ്വർഗ്ഗത്തിലേക്ക് ആരോഹണം ചെയ്ത കർത്താവ് നമുക്കായി സ്ഥലം ഒരുക്കുന്നുവെന്ന് വിശ്വസിക്കാം.",
                    "Christ ascends to the Father, promising to be with us always."
                ),
                fruit = LocalizedText("ഫലം: പ്രത്യാശ", "Fruit: Christian Hope")
            ),
            RosaryMystery(
                number = 3,
                title = LocalizedText("പരിശുദ്ധാത്മാവിന്റെ ആഗമനം", "Descent of the Holy Spirit"),
                reflection = LocalizedText(
                    "സഭയെ നയിക്കുന്ന പരിശുദ്ധാത്മാവിനെ ശ്ലീഹന്മാരുടെ മേൽ അയച്ച കർത്താവിനെ സ്തുതിക്കാം.",
                    "The Holy Spirit fills the Apostles and Mary with courage, wisdom, and love."
                ),
                fruit = LocalizedText("ഫലം: ദൈവസ്നേഹം", "Fruit: Love of God")
            ),
            RosaryMystery(
                number = 4,
                title = LocalizedText("മറിയത്തിന്റെ സ്വർഗ്ഗാരോപണം", "The Assumption"),
                reflection = LocalizedText(
                    "പരിശുദ്ധ മറിയത്തെ ആത്മാവോടും ശരീരത്തോടും കൂടി സ്വർഗ്ഗത്തിലേക്ക് എടുത്ത മഹത്വത്തെ ധ്യാനിക്കാം.",
                    "Mary is taken body and soul into the glory of heaven."
                ),
                fruit = LocalizedText("ഫലം: നല്ല മരണത്തിനുള്ള കൃപ", "Fruit: Grace of a Happy Death")
            ),
            RosaryMystery(
                number = 5,
                title = LocalizedText("സ്വർഗ്ഗീയ രാജ്ഞിപ്പട്ടം", "The Coronation of Mary"),
                reflection = LocalizedText(
                    "സ്വർഗ്ഗത്തിന്റെയും ഭൂമിയുടെയും രാജ്ഞിയായി കിരീടം ചൂടിയ അമ്മയുടെ മധ്യസ്ഥത തേടാം.",
                    "Mary is crowned Queen of Heaven and Earth, our loving intercessor."
                ),
                fruit = LocalizedText("ഫലം: മരിയഭക്തി", "Fruit: Trust in Mary's Intercession")
            )
        )
    ),
    LUMINOUS(
        title = LocalizedText("പ്രകാശത്തിന്റെ രഹസ്യങ്ങൾ", "Luminous Mysteries"),
        subtitle = LocalizedText("വ്യാഴം", "Thursday"),
        recommendedDays = LocalizedText("വ്യാഴം", "Thursday"),
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = LocalizedText("ജോർദ്ദാനിലെ ജ്ഞാനസ്നാനം", "Baptism in the Jordan"),
                reflection = LocalizedText(
                    "'ഇവൻ എന്റെ പ്രിയപുത്രൻ' എന്ന് പിതാവ് സാക്ഷ്യം വഹിച്ച ഈശോയുടെ ജ്ഞാനസ്നാനം ധ്യാനിക്കാം.",
                    "The Father declares Jesus His beloved Son as the Spirit descends."
                ),
                fruit = LocalizedText("ഫലം: ആത്മീയ ഉണർവ്", "Fruit: Openness to the Holy Spirit")
            ),
            RosaryMystery(
                number = 2,
                title = LocalizedText("കാനായിലെ കല്യാണം", "Wedding at Cana"),
                reflection = LocalizedText(
                    "'അവൻ നിങ്ങളോട് പറയുന്നത് ചെയ്യുക' എന്ന മറിയത്തിന്റെ വാക്കുകൾ ഹൃദയത്തിൽ സ്വീകരിക്കാം.",
                    "Jesus performs His first miracle at Mary's intercession."
                ),
                fruit = LocalizedText("ഫലം: ദൈവത്തിലുള്ള വിശ്വാസം", "Fruit: To Jesus through Mary")
            ),
            RosaryMystery(
                number = 3,
                title = LocalizedText("ദൈവരാജ്യ പ്രഘോഷണം", "Proclamation of the Kingdom"),
                reflection = LocalizedText(
                    "മനസാന്തരത്തിനും കരുണയ്ക്കുമായി നമ്മെ വിളിക്കുന്ന ഈശോയുടെ സുവിശേഷം ധ്യാനിക്കാം.",
                    "Jesus proclaims the Kingdom of God and calls every heart to conversion."
                ),
                fruit = LocalizedText("ഫലം: മനസാന്തരം", "Fruit: Repentance & Trust")
            ),
            RosaryMystery(
                number = 4,
                title = LocalizedText("രൂപാന്തരീകരണം", "The Transfiguration"),
                reflection = LocalizedText(
                    "താബോർ മലയിൽ തന്റെ ദൈവിക മഹത്വം വെളിപ്പെടുത്തിയ ഈശോയെ നമുക്ക് ധ്യാനിക്കാം.",
                    "Jesus reveals His radiant glory on Mount Tabor to strengthen the disciples."
                ),
                fruit = LocalizedText("ഫലം: വിശുദ്ധിയോടുള്ള ആഗ്രഹം", "Fruit: Desire for Holiness")
            ),
            RosaryMystery(
                number = 5,
                title = LocalizedText("വിശുദ്ധ കുർബാനയുടെ സ്ഥാപനം", "Institution of the Eucharist"),
                reflection = LocalizedText(
                    "അന്ത്യഅത്താഴത്തിൽ നമ്മോടൊത്ത് എന്നും വസിക്കാൻ വിശുദ്ധ കുർബാന നൽകിയ കർത്താവിനെ ആരാധിക്കാം.",
                    "At the Last Supper, Jesus gives us His Body and Blood as the Bread of Life."
                ),
                fruit = LocalizedText("ഫലം: കുർബാനഭക്തി", "Fruit: Adoration")
            )
        )
    )
}

data class RosaryMystery(
    val number: Int,
    val title: LocalizedText,
    val reflection: LocalizedText,
    val fruit: LocalizedText
)

data class ReminderSlot(
    val id: Int,
    val title: LocalizedText,
    val message: LocalizedText,
    val defaultHour: Int,
    val defaultMinute: Int,
    val defaultEnabled: Boolean
)
