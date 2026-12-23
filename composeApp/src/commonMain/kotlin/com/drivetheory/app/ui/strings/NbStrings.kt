package com.drivetheory.app.ui.strings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

/** Norwegian Bokmål. */
object NbStrings : UiStrings {
    override val languageCode = "nb"

    override val appName = "Drive Theory"
    override val chooseCountryTitle = "Hvor skal du ta prøven?"
    override val chooseCountryBody = "Velg et land. Du kan når som helst bytte mellom språkene i landet og engelsk."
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
        "nl" -> "Nederland"
        "es" -> "Spania"
        "it" -> "Italia"
        else -> code.uppercase()
    }
    override val comingSoon = "Kommer snart"
    override val yourCountry = "Ditt land"
    override fun languageName(code: String) =
        languageNameIn(code, sv = "Svensk", da = "Dansk", fi = "Finsk", de = "Tysk", nb = "Norsk", fr = "Fransk", en = "Engelsk")
    override val language = "Språk"
    override val country = "Land"

    override val homeGreeting = "På vei mot førerkortet"
    override val yourProgress = "Din framgang"
    override fun answeredOf(answered: Int, total: Int) = "$answered av $total spørsmål besvart"
    override fun mistakesCount(count: Int) = if (count == 1) "1 feil å øve på" else "$count feil å øve på"
    override fun lastExam(score: Int, total: Int, passed: Boolean) =
        "Siste prøveeksamen: $score/$total – ${if (passed) "bestått" else "ikke bestått"}"
    override val noExamYet = "Ingen prøveeksamen ennå"
    override val readyMeterLabel = "klar"

    override val practiceByTopic = "Øv etter tema"
    override val practiceByTopicBody = "Skilt, vikeplikt, fart, parkering og mer"
    override val mockExam = "Prøveeksamen"
    override fun mockExamBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions spørsmål · $minutes min · bestått med $passMark"
    override fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int) =
        "$questions spørsmål · høyst $maxErrorPoints feilpoeng"
    override val myMistakes = "Mine feil"
    override fun myMistakesBody(count: Int) = if (count == 0) "Ingenting å øve på – bra!" else "$count å prøve igjen"
    override val quickPractice = "Rask øving"
    override fun quickPracticeBody(count: Int) = "$count tilfeldige spørsmål"
    override val roadSigns = "Trafikkskilt"
    override val roadSignsBody = "Alle skiltene og hva de betyr"
    override val signQuiz = "Skiltquiz"
    override val licenceSteps = "Slik får du førerkort"
    override val licenceStepsBody = "Steg for steg, fra grunnkurs til førerkort"
    override val settings = "Innstillinger"

    override val topics = "Tema"
    override fun topicProgress(correct: Int, total: Int) = "$correct / $total riktige"

    override fun questionOf(index: Int, total: Int) = "Spørsmål $index av $total"
    override fun questionPoints(points: Int) = "$points poeng"
    override val next = "Neste"
    override val finish = "Ferdig"
    override val check = "Sjekk"
    override val selectAll = "Velg alle riktige svar"
    override val correct = "Riktig!"
    override val wrong = "Ikke helt"
    override val correctCheers = listOf("Riktig!", "Akkurat!", "Sitter!", "Bra!", "Helt riktig!")
    override val wrongNudges = listOf("Ikke helt", "Nesten – les hvorfor", "Bedre å lære det nå enn på prøven")
    override val explanation = "Hvorfor"
    override fun source(text: String) = "Kilde: $text"
    override fun streak(count: Int) = "$count på rad"
    override val sessionDone = "Runden er ferdig"
    override fun sessionScore(correct: Int, total: Int) = "Du hadde $correct av $total riktige"
    override val practiceAgain = "Øv igjen"
    override val backHome = "Til forsiden"
    override val noMistakes = "Ingen feil å øve på. Fortsett sånn!"
    override val noQuestions = "Det er ingen spørsmål her ennå."

    override val examIntroTitle = "Prøv teoriprøven"
    override fun examIntroBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions spørsmål på $minutes minutter. For å bestå trenger du $passMark riktige svar. " +
            "Du ser svarene til slutt."
    override fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int) =
        "$questions spørsmål som på den ekte prøven. Hvert spørsmål teller 2 til 5 poeng. Du består med høyst " +
            "$maxErrorPoints feilpoeng, men ikke med to gale 5-poengsspørsmål. Her går klokka i $minutes minutter. " +
            "Du ser svarene til slutt."
    override val startExam = "Start prøven"
    override fun timeLeft(time: String) = "$time igjen"
    override val previous = "Forrige"
    override val submit = "Lever"
    override val submitConfirmTitle = "Levere prøven?"
    override fun submitConfirmBody(unanswered: Int) =
        when (unanswered) {
            0 -> "Du har svart på alle spørsmålene."
            1 -> "1 spørsmål er ubesvart og teller som feil."
            else -> "$unanswered spørsmål er ubesvart og teller som feil."
        }
    override val cancel = "Avbryt"
    override val passed = "Bestått!"
    override val failed = "Ikke bestått denne gangen"
    override fun examScore(score: Int, total: Int, passMark: Int) = "$score av $total riktige (grense $passMark)"
    override fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int) =
        "$errorPoints feilpoeng (tillatt: høyst $maxErrorPoints, ingen to gale 5-poengsspørsmål)"
    override val reviewMistakes = "Se feilene"
    override val yourAnswer = "Ditt svar"
    override val rightAnswer = "Riktig svar"
    override val notAnswered = "Ikke besvart"
    override val timeUp = "Tiden er ute"
    override val questionGrid = "Spørsmål"

    override val signsSearchHint = "Søk etter skilt"
    override val signDetails = "Skilt"
    override val close = "Lukk"

    override val guideTitle = "Slik får du førerkort"
    override val guideIntro = "De offisielle stegene. Reglene endres – sjekk alltid myndighetenes sider før du bestiller noe."
    override val openOfficialPage = "Åpne offisiell side"

    override val resetProgress = "Nullstill framgang"
    override val resetProgressBody = "Dette sletter svarene og prøveresultatene dine for dette landet på denne enheten."
    override val reset = "Nullstill"
    override val about = "Om appen"
    override val aboutBody = "Spørsmålene er skrevet ut fra vegtrafikkloven og forskriftene om trafikkregler og skilt. " +
        "Det er ikke Statens vegvesens spørsmål. Appen hører ikke til noen myndighet. Sjekk alltid de offisielle kildene."
    override val imageCredits =
        "Bilder av trafikkskilt: Wikimedia Commons. Svenske, danske, finske, tyske og norske skilt: fri bruk (public domain). Franske skilt: CC BY-SA 3.0 eller 4.0 (creativecommons.org/licenses/by-sa/4.0), av Roulex 45, Bertrand Grondin, Kilyann Le Hen, Gigillo83, Ryse93, Mathgb og Jcrovetti, gjort om til PNG; hele listen i content/fr/IMAGE_CREDITS.md i kildekoden. Skrifttyper: Baloo 2 og Nunito (SIL Open Font License)."

    override val loading = "Laster…"
    override val contentMissing = "Spørsmålene for dette landet er ikke klare ennå."

    override val leaveExamTitle = "Avslutte prøven?"
    override val leaveExamBody = "Svarene dine går tapt, og prøven blir ikke lagret."
    override val leaveExam = "Avslutt"

    override val back = "Tilbake"

    override val appearance = "Utseende"
    override fun themeName(theme: ThemeMode) = when (theme) {
        ThemeMode.SYSTEM -> "Som telefonen"
        ThemeMode.LIGHT -> "Lyst"
        ThemeMode.DARK -> "Mørkt"
    }

    override val testDate = "Prøvedato"
    override val testDateNotSet = "Ikke satt – legg den inn, så ser du en nedtelling på forsiden og i widgeten"
    override val removeTestDate = "Fjern dato"
    override val ok = "OK"
    override fun daysToTest(days: Int) = when (days) {
        0 -> "I dag er prøvedagen – lykke til!"
        1 -> "1 dag igjen til prøven"
        else -> "$days dager igjen til prøven"
    }
    override fun formatDate(date: LocalDate) =
        "${date.day}. ${listOf("januar", "februar", "mars", "april", "mai", "juni", "juli", "august", "september", "oktober", "november", "desember")[date.month.ordinal]} ${date.year}"
    override val widgetPickCountry = "Åpne appen og velg land"
    override val widgetSetTestDate = "Legg inn prøvedatoen i innstillingene"

    override val drives = "Bli med på tur"
    override val drivesBody = "Se en kjøretur og svar ved hvert stopp"
    override val drivesIntro = "Du sitter bak rattet. Turen stopper når noe skjer på vegen – svar, så kjører vi videre."
    override fun driveMeta(minutes: Int, stops: Int) = "Omtrent $minutes min · ${if (stops == 1) "1 stopp" else "$stops stopp"}"
    override fun driveRight(right: Int, total: Int) = "$right av $total spørsmål riktige"
    override val driveWatch = "Følg med på vegen. Turen stopper når noe skjer."
    override fun driveStop(index: Int, total: Int) = "Stopp $index av $total"
    override val driveWhatNow = "Hva gjør du nå?"
    override val driveOn = "Kjør videre"
    override val driveDone = "Du er framme"
    override fun driveScore(right: Int, total: Int) = "$right av $total riktige på denne turen"
    override val driveAgain = "Kjør igjen"
    override val play = "Spill av"
    override val pause = "Pause"
    override val restart = "Start på nytt"
    override val noDrives = "Det er ingen kjøreturer for dette landet ennå."
    override val driveScene = "Vegen foran deg"
}
