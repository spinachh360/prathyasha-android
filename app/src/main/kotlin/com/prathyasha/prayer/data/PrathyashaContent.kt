package com.prathyasha.prayer.data

import java.util.Calendar

object PrathyashaContent {

    val reminderSlots: List<ReminderSlot> = listOf(
        ReminderSlot(
            id = 1001,
            title = LocalizedText("പ്രഭാത പ്രാർത്ഥന", "Morning Prayer"),
            message = LocalizedText(
                "പുതിയ പ്രഭാതത്തിന് ദൈവത്തിന് നന്ദി പറഞ്ഞ് ഈ ദിവസം സമർപ്പിക്കാം.",
                "Pause for a moment to offer this new day to God in peace."
            ),
            defaultHour = 6,
            defaultMinute = 30,
            defaultEnabled = true
        ),
        ReminderSlot(
            id = 1002,
            title = LocalizedText("ഉച്ചയ്ക്കുള്ള ത്രികാല ജപം", "Midday Angelus"),
            message = LocalizedText(
                "പരിശുദ്ധ മറിയത്തോടൊത്ത് ഉച്ചനേരത്ത് കർത്താവിനെ സ്മരിക്കാം.",
                "Take a quiet minute for the midday Angelus prayer."
            ),
            defaultHour = 12,
            defaultMinute = 0,
            defaultEnabled = true
        ),
        ReminderSlot(
            id = 1003,
            title = LocalizedText("സന്ധ്യാ പ്രാർത്ഥന & ജപമാല", "Evening Rosary"),
            message = LocalizedText(
                "കുടുംബത്തോടൊത്ത് സന്ധ്യാ പ്രാർത്ഥനയിലും ജപമാലയിലും പങ്കുചേരാം.",
                "Gather your heart for evening prayer and the Holy Rosary."
            ),
            defaultHour = 18,
            defaultMinute = 30,
            defaultEnabled = true
        ),
        ReminderSlot(
            id = 1004,
            title = LocalizedText("രാത്രി പ്രാർത്ഥന", "Night Prayer"),
            message = LocalizedText(
                "ഇന്നത്തെ അനുഗ്രഹങ്ങൾക്ക് നന്ദി പറഞ്ഞ് സമാധാനത്തോടെ വിശ്രമിക്കാം.",
                "Thank God for today's blessings and rest in His protection."
            ),
            defaultHour = 21,
            defaultMinute = 0,
            defaultEnabled = false
        )
    )

    val dailyVerses: List<DailyVerse> = listOf(
        DailyVerse(
            id = "dv_1",
            reference = LocalizedText("റോമാ 15:13", "Romans 15:13"),
            verse = LocalizedText(
                "പ്രത്യാശയുടെ ദൈവം വിശ്വാസത്താൽ സകല സന്തോഷവും സമാധാനവും നിങ്ങളിൽ നിറയ്ക്കട്ടെ.",
                "May the God of hope fill your heart with deep joy and steady peace as you trust in Him."
            ),
            reflection = LocalizedText(
                "പ്രയാസങ്ങൾക്കിടയിലും ദൈവത്തിലുള്ള വിശ്വാസം നമ്മുടെ ഹൃദയത്തിന് ശാന്തത നൽകുന്നു. ഇന്ന് ഒരു നിമിഷം നിശബ്ദമായി കർത്താവിൽ ആശ്രയിക്കാം.",
                "Even in busy or uncertain seasons, trust invites calm into the soul. Take a quiet breath today and lean on God's faithfulness."
            ),
            shortPrayer = LocalizedText(
                "പ്രത്യാശയുടെ നാഥാ, ഇന്നത്തെ ഓരോ ചുവടിലും അവിടുത്തെ സമാധാനം എന്നെ നയിക്കട്ടെ. ആമ്മേൻ.",
                "Lord of hope, let Your gentle peace guide every step I take today. Amen."
            )
        ),
        DailyVerse(
            id = "dv_2",
            reference = LocalizedText("സങ്കീർത്തനം 23:1-3", "Psalm 23:1-3"),
            verse = LocalizedText(
                "കർത്താവാണ് എന്റെ ഇടയൻ; എന്റെ ആത്മാവിന് അവിടുന്ന് ശാന്തിയും വഴികാട്ടിയും നൽകുന്നു.",
                "The Lord walks with me as a loving shepherd, restoring my weary spirit and guiding me on right paths."
            ),
            reflection = LocalizedText(
                "ഓട്ടത്തിനിടയിൽ നമുക്ക് ആവശ്യമായ വിശ്രമവും ആത്മീയ ഉണർവും നല്ല ഇടയനായ ഈശോയുടെ സാന്നിധ്യത്തിലാണുള്ളത്.",
                "True rest is found in remembering we are never walking alone. The Good Shepherd watches over us with patient care."
            ),
            shortPrayer = LocalizedText(
                "നല്ല ഇടയനായ ഈശോയേ, എന്റെ കുടുംബത്തെ അവിടുത്തെ കരുതലിൽ കാത്തുകൊള്ളണമേ. ആമ്മേൻ.",
                "Good Shepherd Jesus, keep my family close to Your caring heart. Amen."
            )
        ),
        DailyVerse(
            id = "dv_3",
            reference = LocalizedText("യോഹന്നാൻ 14:27", "John 14:27"),
            verse = LocalizedText(
                "ലോകം നൽകുന്നതുപോലെയല്ല, ഹൃദയത്തെ ശാന്തമാക്കുന്ന സമാധാനമാണ് ഈശോ നമുക്ക് നൽകുന്നത്.",
                "Christ offers a lasting peace unlike anything the world gives—steadying troubled and anxious hearts."
            ),
            reflection = LocalizedText(
                "ആകുലതകൾ നമ്മെ തളർത്തുമ്പോൾ, കർത്താവിന്റെ കൈകളിലേക്ക് അവ സമർപ്പിക്കുന്നത് പുതിയ ശക്തി നൽകും.",
                "When worries grow heavy, surrendering them to Christ opens space for calm clarity and quiet courage."
            ),
            shortPrayer = LocalizedText(
                "സമാധാനത്തിന്റെ രാജാവേ, എന്റെ ഹൃദയത്തിലെ ഭയങ്ങൾ മാറ്റി അവിടുത്തെ ശാന്തി നിറയ്ക്കണമേ. ആമ്മേൻ.",
                "Prince of Peace, lift my worries and fill my mind with Your stillness. Amen."
            )
        ),
        DailyVerse(
            id = "dv_4",
            reference = LocalizedText("ഫിലിപ്പി 4:6-7", "Philippians 4:6-7"),
            verse = LocalizedText(
                "ഒന്നിനെയും കുറിച്ച് ആകുലപ്പെടാതെ, കൃതജ്ഞതയോടും പ്രാർത്ഥനയോടും കൂടെ നിങ്ങളുടെ ആവശ്യങ്ങൾ ദൈവത്തെ അറിയിക്കുക.",
                "Instead of carrying anxiety alone, bring every need to God with gratitude, trusting His peace to guard your heart."
            ),
            reflection = LocalizedText(
                "കൃതജ്ഞതയോടുള്ള പ്രാർത്ഥന നമ്മുടെ കാഴ്ചപ്പാട് മാറ്റുന്നു. ചെറിയ അനുഗ്രഹങ്ങൾക്കായി ഇന്ന് നമുക്ക് നന്ദി പറയാം.",
                "Gratitude shifts our focus from what feels lacking to how richly God is already working around us."
            ),
            shortPrayer = LocalizedText(
                "കരുണയുള്ള പിതാവേ, ഞാൻ ഇന്നു ലഭിക്കുന്ന എല്ലാ നന്മകൾക്കും അങ്ങേയ്ക്ക് നന്ദി പറയുന്നു. ആമ്മേൻ.",
                "Merciful Father, thank You for every quiet blessing You place in my day. Amen."
            )
        ),
        DailyVerse(
            id = "dv_5",
            reference = LocalizedText("മത്തായി 5:14-16", "Matthew 5:14-16"),
            verse = LocalizedText(
                "നമ്മുടെ സ്നേഹപൂർണ്ണമായ പ്രവൃത്തികളിലൂടെ മറ്റുള്ളവരുടെ ജീവിതത്തിൽ ക്രിസ്തുവിന്റെ പ്രകാശമായി മാറാൻ നാം വിളിക്കപ്പെട്ടിരിക്കുന്നു.",
                "We are called to reflect the light of Christ through kindness, mercy, and humble service to others."
            ),
            reflection = LocalizedText(
                "ഒരു ചെറിയ പുഞ്ചിരിയും സഹായവാക്കും മറ്റൊരാളുടെ ഇരുണ്ട ദിവസത്തിൽ പ്രത്യാശയുടെ തിരി തെളിക്കാൻ മതിയാകും.",
                "A kind word or patient gesture can brighten someone else's hardest day and honor God quietly."
            ),
            shortPrayer = LocalizedText(
                "ഈശോയേ, ഇന്ന് ഞാൻ കാണുന്നവരിലേക്ക് അങ്ങയുടെ സ്നേഹവും പ്രകാശവും പകരാൻ എന്നെ സഹായിക്കണമേ. ആമ്മേൻ.",
                "Jesus, help me share Your warmth and kindness with everyone I meet today. Amen."
            )
        ),
        DailyVerse(
            id = "dv_6",
            reference = LocalizedText("സങ്കീർത്തനം 46:1", "Psalm 46:1"),
            verse = LocalizedText(
                "ദൈവം നമ്മുടെ അഭയവും ബലവുമാണ്; കഷ്ടതകളിൽ എപ്പോഴും കൂടെയുള്ള തുണയാണ്.",
                "God stands as our steady refuge and strength, always near when life feels overwhelming."
            ),
            reflection = LocalizedText(
                "കൊടുങ്കാറ്റുകൾ വരുമ്പോൾ ദൈവസാന്നിധ്യത്തിന്റെ ഉറച്ച പാറയിൽ നമുക്ക് ആശ്രയിക്കാം.",
                "In moments of challenge, we can return to God as our safe shelter and renew our strength in prayer."
            ),
            shortPrayer = LocalizedText(
                "എന്റെ അഭയമായ കർത്താവേ, അവിടുത്തെ ശക്തിയിൽ ഞാൻ ഇന്നും വിശ്വസിക്കുന്നു. ആമ്മേൻ.",
                "Lord, my refuge, I place my trust in Your steady strength today. Amen."
            )
        ),
        DailyVerse(
            id = "dv_7",
            reference = LocalizedText("ലൂക്കാ 1:37", "Luke 1:37"),
            verse = LocalizedText(
                "ദൈവത്തിന് ഒന്നും അസാധ്യമല്ല; വിശ്വാസത്തോടെ സമർപ്പിക്കുന്ന ജീവിതത്തിൽ അവിടുന്ന് അത്ഭുതങ്ങൾ പ്രവർത്തിക്കുന്നു.",
                "Nothing lies beyond God's power; He works wonders through hearts open to His will."
            ),
            reflection = LocalizedText(
                "പരിശുദ്ധ മറിയത്തെപ്പോലെ എളിയ മനസ്സോടെ ദൈവത്തിന്റെ പദ്ധതിക്ക് 'ആമ്മേൻ' പറയാം.",
                "Like our Blessed Mother Mary, saying a humble 'yes' to God invites grace into our ordinary days."
            ),
            shortPrayer = LocalizedText(
                "അമ്മേ മറിയമേ, ദൈവഹിതം സന്തോഷത്തോടെ സ്വീകരിക്കാൻ ഞങ്ങൾക്ക് വേണ്ടി പ്രാർത്ഥിക്കണമേ. ആമ്മേൻ.",
                "Mother Mary, pray for us to welcome God's plan with peaceful trust. Amen."
            )
        ),
        DailyVerse(
            id = "dv_8",
            reference = LocalizedText("1 കൊറിന്തോസ് 13:4-7", "1 Corinthians 13:4-7"),
            verse = LocalizedText(
                "സ്നേഹം ദീർഘക്ഷമയുള്ളതും ദയയുള്ളതുമാണ്; അത് എപ്പോഴും വിശ്വസിക്കുകയും പ്രത്യാശിക്കുകയും ചെയ്യുന്നു.",
                "True Christian love is patient, gentle, forgiving, and holds steadfast hope in every trial."
            ),
            reflection = LocalizedText(
                "നമ്മുടെ കുടുംബത്തിലും സൗഹൃദങ്ങളിലും ക്ഷമയും ദയയും കൂടുതൽ വളർത്തിയെടുക്കാൻ ഇന്ന് പരിശ്രമിക്കാം.",
                "Practicing patience with the people closest to us is one of the purest forms of prayer."
            ),
            shortPrayer = LocalizedText(
                "സ്നേഹസ്വരൂപനായ കർത്താവേ, ക്ഷമയോടും ദയയോടും കൂടി ജീവിക്കാൻ എന്നെ പഠിപ്പിക്കണമേ. ആമ്മേൻ.",
                "Loving Lord, teach my heart to respond with patience and mercy today. Amen."
            )
        ),
        DailyVerse(
            id = "dv_9",
            reference = LocalizedText("ഏശയ്യാ 40:31", "Isaiah 40:31"),
            verse = LocalizedText(
                "കർത്താവിൽ പ്രത്യാശ വയ്ക്കുന്നവർക്ക് പുതിയ ശക്തി ലഭിക്കും; അവർ തളരാതെ മുന്നോട്ട് നടക്കും.",
                "Those who wait on the Lord in hope receive renewed strength to keep going without growing faint."
            ),
            reflection = LocalizedText(
                "ക്ഷീണിതമായ ദിനങ്ങളിൽ പ്രാർത്ഥന നമ്മുടെ ആത്മാവിന് പുതുജീവൻ നൽകുന്ന ഉറവയാണ്.",
                "Waiting patiently on God is never wasted time; He renews our courage silently."
            ),
            shortPrayer = LocalizedText(
                "ദൈവമേ, തളർന്നുപോകുന്ന നിമിഷങ്ങളിൽ അവിടുത്തെ പുതിയ ശക്തിയാൽ എന്നെ താങ്ങണമേ. ആമ്മേൻ.",
                "Lord, uphold me with fresh strength whenever I feel tired or discouraged. Amen."
            )
        ),
        DailyVerse(
            id = "dv_10",
            reference = LocalizedText("സങ്കീർത്തനം 118:24", "Psalm 118:24"),
            verse = LocalizedText(
                "ഇത് കർത്താവ് ഒരുക്കിയ പുതിയ ദിനമാണ്; സന്തോഷത്തോടും നന്ദിയോടും കൂടെ നമുക്ക് ഈ ദിനം സ്വീകരിക്കാം.",
                "This day is a gift from the Lord; let us greet it with gratitude and quiet joy."
            ),
            reflection = LocalizedText(
                "ഇന്നലെത്തെ ഭാരങ്ങൾ മാറ്റിവച്ച്, ദൈവം നൽകിയ ഈ പുതിയ അവസരത്തെ സ്നേഹത്തോടെ വരവേൽക്കാം.",
                "Each morning brings fresh mercy. Release yesterday's regrets and begin anew in grace."
            ),
            shortPrayer = LocalizedText(
                "പിതാവേ, ഈ പുതിയ ദിവസത്തിന്റെ അനുഗ്രഹത്തിന് ഞാൻ അങ്ങേയ്ക്ക് സ്തുതി പറയുന്നു. ആമ്മേൻ.",
                "Father, I praise You for the gift and mercy of this new day. Amen."
            )
        )
    )

