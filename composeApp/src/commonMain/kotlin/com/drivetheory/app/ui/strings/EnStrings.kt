package com.drivetheory.app.ui.strings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

object EnStrings : UiStrings {
    override val languageCode = "en"

    override val appName = "Drive Theory"
    override val chooseCountryTitle = "Where are you taking your test?"
    override val chooseCountryBody = "Pick a country. You can switch between its languages and English at any time."
    override fun countryName(country: Country) = when (country) {
        Country.SE -> "Sweden"
        Country.DK -> "Denmark"
        Country.FI -> "Finland"
        Country.DE -> "Germany"
        Country.NO -> "Norway"
        Country.FR -> "France"
    }
    override fun upcomingCountryName(code: String) = when (code) {
        "pl" -> "Poland"
        "nl" -> "Netherlands"
        "es" -> "Spain"
        "it" -> "Italy"
        else -> code.uppercase()
    }
    override val comingSoon = "Coming soon"
    override val yourCountry = "Your country"
    override fun languageName(code: String) = languageNameIn(code, sv = "Swedish", da = "Danish", fi = "Finnish", de = "German", nb = "Norwegian", fr = "French", en = "English")
    override val language = "Language"
    override val country = "Country"

    override val homeGreeting = "Let's get you road-ready"
    override val yourProgress = "Your progress"
    override fun answeredOf(answered: Int, total: Int) = "$answered of $total questions answered"
    override fun mistakesCount(count: Int) = if (count == 1) "1 mistake to review" else "$count mistakes to review"
    override fun lastExam(score: Int, total: Int, passed: Boolean) =
        "Last mock test: $score/$total – ${if (passed) "passed" else "not passed"}"
    override val noExamYet = "No mock test yet"
    override val readyMeterLabel = "ready"

