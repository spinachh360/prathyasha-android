# Store Screenshots Capture Guide

This headless build environment has no Android emulator or physical device connected, so the 5 store screenshots must be captured from a real phone or emulator before uploading to **Samsung Galaxy Store** / **Google Play Store**.

## Required 5 Phone-Resolution Screenshots (save in `store-assets/`)
1. `store-assets/01-home.png` — Home screen (`ഇന്നത്തെ വെളിച്ചം` / Daily Reflection & quick actions)
2. `store-assets/02-bible.png` — Offline Malayalam IRV Bible (Bible Home or reader showing a highlighted passage)
3. `store-assets/03-prayers.png` — Prayers library (2-column visual grid with sacred art)
4. `store-assets/04-rosary-hub.png` — Holy Rosary Hub (Today's Mystery hero card & Weekly Streak Tracker)
5. `store-assets/05-rosary-bead-ring.png` — Meditative Rosary Bead Ring Mode (with step-back button visible)

## Quick capture via USB debugging (`adb`)
```bash
adb exec-out screencap -p > store-assets/01-home.png
adb exec-out screencap -p > store-assets/02-bible.png
adb exec-out screencap -p > store-assets/03-prayers.png
adb exec-out screencap -p > store-assets/04-rosary-hub.png
adb exec-out screencap -p > store-assets/05-rosary-bead-ring.png
```
