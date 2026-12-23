package com.drivetheory.app.ui.strings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

object DeStrings : UiStrings {
    override val languageCode = "de"

    override val appName = "Drive Theory"
    override val chooseCountryTitle = "Wo machst du deine Prüfung?"
    override val chooseCountryBody = "Wähle ein Land. Du kannst jederzeit zwischen seinen Sprachen und Englisch wechseln."
    override fun countryName(country: Country) = when (country) {
        Country.SE -> "Schweden"
        Country.DK -> "Dänemark"
        Country.FI -> "Finnland"
        Country.DE -> "Deutschland"
        Country.NO -> "Norwegen"
        Country.FR -> "Frankreich"
    }
    override fun upcomingCountryName(code: String) = when (code) {
        "pl" -> "Polen"
        "nl" -> "Niederlande"
        "es" -> "Spanien"
        "it" -> "Italien"
        else -> code.uppercase()
    }
    override val comingSoon = "Bald verfügbar"
    override val yourCountry = "Dein Land"
    override fun languageName(code: String) =
        languageNameIn(code, sv = "Schwedisch", da = "Dänisch", fi = "Finnisch", de = "Deutsch", nb = "Norwegisch", fr = "Französisch", en = "Englisch")
    override val language = "Sprache"
    override val country = "Land"

    override val homeGreeting = "Auf geht's zum Führerschein"
    override val yourProgress = "Dein Fortschritt"
    override fun answeredOf(answered: Int, total: Int) = "$answered von $total Fragen beantwortet"
    override fun mistakesCount(count: Int) = if (count == 1) "1 Fehler zum Wiederholen" else "$count Fehler zum Wiederholen"
    override fun lastExam(score: Int, total: Int, passed: Boolean) =
        "Letzte Prüfungssimulation: $score/$total – ${if (passed) "bestanden" else "nicht bestanden"}"
    override val noExamYet = "Noch keine Prüfungssimulation"
    override val readyMeterLabel = "bereit"

