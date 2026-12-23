package com.drivetheory.app.ui.strings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

object DaStrings : UiStrings {
    override val languageCode = "da"

    override val appName = "Drive Theory"
    override val chooseCountryTitle = "Hvor skal du til prøve?"
    override val chooseCountryBody = "Vælg land. Du kan altid skifte mellem landets sprog og engelsk."
    override fun countryName(country: Country) = when (country) {
        Country.SE -> "Sverige"
        Country.DK -> "Danmark"
        Country.FI -> "Finland"
        Country.DE -> "Tyskland"
        Country.NO -> "Norge"
        Country.FR -> "Frankrig"
    }
    override fun upcomingCountryName(code: String) = when (code) {
        "pl" -> "Polen"
        "nl" -> "Nederlandene"
        "es" -> "Spanien"
        "it" -> "Italien"
        else -> code.uppercase()
    }
    override val comingSoon = "Kommer snart"
    override val yourCountry = "Dit land"
    override fun languageName(code: String) = languageNameIn(code, sv = "Svensk", da = "Dansk", fi = "Finsk", de = "Tysk", nb = "Norsk", fr = "Fransk", en = "Engelsk")
    override val language = "Sprog"
    override val country = "Land"

    override val homeGreeting = "Klar til kørekortet"
    override val yourProgress = "Dine fremskridt"
    override fun answeredOf(answered: Int, total: Int) = "$answered af $total spørgsmål besvaret"
    override fun mistakesCount(count: Int) = if (count == 1) "1 fejl at gennemgå" else "$count fejl at gennemgå"
    override fun lastExam(score: Int, total: Int, passed: Boolean) =
        "Seneste prøve: $score/$total – ${if (passed) "bestået" else "ikke bestået"}"
    override val noExamYet = "Ingen prøveeksamen endnu"
    override val readyMeterLabel = "klar"

