# Store Screenshots — Capture Guide

Capture on a real phone (light mode, Malayalam UI, clean status bar, no
personal prayer notes/intentions visible). Save at device-native resolution
(1080×1920 or taller) with exactly these filenames, in this order:

## 1. `01-home.png` — Home
- Open the app, dismiss the splash, stay on **Home**.
- Must show: daily verse/reflection card, quick actions, bottom navigation.

## 2. `02-daily-readings.png` — Daily Readings
- Home → **Daily Bible Readings** card (or drawer → Bible Reading).
- Rite: **Syro-Malabar**, day: **Today**.
- Must show: hero banner with date/season, Yesterday/Today/Tomorrow pills,
  Liturgy of the Word reading cards.

## 3. `03-bible-books.png` — Bible book list
- Bottom navigation → **Bible**.
- Must show: search field, Old Testament book list with Malayalam names
  and chapter counts.

## 4. `04-bible-reader.png` — Verse reader with highlighted Gospel
- Daily Readings → tap today's **Gospel** card.
- Must show: chapter verses with the reading range highlighted in gold.

## 5. `05-rosary-hub.png` — Rosary Hub
- Bottom navigation → **Rosary**.
- Must show: Today's Mystery hero card, weekly streak tracker, stepper.

## Capture via USB debugging (optional)
```bash
adb exec-out screencap -p > store-assets/01-home.png
adb exec-out screencap -p > store-assets/02-daily-readings.png
adb exec-out screencap -p > store-assets/03-bible-books.png
adb exec-out screencap -p > store-assets/04-bible-reader.png
adb exec-out screencap -p > store-assets/05-rosary-hub.png
```

## Icon note
`prathyasha-icon-512.png` predates the current launcher mark. Regenerate the
512×512 store icon from `app/src/main/res/drawable/ic_prathyasha_mark.xml`
(gold cross in rising sun) over the forest-green background
(`ic_launcher_background.xml`) so store and launcher icons match. Full-bleed,
no baked-in rounded corners.
