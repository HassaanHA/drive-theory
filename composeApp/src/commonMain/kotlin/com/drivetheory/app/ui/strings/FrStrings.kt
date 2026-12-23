package com.drivetheory.app.ui.strings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.datetime.LocalDate

/** French. "Vous", as in the questions, and the French spaces before ? ! : and inside « ». */
object FrStrings : UiStrings {
    override val languageCode = "fr"

    override val appName = "Drive Theory"
    override val chooseCountryTitle = "Où passez-vous votre examen ?"
    override val chooseCountryBody = "Choisissez un pays. Vous pouvez passer de ses langues à l'anglais à tout moment."
    override fun countryName(country: Country) = when (country) {
        Country.SE -> "Suède"
        Country.DK -> "Danemark"
        Country.FI -> "Finlande"
        Country.DE -> "Allemagne"
        Country.NO -> "Norvège"
        Country.FR -> "France"
    }
    override fun upcomingCountryName(code: String) = when (code) {
        "pl" -> "Pologne"
        "nl" -> "Pays-Bas"
        "es" -> "Espagne"
        "it" -> "Italie"
        else -> code.uppercase()
    }
    override val comingSoon = "Bientôt"
    override val yourCountry = "Votre pays"
    override fun languageName(code: String) =
        languageNameIn(code, sv = "Suédois", da = "Danois", fi = "Finnois", de = "Allemand", nb = "Norvégien", fr = "Français", en = "Anglais")
    override val language = "Langue"
    override val country = "Pays"

    override val homeGreeting = "En route vers le permis"
    override val yourProgress = "Votre progression"
    override fun answeredOf(answered: Int, total: Int) = "$answered questions sur $total répondues"
    override fun mistakesCount(count: Int) = if (count == 1) "1 erreur à revoir" else "$count erreurs à revoir"
    override fun lastExam(score: Int, total: Int, passed: Boolean) =
        "Dernier examen blanc : $score/$total – ${if (passed) "réussi" else "pas réussi"}"
    override val noExamYet = "Pas encore d'examen blanc"
    override val readyMeterLabel = "de préparation"

    override val practiceByTopic = "S'entraîner par thème"
    override val practiceByTopicBody = "Panneaux, priorités, vitesse, stationnement et plus"
    override val mockExam = "Examen blanc"
    override fun mockExamBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions questions · $minutes min · réussi avec $passMark"
    override fun mockExamBodyPoints(questions: Int, maxErrorPoints: Int) =
        "$questions questions · au plus $maxErrorPoints points de faute"
    override val myMistakes = "Mes erreurs"
    override fun myMistakesBody(count: Int) = if (count == 0) "Rien à revoir – bravo !" else "$count à refaire"
    override val quickPractice = "Entraînement rapide"
    override fun quickPracticeBody(count: Int) = "$count questions au hasard"
    override val roadSigns = "Panneaux"
    override val roadSignsBody = "Tous les panneaux et leur sens"
    override val signQuiz = "Quiz des panneaux"
    override val licenceSteps = "Comment obtenir le permis"
    override val licenceStepsBody = "Étape par étape, du code au permis"
    override val settings = "Réglages"

    override val topics = "Thèmes"
    override fun topicProgress(correct: Int, total: Int) = "$correct / $total justes"

    override fun questionOf(index: Int, total: Int) = "Question $index sur $total"
    override fun questionPoints(points: Int) = "$points points"
    override val next = "Suivante"
    override val finish = "Terminer"
    override val check = "Vérifier"
    override val selectAll = "Plusieurs réponses possibles"
    override val correct = "Juste !"
    override val wrong = "Pas tout à fait"
    override val correctCheers = listOf("Juste !", "Bien vu !", "Parfait !", "Bravo !", "Exactement !")
    override val wrongNudges = listOf("Pas tout à fait", "Presque – lisez pourquoi", "Mieux vaut l'apprendre maintenant qu'à l'examen")
    override val explanation = "Pourquoi"
    override fun source(text: String) = "Source : $text"
    override fun streak(count: Int) = "$count d'affilée"
    override val sessionDone = "Série terminée"
    override fun sessionScore(correct: Int, total: Int) = "$correct bonnes réponses sur $total"
    override val practiceAgain = "Recommencer"
    override val backHome = "Retour à l'accueil"
    override val noMistakes = "Aucune erreur à revoir. Continuez à vous entraîner !"
    override val noQuestions = "Pas encore de questions ici."

