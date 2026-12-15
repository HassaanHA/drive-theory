# Drive Theory — handover

KMP app (Android + iOS, Compose Multiplatform) for practising the category B theory test in **Sweden (sv/en)**, **Denmark (da/en)** and **Finland (fi/sv/en)**. No login, no backend: each country's questions ship inside the app as `composeResources/files/<cc>/bank.json`.

## §0.0 Work queue (asked 2026-12-13, in this order)

1. ✅ Test on the real device (Samsung A26, `RZCYA12975N`) and add animations. Added:
   - confetti rain at every 5 right answers in a row,
   - the answer letter pops when ticked,
   - a mock-test strip dot pops when its question is answered,
   - progress bars fill up from empty,
   - "Question X of Y" rolls.

   Sign images are now read and decoded off the main thread. On the A26, a release build scrolls the sign library with 0 janky frames. The debug build stutters there; that is debug-only.
2. ✅ Light/dark theme.
   - Settings → Appearance: Same as phone / Light / Dark (`ThemeMode`, stored as `theme`).
   - `SystemBarsStyle` (expect/actual) keeps the status bar readable:
     - Android calls `enableEdgeToEdge` again with the app's choice.
     - iOS sets the window's `overrideUserInterfaceStyle`.
   - Tested on the A26: Light on a dark phone, and the choice survives a cold restart.
3. ✅ Home-screen widget.
   - Settings → Test date: a Material date picker where only today and later can be picked; "Remove date" clears it.
   - Home shows "N days to your test".
   - `ObserveStudySummaryUseCase` (country, language, answered/total, readiness %, days to test) feeds both platforms. Texts come from `ui/widget/WidgetSnapshot.kt` (`toWidgetSnapshot`), in the app language.
   - **Android** (Glance 1.1.1, `androidMain/.../widget/`):
     - `ProgressWidget` + receiver; 2×2 and wider sizes; tapping it opens the app.
     - The app redraws it on every change (debounced) and at each app start.
     - `WidgetRefreshReceiver` redraws it after an app update; without that it stayed on a loading spinner.
     - The hourly `updatePeriodMillis` turns the countdown over after midnight.
     - Tested on the A26: added to the home screen, showed "13 dage til din prøve", went from 0 to 4 answered after 4 answers, and the tap opens the app.
   - **Redesigned 2026-12-13** (see item 7): frosted see-through panel, a car that drives along the readiness road.
   - **iOS: code ready, Xcode target NOT added yet.**
     - `iosMain/.../widget/WidgetBridge.kt` writes the snapshot JSON (with 60 days of countdown texts) to the App Group `group.com.drivetheory.app`.
     - `iOSApp.swift` calls it and `WidgetCenter.shared.reloadAllTimelines()`.
     - The widget UI is `iosApp/ProgressWidget/ProgressWidget.swift`: it type-checks, and the app builds for the simulator.
     - To finish in Xcode:
       1. File → New → Target → Widget Extension "ProgressWidget", without "Include Configuration Intent". Delete Xcode's generated Swift files and add the existing `iosApp/ProgressWidget/ProgressWidget.swift` to the new target.
       2. Signing & Capabilities → **App Groups** → `group.com.drivetheory.app` on BOTH the iosApp and the ProgressWidget targets. This needs the Apple team set (`TEAM_ID` in `Configuration/Config.xcconfig`).
       3. Set the widget's deployment target to 15.6 or higher.
4. ✅ **Finland** (written without helper agents, as asked): **1,003 questions** in Finnish + Swedish + English. That is 228 generated sign questions plus 775 rule questions in 18 topics (`content/fi/rules/01…17_*.md`), plus an 8-step licence guide.
   - Sources: Tieliikennelaki 729/2018 (with its annexes on signs and markings) and Ajokorttilaki 386/2011, checked section by section. The 2026 amendments 349/2026 and 405/2026 are NOT used.
   - The checker reports 0 give-aways and 0 repeats. The right answer is the longest option in 33% of questions.
   - Road markings have no images in `signs.tsv`, so the markings questions are text only.
   - The markings topic is just "Tiemerkinnät / Vägmarkeringar / Road markings". Traffic-light and police-signal questions sit in the right-of-way and lights topics.
   - The winter and hazard topics got their own icons (`TopicsScreen.kt`).
   - The Swedish About text no longer names Sweden's ordinances, because the Swedish strings serve Finland too.
