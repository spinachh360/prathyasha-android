# Device Pass Checklist — Prathyasha

Run on a real phone with the release-candidate build before store submission.
Mark each item pass/fail; note device model + Android version at the top.

Device: __________  Android: __________  Build/version: __________

## Rendering
- [ ] Malayalam text renders without clipping/tofu on Home
- [ ] Malayalam renders correctly on Daily Readings (season, references)
- [ ] Malayalam verses render correctly in Bible reader, largest font size
- [ ] Dark mode: Home, Daily Readings, Bible list, Reader, Rosary Hub
- [ ] Splash: brand mark centred, title/quote legible, tap dismisses
- [ ] Launcher icon: mark inside safe zone (circle + squircle masks), no crop
- [ ] Daily Readings hero banner: mark + date/season text legible

## Bible & readings
- [ ] Today shows correct readings for Syro-Malabar and Latin
- [ ] Yesterday/Tomorrow arrows move instantly, no hanging spinner
- [ ] Tapping Gospel card opens reader scrolled to highlighted verses
- [ ] Deuterocanonical reading card shows honest note, not tappable
- [ ] Verse search finds a Malayalam word and opens at the right verse
- [ ] Listen (TTS ml-IN): speaks Malayalam, or shows honest unavailable message
- [ ] Continue-reading remembers last book/chapter after app restart

## Rosary
- [ ] Rotation mid-decade keeps bead progress
- [ ] Kill + reopen app offers resume of in-progress rosary
- [ ] Bead ring: tap advances, step-back button goes back one bead
- [ ] TalkBack: bead ring announces "Next bead — Hail Mary N of 10" (ML + EN)
- [ ] Rosary guide dialog shows 6 text steps, readable in ML + EN

## Reminders & privacy
- [ ] Fresh install: no reminder fires before opt-in
- [ ] Opt-in enables reminders; declining leaves none scheduled
- [ ] Upgrade from v1.1: opt-in dialog shown once
- [ ] Prayer notes survive restart; airplane mode: whole app works offline

## Credits
- [ ] Settings → Bible & Art Credits: IRV attribution + creator names visible
- [ ] No "Source to Verify" card shown (all assets credited/replaced)
