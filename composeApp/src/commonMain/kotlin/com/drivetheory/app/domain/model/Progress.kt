package com.drivetheory.app.domain.model

import kotlinx.datetime.LocalDate

/** How a member has done on one question so far. Stored on the device only. */
data class QuestionStat(
    val correct: Int,
    val wrong: Int,
    val lastCorrect: Boolean,
)

data class ExamRecord(
    val score: Int,
    val total: Int,
    val passed: Boolean,
    val takenAtEpochMs: Long,
)

data class ProgressSnapshot(
    val stats: Map<String, QuestionStat>,
    val exams: List<ExamRecord>,
) {
    companion object {
        val EMPTY = ProgressSnapshot(stats = emptyMap(), exams = emptyList())
    }
}

data class TopicProgress(
    val category: Category,
    val total: Int,
    val answered: Int,
    val lastCorrect: Int,
)

data class ProgressOverview(
    val country: Country,
    val exam: ExamRules,
    val totalQuestions: Int,
    val answered: Int,
    val mistakes: Int,
    val topics: List<TopicProgress>,
    val lastExam: ExamRecord?,
) {
    /** Share of the bank answered right the last time: the "ready" meter on Home and in the widget. */
    val readiness: Float
        get() = if (totalQuestions == 0) 0f else topics.sumOf { it.lastCorrect }.toFloat() / totalQuestions
}

data class ExamOutcome(
    val score: Int,
    val total: Int,
    val passMark: Int,
    val passed: Boolean,
    val wrongQuestionIds: List<String>,
    /** In a test scored in error points: the points lost and the most that may be lost. Null otherwise. */
    val errorPoints: Int? = null,
    val maxErrorPoints: Int? = null,
)

data class AppSettings(
    val country: Country?,
    val language: String,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    /** The day of the member's theory test, if they told the app. Drives the countdown on Home and in the widget. */
    val testDate: LocalDate? = null,
)

/**
 * Where the member is in their preparation, as the home-screen widget shows it. [country] is null before a country
 * is picked; then the counts are 0.
 */
data class StudySummary(
    val language: String,
    val country: Country?,
    val answered: Int,
    val totalQuestions: Int,
    val readinessPercent: Int,
    val testDate: LocalDate?,
    val today: LocalDate,
) {
    /** Days until the test: 0 on the day itself, null without a date or once the day has passed. */
    val daysToTest: Int? get() = testDate?.let { daysUntil(today, it) }
}

/** Whole days from [from] to [to], or null if [to] is already past. */
fun daysUntil(from: LocalDate, to: LocalDate): Int? =
    (to.toEpochDays() - from.toEpochDays()).takeIf { it >= 0 }?.toInt()

/** Light or dark colours: following the phone's setting, or chosen in the app. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    companion object {
        /** A stored value from an older or newer app version that is not known here falls back to the phone's setting. */
        fun fromStored(value: String?): ThemeMode = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

/** What a practice session draws its questions from. */
enum class PracticeKind {
    TOPIC,
    MISTAKES,
    QUICK,
}
