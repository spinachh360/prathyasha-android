# Privacy Policy — Prathyasha (പ്രത്യാശ)

**Effective date:** December 26, 2026

**Prathyasha (പ്രത്യാശ)** is an offline-first, ad-free Catholic prayer companion for Malayalam and English speaking families. The app itself has **no INTERNET permission**, so it cannot send data anywhere on its own. All core features (prayers, Rosary, Bible, readings, notes, verse cards, reminders) work fully offline.

## Data collection
* **No personal data collected by us:** Prathyasha does not collect, transmit to us, store on our servers, or sell any personal information. We operate no server for the app.
* **No ads or tracking:** zero advertising SDKs, zero analytics trackers, no user account or sign-in. The app's only dependencies are AndroidX libraries.
* **Local-only storage:** everything below is stored only in the app's private storage on your device.

## What is stored on your device
* **Prayer intentions/notes** (text, date, answered flag) in a dedicated file (`prathyasha_notes_private`) that is **explicitly excluded** from Android cloud backup and device-to-device transfer. They never leave your device unless you yourself share or copy them.
* **Settings and progress** in `prathyasha_prefs` (and verse-card format choice in `verse_card`): language, liturgical rite, theme, text size, bookmarks, reminder opt-in/times, Rosary streak dates, completion times and in-progress position, last-read and completed Bible chapters, devotion/novena progress, recently opened prayers, music on/off, and display preferences (grid mode, splash, tour/notification prompt state).
* The bundled Bible database copy is kept in no-backup storage; generated verse-card images and the bundled font copy live in the app cache, which Android does not back up.

## Android backup and device transfer
If **you** enable Android Auto Backup or device-to-device transfer, Android may copy the settings/progress files named above to **your own Google account / new device** — that is Android's feature, not data sent to us, and we cannot access it. Prayer intentions/notes are excluded from both by the app's backup rules. You can turn backup off in your phone's Android settings.

## Device permissions
The app requests only two permissions:
* **`POST_NOTIFICATIONS`:** solely to show the daily prayer reminders you choose to enable (Morning Word, Midday Angelus, Evening Rosary, Night Word). Reminders are off until you opt in.
* **`RECEIVE_BOOT_COMPLETED`:** solely to restore your enabled reminders after your phone restarts or after the app is updated.

The app has no INTERNET, location, contacts, microphone, camera, or storage permission.

## Things that leave the app only when you tap them
Prathyasha itself never goes online, but some buttons hand over to other apps **only when you tap them**, and those apps/services then follow their own privacy policies:
* **Share / Copy:** sharing a prayer, reading, intention, or verse-card image opens Android's share sheet to an app you choose (such as WhatsApp); copying puts prayer text on your device clipboard. A shared intention is visible to whoever you send it to.
* **Links:** art-credit source links, the "Check for Updates" APK download, and feedback email open your browser or email app. Those services (e.g. Wikimedia, GitHub, your email provider) may receive your IP address and whatever you type in an email. Feedback email goes to prathyasha.app@gmail.com.
* **Text-to-speech:** Bible listening sends the verse text to the text-to-speech engine installed on your phone (chosen by you/Android). That engine's provider governs how it processes the text; some engines can use online voices. Prathyasha does not record audio and has no microphone permission.
* **Phone settings shortcuts:** buttons may open Android Settings (notifications, text-to-speech voice install, app info). Nothing is sent to us.

Prathyasha does not read your contacts or messages.

## Children
The app is suitable for all ages and collects no data from anyone, including children.

## Changes
If a future version adds any data collection or new permission, this policy will be updated before that version is released, with a new effective date.

## Contact
Questions, prayer text corrections, or feedback:
* Email: prathyasha.app@gmail.com
* GitHub issues: https://github.com/spinachh360/prathyasha-android/issues

---

## മലയാളം സംഗ്രഹം (Malayalam summary)

**പ്രാബല്യ തീയതി:** 2026 ഡിസംബർ 26

പ്രത്യാശയ്ക്ക് **ഇന്റർനെറ്റ് അനുമതി ഇല്ല**; ആപ്പ് സ്വയം ഒരു വിവരവും എങ്ങോട്ടും അയക്കില്ല. പ്രാർത്ഥനകൾ, ജപമാല, ബൈബിൾ, വായനകൾ, കുറിപ്പുകൾ, വചന കാർഡുകൾ, ഓർമ്മപ്പെടുത്തലുകൾ എന്നിവയെല്ലാം ഓഫ്‌ലൈനായി പ്രവർത്തിക്കും. പരസ്യങ്ങളോ ട്രാക്കറുകളോ അക്കൗണ്ടോ ഇല്ല.

* **പ്രാർത്ഥനാ നിയോഗങ്ങൾ/കുറിപ്പുകൾ** നിങ്ങളുടെ ഫോണിൽ മാത്രം സൂക്ഷിക്കുന്നു; ആൻഡ്രോയിഡ് ക്ലൗഡ് ബാക്കപ്പിൽ നിന്നും ഫോൺ മാറ്റത്തിലെ കൈമാറ്റത്തിൽ നിന്നും അവ ഒഴിവാക്കിയിരിക്കുന്നു.
* ഭാഷ, ആരാധനാക്രമം, തീം, അക്ഷരവലുപ്പം, ബുക്ക്‌മാർക്കുകൾ, ഓർമ്മപ്പെടുത്തൽ സമയങ്ങൾ, ജപമാല/ബൈബിൾ പുരോഗതി, അടുത്തിടെ തുറന്ന പ്രാർത്ഥനകൾ തുടങ്ങിയ **ക്രമീകരണങ്ങളും പുരോഗതിയും** ഫോണിൽ സൂക്ഷിക്കുന്നു. നിങ്ങൾ ആൻഡ്രോയിഡ് ഓട്ടോ ബാക്കപ്പ് പ്രവർത്തനക്ഷമമാക്കിയിട്ടുണ്ടെങ്കിൽ, ആൻഡ്രോയിഡ് അവ നിങ്ങളുടെ സ്വന്തം Google അക്കൗണ്ടിലേക്ക് പകർത്തിയേക്കാം; ഞങ്ങൾക്ക് അവ കാണാൻ കഴിയില്ല.
* ആപ്പ് ആവശ്യപ്പെടുന്ന അനുമതികൾ രണ്ടെണ്ണം മാത്രം: നിങ്ങൾ തിരഞ്ഞെടുക്കുന്ന ദൈനംദിന ഓർമ്മപ്പെടുത്തലുകൾ കാണിക്കാനുള്ള **അറിയിപ്പ് അനുമതി**, ഫോൺ പുനരാരംഭിച്ചാലോ ആപ്പ് അപ്ഡേറ്റ് ചെയ്താലോ അവ പുനഃസ്ഥാപിക്കാനുള്ള **ബൂട്ട് അനുമതി**.
* പങ്കിടൽ, പകർത്തൽ, ലിങ്കുകൾ, ഇമെയിൽ, വചനം കേൾക്കാനുള്ള ശബ്ദസേവനം (TTS) എന്നിവ **നിങ്ങൾ തൊടുമ്പോൾ മാത്രം** മറ്റ് ആപ്പുകളിലേക്ക് പോകും; അവയുടെ സ്വകാര്യതാ നയങ്ങൾ ബാധകമാണ്. പങ്കിടുന്ന നിയോഗം സ്വീകർത്താവിന് കാണാം.
* ചോദ്യങ്ങൾക്ക്: prathyasha.app@gmail.com
