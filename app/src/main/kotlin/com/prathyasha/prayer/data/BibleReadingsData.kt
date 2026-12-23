package com.prathyasha.prayer.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Offline Bible reading guide (Liturgy of the Word) supporting both
 * Syro-Malabar and Latin rite calendars with Malayalam & English reflections.
 *
 * Currently includes 3 clearly-labelled sample days per rite. Real calendar-date
 * lectionary entries should be added to [readingsByDate] (keyed by ISO "YYYY-MM-DD").
 * [getReadingForDate] intentionally returns null when no real reading exists for a date.
 */
object BibleReadingsData {

    /**
     * Real calendar-date keyed lectionary data: Pair(rite, "YYYY-MM-DD") -> BibleReadingDay.
     * Keep empty until verified full-year lectionary data is added.
     */
    private val readingsByDate: Map<Pair<LiturgicalRite, String>, BibleReadingDay> = emptyMap()

    /**
     * Looks up a real reading for the given [rite] and calendar date ([year], [month] 1-12, [day] 1-31).
     * Returns null when no verified reading exists for that date (never substitutes sample data).
     */
    fun getReadingForDate(rite: LiturgicalRite, year: Int, month: Int, day: Int): BibleReadingDay? {
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        return getReadingForDate(rite, dateKey)
    }

    /**
     * Looks up a real reading for the given [rite] and ISO date key ("YYYY-MM-DD").
     * Returns null when no verified reading exists for that date.
     */
    fun getReadingForDate(rite: LiturgicalRite, dateKey: String): BibleReadingDay? {
        return readingsByDate[rite to dateKey]
    }