    override val examIntroTitle = "Examen blanc du code"
    override fun examIntroBody(questions: Int, minutes: Int, passMark: Int) =
        "$questions questions en $minutes minutes, comme à l'examen. Il faut $passMark bonnes réponses pour réussir. " +
            "Les réponses sont données à la fin."
    override fun examIntroBodyPoints(questions: Int, minutes: Int, maxErrorPoints: Int) =
        "$questions questions, comme à l'examen. Chaque question vaut de 2 à 5 points. Vous réussissez avec au plus " +
            "$maxErrorPoints points de faute, mais pas avec deux questions à 5 points fausses. L'examen réel n'a pas de " +
            "durée fixe ; ici, le chrono tourne $minutes minutes. Les réponses sont données à la fin."
    override val startExam = "Commencer"
    override fun timeLeft(time: String) = "Encore $time"
    override val previous = "Précédente"
    override val submit = "Valider"
    override val submitConfirmTitle = "Valider l'examen ?"
    override fun submitConfirmBody(unanswered: Int) =
        when (unanswered) {
            0 -> "Vous avez répondu à toutes les questions."
            1 -> "1 question est sans réponse et compte comme fausse."
            else -> "$unanswered questions sont sans réponse et comptent comme fausses."
        }
    override val cancel = "Annuler"
    override val passed = "Réussi !"
    override val failed = "Pas réussi cette fois"
    override fun examScore(score: Int, total: Int, passMark: Int) = "$score sur $total justes (seuil : $passMark)"
    override fun examErrorPoints(errorPoints: Int, maxErrorPoints: Int) =
        "$errorPoints points de faute (au plus $maxErrorPoints, et pas deux questions à 5 points fausses)"
    override val reviewMistakes = "Revoir vos erreurs"
    override val yourAnswer = "Votre réponse"
    override val rightAnswer = "Bonne réponse"
    override val notAnswered = "Sans réponse"
    override val timeUp = "Temps écoulé"
    override val questionGrid = "Questions"

    override val signsSearchHint = "Chercher un panneau"
    override val signDetails = "Panneau"
    override val close = "Fermer"

    override val guideTitle = "Comment obtenir le permis"
    override val guideIntro = "Les étapes officielles. Les règles changent : vérifiez toujours la page officielle avant de vous inscrire."
    override val openOfficialPage = "Ouvrir la page officielle"

    override val resetProgress = "Effacer la progression"
    override val resetProgressBody = "Vos réponses et vos examens blancs pour ce pays seront effacés de cet appareil."
    override val reset = "Effacer"
    override val about = "À propos"
    override val aboutBody = "Les questions sont rédigées à partir du Code de la route et des textes officiels sur la signalisation. " +
        "Cette appli n'est liée à aucune administration. Vérifiez toujours les sources officielles."
    override val imageCredits = "Images des panneaux : Wikimedia Commons. Panneaux suédois, danois, finlandais, allemands et " +
        "norvégiens : domaine public. Dessins des panneaux français : licence CC BY-SA 3.0 ou 4.0 " +
        "(creativecommons.org/licenses/by-sa/4.0), par Roulex 45, Bertrand Grondin, Kilyann Le Hen, Gigillo83, Ryse93, " +
        "Mathgb et Jcrovetti, convertis en PNG ; liste détaillée dans content/fr/IMAGE_CREDITS.md du code source. " +
        "Polices : Baloo 2 et Nunito (SIL Open Font License)."

    override val loading = "Chargement…"
    override val contentMissing = "Les questions de ce pays ne sont pas encore disponibles."

    override val leaveExamTitle = "Quitter l'examen ?"
    override val leaveExamBody = "Vos réponses seront perdues et l'examen ne sera pas enregistré."
    override val leaveExam = "Quitter"

    override val back = "Retour"

    override val appearance = "Apparence"
    override fun themeName(theme: ThemeMode) = when (theme) {
        ThemeMode.SYSTEM -> "Comme le téléphone"
        ThemeMode.LIGHT -> "Clair"
        ThemeMode.DARK -> "Sombre"
    }

    override val testDate = "Date de l'examen"
    override val testDateNotSet = "Pas de date – ajoutez-la pour voir un compte à rebours sur l'accueil et dans le widget"
    override val removeTestDate = "Supprimer la date"
    override val ok = "OK"
    override fun daysToTest(days: Int) = when (days) {
        0 -> "C'est le jour de l'examen – bonne chance !"
        1 -> "1 jour avant votre examen"
        else -> "$days jours avant votre examen"
    }
    override fun formatDate(date: LocalDate) =
        "${date.day} ${listOf("janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc.")[date.month.ordinal]} ${date.year}"
    override val widgetPickCountry = "Ouvrez l'appli et choisissez votre pays"
    override val widgetSetTestDate = "Ajoutez la date de votre examen dans les réglages"

    override val drives = "En voiture"
    override val drivesBody = "Regardez un trajet et répondez à chaque arrêt"
    override val drivesIntro = "Installez-vous au volant. Le trajet s'arrête quand il se passe quelque chose sur la route : répondez, puis repartez."
    override fun driveMeta(minutes: Int, stops: Int) = "Environ $minutes min · ${if (stops == 1) "1 arrêt" else "$stops arrêts"}"
    override fun driveRight(right: Int, total: Int) = "$right questions justes sur $total"
    override val driveWatch = "Regardez la route. Le trajet s'arrête quand il se passe quelque chose."
    override fun driveStop(index: Int, total: Int) = "Arrêt $index sur $total"
    override val driveWhatNow = "Que faites-vous ?"
    override val driveOn = "Repartir"
    override val driveDone = "Arrivée !"
    override fun driveScore(right: Int, total: Int) = "$right sur $total justes sur ce trajet"
    override val driveAgain = "Refaire le trajet"
    override val play = "Lecture"
    override val pause = "Pause"
    override val restart = "Recommencer"
    override val noDrives = "Pas encore de trajets pour ce pays."
    override val driveScene = "La route devant vous"
}
