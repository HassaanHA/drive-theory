package com.drivetheory.app.ui.strings

import androidx.compose.runtime.staticCompositionLocalOf
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

/**
 * Every UI text of the app, one implementation per language. Plain Kotlin instead of string resources so the
 * language can switch instantly inside the app, on both platforms, without touching the device locale.
 */
interface UiStrings {
    val languageCode: String

    val appName: String
    val chooseCountryTitle: String
    val chooseCountryBody: String
    fun countryName(country: Country): String

    /** A country that is not in the app yet, shown as "coming soon" on the first screen; by code: pl, nl, es, it. */
    fun upcomingCountryName(code: String): String
    val comingSoon: String
    /** Over the card of the country the phone points to (from its SIM or region setting). */
    val yourCountry: String
    fun languageName(code: String): String
    val language: String
    val country: String

    val homeGreeting: String
    val yourProgress: String
    fun answeredOf(answered: Int, total: Int): String
    fun mistakesCount(count: Int): String
    fun lastExam(score: Int, total: Int, passed: Boolean): String
    val noExamYet: String
    val readyMeterLabel: String

    val practiceByTopic: String
    val practiceByTopicBody: String
    val mockExam: String
    fun mockExamBody(questions: Int, minutes: Int, passMark: Int): String
    /** The mock-test card for a test scored in error points (Germany). */
    fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int): String
    val myMistakes: String
    fun myMistakesBody(count: Int): String
    val quickPractice: String
    fun quickPracticeBody(count: Int): String
    val roadSigns: String
    val roadSignsBody: String
    val signQuiz: String
    val licenceSteps: String
    val licenceStepsBody: String
    val settings: String

    val topics: String
    fun topicProgress(correct: Int, total: Int): String

    fun questionOf(index: Int, total: Int): String
    /** What a question is worth, shown in a test scored in error points. */
    fun questionPoints(points: Int): String
    val next: String
    val finish: String
    val check: String
    val selectAll: String
    val correct: String
    val wrong: String
    val correctCheers: List<String>
    val wrongNudges: List<String>
    val explanation: String
    fun source(text: String): String
    fun streak(count: Int): String
    val sessionDone: String
    fun sessionScore(correct: Int, total: Int): String
    val practiceAgain: String
    val backHome: String
    val noMistakes: String
    val noQuestions: String

    val examIntroTitle: String
    fun examIntroBody(questions: Int, minutes: Int, passMark: Int): String
    fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int): String
    val startExam: String
    fun timeLeft(time: String): String
    val previous: String
    val submit: String
    val submitConfirmTitle: String
    fun submitConfirmBody(unanswered: Int): String
    val cancel: String
    val passed: String
    val failed: String
    fun examScore(score: Int, total: Int, passMark: Int): String
    fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int): String
    val reviewMistakes: String
    val yourAnswer: String
    val rightAnswer: String
    val notAnswered: String
    val timeUp: String
    val questionGrid: String

    val signsSearchHint: String
    val signDetails: String
    val close: String

    val guideTitle: String
    val guideIntro: String
    val openOfficialPage: String

    val resetProgress: String
    val resetProgressBody: String
    val reset: String
    val about: String
    val aboutBody: String
    val imageCredits: String

    val loading: String
    val contentMissing: String

    val leaveExamTitle: String
    val leaveExamBody: String
    val leaveExam: String

    /** Screen-reader label of the top bar's back arrow. */
    val back: String

    val appearance: String
    fun themeName(theme: ThemeMode): String

    val testDate: String
    val testDateNotSet: String
    val removeTestDate: String
    val ok: String
    fun daysToTest(days: Int): String
    fun formatDate(date: LocalDate): String
    val widgetPickCountry: String
    val widgetSetTestDate: String

    // Drive along: a drawn drive that stops and asks questions.
    val drives: String
    val drivesBody: String
    val drivesIntro: String
    fun driveMeta(minutes: Int, stops: Int): String
    fun driveRight(right: Int, total: Int): String
    val driveWatch: String
    fun driveStop(index: Int, total: Int): String
    val driveWhatNow: String
    val driveOn: String
    val driveDone: String
    fun driveScore(right: Int, total: Int): String
    val driveAgain: String
    val play: String
    val pause: String
    val restart: String
    val noDrives: String
    val driveScene: String
}

val LocalStrings = staticCompositionLocalOf<UiStrings> { EnStrings }

fun stringsFor(language: String): UiStrings = when (language) {
    "sv" -> SvStrings
    "da" -> DaStrings
    "fi" -> FiStrings
    "de" -> DeStrings
    "nb" -> NbStrings
    "fr" -> FrStrings
    else -> EnStrings
}