    /** Returns today's ISO date key ("YYYY-MM-DD") using the device calendar (API 24+ safe). */
    fun todayIsoDateKey(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Returns a human-readable label for today's date (used only in the empty-state notice). */
    fun formattedTodayLabel(language: AppLanguage): String {
        val cal = Calendar.getInstance()
        val pattern = if (language == AppLanguage.ML) "d MMM yyyy, EEEE" else "EEEE, d MMMM yyyy"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(cal.time)
    }

    /**
     * Returns the 3 clearly-labelled sample reading days for [rite].
     * Indices: 0 = Monday sample, 1 = Tuesday sample, 2 = Wednesday sample.
     */
    fun getSampleReadings(rite: LiturgicalRite): List<BibleReadingDay> {
        return listOf(
            getSampleReadingDay(rite, 0),
            getSampleReadingDay(rite, 1),
            getSampleReadingDay(rite, 2)
        )
    }

    fun getSampleReadingDay(rite: LiturgicalRite, sampleIndex: Int): BibleReadingDay {
        return when (rite) {
            LiturgicalRite.SYRO_MALABAR -> when (sampleIndex) {
                0 -> BibleReadingDay(
                    dayOffset = 0,
                    liturgicalSeason = LocalizedText(
                        "മാതൃക — മംഗളവാർത്തക്കാലം (തിങ്കൾ)",
                        "Sample — Season of Annunciation (Monday)"
                    ),
                    readings = listOf(
                        ReadingEntry(
                            type = ReadingType.FIRST_READING,
                            reference = LocalizedText("ഗലാത്തിയാ 3:23-29", "Galatians 3:23-29"),
                            summary = LocalizedText(
                                "വിശ്വാസത്താൽ നാമെല്ലാം ക്രിസ്തുവിൽ ഒന്നാണ്; ദൈവത്തിന്റെ മക്കളായി വിളിക്കപ്പെട്ടവർ.",
                                "Through faith in Christ we are all united as children of God, clothed in His grace."
                            ),
                            reflection = LocalizedText(
                                "ഭേദചിന്തകൾ മാറ്റിവച്ച്, എല്ലാവരെയും ക്രിസ്തുവിന്റെ കുടുംബത്തിലെ സഹോദരങ്ങളായി കാണാം.",
                                "Today let unity, humility, and mutual respect guide how we treat every person."
                            ),
                            prayer = LocalizedText(
                                "കർത്താവേ, അവിടുത്തെ സ്നേഹത്തിൽ ഞങ്ങളെ എന്നും ഒന്നാക്കി കാത്തുകൊള്ളണമേ. ആമ്മേൻ.",
                                "Lord, keep our hearts united in Your inclusive love. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.PSALM,
                            reference = LocalizedText("സങ്കീർത്തനം 25:4-9", "Psalm 25:4-9"),
                            summary = LocalizedText(
                                "കർത്താവേ, അവിടുത്തെ വഴികൾ എനിക്ക് കാണിച്ചുതരണമേ; എളിമയുള്ളവരെ അവിടുന്ന് നയിക്കുന്നു.",
                                "Show me Your ways, O Lord; You guide the humble along paths of truth and mercy."
                            ),
                            reflection = LocalizedText(
                                "ദിവസത്തിന്റെ തീരുമാനങ്ങളിൽ നമ്മുടെ ഇഷ്ടത്തെക്കാൾ ദൈവഹിതത്തിന് മുൻഗണന നൽകാം.",
                                "Pause before big decisions and invite God's quiet wisdom into your path."
                            ),
                            prayer = LocalizedText(
                                "എന്റെ ഇടയനായ ദൈവമേ, ഇന്ന് ശരിയായ വഴിയിൽ എന്നെ നയിക്കണമേ. ആമ്മേൻ.",
                                "Lead me along Your gentle path of truth today. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.GOSPEL,
                            reference = LocalizedText("ലൂക്കാ 1:26-38", "Luke 1:26-38"),
                            summary = LocalizedText(
                                "മംഗളവാർത്ത: ദൈവത്തിന്റെ സന്ദേശത്തോട് മറിയം വിനയപൂർവ്വം 'ആമ്മേൻ' പറയുന്നു.",
                                "The Annunciation: Mary responds to God's surprising call with trusting obedience."
                            ),
                            reflection = LocalizedText(
                                "പൂർണ്ണമായി മനസ്സിലാകാത്ത സമയത്തും ദൈവത്തിൽ വിശ്വസിക്കാൻ മറിയത്തിന്റെ മാതൃക നമ്മെ ക്ഷണിക്കുന്നു.",
                                "Even when the future feels unclear, saying 'yes' to God invites peace and grace."
                            ),
                            prayer = LocalizedText(
                                "അമ്മേ മറിയമേ, ദൈവഹിതം സന്തോഷത്തോടെ സ്വീകരിക്കാൻ ഞങ്ങൾക്കായി പ്രാർത്ഥിക്കണമേ. ആമ്മേൻ.",
                                "Mother Mary, pray that we may answer God with peaceful trust. Amen."
                            )
                        )
                    )
                )
                2 -> BibleReadingDay(
                    dayOffset = 2,
                    liturgicalSeason = LocalizedText(
                        "മാതൃക — മംഗളവാർത്തക്കാലം (ബുധൻ)",
                        "Sample — Season of Annunciation (Wednesday)"
                    ),
                    readings = listOf(
                        ReadingEntry(
                            type = ReadingType.FIRST_READING,
                            reference = LocalizedText("ഏശയ്യാ 9:2-7", "Isaiah 9:2-7"),
                            summary = LocalizedText(
                                "ഇരുട്ടിൽ നടക്കുന്നവർ ഒരു വലിയ പ്രകാശം കണ്ടു; സമാധാനത്തിന്റെ രാജാവ് നമ്മുടെ ഇടയിൽ വരുന്നു.",
                                "A great light dawns upon those walking in shadow; the Prince of Peace comes to reign."
                            ),
                            reflection = LocalizedText(
                                "ഏത് ഇരുണ്ട നിമിഷത്തിനപ്പുറവും ക്രിസ്തുവിന്റെ പ്രത്യാശയുടെ പ്രകാശം ഉദിക്കുന്നുണ്ടെന്ന ഉറപ്പോടെ ജീവിക്കാം.",
                                "Hold fast to hope today—Christ brings light into every hidden corner of life."
                            ),
                            prayer = LocalizedText(
                                "നിത്യപ്രകാശമായ ഈശോയേ, എന്റെ കുടുംബത്തെ അവിടുത്തെ ശാന്തിയാൽ നിറയ്ക്കണമേ. ആമ്മേൻ.",
                                "Eternal Light Jesus, fill our home with Your abiding peace. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.PSALM,
                            reference = LocalizedText("സങ്കീർത്തനം 96:1-6", "Psalm 96:1-6"),
                            summary = LocalizedText(
                                "കർത്താവിന് പുതിയ ഒരു ഗീതം പാടുവിൻ; അവിടുത്തെ മഹത്വവും കാരുണ്യവും പ്രഘോഷിക്കുവിൻ.",
                                "Sing a fresh song of gratitude to the Lord; declare His faithfulness to all nations."
                            ),
                            reflection = LocalizedText(
                                "നന്ദിയുള്ള ഒരു ഹൃദയം നമ്മുടെ ദിനങ്ങളെ സന്തോഷത്തിന്റെ പ്രാർത്ഥനയാക്കി മാറ്റുന്നു.",
                                "Start today by naming three quiet blessings you are grateful for."
                            ),
                            prayer = LocalizedText(
                                "പിതാവായ ദൈവമേ, അവിടുത്തെ എല്ലാ അനുഗ്രഹങ്ങൾക്കും ഞാൻ നന്ദി പറയുന്നു. ആമ്മേൻ.",
                                "Father, thank You for every grace You faithfully give. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.GOSPEL,
                            reference = LocalizedText("ലൂക്കാ 1:39-45", "Luke 1:39-45"),
                            summary = LocalizedText(
                                "മറിയത്തിന്റെ സന്ദർശനം: ക്രിസ്തുവിനെ വഹിച്ചുകൊണ്ട് മറിയം ഏലിശബത്തിന്റെ ഭവനത്തിൽ സന്തോഷം പകരുന്നു.",
                                "The Visitation: Mary carries Christ to Elizabeth, filling her home with joy and blessing."
                            ),
                            reflection = LocalizedText(
                                "സേവനസന്നദ്ധമായ സ്നേഹമാണ് നമ്മുടെ വിശ്വാസത്തിന്റെ ഏറ്റവും മനോഹരമായ സാക്ഷ്യം.",
                                "Look for one small way today to bring encouragement to someone you love."
                            ),
                            prayer = LocalizedText(
                                "കർത്താവേ, മറ്റുള്ളവരുടെ സന്തോഷത്തിനായി എന്നെ ഒരു ഉപകരണമാക്കണമേ. ആമ്മേൻ.",
                                "Lord, make me a bearer of peace and encouragement today. Amen."
                            )
                        )
                    )
                )
                else -> BibleReadingDay(
                    dayOffset = 1,
                    liturgicalSeason = LocalizedText(
                        "മാതൃക — മംഗളവാർത്തക്കാലം (ചൊവ്വ)",
                        "Sample — Season of Annunciation (Tuesday)"
                    ),
                    readings = listOf(
                        ReadingEntry(
                            type = ReadingType.FIRST_READING,
                            reference = LocalizedText("ഗലാത്തിയാ 4:1-7", "Galatians 4:1-7"),
                            summary = LocalizedText(
                                "കാലത്തിന്റെ തികവിൽ ദൈവം തന്റെ പുത്രനെ അയച്ചു; നാം ഇനി ദാസന്മാരല്ല, സ്നേഹിക്കപ്പെടുന്ന ദൈവമക്കളാണ്.",
                                "In the fullness of time God sent His Son so we might live not in fear, but as beloved children."
                            ),
                            reflection = LocalizedText(
                                "ഭയം മാറ്റിവച്ച്, സ്നേഹനിധിയായ പിതാവിന്റെ മക്കളെന്ന ആത്മവിശ്വാസത്തോടെ ഇന്ന് മുന്നോട്ട് നടക്കാം.",
                                "Rest in your identity as a deeply loved child of God rather than carrying anxious striving."
                            ),
                            prayer = LocalizedText(
                                "അബ്ബാ പിതാവേ, അവിടുത്തെ സ്നേഹത്തിൽ എന്നും ആശ്രയിക്കാൻ എന്നെ പഠിപ്പിക്കണമേ. ആമ്മേൻ.",
                                "Abba, Father, teach my heart to trust completely in Your care. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.PSALM,
                            reference = LocalizedText("സങ്കീർത്തനം 85:9-13", "Psalm 85:9-13"),
                            summary = LocalizedText(
                                "കരുണയും വിശ്വസ്തതയും പരസ്പരം കണ്ടുമുട്ടും; നീതിയും സമാധാനവും ആലിംഗനം ചെയ്യും.",
                                "Steadfast love and faithfulness meet together; justice and peace embrace in Christ."
                            ),
                            reflection = LocalizedText(
                                "ക്ഷമയും നീതിയും ഒരുമിച്ച് ചേരുന്നിടത്താണ് യഥാർത്ഥ ക്രിസ്തീയ സമാധാനം ജനിക്കുന്നത്.",
                                "Where mercy meets honesty, true peace takes root in our families."
                            ),
                            prayer = LocalizedText(
                                "സമാധാനത്തിന്റെ നാഥാ, ഞങ്ങളുടെ ബന്ധങ്ങളിൽ ക്ഷമയും സത്യവും നിറയ്ക്കണമേ. ആമ്മേൻ.",
                                "Lord of peace, weave mercy and truth through our relationships. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.GOSPEL,
                            reference = LocalizedText("യോഹന്നാൻ 1:6-13", "John 1:6-13"),
                            summary = LocalizedText(
                                "യഥാർത്ഥ പ്രകാശത്തിലേക്ക് സാക്ഷ്യം വഹിക്കാൻ വിളിക്കപ്പെട്ടവർ; കർത്താവിനെ സ്വീകരിക്കുന്നവർക്ക് അവിടുന്ന് പുതുജീവൻ നൽകുന്നു.",
                                "The true Light enters the world, giving new life as God's children to all who welcome Him."
                            ),
                            reflection = LocalizedText(
                                "നിശബ്ദമായ പ്രാർത്ഥനയിലൂടെയും ദയയിലൂടെയും നമ്മുടെ ചുറ്റുപാടിൽ ക്രിസ്തുവിന്റെ പ്രകാശം പകരാം.",
                                "Welcome Christ afresh today and let His gentle light shine through your words."
                            ),
                            prayer = LocalizedText(
                                "ഈശോയേ, അവിടുത്തെ പ്രകാശം എന്റെ ഹൃദയത്തിലും ഭവനത്തിലും എന്നും തെളിഞ്ഞുനിൽക്കട്ടെ. ആമ്മേൻ.",
                                "Jesus, shine Your steady light within my heart and home. Amen."
                            )
                        )
                    )
                )
            }

            LiturgicalRite.LATIN -> when (sampleIndex) {
                0 -> BibleReadingDay(
                    dayOffset = 0,
                    liturgicalSeason = LocalizedText(
                        "മാതൃക — ആഗമനകാലം (തിങ്കൾ)",
                        "Sample — Season of Advent (Monday)"
                    ),
                    readings = listOf(
                        ReadingEntry(
                            type = ReadingType.FIRST_READING,
                            reference = LocalizedText("ഏശയ്യാ 7:10-14", "Isaiah 7:10-14"),
                            summary = LocalizedText(
                                "കർത്താവ് തന്നെ ഒരു അടയാളം നൽകും; 'ദൈവം നമ്മോടുകൂടെ' എന്നർത്ഥമുള്ള ഇമ്മാനുവേൽ നമ്മുടെ ഇടയിലേക്ക് വരുന്നു.",
                                "God promises a sign of abiding presence: Emmanuel, God walking right beside us."
                            ),
                            reflection = LocalizedText(
                                "ഏറ്റവും വലിയ ഏകാന്തതയിലും ദൈവം നമ്മെ കൈവിടാതെ കൂടെയുണ്ടെന്ന് ഓർമ്മിക്കാം.",
                                "No circumstance is ever outside God's caring presence."
                            ),
                            prayer = LocalizedText(
                                "ഇമ്മാനുവേലായ കർത്താവേ, എന്റെ എല്ലാ നിമിഷങ്ങളിലും അങ്ങ് കൂടെയുണ്ടായിരിക്കണമേ. ആമ്മേൻ.",
                                "Emmanuel, remain close beside me in every hour today. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.PSALM,
                            reference = LocalizedText("സങ്കീർത്തനം 24:1-6", "Psalm 24:1-6"),
                            summary = LocalizedText(
                                "ഭൂമിയും അതിലുള്ളതെല്ലാം കർത്താവിന്റേതാണ്; നിർമ്മലമായ ഹൃദയത്തോടെ അവിടുത്തെ അന്വേഷിക്കുന്നവർ അനുഗ്രഹീതർ.",
                                "The earth belongs to the Lord; those who seek Him with sincere hearts receive blessing."
                            ),
                            reflection = LocalizedText(
                                "ഇന്ന് നമ്മുടെ ചിന്തകളിൽ ശാന്തതയും ഹൃദയത്തിൽ സത്യസന്ധതയും സൂക്ഷിക്കാം.",
                                "Keep your heart simple, honest, and attentive to God today."
                            ),
                            prayer = LocalizedText(
                                "കർത്താവേ, ശുദ്ധവും വിനീതവുമായ ഒരു ഹൃദയം എന്നിൽ സൃഷ്ടിക്കണമേ. ആമ്മേൻ.",
                                "Create in me a calm, sincere, and grateful heart. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.GOSPEL,
                            reference = LocalizedText("മത്തായി 1:18-24", "Matthew 1:18-24"),
                            summary = LocalizedText(
                                "വിശ്വസ്തനായ യൗസേപ്പിതാവ് ദൈവത്തിന്റെ സന്ദേശം വിനയത്തോടെ സ്വീകരിച്ച് തിരുക്കുടുംബത്തെ കാത്തുരക്ഷിക്കുന്നു.",
                                "Saint Joseph listens quietly to God's messenger and steps forward in courageous faith."
                            ),
                            reflection = LocalizedText(
                                "വാക്കുകളേക്കാൾ വിശ്വസ്തമായ പ്രവൃത്തികളിലൂടെയാണ് നാം ദൈവത്തോടുള്ള സ്നേഹം കാണിക്കുന്നത്.",
                                "Quiet faithfulness in ordinary responsibilities honors God deeply."
                            ),
                            prayer = LocalizedText(
                                "വിശുദ്ധ യൗസേപ്പിതാവേ, വിശ്വാസത്തോടെ ജീവിക്കാൻ ഞങ്ങൾക്കുവേണ്ടി പ്രാർത്ഥിക്കണമേ. ആമ്മേൻ.",
                                "St. Joseph, pray that we may follow God with steady courage. Amen."
                            )
                        )
                    )
                )
                2 -> BibleReadingDay(
                    dayOffset = 2,
                    liturgicalSeason = LocalizedText(
                        "മാതൃക — ആഗമനകാലം (ബുധൻ)",
                        "Sample — Season of Advent (Wednesday)"
                    ),
                    readings = listOf(
                        ReadingEntry(
                            type = ReadingType.FIRST_READING,
                            reference = LocalizedText("മലാഖി 3:1-4", "Malachi 3:1-4"),
                            summary = LocalizedText(
                                "കർത്താവ് തന്റെ വഴി ഒരുക്കാൻ ദൂതനെ അയക്കുന്നു; നമ്മുടെ ഹൃദയങ്ങളെ ശുദ്ധീകരിച്ച് അവിടുത്തെ വരവിനായി ഒരുക്കാം.",
                                "God sends His messenger to prepare the way and refine our hearts like gold."
                            ),
                            reflection = LocalizedText(
                                "ക്ഷമയിലൂടെയും നല്ല പ്രവൃത്തികളിലൂടെയും നമ്മുടെ മനസ്സ് ദൈവത്തിന് യോഗ്യമായ ഇടമാക്കാം.",
                                "Release one old resentment today to make room for grace."
                            ),
                            prayer = LocalizedText(
                                "കർത്താവേ, അവിടുത്തെ സമാധാനം സ്വീകരിക്കാൻ എന്റെ മനസ്സ് ഒരുക്കണമേ. ആമ്മേൻ.",
                                "Lord, prepare my heart to welcome Your presence warmly. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.PSALM,
                            reference = LocalizedText("സങ്കീർത്തനം 103:1-8", "Psalm 103:1-8"),
                            summary = LocalizedText(
                                "കർത്താവ് ദയാലുവും കരുണാമയനുമാണ്; കോപിക്കാൻ താമസമുള്ളവനും സ്നേഹത്തിൽ സമ്പന്നനുമാണ്.",
                                "The Lord is tender and merciful, patient with our weakness and generous in love."
                            ),
                            reflection = LocalizedText(
                                "ദൈവത്തിന്റെ കരുണ നമ്മെ സ്വതന്ത്രരാക്കുന്നു; അതേ കരുണ മറ്റുള്ളവരോടും നമുക്ക് കാണിക്കാം.",
                                "Extend to someone today the same patience God gives you."
                            ),
                            prayer = LocalizedText(
                                "കരുണയുള്ള ദൈവമേ, മറ്റുള്ളവരോട് ക്ഷമയോടെ പെരുമാറാൻ എന്നെ സഹായിക്കണമേ. ആമ്മേൻ.",
                                "Merciful Lord, shape my words with Your gentle patience. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.GOSPEL,
                            reference = LocalizedText("ലൂക്കാ 1:67-79", "Luke 1:67-79"),
                            summary = LocalizedText(
                                "സഖറിയാസിന്റെ സ്തോത്രഗീതം: സമാധാനത്തിന്റെ വഴിയിൽ നമ്മുടെ പാദങ്ങളെ നയിക്കാൻ ഉദയകിരണം നമ്മെ സന്ദർശിക്കുന്നു.",
                                "Benedictus: The dawn from on high breaks upon us to guide our feet into the path of peace."
                            ),
                            reflection = LocalizedText(
                                "ആകുലതകളിൽ നിന്ന് സമാധാനത്തിലേക്ക് നമ്മെ നയിക്കുന്ന ഈശോയിൽ വിശ്വസിക്കാം.",
                                "Walk forward today trusting that God's dawn rises even after long nights."
                            ),
                            prayer = LocalizedText(
                                "കർത്താവേ, ഞങ്ങളുടെ പാദങ്ങളെ എന്നും സമാധാനത്തിന്റെ വഴിയിൽ നയിക്കണമേ. ആമ്മേൻ.",
                                "Guide our footsteps today into the quiet way of peace. Amen."
                            )
                        )
                    )
                )
                else -> BibleReadingDay(
                    dayOffset = 1,
                    liturgicalSeason = LocalizedText(
                        "മാതൃക — ആഗമനകാലം (ചൊവ്വ)",
                        "Sample — Season of Advent (Tuesday)"
                    ),
                    readings = listOf(
                        ReadingEntry(
                            type = ReadingType.FIRST_READING,
                            reference = LocalizedText("1 സാമുവൽ 1:24-28", "1 Samuel 1:24-28"),
                            summary = LocalizedText(
                                "ഹന്ന കൃതജ്ഞതയോടെ തന്റെ പ്രാർത്ഥനയുടെ ഫലമായ സാമുവലിനെ കർത്താവിന് സമർപ്പിക്കുന്നു.",
                                "Hannah fulfills her grateful vow, dedicating young Samuel wholeheartedly to the Lord."
                            ),
                            reflection = LocalizedText(
                                "ദൈവം നമുക്ക് നൽകിയ എല്ലാ നന്മകളും കൃതജ്ഞതയോടെ തിരികെ സമർപ്പിക്കുന്ന മനസ്സാണ് യഥാർത്ഥ ഭക്തി.",
                                "True prayer begins with trust and blossoms into cheerful gratitude."
                            ),
                            prayer = LocalizedText(
                                "ദൈവമേ, അവിടുന്ന് നൽകുന്ന എല്ലാ അനുഗ്രഹങ്ങളെയും ഞാൻ നന്ദിയോടെ സമർപ്പിക്കുന്നു. ആമ്മേൻ.",
                                "Lord, I return every gift You have entrusted to me with gratitude. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.PSALM,
                            reference = LocalizedText("ലൂക്കാ 1:46-55", "Luke 1:46-55"),
                            summary = LocalizedText(
                                "മറിയത്തിന്റെ സ്തോത്രഗീതം: എന്റെ ആത്മാവ് കർത്താവിനെ മഹത്വപ്പെടുത്തുന്നു; എന്റെ മനസ്സ് എന്റെ രക്ഷകനിൽ ആനന്ദിക്കുന്നു.",
                                "The Magnificat: Mary's heart overflows with praise for God's mercy toward the humble."
                            ),
                            reflection = LocalizedText(
                                "ദൈവം എളിയവരെയാണ് ഉയർത്തുന്നത്; വിനയവും നന്ദിയും നമ്മുടെ ഹൃദയത്തിന്റെ അലങ്കാരമാകട്ടെ.",
                                "Let humility and quiet praise anchor your spirit throughout today."
                            ),
                            prayer = LocalizedText(
                                "കർത്താവേ, അവിടുത്തെ വലിയ കരുണയ്ക്ക് എന്നും ഞാൻ സ്തുതി പാടട്ടെ. ആമ്മേൻ.",
                                "My soul praises You, Lord, for Your steadfast mercy. Amen."
                            )
                        ),
                        ReadingEntry(
                            type = ReadingType.GOSPEL,
                            reference = LocalizedText("ലൂക്കാ 1:46-56", "Luke 1:46-56"),
                            summary = LocalizedText(
                                "ദൈവത്തിന്റെ വിശ്വസ്തതയെയും കരുണയെയും കുറിച്ച് പരിശുദ്ധ മറിയം പ്രത്യാശയോടെ സാക്ഷ്യം വഹിക്കുന്നു.",
                                "Mary proclaims God's enduring faithfulness from generation to generation."
                            ),
                            reflection = LocalizedText(
                                "കഴിഞ്ഞ കാലങ്ങളിൽ ദൈവം നമ്മെ കൈപിടിച്ചു നടത്തിയതിനെ ഓർക്കുമ്പോൾ ഭാവിയെക്കുറിച്ച് പ്രത്യാശ നിറയും.",
                                "Remembering God's past kindness fuels fresh hope for what lies ahead."
                            ),
                            prayer = LocalizedText(
                                "ഈശോയേ, എന്റെ കുടുംബത്തിൽ അവിടുത്തെ സന്തോഷവും പ്രത്യാശയും എന്നും നിലനിൽക്കട്ടെ. ആമ്മേൻ.",
                                "Jesus, keep joy and steady hope alive within our home. Amen."
                            )
                        )
                    )
                )
            }
        }
    }
}