    override val practiceByTopic = "Practise by topic"
    override val practiceByTopicBody = "Signs, right of way, speed, parking and more"
    override val mockExam = "Mock test"
    override fun mockExamBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions questions · $minutes min · pass with $passMark"
    override fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int) =
        "$questions questions · at most $maxErrorPoints error points"
    override val myMistakes = "My mistakes"
    override fun myMistakesBody(count: Int) = if (count == 0) "Nothing to review – nice!" else "$count to try again"
    override val quickPractice = "Quick practice"
    override fun quickPracticeBody(count: Int) = "$count random questions"
    override val roadSigns = "Road signs"
    override val roadSignsBody = "Every sign with its meaning"
    override val signQuiz = "Sign quiz"
    override val licenceSteps = "How to get your licence"
    override val licenceStepsBody = "Step by step, from permit to licence"
    override val settings = "Settings"

    override val topics = "Topics"
    override fun topicProgress(correct: Int, total: Int) = "$correct / $total correct"

    override fun questionOf(index: Int, total: Int) = "Question $index of $total"
    override fun questionPoints(points: Int) = "$points points"
    override val next = "Next"
    override val finish = "Finish"
    override val check = "Check"
    override val selectAll = "Select all that apply"
    override val correct = "Correct!"
    override val wrong = "Not quite"
    override val correctCheers = listOf("Correct!", "Spot on!", "Nailed it!", "Great!", "Exactly right!")
    override val wrongNudges = listOf("Not quite", "Almost – read why", "Good to learn now, not on the test")
    override val explanation = "Why"
    override fun source(text: String) = "Source: $text"
    override fun streak(count: Int) = "$count in a row"
    override val sessionDone = "Session complete"
    override fun sessionScore(correct: Int, total: Int) = "You got $correct of $total right"
    override val practiceAgain = "Practise again"
    override val backHome = "Back to home"
    override val noMistakes = "No mistakes to review. Keep practising!"
    override val noQuestions = "No questions here yet."

    override val examIntroTitle = "Mock theory test"
    override fun examIntroBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions questions in $minutes minutes, like the real test. You need $passMark correct to pass. " +
            "You get the answers at the end."
    override fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int) =
        "$questions questions, like the real test. Each question is worth 2 to 5 points. You pass with at most " +
            "$maxErrorPoints error points, but not with two wrong 5-point questions. The real test has no fixed time limit; " +
            "here the clock runs for $minutes minutes. You get the answers at the end."
    override val startExam = "Start test"
    override fun timeLeft(time: String) = "$time left"
    override val previous = "Previous"
    override val submit = "Submit"
    override val submitConfirmTitle = "Submit the test?"
    override fun submitConfirmBody(unanswered: Int) =
        when (unanswered) {
            0 -> "You have answered every question."
            1 -> "1 question is unanswered and counts as wrong."
            else -> "$unanswered questions are unanswered and count as wrong."
        }
    override val cancel = "Cancel"
    override val passed = "Passed!"
    override val failed = "Not passed this time"
    override fun examScore(score: Int, total: Int, passMark: Int) = "$score of $total correct (pass mark $passMark)"
    override fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int) =
        "$errorPoints error points (allowed: at most $maxErrorPoints, and no two wrong 5-point questions)"
    override val reviewMistakes = "Review your mistakes"
    override val yourAnswer = "Your answer"
    override val rightAnswer = "Right answer"
    override val notAnswered = "Not answered"
    override val timeUp = "Time is up"
    override val questionGrid = "Questions"

    override val signsSearchHint = "Search signs"
    override val signDetails = "Sign"
    override val close = "Close"

    override val guideTitle = "How to get your licence"
    override val guideIntro = "The official steps. Rules change – always check the authority's page before you book."
    override val openOfficialPage = "Open official page"

    override val resetProgress = "Reset progress"
    override val resetProgressBody = "This deletes your answers and mock-test results for this country on this device."
    override val reset = "Reset"
    override val about = "About"
    override val aboutBody = "Questions are written from the traffic laws and the official road-sign regulations. " +
        "This app is not affiliated with any authority. Always check the official sources."
    override val imageCredits =
        "Road-sign images: Wikimedia Commons. Swedish, Danish, Finnish, German and Norwegian signs: public domain. French sign drawings: CC BY-SA 3.0 or 4.0 (creativecommons.org/licenses/by-sa/4.0), by Roulex 45, Bertrand Grondin, Kilyann Le Hen, Gigillo83, Ryse93, Mathgb and Jcrovetti, converted to PNG; full list in content/fr/IMAGE_CREDITS.md of the source code. Fonts: Baloo 2 and Nunito (SIL Open Font License)."

    override val loading = "Loading…"
    override val contentMissing = "The questions for this country are not available yet."

    override val leaveExamTitle = "Leave the test?"
    override val leaveExamBody = "Your answers will be lost and the test will not be saved."
    override val leaveExam = "Leave"

    override val back = "Back"

    override val appearance = "Appearance"
    override fun themeName(theme: ThemeMode) = when (theme) {
        ThemeMode.SYSTEM -> "Same as phone"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }

    override val testDate = "Test date"
    override val testDateNotSet = "Not set – add it to see a countdown on Home and in the widget"
    override val removeTestDate = "Remove date"
    override val ok = "OK"
    override fun daysToTest(days: Int) = when (days) {
        0 -> "Test day is today – good luck!"
        1 -> "1 day to your test"
        else -> "$days days to your test"
    }
    override fun formatDate(date: LocalDate) = "${date.day} ${listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")[date.month.ordinal]} ${date.year}"
    override val widgetPickCountry = "Open the app and pick your country"
    override val widgetSetTestDate = "Add your test date in Settings"

    override val drives = "Drive along"
    override val drivesBody = "Watch a drive and answer at every stop"
    override val drivesIntro = "Sit in the driver's seat. The drive stops when something happens on the road – answer, then drive on."
    override fun driveMeta(minutes: Int, stops: Int) = "About $minutes min · ${if (stops == 1) "1 stop" else "$stops stops"}"
    override fun driveRight(right: Int, total: Int) = "$right of $total questions right"
    override val driveWatch = "Watch the road. The drive stops when something happens."
    override fun driveStop(index: Int, total: Int) = "Stop $index of $total"
    override val driveWhatNow = "What now?"
    override val driveOn = "Drive on"
    override val driveDone = "You've arrived"
    override fun driveScore(right: Int, total: Int) = "$right of $total right on this drive"
    override val driveAgain = "Drive again"
    override val play = "Play"
    override val pause = "Pause"
    override val restart = "Start again"
    override val noDrives = "There are no drives for this country yet."
    override val driveScene = "The road ahead"
}

internal fun languageNameIn(code: String, sv: String, da: String, fi: String, de: String, nb: String, fr: String, en: String) = when (code) {
    "sv" -> sv
    "da" -> da
    "fi" -> fi
    "de" -> de
    "nb" -> nb
    "fr" -> fr
    else -> en
}
