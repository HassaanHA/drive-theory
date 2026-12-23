package com.drivetheory.app.ui.strings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

object FiStrings : UiStrings {
    override val languageCode = "fi"

    override val appName = "Drive Theory"
    override val chooseCountryTitle = "Missä maassa suoritat kokeen?"
    override val chooseCountryBody = "Valitse maa. Voit vaihtaa maan kielten ja englannin välillä milloin tahansa."
    override fun countryName(country: Country) = when (country) {
        Country.SE -> "Ruotsi"
        Country.DK -> "Tanska"
        Country.FI -> "Suomi"
        Country.DE -> "Saksa"
        Country.NO -> "Norja"
        Country.FR -> "Ranska"
    }
    override fun upcomingCountryName(code: String) = when (code) {
        "pl" -> "Puola"
        "nl" -> "Alankomaat"
        "es" -> "Espanja"
        "it" -> "Italia"
        else -> code.uppercase()
    }
    override val comingSoon = "Tulossa pian"
    override val yourCountry = "Sinun maasi"
    override fun languageName(code: String) = languageNameIn(code, sv = "Ruotsi", da = "Tanska", fi = "Suomi", de = "Saksa", nb = "Norja", fr = "Ranska", en = "Englanti")
    override val language = "Kieli"
    override val country = "Maa"

    override val homeGreeting = "Valmiina tielle"
    override val yourProgress = "Edistymisesi"
    override fun answeredOf(answered: Int, total: Int) = "$answered/$total kysymykseen vastattu"
    override fun mistakesCount(count: Int) = if (count == 1) "1 virhe kerrattavana" else "$count virhettä kerrattavana"
    override fun lastExam(score: Int, total: Int, passed: Boolean) =
        "Viimeisin harjoituskoe: $score/$total – ${if (passed) "hyväksytty" else "hylätty"}"
    override val noExamYet = "Ei vielä harjoituskoetta"
    override val readyMeterLabel = "valmis"