    val prayers: List<Prayer> = listOf(
        // ESSENTIAL
        Prayer(
            id = "sign_of_cross",
            category = PrayerCategory.ESSENTIAL,
            title = LocalizedText("കുരിശടയാളം", "Sign of the Cross"),
            subtitle = LocalizedText("ത്രിത്വനാമത്തിലുള്ള പ്രാരംഭ ജപം", "Invocation of the Holy Trinity"),
            body = LocalizedText(
                "പിതാവിന്റെയും പുത്രന്റെയും പരിശുദ്ധാത്മാവിന്റെയും നാമത്തിൽ. ആമ്മേൻ.",
                "In the name of the Father, and of the Son, and of the Holy Spirit. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("cross", "trinity", "basic")
        ),
        Prayer(
            id = "our_father",
            category = PrayerCategory.ESSENTIAL,
            title = LocalizedText("സ്വർഗ്ഗസ്ഥനായ ഞങ്ങളുടെ പിതാവേ", "Our Father (Lord's Prayer)"),
            subtitle = LocalizedText("കർത്താവ് പഠിപ്പിച്ച പ്രാർത്ഥന", "The prayer Jesus taught"),
            body = LocalizedText(
                "സ്വർഗ്ഗത്തിൽ വാഴുന്ന ഞങ്ങളുടെ പിതാവേ, അവിടുത്തെ തിരുനാമം എന്നും പൂജിതമാകട്ടെ.\n\n" +
                    "അവിടുത്തെ രാജ്യം ഞങ്ങളിൽ വരികയും, സ്വർഗ്ഗത്തിലെപ്പോലെ ഭൂമിയിലും അവിടുത്തെ തിരുഹിതം നിറവേറുകയും ചെയ്യട്ടെ.\n\n" +
                    "ഓരോ ദിവസവും ഞങ്ങൾക്ക് ആവശ്യമായ ആത്മീയവും ഭൗതികവുമായ ആഹാരം അവിടുന്ന് നൽകണമേ.\n\n" +
                    "ഞങ്ങളോട് തെറ്റ് ചെയ്യുന്നവരോട് ഞങ്ങൾ ക്ഷമിക്കുന്നതുപോലെ ഞങ്ങളുടെ വീഴ്ചകളും ക്ഷമിക്കണമേ.\n\n" +
                    "പ്രലോഭനങ്ങളിൽ ഞങ്ങളെ വീഴാൻ വിടാതെ, സകല തിന്മകളിൽ നിന്നും ഞങ്ങളെ കാത്തുരക്ഷിക്കണമേ. ആമ്മേൻ.",
                "Heavenly Father, may Your holy name always be honored.\n\n" +
                    "May Your kingdom come among us, and Your loving will be fulfilled on earth as it is in heaven.\n\n" +
                    "Provide for our daily needs in body and spirit today.\n\n" +
                    "Forgive our failures as we choose to forgive those who have hurt us.\n\n" +
                    "Lead us away from temptation and shelter us from every harm. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("father", "rosary", "basic", "essential")
        ),
        Prayer(
            id = "hail_mary",
            category = PrayerCategory.ESSENTIAL,
            title = LocalizedText("നന്മ നിറഞ്ഞ മറിയമേ", "Hail Mary"),
            subtitle = LocalizedText("പരിശുദ്ധ മറിയത്തോടുള്ള വന്ദന ജപം", "Marian greeting & intercession"),
            body = LocalizedText(
                "കൃപയാൽ നിറഞ്ഞ പരിശുദ്ധ മറിയമേ, നിനക്ക് സമാധാനം; കർത്താവ് നിന്നോടുകൂടെ.\n\n" +
                    "സ്ത്രീകളിൽ അവിടുന്ന് അനുഗ്രഹിക്കപ്പെട്ടവളാകുന്നു; അവിടുത്തെ ഉദരഫലമായ ഈശോയും എന്നും അനുഗ്രഹിക്കപ്പെട്ടവനാകുന്നു.\n\n" +
                    "പരിശുദ്ധ മറിയമേ, ദൈവത്തിന്റെ അമ്മേ, പാപികളായ ഞങ്ങൾക്കുവേണ്ടി ഇപ്പോഴും ഞങ്ങളുടെ ജീവിതത്തിന്റെ അന്ത്യസമയത്തും കർത്താവിനോട് അപേക്ഷിക്കണമേ. ആമ്മേൻ.",
                "Peace be with you, Mary, filled with God's grace; the Lord abides with you.\n\n" +
                    "Blessed are you among all women, and blessed is Jesus, the fruit of your womb.\n\n" +
                    "Holy Mary, Mother of God, intercede for us sinners now and in the hour of our death. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("mary", "rosary", "basic", "marian")
        ),
        Prayer(
            id = "glory_be",
            category = PrayerCategory.ESSENTIAL,
            title = LocalizedText("ത്രിത്വസ്തുതി", "Glory Be"),
            subtitle = LocalizedText("പരിശുദ്ധ ത്രിത്വത്തിനുള്ള സ്തുതി", "Doxology to the Trinity"),
            body = LocalizedText(
                "പിതാവിനും പുത്രനും പരിശുദ്ധാത്മാവിനും ആദിയിലെപ്പോലെ ഇപ്പോഴും എപ്പോഴും എന്നേക്കും മഹത്വവും സ്തുതിയും ഉണ്ടായിരിക്കട്ടെ. ആമ്മേൻ.",
                "All praise and glory to the Father, the Son, and the Holy Spirit—as it was from the beginning, is now, and will be forever. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("trinity", "rosary", "basic")
        ),
        Prayer(
            id = "fatima_prayer",
            category = PrayerCategory.ESSENTIAL,
            title = LocalizedText("ഫാത്തിമ ജപം", "Fatima Prayer"),
            subtitle = LocalizedText("ജപമാലയിലെ കരുണയുടെ അപേക്ഷ", "Decade prayer of mercy"),
            body = LocalizedText(
                "ഓ എന്റെ ഈശോയേ, ഞങ്ങളുടെ പാപങ്ങൾ ക്ഷമിച്ച് ഞങ്ങളെ തിന്മയിൽ നിന്ന് രക്ഷിക്കണമേ.\n\n" +
                    "എല്ലാ ആത്മാക്കളെയും—പ്രത്യേകിച്ച് അവിടുത്തെ കരുണ ഏറ്റവും ആവശ്യമുള്ളവരെയും—സ്വർഗ്ഗീയ സമാധാനത്തിലേക്ക് നയിക്കണമേ. ആമ്മേൻ.",
                "O Jesus, pardon our sins and shield us from spiritual harm.\n\n" +
                    "Gather every soul into the light of heaven, especially those most in need of Your mercy. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("rosary", "mercy", "jesus")
        ),
        Prayer(
            id = "creed",
            category = PrayerCategory.ESSENTIAL,
            title = LocalizedText("വിശ്വാസപ്രമാണം", "Apostles' Creed"),
            subtitle = LocalizedText("കത്തോലിക്കാ വിശ്വാസത്തിന്റെ ഏറ്റുപറച്ചിൽ", "Summary of Catholic faith"),
            body = LocalizedText(
                "സ്വർഗ്ഗത്തിന്റെയും ഭൂമിയുടെയും സ്രഷ്ടാവായ സർവ്വശക്തനായ പിതാവായ ദൈവത്തിൽ ഞാൻ വിശ്വസിക്കുന്നു.\n\n" +
                    "അവിടുത്തെ ഏകപുത്രനും നമ്മുടെ കർത്താവുമായ ഈശോമിശിഹായിലും ഞാൻ വിശ്വസിക്കുന്നു. പരിശുദ്ധാത്മാവിനാൽ ഉത്ഭവിച്ച് കന്യകാമറിയത്തിൽ നിന്ന് ജനിച്ച്, പീഡകൾ സഹിച്ച് കുരിശിൽ മരിച്ച് അടക്കപ്പെട്ട്, മൂന്നാം ദിവസം ഉത്ഥാനം ചെയ്ത് സ്വർഗ്ഗാരോഹണം ചെയ്തവനാണ് അവിടുന്ന്.\n\n" +
                    "പരിശുദ്ധാത്മാവിലും, ഏകവും പരിശുദ്ധവുമായ കത്തോലിക്കാ സഭയിലും, വിശുദ്ധരുടെ കൂട്ടായ്മയിലും, പാപങ്ങളുടെ മോചനത്തിലും, നിത്യജീവനിലും ഞാൻ ഉറച്ചു വിശ്വസിക്കുന്നു. ആമ്മേൻ.",
                "I profess faith in God, the Almighty Father, Maker of heaven and earth.\n\n" +
                    "I believe in Jesus Christ, His only Son and our Lord, conceived by the Holy Spirit, born of the Virgin Mary, who suffered, died on the Cross, was buried, rose again on the third day, and ascended to heaven.\n\n" +
                    "I believe in the Holy Spirit, the one holy Catholic Church, the communion of saints, the forgiveness of sins, and the promise of everlasting life. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("creed", "rosary", "faith")
        ),

        // DAILY
        Prayer(
            id = "morning_offering",
            category = PrayerCategory.DAILY,
            title = LocalizedText("പ്രഭാത സമർപ്പണം", "Morning Offering"),
            subtitle = LocalizedText("ദിവസം ദൈവത്തിന് സമർപ്പിക്കാൻ", "Offer your day to Christ"),
            body = LocalizedText(
                "കരുണയുള്ള ഈശോയേ, ഈ പുതിയ പ്രഭാതത്തിൽ എന്റെ ചിന്തകളും വാക്കുകളും പ്രവൃത്തികളും സന്തോഷങ്ങളും സഹനങ്ങളും അങ്ങയുടെ തിരുഹൃദയത്തിന് ഞാൻ സമർപ്പിക്കുന്നു.\n\n" +
                    "ലോകമെങ്ങുമുള്ള കുടുംബങ്ങളുടെ സമാധാനത്തിനായും, വേദനിക്കുന്നവരുടെ ആശ്വാസത്തിനായും, എന്റെ ഇന്നത്തെ എല്ലാ ഉത്തരവാദിത്തങ്ങളും ഞാൻ അവിടുത്തെ കരങ്ങളിൽ ഏൽപ്പിക്കുന്നു.\n\n" +
                    "പരിശുദ്ധ അമ്മേ, ഇന്നത്തെ ദിവസം മുഴുവൻ എന്നെ നയിക്കണമേ. ആമ്മേൻ.",
                "Loving Jesus, on this new morning I offer You my thoughts, words, work, joys, and struggles.\n\n" +
                    "I unite this day with Your Sacred Heart for the peace of families everywhere and comfort for those who suffer.\n\n" +
                    "Holy Mother Mary, walk beside me through every hour of today. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("morning", "daily", "offering")
        ),
        Prayer(
            id = "angelus",
            category = PrayerCategory.DAILY,
            title = LocalizedText("ത്രികാല ജപം", "The Angelus"),
            subtitle = LocalizedText("രാവിലെയും ഉച്ചയ്ക്കും സന്ധ്യയ്ക്കും", "Morning, Noon & Evening prayer"),
            body = LocalizedText(
                "കർത്താവിന്റെ ദൂതൻ പരിശുദ്ധ മറിയത്തെ അറിയിച്ചപ്പോൾ, പരിശുദ്ധാത്മാവിനാൽ അവിടുന്ന് ഗർഭം ധരിച്ചു.\n" +
                    "(ഒരു നന്മ നിറഞ്ഞ മറിയമേ)\n\n" +
                    "'ഇതാ, ഞാൻ കർത്താവിന്റെ എളിയ ദാസി; അവിടുത്തെ വചനപ്രകാരം എന്നിൽ നിറവേറട്ടെ.'\n" +
                    "(ഒരു നന്മ നിറഞ്ഞ മറിയമേ)\n\n" +
                    "വചനം മനുഷ്യനായി നമ്മുടെ ഇടയിൽ വസിച്ചു.\n" +
                    "(ഒരു നന്മ നിറഞ്ഞ മറിയമേ)\n\n" +
                    "പ്രാർത്ഥിക്കാം: പിതാവായ ദൈവമേ, മാലാഖയുടെ സന്ദേശത്തിലൂടെ അവിടുത്തെ പുത്രന്റെ മനുഷ്യാവതാരം ഞങ്ങൾ അറിഞ്ഞല്ലോ. അവിടുത്തെ പീഡാസഹനത്തിന്റെയും കുരിശിന്റെയും വഴിയിലൂടെ ഞങ്ങളെ ഉത്ഥാനത്തിന്റെ മഹത്വത്തിലേക്ക് നയിക്കണമേ. ആമ്മേൻ.",
                "The messenger of the Lord spoke to Mary, and she conceived by the Holy Spirit.\n" +
                    "(Pray one Hail Mary)\n\n" +
                    "'Behold the humble servant of the Lord; let it unfold according to Your word.'\n" +
                    "(Pray one Hail Mary)\n\n" +
                    "The Word took flesh and dwelt among us.\n" +
                    "(Pray one Hail Mary)\n\n" +
                    "Let us pray: Father, pour Your grace into our hearts so that, having heard of Christ's incarnation, we may be guided by His Cross to the joy of the Resurrection. Amen."
            ),
            durationMinutes = 3,
            tags = listOf("angelus", "daily", "noon", "evening", "marian")
        ),
        Prayer(
            id = "meal_prayer",
            category = PrayerCategory.DAILY,
            title = LocalizedText("ഭക്ഷണ പ്രാർത്ഥന", "Grace Before Meals"),
            subtitle = LocalizedText("അനുഗ്രഹത്തിനും കൃതജ്ഞതയ്ക്കും", "Blessing & gratitude"),
            body = LocalizedText(
                "ദയാലുവായ കർത്താവേ, ഞങ്ങളുടെ മേശയിൽ അവിടുന്ന് ഒരുക്കിത്തന്ന ഈ ആഹാരത്തെ അനുഗ്രഹിക്കണമേ.\n\n" +
                    "ഈ ആഹാരം തയ്യാറാക്കാൻ കഷ്ടപ്പെട്ട എല്ലാവരെയും സമൃദ്ധമായി അനുഗ്രഹിക്കുകയും, ഇന്ന് ഭക്ഷണമില്ലാതെ വിഷമിക്കുന്നവരെ കരുണയോടെ ഓർക്കുകയും ചെയ്യണമേ. ആമ്മേൻ.",
                "Generous Lord, bless the food placed before us and strengthen our bodies to serve You well.\n\n" +
                    "Bless the hands that prepared it, and provide comfort and nourishment for those who go hungry today. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("meal", "food", "daily", "gratitude")
        ),
        Prayer(
            id = "night_prayer",
            category = PrayerCategory.DAILY,
            title = LocalizedText("രാത്രി പ്രാർത്ഥന", "Night Prayer"),
            subtitle = LocalizedText("ഉറങ്ങുന്നതിന് മുമ്പുള്ള സമർപ്പണം", "Evening thanksgiving & rest"),
            body = LocalizedText(
                "സ്വർഗ്ഗീയ പിതാവേ, ഇന്ന് എനിക്ക് നൽകിയ ജീവനും ആരോഗ്യത്തിനും എല്ലാ ചെറിയ അനുഗ്രഹങ്ങൾക്കും ഹൃദയം നിറഞ്ഞ നന്ദി.\n\n" +
                    "എന്റെ വാക്കുകൊണ്ടോ പ്രവൃത്തികൊണ്ടോ ആരെയെങ്കിലും വേദനിപ്പിച്ചിട്ടുണ്ടെങ്കിൽ കരുണയോടെ ക്ഷമിക്കണമേ.\n\n" +
                    "ഈ രാത്രിയിൽ എന്റെ കുടുംബത്തെ അവിടുത്തെ മാലാഖമാരുടെ സംരക്ഷണയിൽ സുരക്ഷിതമായി കാത്തുകൊള്ളണമേ. ശാന്തമായ ഉറക്കം നൽകണമേ. ആമ്മേൻ.",
                "Heavenly Father, thank You for the gift of life, strength, and every grace You placed in today.\n\n" +
                    "Where I fell short or hurt anyone by word or deed, forgive me in Your mercy.\n\n" +
                    "Keep my loved ones safe under the watch of Your angels tonight, and grant us peaceful rest. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("night", "sleep", "daily")
        ),
        Prayer(
            id = "guardian_angel",
            category = PrayerCategory.DAILY,
            title = LocalizedText("കാവൽമാലാഖയോടുള്ള പ്രാർത്ഥന", "Prayer to Guardian Angel"),
            subtitle = LocalizedText("സംരക്ഷണത്തിനും വഴികാട്ടലിനും", "Daily angelic guidance"),
            body = LocalizedText(
                "ദൈവത്തിന്റെ സ്നേഹത്താൽ എന്നെ കാത്തുരക്ഷിക്കാൻ നിയോഗിക്കപ്പെട്ട എന്റെ കാവൽമാലാഖേ, ഈ ദിവസവും രാത്രിയും എന്റെ കൂടെ ഉണ്ടായിരിക്കണമേ.\n\n" +
                    "സത്യത്തിന്റെയും നന്മയുടെയും പാതയിൽ എന്നെ നയിക്കുകയും, എല്ലാ ആപത്തുകളിൽ നിന്നും എന്നെ സംരക്ഷിക്കുകയും ചെയ്യണമേ. ആമ്മേൻ.",
                "Guardian Angel, entrusted by God's love to watch over me, remain close beside me through day and night.\n\n" +
                    "Illuminate my decisions, shelter me from harm, and gently lead me along the path of goodness. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("angel", "protection", "daily")
        ),

        // MARIAN
        Prayer(
            id = "hail_holy_queen",
            category = PrayerCategory.MARIAN,
            title = LocalizedText("പരിശുദ്ധ രാജ്ഞീ", "Hail, Holy Queen (Salve Regina)"),
            subtitle = LocalizedText("ജപമാല സമാപന ജപം", "Closing prayer of the Rosary"),
            body = LocalizedText(
                "കരുണയുടെ മാതാവും ഞങ്ങളുടെ പ്രത്യാശയുമായ പരിശുദ്ധ രാജ്ഞീ, അവിടുത്തേക്ക് വന്ദനം.\n\n" +
                    "ഈ ഭൂമിയിലെ പ്രയാസങ്ങളിൽ ഞങ്ങൾ അമ്മയെ വിളിച്ചപേക്ഷിക്കുന്നു. ഞങ്ങളുടെ നേരെ ദയയോടെ കരുണയുള്ള കണ്ണുകൾ തിരിക്കണമേ.\n\n" +
                    "ഈ ജീവിതയാത്രയുടെ അവസാനം, അവിടുത്തെ പ്രിയപുത്രനായ ഈശോയുടെ തിരുമുഖം ഞങ്ങൾക്ക് കാണിച്ചുതരണമേ. ദയാലുവും സ്നേഹനിധിയുമായ കന്യകാമറിയമേ, ഞങ്ങൾക്കുവേണ്ടി പ്രാർത്ഥിക്കണമേ. ആമ്മേൻ.",
                "Hail, Holy Queen, Mother of mercy—our sweetness, our life, and our hope.\n\n" +
                    "From this earthly journey we call to you in trust. Turn your compassionate gaze toward us and walk beside us.\n\n" +
                    "When our pilgrimage is complete, show us Jesus, the blessed fruit of your womb. O gentle, loving, and sweet Virgin Mary, pray for us. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("mary", "marian", "rosary", "salve")
        ),
        Prayer(
            id = "memorare",
            category = PrayerCategory.MARIAN,
            title = LocalizedText("ഓർമ്മിക്കണമേ", "The Memorare"),
            subtitle = LocalizedText("സഹായത്തിനായി മറിയത്തോടുള്ള അപേക്ഷ", "Confident plea to Mary"),
            body = LocalizedText(
                "അത്യന്തം കരുണയുള്ള പരിശുദ്ധ കന്യകാമറിയമേ, അവിടുത്തെ സഹായം തേടി അടുത്തു വരുന്നവരെ ഒരിക്കലും ഉപേക്ഷിച്ചിട്ടില്ലെന്ന് സ്നേഹത്തോടെ ഓർമ്മിക്കണമേ.\n\n" +
                    "ആ ഉറച്ച വിശ്വാസത്തോടെയാണ് ഞാൻ ഇന്ന് അമ്മയുടെ പാദത്തിങ്കൽ അണയുന്നത്. എന്റെ ഈ പ്രാർത്ഥനയെ കേട്ട് കരുണയോടെ ഉത്തരമേകണമേ. ആമ്മേൻ.",
                "Remember, most gracious Virgin Mary, that no soul who sought your protection and intercession was ever turned away.\n\n" +
                    "Inspired by this confidence, I come before you today with my humble needs. Hear my prayer with a mother's mercy and bring it to Christ. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("mary", "marian", "intercession")
        ),

        // HEALING
        Prayer(
            id = "healing_prayer",
            category = PrayerCategory.HEALING,
            title = LocalizedText("സൗഖ്യ പ്രാർത്ഥന", "Prayer for Healing"),
            subtitle = LocalizedText("ശരീരത്തിന്റെയും മനസ്സിന്റെയും സൗഖ്യത്തിന്", "Strength in illness & pain"),
            body = LocalizedText(
                "വൈദ്യന്മാരിൽ ശ്രേഷ്ഠനായ ഈശോയേ, വേദനയും രോഗവും അനുഭവിക്കുന്നവരുടെ അടുക്കലേക്ക് അവിടുത്തെ സൗഖ്യദായകമായ കരം നീട്ടണമേ.\n\n" +
                    "ഞങ്ങളുടെ ശരീരത്തിനും മനസ്സിനും ആവശ്യമായ ശാന്തിയും പുതുജീവനും നൽകണമേ. ഈ പരീക്ഷണ സമയത്ത് പ്രത്യാശ നഷ്ടപ്പെടാതെ അവിടുത്തെ സ്നേഹത്തിൽ നിലനിൽക്കാൻ ഞങ്ങളെ ശക്തിപ്പെടുത്തണമേ. ആമ്മേൻ.",
                "Divine Healer Jesus, reach out with Your compassionate hand to all who carry illness, pain, or exhaustion.\n\n" +
                    "Restore peace to troubled minds and healing strength to weary bodies. Keep our hearts anchored in hope and aware of Your nearness. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("healing", "sick", "peace", "hope")
        ),
        Prayer(
            id = "family_prayer",
            category = PrayerCategory.HEALING,
            title = LocalizedText("കുടുംബത്തിനുള്ള പ്രാർത്ഥന", "Prayer for the Family"),
            subtitle = LocalizedText("സ്നേഹവും ഐക്യവും നിറഞ്ഞ ഭവനത്തിന്", "Harmony in the home"),
            body = LocalizedText(
                "നസറത്തിലെ തിരുക്കുടുംബത്തിന്റെ നാഥനായ കർത്താവേ, ഞങ്ങളുടെ ഭവനത്തെ അവിടുത്തെ സ്നേഹത്തിന്റെയും സമാധാനത്തിന്റെയും ഇടമാക്കണമേ.\n\n" +
                    "മാതാപിതാക്കൾക്ക് ജ്ഞാനവും, മക്കൾക്ക് നല്ല മനസ്സും, പ്രായമായവർക്ക് ആരോഗ്യവും സന്തോഷവും നൽകണമേ. ഞങ്ങളുടെ വാക്കുകളിൽ പരസ്പര ബഹുമാനവും ക്ഷമയും നിറയ്ക്കണമേ. ആമ്മേൻ.",
                "Lord of the Holy Family of Nazareth, make our home a sanctuary of warmth, harmony, and faith.\n\n" +
                    "Grant wisdom to parents, courage to children, and gentle health to our elders. Fill our conversations with patience, gratitude, and mutual forgiveness. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("family", "home", "peace")
        ),
        Prayer(
            id = "prayer_of_hope",
            category = PrayerCategory.HEALING,
            title = LocalizedText("പ്രത്യാശയുടെ പ്രാർത്ഥന", "Prayer of Hope (Prathyasha)"),
            subtitle = LocalizedText("പ്രയാസങ്ങളിൽ ആശ്വാസം കണ്ടെത്താൻ", "Finding light in hard days"),
            body = LocalizedText(
                "പ്രത്യാശയുടെ ദൈവമായ ഈശോയേ, വഴികൾ അടഞ്ഞതുപോലെ തോന്നുമ്പോൾ അവിടുത്തെ വെളിച്ചം എന്റെ മുന്നിൽ തെളിയിക്കണമേ.\n\n" +
                    "ഭാവിയെക്കുറിച്ചുള്ള ഭയങ്ങൾ മാറ്റിവച്ച്, അങ്ങയുടെ സമയവും പദ്ധതിയും എപ്പോഴും നന്മയ്ക്കായിരിക്കുമെന്ന് വിശ്വസിക്കാൻ എന്നെ പഠിപ്പിക്കണമേ. ആമ്മേൻ.",
                "Jesus, God of hope, shine Your steady light whenever the road ahead feels unclear.\n\n" +
                    "Calm my fears about tomorrow and teach me to trust that Your timing and mercy are always working for my good. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("hope", "prathyasha", "comfort", "peace")
        ),
        Prayer(
            id = "act_of_contrition",
            category = PrayerCategory.HEALING,
            title = LocalizedText("മനസ്താപപ്രകരണം", "Act of Contrition"),
            subtitle = LocalizedText("ക്ഷമയും ഹൃദയശുദ്ധിയും തേടുന്ന ജപം", "Prayer of repentance"),
            body = LocalizedText(
                "അത്യന്തം സ്നേഹനിധിയായ എന്റെ ദൈവമേ, എന്റെ ബലഹീനതകളാലും വീഴ്ചകളാലും അങ്ങയെ ഞാൻ വേദനിപ്പിച്ചതിൽ ആത്മാർത്ഥമായി ദുഃഖിക്കുന്നു.\n\n" +
                    "അവിടുത്തെ കരുണയിൽ ആശ്രയിച്ച്, ഇനി മുതൽ കൂടുതൽ നല്ല ജീവിതം നയിക്കാൻ ഞാൻ തീരുമാനിക്കുന്നു. എന്നെ ശുദ്ധീകരിച്ച് അങ്ങയുടെ സ്നേഹത്തിലേക്ക് സ്വീകരിക്കണമേ. ആമ്മേൻ.",
                "My loving God, I am genuinely sorry for every moment I turned away from Your goodness.\n\n" +
                    "Trusting in Your boundless mercy, I resolve to begin anew with a kinder, more faithful heart. Forgive me and walk with me. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("mercy", "confession", "forgiveness")
        ),

        // SAINTS & MERCY
        Prayer(
            id = "st_alphonsa",
            category = PrayerCategory.SAINTS,
            title = LocalizedText("വി. അൽഫോൻസാമ്മയോടുള്ള പ്രാർത്ഥന", "Prayer to St. Alphonsa"),
            subtitle = LocalizedText("കേരളത്തിന്റെ പ്രിയ വിശുദ്ധയോട്", "Beloved saint of Kerala"),
            body = LocalizedText(
                "സഹനത്തിലും എളിമയിലും പുഞ്ചിരിച്ച കേരളത്തിന്റെ പ്രിയ വിശുദ്ധ അൽഫോൻസാമ്മേ, ഈശോയോടുള്ള അവിടുത്തെ അഗാധമായ സ്നേഹത്താൽ ഞങ്ങളെയും നിറയ്ക്കണമേ.\n\n" +
                    "വേദനകളിൽ ക്ഷമയോടെ മുന്നോട്ട് പോകാനും, രോഗികൾക്കും ആവശ്യക്കാർക്കും വേണ്ടി പ്രാർത്ഥിക്കാനും ഞങ്ങളുടെ കുടുംബത്തിന് വേണ്ടി ദൈവത്തോട് മാധ്യസ്ഥ്യം വഹിക്കണമേ. ആമ്മേൻ.",
                "Beloved Saint Alphonsa of Kerala, who met quiet suffering with humility and a gentle smile, teach us your deep love for Christ.\n\n" +
                    "Intercede for our families, strengthen the sick, and help us carry our daily crosses with peaceful faith. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("alphonsa", "kerala", "saint", "healing")
        ),
        Prayer(
            id = "st_joseph",
            category = PrayerCategory.SAINTS,
            title = LocalizedText("വി. യൗസേപ്പിതാവിനോടുള്ള പ്രാർത്ഥന", "Prayer to St. Joseph"),
            subtitle = LocalizedText("കുടുംബങ്ങളുടെയും തൊഴിലാളികളുടെയും മധ്യസ്ഥൻ", "Patron of families & workers"),
            body = LocalizedText(
                "തിരുക്കുടുംബത്തിന്റെ കാവൽക്കാരനായ വിശുദ്ധ യൗസേപ്പിതാവേ, നിശബ്ദമായ സേവനത്തിലൂടെയും വിശ്വാസത്തിലൂടെയും ദൈവഹിതം നിറവേറ്റിയ അങ്ങ് ഞങ്ങൾക്ക് വഴികാട്ടിയാകണമേ.\n\n" +
                    "ഞങ്ങളുടെ തൊഴിലുകളെയും കുടുംബ ആവശ്യങ്ങളെയും അവിടുത്തെ മാധ്യസ്ഥ്യത്തിൽ സമർപ്പിക്കുന്നു. ഞങ്ങളെ കാത്തുരക്ഷിക്കണമേ. ആമ്മേൻ.",
                "Saint Joseph, humble protector of the Holy Family, inspire us by your quiet courage and faithful service.\n\n" +
                    "We place our work, our providers, and our family needs under your watchful intercession. Guard and guide our home. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("joseph", "saint", "family", "work")
        ),
        Prayer(
            id = "divine_mercy_short",
            category = PrayerCategory.SAINTS,
            title = LocalizedText("ദൈവകരുണയുടെ ജപം", "Divine Mercy Prayer"),
            subtitle = LocalizedText("കരുണയുടെ പ്രാർത്ഥന", "Trust in Jesus' mercy"),
            body = LocalizedText(
                "നിത്യപിതാവേ, ഞങ്ങളുടെയും ലോകം മുഴുവന്റെയും വീണ്ടെടുപ്പിനായി അവിടുത്തെ പ്രിയപുത്രന്റെ സ്നേഹവും ത്യാഗവും ഞങ്ങൾ അങ്ങേയ്ക്ക് സമർപ്പിക്കുന്നു.\n\n" +
                    "അവിടുത്തെ അളവറ്റ കരുണയാൽ ഞങ്ങളിലും ലോകമെങ്ങും സമാധാനം വർഷിക്കണമേ.\n\n" +
                    "ഈശോയേ, അവിടുത്തെ കരുണയിൽ ഞാൻ പൂർണ്ണമായി ശരണപ്പെടുന്നു. ആമ്മേൻ.",
                "Eternal Father, we lift up the saving love and sacrifice of Your beloved Son for the healing of our hearts and the whole world.\n\n" +
                    "For the sake of His mercy, pour compassion and peace upon humanity.\n\n" +
                    "Jesus, I place my complete trust in You. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("mercy", "divine mercy", "jesus")
        ),
        Prayer(
            id = "anima_christi",
            category = PrayerCategory.SAINTS,
            title = LocalizedText("ക്രിസ്തുവിന്റെ ആത്മാവേ", "Soul of Christ (Anima Christi)"),
            subtitle = LocalizedText("ദിവ്യകാരുണ്യ സ്വീകരണത്തിന് ശേഷം", "Post-Communion meditation"),
            body = LocalizedText(
                "ക്രിസ്തുവിന്റെ ആത്മാവേ, എന്നെ വിശുദ്ധീകരിക്കണമേ. ക്രിസ്തുവിന്റെ തിരുശ്ശരീരമേ, എന്നെ രക്ഷിക്കണമേ.\n\n" +
                    "ഈശോയേ, എന്റെ അപേക്ഷ ദയയോടെ കേൾക്കണമേ. അവിടുത്തെ സ്നേഹത്തിൽ നിന്ന് ഒരിക്കലും വേർപിരിയാൻ എന്നെ അനുവദിക്കരുതേ.\n\n" +
                    "എന്നെ തിന്മയിൽ നിന്ന് സംരക്ഷിച്ച്, നിത്യമായി അവിടുത്തെ സ്തുതിക്കാൻ എന്നെ അവിടുത്തേക്ക് അരികിലേക്ക് വിളിക്കണമേ. ആമ്മേൻ.",
                "Soul of Christ, make me holy. Body of Christ, keep me safe.\n\n" +
                    "Gracious Jesus, hear my quiet prayer and keep me forever close to Your heart.\n\n" +
                    "Shield me from harm and call me at life's end to praise You with Your saints forever. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("eucharist", "communion", "jesus")
        ),

        // DEVOTIONS (Litany, Way of the Cross, Novenas)
        Prayer(
            id = "marian_litany",
            category = PrayerCategory.DEVOTIONS,
            title = LocalizedText("പരിശുദ്ധ മറിയത്തിന്റെ ലുത്തിനിയ", "Marian Litany (ലുത്തിനിയ)"),
            subtitle = LocalizedText("ജപമാലയ്ക്ക് ശേഷം ചൊല്ലുന്ന സ്തുതികൾ", "Invocations after the Rosary"),
            body = LocalizedText(
                "കർത്താവേ, ഞങ്ങളുടെ മേൽ കരുണയായിരിക്കണമേ.\n" +
                    "മിശിഹായേ, ഞങ്ങളുടെ മേൽ കരുണയായിരിക്കണമേ.\n" +
                    "കർത്താവേ, ഞങ്ങളുടെ പ്രാർത്ഥന കേൾക്കണമേ.\n\n" +
                    "പരിശുദ്ധ മറിയമേ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "ദൈവത്തിന്റെ പരിശുദ്ധ മാതാവേ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "ക്രിസ്തുവിന്റെ പ്രത്യാശയുടെ അമ്മേ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "സഭയുടെ അമ്മേ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "ദൈവകൃപയുടെ മാതാവേ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "ദുഃഖിതരുടെ ആശ്വാസമേ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "രോഗികളുടെ ആരോഗ്യമേ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "കുടുംബങ്ങളുടെ രാജ്ഞീ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "സമാധാനത്തിന്റെ രാജ്ഞീ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n" +
                    "പരിശുദ്ധ ജപമാലയുടെ രാജ്ഞീ — ഞങ്ങൾക്കുവേണ്ടി അപേക്ഷിക്കണമേ.\n\n" +
                    "ലോകത്തിന്റെ പാപങ്ങൾ നീക്കുന്ന ദൈവത്തിന്റെ കുഞ്ഞാടേ, ഞങ്ങളെ കരുണയോടെ സ്വീകരിക്കണമേ. ആമ്മേൻ.",
                "Lord, look upon us with mercy.\n" +
                    "Christ, hear our humble prayer.\n" +
                    "Lord, renew our hearts in peace.\n\n" +
                    "Holy Mary — pray for us.\n" +
                    "Holy Mother of God — pray for us.\n" +
                    "Mother of Christian hope — pray for us.\n" +
                    "Mother of the Church — pray for us.\n" +
                    "Mother of divine grace — pray for us.\n" +
                    "Comforter of those who grieve — pray for us.\n" +
                    "Health of the sick — pray for us.\n" +
                    "Queen of families — pray for us.\n" +
                    "Queen of peace — pray for us.\n" +
                    "Queen of the Holy Rosary — pray for us.\n\n" +
                    "Lamb of God, who heals the wounds of the world, grant us Your lasting peace. Amen."
            ),
            durationMinutes = 4,
            tags = listOf("litany", "luthi", "marian", "rosary", "devotion")
        ),
        Prayer(
            id = "way_of_the_cross",
            category = PrayerCategory.DEVOTIONS,
            title = LocalizedText("കുരിശിന്റെ വഴി (14 സ്ഥലങ്ങൾ)", "Way of the Cross (14 Stations)"),
            subtitle = LocalizedText("കർത്താവിന്റെ പീഡാസഹന ധ്യാനം", "Lenten & Friday meditation"),
            body = LocalizedText(
                "ആരാധ്യനായ ഈശോയേ, അവിടുത്തെ കുരിശിന്റെ സ്നേഹവഴിയിലൂടെ ഇന്ന് ഞങ്ങളും നടക്കാൻ ആഗ്രഹിക്കുന്നു.\n\n" +
                    "1. ഈശോയെ മരണത്തിന് വിധിക്കുന്നു — അനീതിയിലും നിശബ്ദനായി സ്നേഹിച്ച നാഥനെ ധ്യാനിക്കാം.\n" +
                    "2. ഈശോ കുരിശ് ചുമക്കുന്നു — നമ്മുടെ ദൈനംദിന ഉത്തരവാദിത്തങ്ങൾ വിശ്വാസത്തോടെ സ്വീകരിക്കാം.\n" +
                    "3. ഈശോ ഒന്നാം പ്രാവശ്യം വീഴുന്നു — തളർച്ചകളിൽ എഴുന്നേൽക്കാൻ കൃപ തേടാം.\n" +
                    "4. ഈശോ തന്റെ അമ്മയെ കാണുന്നു — ദുഃഖിതരോടൊത്ത് കരുണയോടെ നിൽക്കാം.\n" +
                    "5. ശിമയോൻ കുരിശ് ചുമക്കാൻ സഹായിക്കുന്നു — മറ്റുള്ളവരുടെ ഭാരങ്ങൾ പങ്കുവയ്ക്കാം.\n" +
                    "6. വെറോനിക്ക ഈശോയുടെ മുഖം തുടയ്ക്കുന്നു — ചെറിയ ദയാപ്രവൃത്തികൾ വിലമതിക്കാം.\n" +
                    "7. ഈശോ രണ്ടാം പ്രാവശ്യം വീഴുന്നു — പ്രത്യാശ നഷ്ടപ്പെടാതെ മുന്നോട്ട് പോകാം.\n" +
                    "8. ഈശോ ജറുസലേം സ്ത്രീകളെ ആശ്വസിപ്പിക്കുന്നു — കുടുംബങ്ങൾക്കായി പ്രാർത്ഥിക്കാം.\n" +
                    "9. ഈശോ മൂന്നാം പ്രാവശ്യം വീഴുന്നു — അങ്ങേയറ്റത്തെ തളർച്ചയിലും ദൈവത്തിൽ ആശ്രയിക്കാം.\n" +
                    "10. ഈശോയുടെ വസ്ത്രങ്ങൾ ഉരിയുന്നു — ലാളിത്യവും ഹൃദയശുദ്ധിയും തേടാം.\n" +
                    "11. ഈശോയെ കുരിശിൽ തറയ്ക്കുന്നു — നമ്മെ വേദനിപ്പിച്ചവരോട് ക്ഷമിക്കാം.\n" +
                    "12. ഈശോ കുരിശിൽ മരിക്കുന്നു — അവിടുത്തെ അളവറ്റ സ്നേഹത്തിന് നന്ദി പറയാം.\n" +
                    "13. ഈശോയുടെ തിരുശ്ശരീരം ഇറക്കുന്നു — അമ്മയുടെ വിശ്വാസത്തിൽ ആശ്രയിക്കാം.\n" +
                    "14. ഈശോയെ കല്ലറയിൽ അടക്കുന്നു — ഉത്ഥാനത്തിന്റെ പുതിയ പ്രഭാതത്തിനായി പ്രത്യാശിക്കാം.\n\n" +
                    "കർത്താവേ, അവിടുത്തെ സ്നേഹത്താൽ ഞങ്ങളെ എന്നും നയിക്കണമേ. ആമ്മേൻ.",
                "Gracious Jesus, walk with us as we pause along the fourteen stations of Your loving sacrifice.\n\n" +
                    "1. Jesus is condemned — Teach us steady mercy when misunderstood.\n" +
                    "2. Jesus carries the Cross — Help us embrace daily duties with peace.\n" +
                    "3. First fall — Lift us whenever we stumble in weakness.\n" +
                    "4. Jesus meets His Mother — Keep our families united in compassion.\n" +
                    "5. Simon helps carry the Cross — Make us willing to lighten another's load.\n" +
                    "6. Veronica wipes Jesus' face — Bless every quiet act of kindness.\n" +
                    "7. Second fall — Renew our courage to keep beginning again.\n" +
                    "8. Jesus comforts the women — Draw our hearts to pray for the suffering.\n" +
                    "9. Third fall — Sustain us with hope in our hardest hours.\n" +
                    "10. Jesus is stripped — Clothe our spirits in humility and trust.\n" +
                    "11. Jesus is nailed to the Cross — Grant us grace to forgive freely.\n" +
                    "12. Jesus dies on the Cross — Thank You for love poured out completely.\n" +
                    "13. Taken down from the Cross — Hold us close beside our Blessed Mother.\n" +
                    "14. Laid in the tomb — Anchor our waiting in the promise of Easter morning.\n\n" +
                    "Lord, by Your Cross, keep hope alive in our hearts. Amen."
            ),
            durationMinutes = 8,
            tags = listOf("cross", "stations", "lent", "friday", "devotion")
        ),
        Prayer(
            id = "novena_perpetual_help",
            category = PrayerCategory.DEVOTIONS,
            title = LocalizedText("നിത്യസഹായ മാതാവിനോടുള്ള നൊവേന", "Our Lady of Perpetual Help Novena"),
            subtitle = LocalizedText("സഹായത്തിനും സംരക്ഷണത്തിനും", "Beloved Kerala Wednesday devotion"),
            body = LocalizedText(
                "നിത്യസഹായ മാതാവേ, അവിടുത്തെ സ്നേഹനിർഭരമായ സംരക്ഷണത്തിൽ വിശ്വസിച്ച് ഞാൻ ഇന്ന് അമ്മയുടെ സന്നിധിയിൽ എത്തുന്നു.\n\n" +
                    "എന്റെ ജീവിതത്തിലെ ആശങ്കകളും കുടുംബത്തിന്റെ ആവശ്യങ്ങളും അമ്മയുടെ കരങ്ങളിൽ ഞാൻ സമർപ്പിക്കുന്നു. അവിടുത്തെ പ്രിയപുത്രനായ ഈശോയോട് എനിക്കുവേണ്ടി മാധ്യസ്ഥ്യം വഹിക്കണമേ.\n\n" +
                    "ഇരുണ്ട ദിനങ്ങളിൽ പ്രത്യാശയും, തീരുമാനങ്ങളിൽ ജ്ഞാനവും, ഞങ്ങളുടെ ഭവനത്തിൽ സമാധാനവും നേടിത്തരാൻ ദയയോടെ പ്രാർത്ഥിക്കണമേ. ആമ്മേൻ.",
                "Mother of Perpetual Help, trusting in your constant care, I bring my heart and my family's intentions before you today.\n\n" +
                    "Present our needs to your beloved Son, Jesus. Be our steady comfort in anxious moments, our guide in hard decisions, and a shield of peace around our home.\n\n" +
                    "Keep us faithful to Christ all the days of our life. Amen."
            ),
            durationMinutes = 3,
            tags = listOf("novena", "perpetual help", "mary", "wednesday", "kerala")
        ),
        Prayer(
            id = "novena_st_jude",
            category = PrayerCategory.DEVOTIONS,
            title = LocalizedText("വി. യൂദാ തദേവൂസ് നൊവേന", "Novena to St. Jude"),
            subtitle = LocalizedText("അസാധ്യകാര്യങ്ങളുടെ മധ്യസ്ഥനോട്", "Patron of hopeful causes"),
            body = LocalizedText(
                "ക്രിസ്തുവിന്റെ വിശ്വസ്ത ശ്ലീഹായായ വിശുദ്ധ യൂദാ തദേവൂസേ, നിരാശയിൽ അകപ്പെട്ടവരുടെയും പ്രയാസങ്ങളിൽ കഴിയുന്നവരുടെയും ആശ്രയമായി അവിടുന്ന് നിൽക്കുന്നുവല്ലോ.\n\n" +
                    "എന്റെ ഇന്നത്തെ ഈ പ്രത്യേക നിയോഗം ഞാൻ അവിടുത്തെ മാധ്യസ്ഥ്യത്തിൽ സമർപ്പിക്കുന്നു. പ്രത്യാശ നഷ്ടപ്പെടാതെ ദൈവത്തിന്റെ പദ്ധതിയിൽ വിശ്വസിച്ച് മുന്നോട്ട് പോകാൻ എനിക്കുവേണ്ടി പ്രാർത്ഥിക്കണമേ.\n\n" +
                    "എല്ലാ പ്രതിസന്ധികളിലും സമാധാനവും ആത്മീയ ശക്തിയും നേടിത്തരാൻ കരുണയോടെ അപേക്ഷിക്കണമേ. ആമ്മേൻ.",
                "Faithful Apostle Saint Jude, steadfast friend to those in urgent and difficult trials, I ask for your caring intercession.\n\n" +
                    "Bring my special intention before our merciful God. Help me hold firmly to hope, patience, and trust even when a path seems closed.\n\n" +
                    "Obtain peace for my mind and grace for my family through Christ our Lord. Amen."
            ),
            durationMinutes = 3,
            tags = listOf("novena", "jude", "saint", "hope", "thursday")
        ),
        Prayer(
            id = "novena_st_anthony",
            category = PrayerCategory.DEVOTIONS,
            title = LocalizedText("വി. അന്തോണീസിനോടുള്ള പ്രാർത്ഥന", "Prayer to St. Anthony"),
            subtitle = LocalizedText("സഹായത്തിനും വഴികാട്ടലിനും", "Beloved Tuesday devotion"),
            body = LocalizedText(
                "വിശുദ്ധ അന്തോണീസേ, ദരിദ്രരുടെയും ആവശ്യക്കാരുടെയും വിശ്വസ്ത മിത്രമായി ജീവിച്ച അങ്ങ് ഞങ്ങളുടെ അപേക്ഷകൾ സ്നേഹത്തോടെ കേൾക്കണമേ.\n\n" +
                    "ഞങ്ങളുടെ ജീവിതത്തിൽ നഷ്ടപ്പെട്ട സമാധാനവും വ്യക്തതയും തിരികെ കണ്ടെത്താനും, നല്ല വഴിയിൽ മുന്നോട്ട് പോകാനും കർത്താവിനോട് ഞങ്ങൾക്കുവേണ്ടി മാധ്യസ്ഥ്യം വഹിക്കണമേ. ആമ്മേൻ.",
                "Gentle Saint Anthony, devoted friend of the poor and the searching, listen kindly to my prayer today.\n\n" +
                    "Intercede that I may recover what is lost in my life—especially peace of heart, clarity of purpose, and steady trust in God's goodness. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("anthony", "novena", "saint", "tuesday", "kerala")
        ),
        Prayer(
            id = "sacred_heart_consecration",
            category = PrayerCategory.DEVOTIONS,
            title = LocalizedText("തിരുഹൃദയ സമർപ്പണ ജപം", "Sacred Heart Family Prayer"),
            subtitle = LocalizedText("വെള്ളിയാഴ്ച സമർപ്പണം", "First Friday & home blessing"),
            body = LocalizedText(
                "സ്നേഹം നിറഞ്ഞ ഈശോയുടെ തിരുഹൃദയമേ, ഞങ്ങളുടെ ഭവനത്തെയും കുടുംബാംഗങ്ങളെയും ഇന്ന് പൂർണ്ണമായി അങ്ങേയ്ക്ക് ഞങ്ങൾ സമർപ്പിക്കുന്നു.\n\n" +
                    "ഞങ്ങളുടെ സന്തോഷങ്ങളിലും വിഷമങ്ങളിലും അവിടുത്തെ സാന്നിധ്യം ഞങ്ങളെ നയിക്കട്ടെ. ക്ഷമയും ഐക്യവും വിനയവും ഞങ്ങളുടെ വീടിന്റെ അടയാളങ്ങളാകട്ടെ.\n\n" +
                    "ഈശോയുടെ തിരുഹൃദയമേ, അവിടുത്തെ സ്നേഹത്തിൽ ഞങ്ങൾ പൂർണ്ണമായി ആശ്രയിക്കുന്നു. ആമ്മേൻ.",
                "Most loving Sacred Heart of Jesus, we dedicate our home and every member of our family to Your care.\n\n" +
                    "Remain at the center of our joys and our struggles. Let forgiveness, harmony, and quiet gratitude shape our days together.\n\n" +
                    "Sacred Heart of Jesus, we place our trust in You. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("sacred heart", "friday", "family", "devotion")
        ),

        // ADDITIONAL KERALA & DAILY CATHOLIC PRAYERS
        Prayer(
            id = "come_holy_spirit",
            category = PrayerCategory.DAILY,
            title = LocalizedText("പരിശുദ്ധാത്മാവേ എഴുന്നള്ളി വരണമേ", "Come, Holy Spirit"),
            subtitle = LocalizedText("ജ്ഞാനത്തിനും വഴികാട്ടലിനും", "Prayer for wisdom & renewal"),
            body = LocalizedText(
                "പരിശുദ്ധാത്മാവേ, എന്റെ ഹൃദയത്തിൽ എഴുന്നള്ളി വന്ന് അവിടുത്തെ സ്നേഹത്തിന്റെ തിരി തെളിയിക്കണമേ.\n\n" +
                    "നല്ല തീരുമാനങ്ങൾ എടുക്കാൻ ജ്ഞാനവും, പ്രയാസങ്ങളിൽ ശാന്തതയും, സ്നേഹത്തിൽ വളരാൻ പുതിയ ഉത്സാഹവും എനിക്ക് നൽകണമേ.\n\n" +
                    "അവിടുത്തെ പ്രകാശത്താൽ എന്റെ ഇന്നത്തെ ഓരോ ചുവടും നയിക്കണമേ. ആമ്മേൻ.",
                "Come, Holy Spirit, fill my heart and kindle within me the quiet fire of Your love.\n\n" +
                    "Grant me wisdom for every choice, calm in uncertain moments, and renewed joy to serve others with kindness.\n\n" +
                    "Guide my thoughts, words, and actions today. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("holy spirit", "wisdom", "daily", "pentecost")
        ),
        Prayer(
            id = "sub_tuum",
            category = PrayerCategory.MARIAN,
            title = LocalizedText("അമ്മേ, നിന്റെ സംരക്ഷണത്തിൽ", "Under Your Protection"),
            subtitle = LocalizedText("പരിശുദ്ധ മറിയത്തിലുള്ള അഭയം", "Ancient Marian refuge prayer"),
            body = LocalizedText(
                "ദൈവത്തിന്റെ പരിശുദ്ധ മാതാവേ, അവിടുത്തെ കരുണയുള്ള സംരക്ഷണത്തിൽ ഞങ്ങൾ അഭയം തേടുന്നു.\n\n" +
                    "ഞങ്ങളുടെ ആവശ്യങ്ങളിൽ ഞങ്ങളുടെ പ്രാർത്ഥനയെ കേൾക്കുകയും, എല്ലാ ആപത്തുകളിൽ നിന്നും ഞങ്ങളുടെ കുടുംബത്തെ കാത്തുരക്ഷിക്കുകയും ചെയ്യണമേ.\n\n" +
                    "അനുഗ്രഹിക്കപ്പെട്ട കന്യകാമറിയമേ, എന്നും ഞങ്ങളോടുകൂടെ ഉണ്ടായിരിക്കണമേ. ആമ്മേൻ.",
                "Holy Mother of God, we take shelter beneath your loving protection.\n\n" +
                    "Hear our humble petitions in every time of need, and keep our family safe from harm and fear.\n\n" +
                    "Ever-blessed Virgin Mary, stay close beside us always. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("mary", "marian", "protection", "refuge")
        ),
        Prayer(
            id = "st_michael",
            category = PrayerCategory.SAINTS,
            title = LocalizedText("വി. മിഖായേൽ മാലാഖയോടുള്ള പ്രാർത്ഥന", "Prayer to St. Michael"),
            subtitle = LocalizedText("സംരക്ഷണത്തിനും ആത്മീയ ശക്തിക്കും", "Strength & spiritual defense"),
            body = LocalizedText(
                "വിശുദ്ധ മിഖായേൽ പ്രധാനമാലാഖേ, ഞങ്ങളുടെ ദൈനംദിന പോരാട്ടങ്ങളിൽ ഞങ്ങളെ കാത്തുരക്ഷിക്കണമേ.\n\n" +
                    "ഭയത്തിൽ നിന്നും തിന്മയുടെ പ്രലോഭനങ്ങളിൽ നിന്നും ഞങ്ങളുടെ കുടുംബത്തെയും മനസ്സിനെയും ദൈവത്തിന്റെ ശക്തിയാൽ സംരക്ഷിക്കണമേ.\n\n" +
                    "സത്യത്തിലും നന്മയിലും ഉറച്ചു നിൽക്കാൻ ഞങ്ങൾക്ക് ധൈര്യം നൽകണമേ. ആമ്മേൻ.",
                "Saint Michael the Archangel, stand beside us in every spiritual struggle.\n\n" +
                    "By the power of God, shield our minds and homes from fear, discouragement, and temptation.\n\n" +
                    "Help us walk steadily in truth, humility, and peace. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("michael", "angel", "protection", "saint")
        ),
        Prayer(
            id = "st_chavara",
            category = PrayerCategory.SAINTS,
            title = LocalizedText("വി. ചാവറയച്ചനോടുള്ള പ്രാർത്ഥന", "Prayer to St. Kuriakose Elias Chavara"),
            subtitle = LocalizedText("കേരള സഭയുടെ വെളിച്ചം", "Beloved saint & reformer of Kerala"),
            body = LocalizedText(
                "കുടുംബങ്ങളുടെയും വിദ്യാഭ്യാസത്തിന്റെയും നന്മയ്ക്കായി ജീവിച്ച വിശുദ്ധ ചാവറയച്ചാ, അവിടുത്തെ പ്രാർത്ഥനാനിരതമായ ജീവിതം ഞങ്ങൾക്ക് മാതൃകയാകട്ടെ.\n\n" +
                    "ഞങ്ങളുടെ കുടുംബങ്ങളിൽ ദൈവഭയവും പരസ്പര സ്നേഹവും വളർത്താനും, കുഞ്ഞുങ്ങൾ നല്ല ജ്ഞാനത്തിലും വിശ്വാസത്തിലും മുന്നേറാനും ഞങ്ങൾക്കുവേണ്ടി ദൈവത്തോട് അപേക്ഷിക്കണമേ. ആമ്മേൻ.",
                "Saint Kuriakose Elias Chavara, shining light of Kerala and devoted champion of families and learning, inspire our home by your faith.\n\n" +
                    "Intercede that our families may grow in unity, prayer, and compassion, and that our children may walk in wisdom and grace. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("chavara", "kerala", "saint", "family", "education")
        ),
        Prayer(
            id = "st_euphrasia",
            category = PrayerCategory.SAINTS,
            title = LocalizedText("വി. ഏവുപ്രാസ്യാമ്മയോടുള്ള പ്രാർത്ഥന", "Prayer to St. Euphrasia"),
            subtitle = LocalizedText("പ്രാർത്ഥനയുടെയും എളിമയുടെയും അമ്മ", "Beloved praying mother of Kerala"),
            body = LocalizedText(
                "നിരന്തര പ്രാർത്ഥനയാൽ ദൈവത്തോട് അടുത്തു ജീവിച്ച വിശുദ്ധ ഏവുപ്രാസ്യാമ്മേ, ഞങ്ങളുടെ പ്രാർത്ഥനകളും അവിടുത്തെ മാധ്യസ്ഥ്യത്തിൽ സമർപ്പിക്കുന്നു.\n\n" +
                    "വേദനിക്കുന്നവർക്ക് ആശ്വാസവും, പ്രാർത്ഥിക്കാൻ മറന്നുപോകുന്ന മനസ്സുകൾക്ക് പുതിയ ഉണർവും, ഞങ്ങളുടെ കുടുംബത്തിന് സമാധാനവും നേടിത്തരണമേ. ആമ്മേൻ.",
                "Saint Euphrasia, faithful mother of constant prayer in Kerala, carry our intentions close to the heart of Jesus.\n\n" +
                    "Ask for comfort for the weary, a deeper spirit of stillness in our busy days, and lasting peace in our families. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("euphrasia", "kerala", "saint", "prayer")
        ),
        Prayer(
            id = "student_prayer",
            category = PrayerCategory.DAILY,
            title = LocalizedText("പഠനത്തിനും പരീക്ഷയ്ക്കുമുള്ള പ്രാർത്ഥന", "Prayer for Students & Exams"),
            subtitle = LocalizedText("ഏകാഗ്രതയ്ക്കും ആത്മവിശ്വാസത്തിനും", "Focus, memory & calm confidence"),
            body = LocalizedText(
                "ജ്ഞാനത്തിന്റെ ഉറവിടമായ കർത്താവേ, ഞാൻ ഇന്ന് പഠിക്കുന്നതും ഒരുങ്ങുന്നതുമായ എല്ലാം അങ്ങേയ്ക്ക് സമർപ്പിക്കുന്നു.\n\n" +
                    "എനിക്ക് തെളിഞ്ഞ മനസ്സും, നല്ല ഏകാഗ്രതയും, ഓർമ്മശക്തിയും നൽകണമേ. പരീക്ഷാസമയത്തെ ഭയവും പരിഭ്രമവും മാറ്റി ശാന്തമായ ആത്മവിശ്വാസം എന്നിൽ നിറയ്ക്കണമേ.\n\n" +
                    "എന്റെ പരിശ്രമങ്ങളെ അനുഗ്രഹിക്കുകയും, മറ്റുള്ളവർക്ക് നന്മയായി എന്റെ അറിവ് ഉപയോഗിക്കാൻ എന്നെ സഹായിക്കുകയും ചെയ്യണമേ. ആമ്മേൻ.",
                "Lord, source of all wisdom, I offer my studies and preparation into Your hands.\n\n" +
                    "Bless me with a clear mind, steady focus, and calm recall. Lift away anxiety and replace it with quiet confidence as I do my best.\n\n" +
                    "May what I learn help me serve others faithfully. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("student", "exam", "study", "wisdom", "daily")
        ),
        Prayer(
            id = "travel_prayer",
            category = PrayerCategory.DAILY,
            title = LocalizedText("യാത്രയ്ക്കുള്ള പ്രാർത്ഥന", "Prayer for a Safe Journey"),
            subtitle = LocalizedText("യാത്ര തുടങ്ങുന്നതിന് മുമ്പ്", "Protection on the road"),
            body = LocalizedText(
                "എപ്പോഴും ഞങ്ങളോടുകൂടെ സഞ്ചരിക്കുന്ന കർത്താവേ, ഇന്നത്തെ ഈ യാത്ര അവിടുത്തെ കാവൽക്കരങ്ങളിൽ ഞങ്ങൾ സമർപ്പിക്കുന്നു.\n\n" +
                    "എല്ലാ അപകടങ്ങളിൽ നിന്നും തടസ്സങ്ങളിൽ നിന്നും ഞങ്ങളെ സംരക്ഷിക്കുകയും, സുരക്ഷിതമായി ലക്ഷ്യസ്ഥാനത്ത് എത്തിക്കുകയും ചെയ്യണമേ. ആമ്മേൻ.",
                "Lord, faithful companion on every path, we entrust this journey to Your watchful care.\n\n" +
                    "Guide every driver and traveler, guard us from danger and delay, and bring us safely to our destination in peace. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("travel", "journey", "safe", "protection", "daily")
        ),
        Prayer(
            id = "married_couples_prayer",
            category = PrayerCategory.HEALING,
            title = LocalizedText("ദമ്പതികൾക്കുള്ള പ്രാർത്ഥന", "Prayer for Married Couples"),
            subtitle = LocalizedText("വിശ്വസ്തതയ്ക്കും സ്നേഹത്തിനും", "Unity, patience & grace"),
            body = LocalizedText(
                "സ്നേഹത്തിന്റെ ഉറവിടമായ ദൈവമേ, ഞങ്ങളുടെ ദാമ്പത്യബന്ധത്തെ അവിടുത്തെ കൃപയാൽ എന്നും പുതുക്കണമേ.\n\n" +
                    "പരസ്പരം കേൾക്കാനും, വേഗം ക്ഷമിക്കാനും, ചെറിയ കാര്യങ്ങളിൽ പോലും നന്ദി പറയാനും ഞങ്ങളെ പഠിപ്പിക്കണമേ. എല്ലാ വെല്ലുവിളികളിലും ഞങ്ങളെ ഒന്നായി കാത്തുകൊള്ളണമേ. ആമ്മേൻ.",
                "God of faithful love, keep renewing our marriage with patience, tenderness, and mutual respect.\n\n" +
                    "Teach us to listen gently, forgive quickly, and celebrate each other in ordinary days. Hold our hearts united through every season. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("marriage", "couple", "family", "love")
        ),
        Prayer(
            id = "work_prayer",
            category = PrayerCategory.DAILY,
            title = LocalizedText("ജോലിക്കും ജീവനോപാധിക്കുമുള്ള പ്രാർത്ഥന", "Prayer for Work & Guidance"),
            subtitle = LocalizedText("ജോലിസ്ഥലത്തെ അനുഗ്രഹത്തിനായി", "Purpose, integrity & provision"),
            body = LocalizedText(
                "കർത്താവേ, എന്റെ ജോലിയെയും കരങ്ങളുടെ അധ്വാനത്തെയും അവിടുത്തെ അനുഗ്രഹത്തിനായി സമർപ്പിക്കുന്നു.\n\n" +
                    "സത്യസന്ധതയോടും ഉത്തരവാദിത്തത്തോടും കൂടെ പ്രവർത്തിക്കാൻ എനിക്ക് ശക്തി നൽകണമേ. ജോലി അന്വേഷിക്കുന്ന എല്ലാവർക്കും നല്ല വഴികൾ തുറന്നു കൊടുക്കണമേ. ആമ്മേൻ.",
                "Lord, I offer my daily work and responsibilities to Your blessing.\n\n" +
                    "Grant me integrity, creativity, and patience with everyone I work alongside. Open worthy doors for all who are seeking livelihood today. Amen."
            ),
            durationMinutes = 1,
            tags = listOf("work", "job", "career", "guidance", "daily")
        ),
        Prayer(
            id = "departed_souls",
            category = PrayerCategory.HEALING,
            title = LocalizedText("മരിച്ചുപോയവർക്കുള്ള പ്രാർത്ഥന", "Prayer for the Faithful Departed"),
            subtitle = LocalizedText("നിത്യശാന്തിക്കായുള്ള ജപം", "Eternal rest & loving remembrance"),
            body = LocalizedText(
                "കരുണാമയനായ കർത്താവേ, ഞങ്ങളിൽ നിന്ന് വേർപിരിഞ്ഞുപോയ ഞങ്ങളുടെ പ്രിയപ്പെട്ടവർക്ക് അവിടുത്തെ നിത്യമായ പ്രകാശവും സമാധാനവും നൽകണമേ.\n\n" +
                    "അവരുടെ സ്നേഹവും ഓർമ്മകളും ഞങ്ങൾക്ക് ശക്തിയാകട്ടെ. വേർപാടിന്റെ വേദന അനുഭവിക്കുന്ന കുടുംബങ്ങളെ അവിടുത്തെ സ്നേഹത്താൽ ആശ്വസിപ്പിക്കണമേ. ആമ്മേൻ.",
                "Merciful Lord, welcome our beloved departed into Your eternal light and gentle rest.\n\n" +
                    "May their love continue to inspire us, and may Your comforting presence sustain every family carrying grief today. Amen."
            ),
            durationMinutes = 2,
            tags = listOf("departed", "souls", "rest", "remembrance", "november")
        )
    )

    fun getTodayVerseIndex(): Int {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return dayOfYear % dailyVerses.size
    }

    fun getTodayMysterySet(): RosaryMysterySet {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY, Calendar.SATURDAY -> RosaryMysterySet.JOYFUL
            Calendar.TUESDAY, Calendar.FRIDAY -> RosaryMysterySet.SORROWFUL
            Calendar.THURSDAY -> RosaryMysterySet.LUMINOUS
            else -> RosaryMysterySet.GLORIOUS
        }
    }

    fun getPrayerById(id: String): Prayer? = prayers.firstOrNull { it.id == id }
}