5. ✅ Tested 2026-12-13.
   - 51 unit tests pass, including the bank checks for all three countries.
   - iOS Kotlin compiles; the Swift widget type-checks for iOS 15.6 and 17.
   - Emulator: Finland, the FI/SV/EN switch, topics, questions and the widget in light and dark.
   - Samsung A26: release build installed over the old one (data kept). Checked Finland, a sign question and the widget, then switched back to Denmark/Dansk.
6. ✅ App icon: a sunset over a winding road. `tools/make_app_icon.py` (with `tools/render_icon.swift`) draws it once and writes the Android adaptive and monochrome icons and the iOS `AppIcon.png`.
7. ✅ Widget redesign, after a look at Android's widget pages and Apple's HIG.
   - Glanceable: one big number, the road, the countdown, and less text the smaller the widget is.
   - **Android** (`ProgressWidget.kt`, `res/drawable/ic_widget_car.xml`):
     - A frosted panel (white 78% by day, dark navy 60% at night); Android widgets cannot blur the wallpaper.
     - An orange car drives along the readiness road.
     - `SizeMode.Exact`, so the car stops at the right spot. The title is hidden below 140 dp of height.
     - Wide (≥ 200 dp): the countdown and "answered" move to the right.
     - Light or dark follows the PHONE, not the app's Appearance setting.
   - **iOS** (`ProgressWidget.swift`):
     - The same layout, with the car drawn in code (`CarShape`, the same drawing as Android).
     - Full-colour home screens get a soft gradient. On Clear and Tinted home screens (iOS 18+) the system swaps it for see-through glass, which is the only way iOS lets a widget be transparent.
     - The % figure, the road and the car are `widgetAccentable`.
   - Not done: the Android widget picker preview still shows the app icon. A real preview image needs Glance 1.2 generated previews or a `previewLayout`.

## §0 State (2026-12-12)

- **Phase 1, Sweden:** 1,015 questions (207 sign + 808 rule questions) and an 8-step licence guide.
- **Phase 2, Denmark:** 1,018 questions (181 sign + 837 rule questions in 15 topics) and a 10-step licence guide.
- **Content round 2 (2026-12-12):** 500 new questions per country. Every question where the right answer was clearly the longest option was rewritten, and the 6 repeated questions were reworded.
  - The checker now reports 0 give-aways and 0 repeats in both countries.
  - The right answer is the longest option in 28-29% of questions, about what chance gives.
  - The work was split between 8 helper agents. Each checked its new rules against the law texts on riksdagen.se and retsinformation.dk.
  - Errors found and fixed in older questions: SE lc-10 (a light trailer can exceed 750 kg when car plus trailer weigh at most 3.5 t), SE al-05 (the red medicine triangle was dropped in 2005), DK li-05 (fog lights may replace dipped beam in daylight).
- **Content checker:** `python3 -I tools/check_content.py <cc> [--files …] [--show]`. It writes nothing and flags parse errors, length give-aways (`LONG`/`SHORT`) and repeated questions (`REPEAT`). Run it before every build.
- **Tests:** 37 unit tests pass (`./gradlew :composeApp:testDebugUnitTest`).
  - The content test reads both real bank files and checks that every question loads, has every language, has 2-4 distinct options and points only at bundled images.
  - It also guards each country's bank against fewer than 1,000 questions, length give-aways and repeated questions.
  - 9 of the tests guard the code-review fixes below.
