# Drive Theory — handover

KMP app (Android + iOS, Compose Multiplatform) for practising the category B theory test in **Sweden (sv/en)**, **Denmark (da/en)**, **Finland (fi/sv/en)** and **Germany (de/en)**. No login, no backend: each country's questions ship inside the app as `composeResources/files/<cc>/bank.json`.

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
8. ✅ **Drives** (2026-12-19, UNCOMMITTED). Home → "Drive along" / "Kør med" / "Kör med" / "Ajotilanteet". Why: the real tests are built on traffic-scene pictures, and the app only had sign images.
   - The user watches a drive from the driver's seat. It pauses at each stop and asks questions from the bank ("What now?"), then drives on. Answers count in progress like any other answer.
   - Drawn in code, with no video and no photos: a pseudo-3D road on a Compose Canvas (`ui/drive/DriveRenderer.kt`), with country looks (yellow centre line in FI, forest in SE and FI, fields and hedges in DK) and day, dusk or snow.
   - The drives are scripts in `content/<cc>/drives/*.md`, built into `bank.json` (`"drives"`). The format, the checks and staging tips are in **`content/DRIVES.md`**.
   - Six drives, two per country:
     - **DK**: town (7 stops); dusk country road, level crossing and motorway (7 stops).
     - **SE**: town (7 stops); forest road with an elk, level crossing and motorway (8 stops).
     - **FI**: town (6 stops); snowy Lapland road with reindeer, an oncoming ambulance and a level crossing (7 stops).
     - 42 stops and 61 questions in all.
   - Code: `domain/model/Drive.kt`, `domain/drive/DriveTimeline.kt` (the whole drive is simulated up front: our speed, actors, lights, barriers), `data/dto/DriveDto.kt`, `data/mapper/DriveMapper.kt`, `ui/drive/` (list, player, renderer, looks), `DrivesRoute`/`DriveRoute`.
   - Tests: `BundledDrivesTest` drives every drive and fails on a collision, a red light, a barrier or a stop that is never reached. 55 unit tests pass, iOS Kotlin compiles, and the rest of each `bank.json` is byte-for-byte unchanged.
   - Checked on the Pixel_9a emulator: all DK stops played through to the end screen, plus the main SE and FI scenes, in Danish and English. Not yet run on the A26 or an iPhone.
   - Open: a native speaker should read the new drive titles and descriptions in Danish, Swedish and Finnish, and an instructor should review the scenes. More drives can be added as scripts without any code.
   - The user commits and pushes this work themselves ("NO I WILL DO IT"). Don't commit or push it.
   - **2026-12-20, the user: "WE WILL ADD MORE VIDEOS .. THEY ARE VERY LESS", then "make all types of videos ... so we can have a lot of content in all the countries and all types of preparations could be done by the users".** That second message is the go-ahead for the new drawing code as well.
     - ✅ Round 1, script only, UNCOMMITTED: 12 new drives, 4 per country, so 6 per country and 18 in all.
       - `03_junctions`: main/priority road, give way, the right-hand rule, a stop sign with edging forward, lights switched off (DK, FI) or flashing amber (SE).
       - `04_tractor` / FI `04_dusk`: a cyclist with an oncoming car, a tractor, overtaking, an oncoming overtaker (SE, FI), a car pulling out (DK), deer (FI), a pedestrian and an ambulance from behind.
       - `05_motorway_snow` (DK, SE) / FI `05_motorway`: a queue, an emergency corridor (DK, FI), the end of the motorway, a slide-out (DK), an oncoming lorry and ambulance (SE), following distance (FI).
       - `06_school`: a pedestrian street (DK), a walking-pace zone (SE) or a living street (FI), children, a school bus, a play street (DK), an ice-cream van (FI).
     - Checks: `check_content` exits 0 for all three, the rest of each `bank.json` is unchanged against HEAD, and 55 unit tests pass (BundledDrivesTest included).
     - `tools/drive_sim.py <cc> [id]`: a Python copy of `DriveTimeline` plus the test's checks, for tuning a script in a second without Gradle. Gradle stays the final check.
     - Content defect found, NOT fixed: DK `mw-37` says the E41 sign shows 60, but its picture shows 40 and a left bend.
     - ✅ Round 2, 2026-12-20, UNCOMMITTED: new drawing code plus 16 drives that use it (DK 5, SE 6, FI 5), so 34 drives in all (DK 11, SE 12, FI 11; 251 stops, 293 questions).
       - New in the drawing code: `W: night | rain | fog`, main/dipped beam (`beam`), road works with cones (`works`), tunnels (`tunnel`), tram rails and wires (`tramway`, `junction ... tram=yes`, actor `tram`), roundabouts as approach scenes before a `cut` (`roundabout`), actor flags `reflector` and `beacon`, and long vehicles drawn with their side wall. Old drives keep the same JSON; the long-vehicle side wall changes how oncoming buses and lorries look in them too. The syntax is in `content/DRIVES.md`.
       - DK: `07_night`, `08_rain` (motorway and tunnel), `09_fog`, `10_roadworks` (and a works tractor on the motorway), `11_city` (light rail, roundabout).
       - SE: `07_night` (elk, stop sign), `08_rain` (motorway), `09_fog` (queue), `10_roadworks`, `11_tunnel` (queue in the tunnel), `12_city` (trams, roundabout).
       - FI: `07_night` (elk, lit village street), `08_rain` (motorway), `09_fog` (road works), `10_tunnel` (queue in the tunnel), `11_city` (trams, passengers at a stop, roundabout).
       - Checks: `check_content` exits 0 for all three, `drive_sim.py` is clean for all three, the rest of each `bank.json` is unchanged against HEAD (only `"drives"` differs), 55 unit tests pass, iOS Kotlin compiles.
       - Every stop was looked at as a still frame from `DriveFramesPreview` (an iOS test that draws the stops into PNGs on a simulator, no app; usage in `content/DRIVES.md`). Not played on a phone or an emulator.
       - Content defects found, NOT fixed: FI `mk-01`/`mk-05` say the centre line is white, but FI drives draw it yellow; DK `C55.png` shows 60, so no 80 km/h sign could be shown with `sp-55`.
     - Start with `content/DRIVES.md`: the format, events, actors, checks and staging tips.
     - Copy an existing script in `content/<cc>/drives/` as the pattern.
     - Pick questions that no drive uses yet: grep `content/<cc>/drives/` for question ids.
     - For each new drive: `drive_sim.py <cc> <id>` while staging, then `check_content.py <cc>`, `build_content.py <cc>` and `./gradlew :composeApp:testDebugUnitTest --rerun`.
     - Use the Pixel_9a emulator only if the user allows it again for that task.
     - Ideas still open: bus lane, parking, a ferry queue (DK), a motorway exit, a turning tram (needs curved actor paths). The car itself can only drive straight on, so turns stay approach scenes before a `cut`.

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

