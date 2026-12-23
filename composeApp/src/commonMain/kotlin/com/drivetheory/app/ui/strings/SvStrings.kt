package com.drivetheory.app.ui.strings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

object SvStrings : UiStrings {
    override val languageCode = "sv"

    override val appName = "Drive Theory"
    override val chooseCountryTitle = "Var ska du göra provet?"
    override val chooseCountryBody = "Välj land. Du kan när som helst växla mellan landets språk och engelska."
    override fun countryName(country: Country) = when (country) {
        Country.SE -> "Sverige"
        Country.DK -> "Danmark"
        Country.FI -> "Finland"
        Country.DE -> "Tyskland"
        Country.NO -> "Norge"
        Country.FR -> "Frankrike"
    }
    override fun upcomingCountryName(code: String) = when (code) {
        "pl" -> "Polen"
        "nl" -> "Nederländerna"
        "es" -> "Spanien"
        "it" -> "Italien"
        else -> code.uppercase()
    }
    override val comingSoon = "Kommer snart"
    override val yourCountry = "Ditt land"
    override fun languageName(code: String) = languageNameIn(code, sv = "Svenska", da = "Danska", fi = "Finska", de = "Tyska", nb = "Norska", fr = "Franska", en = "Engelska")
    override val language = "Språk"
    override val country = "Land"

    override val homeGreeting = "Nu kör vi mot körkortet"
    override val yourProgress = "Dina framsteg"
    override fun answeredOf(answered: Int, total: Int) = "$answered av $total frågor besvarade"
    override fun mistakesCount(count: Int) = if (count == 1) "1 fel att repetera" else "$count fel att repetera"
    override fun lastExam(score: Int, total: Int, passed: Boolean) =
        "Senaste provet: $score/$total – ${if (passed) "godkänt" else "inte godkänt"}"
    override val noExamYet = "Inget övningsprov ännu"
    override val readyMeterLabel = "redo"