- **Builds:** Android compiles. iOS compiles (app and tests, device and simulator), and the iOS simulator framework links.
- **Android emulator test (2026-12-12, Pixel 9a emulator):** no crashes and no app errors in logcat. Everything below worked:
  - First launch: country picker, then Home with no "questions missing" flash.
  - Practice: right and wrong answers, confetti, a double tap on Next (moves one question), multi-select with Check, the session summary, My mistakes (including the empty state), Quick practice.
  - Mock test:
    - The timer keeps counting in the background (65 s away = 69 s less).
    - Rotation keeps the test.
    - Back asks "Leave the test?". Both Submit buttons ask first, warning about unanswered questions.
    - The result and review screens show the picked sign with its letter.
  - Signs: the library, search, the detail dialog, the sign quiz.
  - Guide: steps, and the official link opens the browser.
  - Settings: country switch (each country keeps its own progress), language switch, reset (with a dialog).
  - Persistence: after a force-stop the app opens straight at Home with progress kept.
- **Fixed during the emulator test:**
  1. After an answer, the explanation opened below the fold. The screen now scrolls it into view.
  2. Long titles (top bar) and sign names (sign library) were cut off with no "…". They now end in "…".
  3. The Sign quiz button and the top-bar back arrow had no label for screen readers. They now read "Sign quiz" and "Back". `back` is a new string in all three languages.
- **Not run yet:** iPhone or iOS simulator.
- **Code review (2026-12-12):** 15 findings, all fixed.
  1. Practice: a double tap on Next skipped a question.
  2. Mock test: the last question's Submit skipped the "unanswered questions" warning.
  3. Mock test: back (button or gesture) threw the test away without asking. It now asks "Leave the test?".
  4. Mock test: the timer stopped while the app was in the background. It now counts down to a fixed end time.
  5. A submit dialog left open when time ran out reappeared in the next test.
  6. A corrupt settings file or a failed save could crash the app. A corrupt file now starts over empty, and a failed save is skipped.
  7. The first country pick rebuilt Home and briefly showed "questions not available".
  8. Coming back to Home or Topics flashed a spinner and lost the scroll position.
  9. The sign-image cache had no limit (about 120 MB after both sign libraries). It is now limited to 48 images.
  10. A double tap on a Home card opened the screen twice.
  11. A save could be dropped if its screen closed. Saves now always finish.
  12. A tap on the question sliding out answered the new question.
  13. The mock-test review didn't show which sign you picked.
  14. "1 questions are unanswered" (wrong plural in all three languages).
  15. An image view kept its old picture when given a new one.
- **Settings read errors (fixed 2026-12-12):** if reading the settings file fails, the app keeps what it shows and keeps retrying (500 ms, growing to at most 30 s). Open screens update by themselves once the file reads again. A corrupt file starts over empty.
- **Git:** the project is not a git repository yet. Create it yourself.

## Open before any store release