    override val practiceByTopic = "Nach Themen üben"
    override val practiceByTopicBody = "Verkehrszeichen, Vorfahrt, Geschwindigkeit, Parken und mehr"
    override val mockExam = "Prüfungssimulation"
    override fun mockExamBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions Fragen · $minutes Min. · bestanden mit $passMark"
    override fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int) =
        "$questions Fragen · höchstens $maxErrorPoints Fehlerpunkte"
    override val myMistakes = "Meine Fehler"
    override fun myMistakesBody(count: Int) = if (count == 0) "Nichts zu wiederholen – super!" else "$count zum erneuten Versuch"
    override val quickPractice = "Schnell üben"
    override fun quickPracticeBody(count: Int) = "$count zufällige Fragen"
    override val roadSigns = "Verkehrszeichen"
    override val roadSignsBody = "Jedes Zeichen mit seiner Bedeutung"
    override val signQuiz = "Zeichen-Quiz"
    override val licenceSteps = "So bekommst du den Führerschein"
    override val licenceStepsBody = "Schritt für Schritt, vom Antrag bis zum Führerschein"
    override val settings = "Einstellungen"

    override val topics = "Themen"
    override fun topicProgress(correct: Int, total: Int) = "$correct / $total richtig"

    override fun questionOf(index: Int, total: Int) = "Frage $index von $total"
    override fun questionPoints(points: Int) = "$points Punkte"
    override val next = "Weiter"
    override val finish = "Fertig"
    override val check = "Prüfen"
    override val selectAll = "Alle zutreffenden Antworten wählen"
    override val correct = "Richtig!"
    override val wrong = "Nicht ganz"
    override val correctCheers = listOf("Richtig!", "Genau!", "Sitzt!", "Super!", "Völlig richtig!")
    override val wrongNudges = listOf("Nicht ganz", "Fast – lies, warum", "Besser jetzt lernen als in der Prüfung")
    override val explanation = "Warum"
    override fun source(text: String) = "Quelle: $text"
    override fun streak(count: Int) = "$count in Folge"
    override val sessionDone = "Runde geschafft"
    override fun sessionScore(correct: Int, total: Int) = "Du hast $correct von $total richtig"
    override val practiceAgain = "Noch einmal üben"
    override val backHome = "Zur Startseite"
    override val noMistakes = "Keine Fehler zum Wiederholen. Weiter so!"
    override val noQuestions = "Hier gibt es noch keine Fragen."

    override val examIntroTitle = "Theorieprüfung simulieren"
    override fun examIntroBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions Fragen in $minutes Minuten. Zum Bestehen brauchst du $passMark richtige Antworten. " +
            "Die Lösungen siehst du am Ende."
    override fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int) =
        "$questions Fragen wie in der echten Prüfung. Jede Frage zählt 2 bis 5 Punkte. Du bestehst mit höchstens " +
            "$maxErrorPoints Fehlerpunkten, aber nicht mit zwei falschen 5-Punkte-Fragen. Die echte Prüfung hat kein " +
            "festes Zeitlimit; hier läuft die Uhr $minutes Minuten. Die Lösungen siehst du am Ende."
    override val startExam = "Prüfung starten"
    override fun timeLeft(time: String) = "noch $time"
    override val previous = "Zurück"
    override val submit = "Abgeben"
    override val submitConfirmTitle = "Prüfung abgeben?"
    override fun submitConfirmBody(unanswered: Int) =
        when (unanswered) {
            0 -> "Du hast alle Fragen beantwortet."
            1 -> "1 Frage ist unbeantwortet und zählt als falsch."
            else -> "$unanswered Fragen sind unbeantwortet und zählen als falsch."
        }
    override val cancel = "Abbrechen"
    override val passed = "Bestanden!"
    override val failed = "Diesmal nicht bestanden"
    override fun examScore(score: Int, total: Int, passMark: Int) = "$score von $total richtig (Grenze $passMark)"
    override fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int) =
        "$errorPoints Fehlerpunkte (erlaubt: höchstens $maxErrorPoints, keine zwei falschen 5-Punkte-Fragen)"
    override val reviewMistakes = "Fehler ansehen"
    override val yourAnswer = "Deine Antwort"
    override val rightAnswer = "Richtige Antwort"
    override val notAnswered = "Nicht beantwortet"
    override val timeUp = "Die Zeit ist um"
    override val questionGrid = "Fragen"

    override val signsSearchHint = "Zeichen suchen"
    override val signDetails = "Zeichen"
    override val close = "Schließen"

    override val guideTitle = "So bekommst du den Führerschein"
    override val guideIntro = "Die offiziellen Schritte. Regeln ändern sich – prüfe immer die Seite der Behörde, bevor du etwas buchst."
    override val openOfficialPage = "Offizielle Seite öffnen"

    override val resetProgress = "Fortschritt zurücksetzen"
    override val resetProgressBody = "Damit werden deine Antworten und Prüfungsergebnisse für dieses Land auf diesem Gerät gelöscht."
    override val reset = "Zurücksetzen"
    override val about = "Über die App"
    override val aboutBody = "Die Fragen sind nach den Verkehrsgesetzen und den amtlichen Vorschriften zu Verkehrszeichen geschrieben. " +
        "Es sind nicht die Fragen des amtlichen Fragenkatalogs. Die App gehört zu keiner Behörde. Prüfe immer die offiziellen Quellen."
    override val imageCredits =
        "Bilder der Verkehrszeichen: Wikimedia Commons. Schwedische, dänische, finnische, deutsche und norwegische Zeichen: gemeinfrei. Französische Zeichen: CC BY-SA 3.0 oder 4.0 (creativecommons.org/licenses/by-sa/4.0), von Roulex 45, Bertrand Grondin, Kilyann Le Hen, Gigillo83, Ryse93, Mathgb und Jcrovetti, in PNG umgewandelt; vollständige Liste in content/fr/IMAGE_CREDITS.md im Quellcode. Schriften: Baloo 2 und Nunito (SIL Open Font License)."

    override val loading = "Wird geladen…"
    override val contentMissing = "Die Fragen für dieses Land sind noch nicht verfügbar."

    override val leaveExamTitle = "Prüfung verlassen?"
    override val leaveExamBody = "Deine Antworten gehen verloren und die Prüfung wird nicht gespeichert."
    override val leaveExam = "Verlassen"

    override val back = "Zurück"

    override val appearance = "Darstellung"
    override fun themeName(theme: ThemeMode) = when (theme) {
        ThemeMode.SYSTEM -> "Wie das Handy"
        ThemeMode.LIGHT -> "Hell"
        ThemeMode.DARK -> "Dunkel"
    }

    override val testDate = "Prüfungstermin"
    override val testDateNotSet = "Nicht gesetzt – trag ihn ein, dann siehst du einen Countdown auf der Startseite und im Widget"
    override val removeTestDate = "Termin entfernen"
    override val ok = "OK"
    override fun daysToTest(days: Int) = when (days) {
        0 -> "Heute ist Prüfungstag – viel Erfolg!"
        1 -> "Noch 1 Tag bis zur Prüfung"
        else -> "Noch $days Tage bis zur Prüfung"
    }
    override fun formatDate(date: LocalDate) =
        "${date.day}. ${listOf("Januar", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember")[date.month.ordinal]} ${date.year}"
    override val widgetPickCountry = "Öffne die App und wähle dein Land"
    override val widgetSetTestDate = "Trag deinen Prüfungstermin in den Einstellungen ein"

    override val drives = "Mitfahren"
    override val drivesBody = "Sieh dir eine Fahrt an und antworte an jedem Halt"
    override val drivesIntro = "Du sitzt am Steuer. Die Fahrt hält an, wenn auf der Straße etwas passiert – antworte, dann geht es weiter."
    override fun driveMeta(minutes: Int, stops: Int) = "Etwa $minutes Min. · ${if (stops == 1) "1 Halt" else "$stops Halte"}"
    override fun driveRight(right: Int, total: Int) = "$right von $total Fragen richtig"
    override val driveWatch = "Achte auf die Straße. Die Fahrt hält an, wenn etwas passiert."
    override fun driveStop(index: Int, total: Int) = "Halt $index von $total"
    override val driveWhatNow = "Was jetzt?"
    override val driveOn = "Weiterfahren"
    override val driveDone = "Du bist angekommen"
    override fun driveScore(right: Int, total: Int) = "$right von $total richtig auf dieser Fahrt"
    override val driveAgain = "Noch einmal fahren"
    override val play = "Abspielen"
    override val pause = "Pause"
    override val restart = "Von vorn"
    override val noDrives = "Für dieses Land gibt es noch keine Fahrten."
    override val driveScene = "Die Straße vor dir"
}
