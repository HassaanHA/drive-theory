package com.drivetheory.app.domain.model

/** The countries the app covers. Each one ships its own bundled question bank under `files/<code>/bank.json`. */
enum class Country(
    val code: String,
    val nativeLanguage: String,
    private val otherNationalLanguages: List<String> = emptyList(),
) {
    SE(code = "se", nativeLanguage = "sv"),
    DK(code = "dk", nativeLanguage = "da"),

    /** Norway: the bank is in Bokmål ("nb"), the written standard most learners use, and English. */
    NO(code = "no", nativeLanguage = "nb"),

    /** Finland has two national languages, and the theory test is offered in both (and in English). */
    FI(code = "fi", nativeLanguage = "fi", otherNationalLanguages = listOf("sv")),

    /** Germany scores its test in error points (Fahrerlaubnis-Verordnung, Anlage 7), see [ExamRules.maxErrorPoints]. */
    DE(code = "de", nativeLanguage = "de"),

    /** France: the bank is in French and English; the ETG has 40 questions, 35 right to pass. */
    FR(code = "fr", nativeLanguage = "fr"),
    ;

    /** The languages offered for this country: the national language(s) first, then English. */
    val languages: List<String> get() = listOf(nativeLanguage) + otherNationalLanguages + ENGLISH

    companion object {
        const val ENGLISH = "en"

        fun fromCode(code: String?): Country? = entries.firstOrNull { it.code == code }
    }
}

/** A text in every language of a bank. Falls back to English, then to any language, so a gap never shows blank. */
data class Localized(
    private val values: Map<String, String>,
) {
    operator fun get(language: String): String =
        values[language] ?: values[Country.ENGLISH] ?: values.values.firstOrNull().orEmpty()
}

data class Bank(
    val country: Country,
    val version: Int,
    val languages: List<String>,
    val exam: ExamRules,
    val categories: List<Category>,
    val guide: List<GuideStep>,
    val questions: List<Question>,
    val drives: List<Drive> = emptyList(),
)

/** The format of the official theory test, as described in the country's content file. */
data class ExamRules(
    val questions: Int,
    val minutes: Int,
    val passMark: Int,
    val maxSignQuestions: Int,
    /**
     * Set for a test scored in error points (Germany): every question is worth [Question.points], and the test is
     * passed with at most this many points for wrong answers, unless two 5-point questions are wrong. Null: the test
     * is passed with [passMark] right answers.
     */
    val maxErrorPoints: Int? = null,
) {
    val usesErrorPoints: Boolean get() = maxErrorPoints != null
}

data class Category(
    val key: String,
    val name: Localized,
) {
    companion object {
        const val SIGNS = "signs"
    }
}

data class GuideStep(
    val title: Localized,
    private val body: Map<String, List<String>>,
    val link: String?,
) {
    fun body(language: String): List<String> =
        body[language] ?: body[Country.ENGLISH] ?: body.values.firstOrNull().orEmpty()
}

data class Question(
    val id: String,
    val category: String,
    val image: String?,
    val text: Localized,
    val options: List<AnswerOption>,
    val correct: Set<Int>,
    val explanation: Localized,
    val source: String,
    /** What a wrong answer costs in a test scored in error points (2 to 5); null where the test has no points. */
    val points: Int? = null,
) {
    val isSign: Boolean get() = category == Category.SIGNS

    /** More than one right option: the member ticks all of them, then checks. */
    val isMultiSelect: Boolean get() = correct.size > 1

    val hasImageOptions: Boolean get() = options.isNotEmpty() && options.all { it.image != null }

    fun isAnsweredCorrectly(selected: Set<Int>): Boolean = selected == correct
}

data class AnswerOption(
    val text: Localized,
    val image: String?,
)

/** One entry of the road-sign library, derived from the sign-meaning questions of a bank. */
data class SignEntry(
    val code: String,
    val image: String,
    val name: Localized,
    val meaning: Localized,
)