    override val practiceByTopic = "Öva per område"
    override val practiceByTopicBody = "Vägmärken, väjningsplikt, hastighet, parkering med mera"
    override val mockExam = "Övningsprov"
    override fun mockExamBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions frågor · $minutes min · godkänt med $passMark"
    override fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int) =
        "$questions frågor · högst $maxErrorPoints felpoäng"
    override val myMistakes = "Mina fel"
    override fun myMistakesBody(count: Int) = if (count == 0) "Inget att repetera – snyggt!" else "$count att försöka igen"
    override val quickPractice = "Snabbövning"
    override fun quickPracticeBody(count: Int) = "$count slumpade frågor"
    override val roadSigns = "Vägmärken"
    override val roadSignsBody = "Alla märken med betydelse"
    override val signQuiz = "Vägmärkesquiz"
    override val licenceSteps = "Så tar du körkort"
    override val licenceStepsBody = "Steg för steg, från tillstånd till körkort"
    override val settings = "Inställningar"

    override val topics = "Områden"
    override fun topicProgress(correct: Int, total: Int) = "$correct / $total rätt"

    override fun questionOf(index: Int, total: Int) = "Fråga $index av $total"
    override fun questionPoints(points: Int) = "$points poäng"
    override val next = "Nästa"
    override val finish = "Klar"
    override val check = "Rätta"
    override val selectAll = "Välj alla som stämmer"
    override val correct = "Rätt!"
    override val wrong = "Inte riktigt"
    override val correctCheers = listOf("Rätt!", "Helt rätt!", "Snyggt!", "Bra jobbat!", "Precis!")
    override val wrongNudges = listOf("Inte riktigt", "Nästan – läs varför", "Bättre att lära sig nu än på provet")
    override val explanation = "Därför"
    override fun source(text: String) = "Källa: $text"
    override fun streak(count: Int) = "$count rätt i rad"
    override val sessionDone = "Klart!"
    override fun sessionScore(correct: Int, total: Int) = "Du hade $correct av $total rätt"
    override val practiceAgain = "Öva igen"
    override val backHome = "Till startsidan"
    override val noMistakes = "Inga fel att repetera. Fortsätt öva!"
    override val noQuestions = "Inga frågor här ännu."

    override val examIntroTitle = "Övningsprov"
    override fun examIntroBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions frågor på $minutes minuter, som det riktiga provet. Du behöver $passMark rätt för godkänt. " +
            "Du får svaren i slutet."
    override fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int) =
        "$questions frågor, som i det riktiga provet. Varje fråga är värd 2 till 5 poäng. Du klarar provet med högst " +
            "$maxErrorPoints felpoäng, men inte med fel på två 5-poängsfrågor. Det riktiga provet har ingen fast tidsgräns; " +
            "här går klockan i $minutes minuter. Svaren får du i slutet."
    override val startExam = "Starta provet"
    override fun timeLeft(time: String) = "$time kvar"
    override val previous = "Föregående"
    override val submit = "Lämna in"
    override val submitConfirmTitle = "Lämna in provet?"
    override fun submitConfirmBody(unanswered: Int) =
        when (unanswered) {
            0 -> "Du har svarat på alla frågor."
            1 -> "1 fråga är obesvarad och räknas som fel."
            else -> "$unanswered frågor är obesvarade och räknas som fel."
        }
    override val cancel = "Avbryt"
    override val passed = "Godkänt!"
    override val failed = "Inte godkänt den här gången"
    override fun examScore(score: Int, total: Int, passMark: Int) = "$score av $total rätt (gräns $passMark)"
    override fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int) =
        "$errorPoints felpoäng (tillåtet: högst $maxErrorPoints och inte fel på två 5-poängsfrågor)"
    override val reviewMistakes = "Gå igenom dina fel"
    override val yourAnswer = "Ditt svar"
    override val rightAnswer = "Rätt svar"
    override val notAnswered = "Inte besvarad"
    override val timeUp = "Tiden är slut"
    override val questionGrid = "Frågor"

    override val signsSearchHint = "Sök vägmärke"
    override val signDetails = "Vägmärke"
    override val close = "Stäng"

    override val guideTitle = "Så tar du körkort"
    override val guideIntro = "De officiella stegen. Regler ändras – kontrollera alltid myndighetens sida innan du bokar."
    override val openOfficialPage = "Öppna officiell sida"

    override val resetProgress = "Nollställ framsteg"
    override val resetProgressBody = "Detta raderar dina svar och provresultat för det här landet på den här enheten."
    override val reset = "Nollställ"
    override val about = "Om appen"
    // Shared by Sweden and Finland (Swedish is used in both), so no country's own law is named here.
    override val aboutBody = "Frågorna är skrivna utifrån trafiklagstiftningen och de officiella reglerna för vägmärken. " +
        "Appen har ingen koppling till någon myndighet. Kontrollera alltid de officiella källorna."
    override val imageCredits =
        "Bilder på vägmärken: Wikimedia Commons. Svenska, danska, finska, tyska och norska märken: allmän egendom. Franska märken: CC BY-SA 3.0 eller 4.0 (creativecommons.org/licenses/by-sa/4.0), av Roulex 45, Bertrand Grondin, Kilyann Le Hen, Gigillo83, Ryse93, Mathgb och Jcrovetti, omgjorda till PNG; hela listan i content/fr/IMAGE_CREDITS.md i källkoden. Typsnitt: Baloo 2 och Nunito (SIL Open Font License)."

    override val loading = "Laddar…"
    override val contentMissing = "Frågorna för det här landet finns inte ännu."

    override val leaveExamTitle = "Lämna provet?"
    override val leaveExamBody = "Dina svar försvinner och provet sparas inte."
    override val leaveExam = "Lämna"

    override val back = "Tillbaka"

    override val appearance = "Utseende"
    override fun themeName(theme: ThemeMode) = when (theme) {
        ThemeMode.SYSTEM -> "Samma som telefonen"
        ThemeMode.LIGHT -> "Ljust"
        ThemeMode.DARK -> "Mörkt"
    }

    override val testDate = "Provdatum"
    override val testDateNotSet = "Inte valt – lägg till det för en nedräkning på startsidan och i widgeten"
    override val removeTestDate = "Ta bort datum"
    override val ok = "OK"
    override fun daysToTest(days: Int) = when (days) {
        0 -> "Provdagen är i dag – lycka till!"
        1 -> "1 dag kvar till provet"
        else -> "$days dagar kvar till provet"
    }
    override fun formatDate(date: LocalDate) = "${date.day} ${listOf("januari", "februari", "mars", "april", "maj", "juni", "juli", "augusti", "september", "oktober", "november", "december")[date.month.ordinal]} ${date.year}"
    override val widgetPickCountry = "Öppna appen och välj ditt land"
    override val widgetSetTestDate = "Lägg till ditt provdatum i Inställningar"

    override val drives = "Kör med"
    override val drivesBody = "Se en körning och svara vid varje stopp"
    override val drivesIntro = "Sätt dig bakom ratten. Körningen stannar när något händer på vägen – svara och kör sedan vidare."
    override fun driveMeta(minutes: Int, stops: Int) = "Cirka $minutes min · $stops stopp"
    override fun driveRight(right: Int, total: Int) = "$right av $total frågor rätt"
    override val driveWatch = "Håll ögonen på vägen. Körningen stannar när något händer."
    override fun driveStop(index: Int, total: Int) = "Stopp $index av $total"
    override val driveWhatNow = "Vad gör du nu?"
    override val driveOn = "Kör vidare"
    override val driveDone = "Du är framme"
    override fun driveScore(right: Int, total: Int) = "$right av $total rätt på körningen"
    override val driveAgain = "Kör igen"
    override val play = "Spela"
    override val pause = "Pausa"
    override val restart = "Börja om"
    override val noDrives = "Det finns inga körningar för det här landet än."
    override val driveScene = "Vägen framför dig"
}