    override val practiceByTopic = "Harjoittele aiheittain"
    override val practiceByTopicBody = "Liikennemerkit, väistäminen, nopeus, pysäköinti ja muuta"
    override val mockExam = "Harjoituskoe"
    override fun mockExamBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions kysymystä · $minutes min · hyväksytty $passMark oikealla"
    override fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int) =
        "$questions kysymystä · enintään $maxErrorPoints virhepistettä"
    override val myMistakes = "Virheeni"
    override fun myMistakesBody(count: Int) = if (count == 0) "Ei kerrattavaa – hienoa!" else "$count yritettävänä uudelleen"
    override val quickPractice = "Pikaharjoitus"
    override fun quickPracticeBody(count: Int) = "$count satunnaista kysymystä"
    override val roadSigns = "Liikennemerkit"
    override val roadSignsBody = "Kaikki merkit ja niiden merkitys"
    override val signQuiz = "Merkkivisa"
    override val licenceSteps = "Näin saat ajokortin"
    override val licenceStepsBody = "Vaihe vaiheelta lupahakemuksesta ajokorttiin"
    override val settings = "Asetukset"

    override val topics = "Aiheet"
    override fun topicProgress(correct: Int, total: Int) = "$correct / $total oikein"

    override fun questionOf(index: Int, total: Int) = "Kysymys $index/$total"
    override fun questionPoints(points: Int) = "$points pistettä"
    override val next = "Seuraava"
    override val finish = "Valmis"
    override val check = "Tarkista"
    override val selectAll = "Valitse kaikki oikeat"
    override val correct = "Oikein!"
    override val wrong = "Ei aivan"
    override val correctCheers = listOf("Oikein!", "Juuri niin!", "Hienoa!", "Täsmälleen!", "Hyvä!")
    override val wrongNudges = listOf("Ei aivan", "Melkein – lue perustelu", "Parempi oppia nyt kuin kokeessa")
    override val explanation = "Miksi"
    override fun source(text: String) = "Lähde: $text"
    override fun streak(count: Int) = "$count putkeen"
    override val sessionDone = "Harjoitus valmis"
    override fun sessionScore(correct: Int, total: Int) = "Sait $correct/$total oikein"
    override val practiceAgain = "Harjoittele uudelleen"
    override val backHome = "Takaisin etusivulle"
    override val noMistakes = "Ei kerrattavia virheitä. Jatka harjoittelua!"
    override val noQuestions = "Täällä ei ole vielä kysymyksiä."

    override val examIntroTitle = "Teoriakokeen harjoitus"
    override fun examIntroBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions kysymystä $minutes minuutissa. Hyväksyttyyn tarvitset $passMark oikeaa vastausta. " +
            "Näet vastaukset lopussa."
    override fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int) =
        "$questions kysymystä, kuten oikeassa kokeessa. Jokainen kysymys on 2–5 pisteen arvoinen. Läpäiset enintään " +
            "$maxErrorPoints virhepisteellä, mutta et, jos kaksi 5 pisteen kysymystä menee väärin. Oikeassa kokeessa ei ole " +
            "kiinteää aikarajaa; tässä kello käy $minutes minuuttia. Vastaukset näet lopussa."
    override val startExam = "Aloita koe"
    override fun timeLeft(time: String) = "$time jäljellä"
    override val previous = "Edellinen"
    override val submit = "Palauta"
    override val submitConfirmTitle = "Palautetaanko koe?"
    override fun submitConfirmBody(unanswered: Int) =
        when (unanswered) {
            0 -> "Olet vastannut kaikkiin kysymyksiin."
            1 -> "1 kysymys on vastaamatta, ja se lasketaan vääräksi."
            else -> "$unanswered kysymystä on vastaamatta, ja ne lasketaan vääriksi."
        }
    override val cancel = "Peruuta"
    override val passed = "Hyväksytty!"
    override val failed = "Ei tällä kertaa"
    override fun examScore(score: Int, total: Int, passMark: Int) = "$score/$total oikein (raja $passMark)"
    override fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int) =
        "$errorPoints virhepistettä (sallittu enintään $maxErrorPoints, eikä kahta väärää 5 pisteen kysymystä)"
    override val reviewMistakes = "Käy virheet läpi"
    override val yourAnswer = "Vastauksesi"
    override val rightAnswer = "Oikea vastaus"
    override val notAnswered = "Ei vastattu"
    override val timeUp = "Aika loppui"
    override val questionGrid = "Kysymykset"

    override val signsSearchHint = "Hae merkkiä"
    override val signDetails = "Merkki"
    override val close = "Sulje"

    override val guideTitle = "Näin saat ajokortin"
    override val guideIntro = "Viralliset vaiheet. Säännöt muuttuvat – tarkista aina viranomaisen sivu ennen varaamista."
    override val openOfficialPage = "Avaa virallinen sivu"

    override val resetProgress = "Nollaa edistyminen"
    override val resetProgressBody = "Tämä poistaa tämän maan vastauksesi ja harjoituskokeiden tulokset tältä laitteelta."
    override val reset = "Nollaa"
    override val about = "Tietoa"
    override val aboutBody = "Kysymykset on laadittu liikennelakien ja virallisten liikennemerkkisäännösten pohjalta. " +
        "Sovellus ei ole minkään viranomaisen tekemä. Tarkista aina viralliset lähteet."
    override val imageCredits =
        "Liikennemerkkien kuvat: Wikimedia Commons. Ruotsin, Tanskan, Suomen, Saksan ja Norjan merkit: vapaasti käytettäviä (public domain). Ranskan merkit: CC BY-SA 3.0 tai 4.0 (creativecommons.org/licenses/by-sa/4.0), tekijät Roulex 45, Bertrand Grondin, Kilyann Le Hen, Gigillo83, Ryse93, Mathgb ja Jcrovetti, muunnettu PNG-muotoon; koko luettelo lähdekoodin tiedostossa content/fr/IMAGE_CREDITS.md. Fontit: Baloo 2 ja Nunito (SIL Open Font License)."

    override val loading = "Ladataan…"
    override val contentMissing = "Tämän maan kysymykset eivät ole vielä saatavilla."

    override val leaveExamTitle = "Keskeytetäänkö koe?"
    override val leaveExamBody = "Vastauksesi menetetään, eikä koetta tallenneta."
    override val leaveExam = "Keskeytä"

    override val back = "Takaisin"

    override val appearance = "Ulkoasu"
    override fun themeName(theme: ThemeMode) = when (theme) {
        ThemeMode.SYSTEM -> "Sama kuin puhelimessa"
        ThemeMode.LIGHT -> "Vaalea"
        ThemeMode.DARK -> "Tumma"
    }

    override val testDate = "Koepäivä"
    override val testDateNotSet = "Ei valittu – lisää se, niin näet lähtölaskennan etusivulla ja widgetissä"
    override val removeTestDate = "Poista päivä"
    override val ok = "OK"
    override fun daysToTest(days: Int) = when (days) {
        0 -> "Koepäivä on tänään – onnea!"
        1 -> "1 päivä kokeeseen"
        else -> "$days päivää kokeeseen"
    }
    override fun formatDate(date: LocalDate) = "${date.day}.${date.month.ordinal + 1}.${date.year}"
    override val widgetPickCountry = "Avaa sovellus ja valitse maa"
    override val widgetSetTestDate = "Lisää koepäiväsi asetuksiin"

    override val drives = "Ajotilanteet"
    override val drivesBody = "Katso ajo ja vastaa jokaisella pysähdyksellä"
    override val drivesIntro = "Istu kuljettajan paikalle. Ajo pysähtyy, kun tiellä tapahtuu jotain – vastaa ja jatka sitten matkaa."
    override fun driveMeta(minutes: Int, stops: Int) = "Noin $minutes min · ${if (stops == 1) "1 pysähdys" else "$stops pysähdystä"}"
    override fun driveRight(right: Int, total: Int) = "$right/$total kysymystä oikein"
    override val driveWatch = "Seuraa tietä. Ajo pysähtyy, kun jotain tapahtuu."
    override fun driveStop(index: Int, total: Int) = "Pysähdys $index/$total"
    override val driveWhatNow = "Mitä teet nyt?"
    override val driveOn = "Jatka ajoa"
    override val driveDone = "Olet perillä"
    override fun driveScore(right: Int, total: Int) = "$right/$total oikein tällä ajolla"
    override val driveAgain = "Aja uudelleen"
    override val play = "Toista"
    override val pause = "Tauko"
    override val restart = "Aloita alusta"
    override val noDrives = "Tälle maalle ei ole vielä ajoja."
    override val driveScene = "Tie edessäsi"
}