9. ✅ **Germany** (2026-12-21, UNCOMMITTED). The user: "lets ccreate the german theory,,, videos... and everything.. in settings also... add fourth language preparation...". Written without helper agents.
   - Languages: German and English only. The real test is also offered in foreign languages (FeV Anlage 7, Nr. 1.3); those are not included.
   - Exam: 30 questions scored in error points. Each question is worth 2 to 5 points; you pass with at most 10, but two wrong 5-point questions fail.
     - Code: `ExamRules.maxErrorPoints`, `Question.points`, and an error-point branch in `GradeExamUseCase`.
     - Points come per topic from `content/de/country.json` (`points`), or per question from a `P:` line in the rule files. The values are our own; the official catalogue's points are not used.
     - The practice clock is 45 minutes. The regulation sets no time limit.
   - Bank: **1,017 questions**: 239 generated sign questions (177 signs, plus 62 reverse questions) and 778 rule questions in 18 topics (`content/de/rules/01…18_*.md`), plus a 10-step licence guide (`content/de/guide.md`).
     - The checker reports 0 give-aways and 0 repeats. The right answer is the longest option in 23% of questions.
     - Sign images: 177 from Wikimedia Commons, public domain (`content/de/IMAGE_CREDITS.md`). Dropped because no free image was found: 315, 394, 450, 620-40.
     - Fixed on the way: the meaning of Zeichen 630 in `signs.tsv`. It is for trailers and vehicles over 3.5 t halting in town (StVO § 17 Abs. 4, § 43 Abs. 4), not outside town.
   - Drives: 9 drives in `content/de/drives/`, with 63 stops and 71 questions.
     - Town; junctions (306/205/206/307/102, flashing amber); country road (deer, Baken and barriers, joining the Autobahn).
     - Autobahn (tunnel, queue, Rettungsgasse with an ambulance, exit); night; fog; rain; road works (208, an obstacle on our side).
     - City (a tram stop without an island, overtaking a tram, a roundabout with 215 + 205).
     - `drive_sim.py de` is clean. Every stop was looked at as a still frame from `DriveFramesPreview`; none was played on a phone.
   - App: `Country.DE` 🇩🇪 in the country picker and in Settings, German UI texts (`DeStrings.kt`, drives = "Mitfahren"), and error points on the exam screen.
   - Fixed during this work (the user's bug report): signs that a drive asks about were too small or blurry. They are now drawn 1.6× larger with high filter quality (`DriveRenderer.kt`, `FEATURED_SIGN`).
   - Checks:
     - `check_content.py de` exits 0.
     - The se/dk/fi `bank.json` files are not changed by this work.
     - 55 unit tests pass (`BundledBankContentTest` checks the 1,000 minimum and the points) and the iOS test binary links. Both were run in a scratch copy without the `Country.NO` lines (see the build note).
   - **Build note (resolved 2026-12-22):** the `Country.NO` entry and 🇳🇴 flag that appeared on 2026-12-21 broke the build. They are now part of item 10, with the native language `nb` and every `when (country)` branch, and the build is green again.
   - Open: a native speaker and a driving instructor must review it. The review list is under "Open before any store release".
   - The user commits and pushes this work themselves. Don't commit or push it.

10. 🚧 **Norway, Poland, France** (Norway and France done, Poland deferred; started 2026-12-22, UNCOMMITTED, on `feature/adding_german_language_and_videos`). The user: "add normway and poland and france... all three at once with same things". Decided with the user: Norwegian Bokmål + English, Polish + English, French + English; Poland gets a per-question timer like the real test; written without helper agents, one country after another (Norway, then France, then Poland). The user commits.
   - A country's `Country` enum entry is added only once its content is complete, because the tests loop over `Country.entries` (1,000-question minimum, drives).
   - ✅ **Norway** (language code `nb`, country code `no`), done 2026-12-22:
     - Sources downloaded from Lovdata (December 2026): trafikkreglene, skiltforskriften, vegtrafikkloven, førerkortforskriften, trafikkopplæringsforskriften, forskrift om bruk av kjøretøy, verneutstyrforskriften, prikkforskriften, the handheld-phone regulation (FOR-1999-12-17-1309). Laws are free to reuse under åndsverkloven § 14. Never copy Statens vegvesen's question bank.
     - Exam: 45 questions, 90 minutes, pass with 38 right (at most 7 wrong). At most 8 sign questions per exam.
     - Content:
       - `content/no/country.json`: 19 topics. `hazard` was added after `tunnel`.
       - `signs.tsv`: 143 signs, all images PD/CC0.
       - 22 rule files (`01_right_of_way.md` … `22_speed_more.md`): 803 written questions. `check_content.py no` reports 0 errors, LONG, SHORT or REPEAT, and the right answer is the longest in 24% of them.
       - Generated sign questions bring the bank to **1,005**.
       - `guide.md`: 7 steps, linking Lovdata.
     - 9 drives in `content/no/drives/`: town, junctions, country (moose, level crossing, motorway merge), motorway (tunnel, queue, ambulance), night, fog, rain, roadworks, tunnel (emergency phone/exit, standing queue). They are adapted from the de/fi drives with Norwegian signs and questions. `drive_sim.py no` exits 0, with 62 stops and 70 questions.
     - Tools: `fetch_sign_images.py` and `build_content.py` (REVERSE/SIGN_Q/SIGN_SOURCE/SIGN_LAW for `no`). `build_content.py` also gained a second fallback for sign distractors in numbered sign groups. Rebuilding se/dk/fi/de with it changes no bytes.
     - App:
       - `Country.NO("no", "nb")` with the 🇳🇴 flag.
       - `NbStrings.kt` (Bokmål UI) and `stringsFor("nb")`.
       - `languageNameIn(..., nb = ...)` and `countryName(NO)` in every strings file.
       - `SceneLook` NO: yellow centre line, red houses, forest with birches.
     - Checks: 55 unit tests pass (`testDebugUnitTest --rerun`, with Norway in every `Country.entries` loop) and `compileKotlinIosSimulatorArm64` passes.
     - Open: a native speaker and a driving instructor must review it.
   - ✅ **France** (language and country code `fr`), done 2026-12-23:
     - Sources: the Code de la route (Légifrance XML, edition of 26 November 2026), the arrêté of 24 November 1967 and the IISR (parts 2-5 and 8) for signs. Official texts are free to reuse. Never copy an ETG question bank.
     - Exam: 40 questions, pass with 35 right; the app gives 30 minutes. At most 8 sign questions per exam.
     - Content:
       - `content/fr/country.json`: 19 topics.
       - `signs.tsv`: 145 signs. Most drawings on Commons are CC BY-SA 3.0/4.0, used under that licence: author and licence per sign in `content/fr/IMAGE_CREDITS.md`, and the authors are named in every language's `imageCredits` (Settings > About).
       - 24 rule files (`01_right_of_way.md` … `24_journey.md`): 809 written questions. `check_content.py fr` reports 0 errors, LONG, SHORT or REPEAT, and the right answer is the longest in 29% of them.
       - Generated sign questions bring the bank to **1,018**.
       - `guide.md`: 7 steps (ASSR2/ASR, learning from 15/16, accompanied driving, the code, the driving test from 17, the probationary licence and points, the new-driver rules), linking Légifrance.
     - 9 drives in `content/fr/drives/`: town, junctions, country (deer, level crossing with barriers, motorway merge), autoroute (tunnel, queue, ambulance), night, fog, rain, roadworks, city (trams, roundabout). They are the German drives with French signs and questions; the traffic lights have no red+amber phase, and the junctions scene has a junction with no sign at all (priorité à droite). `drive_sim.py fr` exits 0, with 61 stops and 69 questions. Five questions were added or reworded to fit a scene: pr-20, pr-21, jo-37 (new), jo-12 (now a deer), ra-19 (passengers crossing between a tram and the pavement).
     - App:
       - `Country.FR("fr", "fr")` with the 🇫🇷 flag.
       - `FrStrings.kt` (French UI, "vous") and `stringsFor("fr")`.
       - `languageNameIn(..., fr = ...)` and `countryName(FR)` in every strings file.
       - `SceneLook` FR: white centre line, stone façades, terracotta roofs, open fields.
     - Checks: 55 unit tests pass (`testDebugUnitTest --rerun`, with France in every `Country.entries` loop) and `compileKotlinIosSimulatorArm64` passes.
     - Open: a native speaker and a driving instructor must review it. The `imageCredits` text points to `content/fr/IMAGE_CREDITS.md` "of the source code"; a link to the repository would make that list easier to find.
   - ⏸️ **Poland**: deferred until the user asks ("whne this country is odne we will stop ... and we will add next country later").
   - 🎨 **UI revamp, 2026-12-23** (same branch, uncommitted):
     - Home: a two-column staggered grid of tiles, each dropping and fading in (`Modifier.dropInEntrance` in `ui/common/Motion.kt`), with a gradient settings badge and no language toggle.
     - Every top bar shows a colour-changing car driving across it (`ui/common/DrivingCarTitle.kt`); the screen title is its screen-reader label.
     - Settings redesigned in `ui/settings/SettingsComponents.kt`: header, section cards, country tiles, a sliding language selector, theme tiles, a test-date card and a reset card.
     - First screen (country picker): it scrolls; cards fly in one by one and shatter when one is picked; Poland, the Netherlands, Spain and Italy show as faded "coming soon" cards (`UpcomingCountries` in `CountryScreen.kt`, names via `upcomingCountryName`, label `comingSoon`).
     - The first screen puts the country the phone points to on top, with "📍 Your country" and an outline (`rememberPhoneCountryCodes()` in `ui/country/PhoneCountry*.kt`). Android reads the SIM's country, then the network's, then the region setting; iOS reads the region setting. There's no location permission and nothing is chosen for the user. A phone from a coming-soon country (Poland, the Netherlands, Spain, Italy) gets that card on top.
     - Fonts: Baloo 2 for headings and Nunito for the rest (`ui/theme/Theme.kt`), static weights cut to Latin (Nordic, German, French and Polish letters) in `composeResources/font/`, SIL OFL licences in `composeResources/files/licenses/`.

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
   - **Germany:**
     - 27 questions cite "Faustformel der Fahrschulausbildung" (the driving-school rules of thumb for reaction and braking distance), not law. List them with `grep -n Faustformel content/de/rules/*.md`.
     - 4 questions rest on case law, marked "(Rechtsprechung)": the 0.3, 1.1 and 1.6 per mille limits for StGB § 316, and Zeichen 325.1.
     - 12 first-aid questions cite "FeV § 19 (Erste Hilfe)": general first-aid teaching, not law text.
     - `sg-56` says "Anlieger frei" lets visitors in. That is the usual reading; check it.
     - The point values (2 to 5) are our own choice per topic and question.
     - Every question needs a native check in German, and the English needs a check too.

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

- Law texts are free to reuse: Sweden under URL 9 §, Denmark under ophavsretsloven § 9, Finland under tekijänoikeuslaki 9 §, Germany under UrhG § 5 Abs. 1 (amtliche Werke).
- Germany's official question catalogue (amtlicher Fragenkatalog, TÜV | DEKRA arge tp 21) is protected. **Never copy it.** The German questions were written from the law texts.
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

German sources (as published on gesetze-im-internet.de in December 2026):
- Straßenverkehrs-Ordnung (StVO 2013) with Anlagen 1-4
- Straßenverkehrsgesetz (StVG), including §§ 2a, 4, 24a, 24c, 29
- Fahrerlaubnis-Verordnung (FeV), including Anlagen 7, 9 and 12
- Bußgeldkatalog-Verordnung (BKatV)
- Straßenverkehrs-Zulassungs-Ordnung (StVZO) §§ 29, 31, 31b, 35h, 36, 53a, 57
- Strafgesetzbuch (StGB) §§ 44, 69, 142, 315c, 316, 323c
- Fahrschüler-Ausbildungsordnung (FahrschAusbO) and Elektrokleinstfahrzeuge-Verordnung (eKFV)