    override val practiceByTopic = "Øv efter emne"
    override val practiceByTopicBody = "Færdselstavler, vigepligt, hastighed, parkering og mere"
    override val mockExam = "Prøveeksamen"
    override fun mockExamBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions spørgsmål · $minutes min · bestået med $passMark"
    override fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int) =
        "$questions spørgsmål · højst $maxErrorPoints fejlpoint"
    override val myMistakes = "Mine fejl"
    override fun myMistakesBody(count: Int) = if (count == 0) "Intet at gennemgå – flot!" else "$count at prøve igen"
    override val quickPractice = "Hurtig øvelse"
    override fun quickPracticeBody(count: Int) = "$count tilfældige spørgsmål"
    override val roadSigns = "Færdselstavler"
    override val roadSignsBody = "Alle tavler med betydning"
    override val signQuiz = "Tavlequiz"
    override val licenceSteps = "Sådan får du kørekort"
    override val licenceStepsBody = "Trin for trin, fra ansøgning til kørekort"
    override val settings = "Indstillinger"

    override val topics = "Emner"
    override fun topicProgress(correct: Int, total: Int) = "$correct / $total rigtige"

    override fun questionOf(index: Int, total: Int) = "Spørgsmål $index af $total"
    override fun questionPoints(points: Int) = "$points point"
    override val next = "Næste"
    override val finish = "Færdig"
    override val check = "Tjek"
    override val selectAll = "Vælg alle rigtige"
    override val correct = "Rigtigt!"
    override val wrong = "Ikke helt"
    override val correctCheers = listOf("Rigtigt!", "Helt rigtigt!", "Flot!", "Godt klaret!", "Præcis!")
    override val wrongNudges = listOf("Ikke helt", "Næsten – læs hvorfor", "Bedre at lære det nu end til prøven")
    override val explanation = "Derfor"
    override fun source(text: String) = "Kilde: $text"
    override fun streak(count: Int) = "$count rigtige i træk"
    override val sessionDone = "Færdig!"
    override fun sessionScore(correct: Int, total: Int) = "Du havde $correct af $total rigtige"
    override val practiceAgain = "Øv igen"
    override val backHome = "Til forsiden"
    override val noMistakes = "Ingen fejl at gennemgå. Bliv ved med at øve!"
    override val noQuestions = "Ingen spørgsmål her endnu."

    override val examIntroTitle = "Prøveeksamen"
    override fun examIntroBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions spørgsmål på $minutes minutter, som den rigtige prøve. Du skal have $passMark rigtige for at bestå. " +
            "Du får svarene til sidst."
    override fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int) =
        "$questions spørgsmål, som i den rigtige prøve. Hvert spørgsmål er værd 2 til 5 point. Du består med højst " +
            "$maxErrorPoints fejlpoint, men ikke med to forkerte 5-point-spørgsmål. Den rigtige prøve har ingen fast tidsgrænse; " +
            "her kører uret i $minutes minutter. Svarene får du til sidst."
    override val startExam = "Start prøven"
    override fun timeLeft(time: String) = "$time tilbage"
    override val previous = "Forrige"
    override val submit = "Aflever"
    override val submitConfirmTitle = "Aflever prøven?"
    override fun submitConfirmBody(unanswered: Int) =
        when (unanswered) {
            0 -> "Du har besvaret alle spørgsmål."
            1 -> "1 spørgsmål er ubesvaret og tæller som fejl."
            else -> "$unanswered spørgsmål er ubesvarede og tæller som fejl."
        }
    override val cancel = "Annuller"
    override val passed = "Bestået!"
    override val failed = "Ikke bestået denne gang"
    override fun examScore(score: Int, total: Int, passMark: Int) = "$score af $total rigtige (grænse $passMark)"
    override fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int) =
        "$errorPoints fejlpoint (tilladt: højst $maxErrorPoints og ikke to forkerte 5-point-spørgsmål)"
    override val reviewMistakes = "Gennemgå dine fejl"
    override val yourAnswer = "Dit svar"
    override val rightAnswer = "Rigtigt svar"
    override val notAnswered = "Ikke besvaret"
    override val timeUp = "Tiden er gået"
    override val questionGrid = "Spørgsmål"

    override val signsSearchHint = "Søg tavle"
    override val signDetails = "Færdselstavle"
    override val close = "Luk"

    override val guideTitle = "Sådan får du kørekort"
    override val guideIntro = "De officielle trin. Regler ændrer sig – tjek altid myndighedens side, før du booker."
    override val openOfficialPage = "Åbn officiel side"

    override val resetProgress = "Nulstil fremskridt"
    override val resetProgressBody = "Dette sletter dine svar og prøveresultater for dette land på denne enhed."
    override val reset = "Nulstil"
    override val about = "Om appen"
    override val aboutBody = "Spørgsmålene er skrevet ud fra færdselsloven og bekendtgørelsen om vejsignaler. " +
        "Appen har ingen tilknytning til nogen myndighed. Tjek altid de officielle kilder."
    override val imageCredits =
        "Billeder af færdselstavler: Wikimedia Commons. Svenske, danske, finske, tyske og norske tavler: offentligt domæne. Franske tavler: CC BY-SA 3.0 eller 4.0 (creativecommons.org/licenses/by-sa/4.0), af Roulex 45, Bertrand Grondin, Kilyann Le Hen, Gigillo83, Ryse93, Mathgb og Jcrovetti, lavet om til PNG; hele listen i content/fr/IMAGE_CREDITS.md i kildekoden. Skrifttyper: Baloo 2 og Nunito (SIL Open Font License)."

    override val loading = "Indlæser…"
    override val contentMissing = "Spørgsmålene for dette land er ikke klar endnu."

    override val leaveExamTitle = "Forlad prøven?"
    override val leaveExamBody = "Dine svar går tabt, og prøven bliver ikke gemt."
    override val leaveExam = "Forlad"

    override val back = "Tilbage"

    override val appearance = "Udseende"
    override fun themeName(theme: ThemeMode) = when (theme) {
        ThemeMode.SYSTEM -> "Som telefonen"
        ThemeMode.LIGHT -> "Lyst"
        ThemeMode.DARK -> "Mørkt"
    }

    override val testDate = "Prøvedato"
    override val testDateNotSet = "Ikke valgt – tilføj den for at se en nedtælling på forsiden og i widgetten"
    override val removeTestDate = "Fjern dato"
    override val ok = "OK"
    override fun daysToTest(days: Int) = when (days) {
        0 -> "Prøvedagen er i dag – held og lykke!"
        1 -> "1 dag til din prøve"
        else -> "$days dage til din prøve"
    }
    override fun formatDate(date: LocalDate) = "${date.day}. ${listOf("januar", "februar", "marts", "april", "maj", "juni", "juli", "august", "september", "oktober", "november", "december")[date.month.ordinal]} ${date.year}"
    override val widgetPickCountry = "Åbn appen og vælg dit land"
    override val widgetSetTestDate = "Tilføj din prøvedato under Indstillinger"

    override val drives = "Kør med"
    override val drivesBody = "Se en køretur og svar ved hvert stop"
    override val drivesIntro = "Sæt dig bag rattet. Turen stopper, når der sker noget på vejen – svar, og kør så videre."
    override fun driveMeta(minutes: Int, stops: Int) = "Ca. $minutes min · $stops stop"
    override fun driveRight(right: Int, total: Int) = "$right af $total spørgsmål rigtige"
    override val driveWatch = "Hold øje med vejen. Turen stopper, når der sker noget."
    override fun driveStop(index: Int, total: Int) = "Stop $index af $total"
    override val driveWhatNow = "Hvad nu?"
    override val driveOn = "Kør videre"
    override val driveDone = "Du er fremme"
    override fun driveScore(right: Int, total: Int) = "$right af $total rigtige på turen"
    override val driveAgain = "Kør igen"
    override val play = "Afspil"
    override val pause = "Pause"
    override val restart = "Start forfra"
    override val noDrives = "Der er endnu ingen køreture for dette land."
    override val driveScene = "Vejen foran dig"
}