1. **Expert review.** A driving instructor in each country, plus native speakers, must review the questions. Claude wrote them from the law texts. Each one cites its source in `S:`. Native speakers should also check the app texts, including the new "Leave the test?" dialog (`leaveExam*` in `SvStrings.kt` and `DaStrings.kt`) and the `back` label.
2. **Danish test duration.** The app uses 25 minutes. No primary source was found for this; Færdselsstyrelsen's pages on the test returned 404. Check it and change `content/dk/country.json` if needed.
3. **Swedish tread-depth question** (`content/se/rules/10_vehicle.md`) needs a final check against the current rules.
4. ~~iOS app icon~~: done 2026-12-13 (`tools/make_app_icon.py`).
5. **Device test on iPhone.** Android passed on the emulator; see §0.
6. **Review list from content round 2.** The helpers marked these as less certain. They are the first ones for the instructor to check.
   - **Sweden, cited as "Allmän trafiksäkerhetskunskap"** (driving advice, not law): 58 questions. Run `grep -n "Allmän trafiksäkerhetskunskap" content/se/rules/*.md` to list them. The instructor should confirm each one or give it a source.
   - **Sweden, a reading or inference of the law:** rw-44, rw-70, rw-88, vu-35, vu-36, vu-61, ma-10, ma-44, li-40, pl-50, ve-52, ve-56, pa-50, pa-53, lc-27, al-49.
   - **Sweden, based on guidance pages or Svenska Röda Korset:** ac-37, ac-39, en-17, en-20, en-35, en-40, pl-54, pl-55, li-20, li-21, li-27, li-28.
   - **Denmark, a reading of the law:** rw-45, rw-62, rw-70, vu-58, ra-13, mk-17, mk-37, mk-38, mk-54, pl-50, li-36, li-37, li-48, mw-34, pa-54, lc-57, en-31, al-23.
   - **Denmark, based only on guidance pages:** al-35, al-36, sa-26, sa-45, ve-23, ve-24, ve-38, ve-48, ve-51, sp-44, ac-25 to ac-27 (the CPR rate differs between sundhed.dk pages).
   - **Kørekortbekendtgørelsen:** the BEK 1239/2026 we cite only takes effect on 1 Feb 2027. Until then BEK 718/2026 applies. The paragraphs we cite read the same in both. The guide links to 1239.
   - **Not covered:** Danish police hand signals (BEK 251/1955 could not be read), electric-car fire and tunnel procedures (no authority page found).
   - **Finland:**
     - 88 questions cite "Yleinen …" (general driving, technical or first-aid guidance, not law). List them with `grep -n "S: Yleinen" content/fi/rules/*.md`.
     - Every question needs a native check in both Finnish and Swedish; Claude wrote all three languages.
     - Left out because no reliable source was found: inspection (katsastus) intervals, the breath-test section of the Police Act, the 60 km/h limit for an unbraked trailer, whether the 2026 under-18 B-licence rules are in force, and the automatic-gearbox restriction (it changes in 2027).

## Content pipeline

```
content/<cc>/country.json     exam format, languages, topic names
content/<cc>/signs.tsv        sign code, Commons file, name + meaning in both languages
content/<cc>/rules/*.md       rule questions (format below)
content/<cc>/guide.md         licence steps (T: title, <lang>: body lines, L: link, --- between steps)
```

```bash
python3 -I tools/fetch_sign_images.py dk   # downloads the sign images (public domain / CC0 only) + IMAGE_CREDITS.md
python3 -I tools/check_content.py dk       # give-aways, repeats, parse errors (writes nothing)
python3 -I tools/build_content.py dk       # validates and writes composeResources/files/dk/bank.json
```

Rule question format:

```
## <id>
I: <sign code>            (optional: shows that sign's image)
Q: <native> || <English>
+ right answer            (two or more + lines = multi-select)
- wrong answer
E: explanation
S: source paragraph
---
```

Rules that are no longer in force are **kept** as "General knowledge" questions that explain the change. For example, Denmark's 0.5 limit for new drivers before 1 July 2025, and the old 17-year trial scheme that required a companion at all times.

## Legal basis

- Law texts are free to reuse: Sweden under URL 9 §, Denmark under ophavsretsloven § 9, Finland under tekijänoikeuslaki 9 §.
- Commercial question banks are protected by copyright and the database right. **Never copy or scrape them.**
- Sign images come from Wikimedia Commons, public domain or CC0 only. See `content/<cc>/IMAGE_CREDITS.md`.

Danish sources:
- Færdselsloven (LBK 118/2026)
- Bekendtgørelse om vejafmærkning (BEK 425/2023)
- Kørekortbekendtgørelsen (BEK 1239/2026)
- Færdselsstyrelsen's news of 14/04/2026 on the theory test
- The older LBK 1312/2024, used only for the "general knowledge" questions on old rules

Finnish sources:
- Tieliikennelaki (729/2018), with its annexes (liite 3 signs, liite 4 road markings), Finlex
- Ajokorttilaki (386/2011), Finlex
