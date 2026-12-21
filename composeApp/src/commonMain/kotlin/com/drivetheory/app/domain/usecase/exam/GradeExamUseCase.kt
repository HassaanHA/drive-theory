package com.drivetheory.app.domain.usecase.exam

import com.drivetheory.app.domain.model.ExamOutcome
import com.drivetheory.app.domain.model.ExamRules
import com.drivetheory.app.domain.model.Question

/**
 * Pure grading: an unanswered question counts as wrong. A test in error points (Germany, FeV Anlage 7 1.2.3) is failed
 * when the points of the wrong answers exceed the limit, or when two 5-point questions are wrong.
 */
class GradeExamUseCase {
    operator fun invoke(
        questions: List<Question>,
        answers: Map<String, Set<Int>>,
        rules: ExamRules,
    ): ExamOutcome {
        val wrong = questions.filterNot { q -> answers[q.id]?.let(q::isAnsweredCorrectly) == true }
        val score = questions.size - wrong.size
        // The pass mark is set for the full format; scale it if the bank could not fill the whole test.
        val passMark = if (questions.size >= rules.questions) {
            rules.passMark
        } else {
            (rules.passMark * questions.size + rules.questions - 1) / rules.questions
        }
        val maxErrorPoints = rules.maxErrorPoints
        if (maxErrorPoints != null) {
            val errorPoints = wrong.sumOf { it.points ?: DEFAULT_POINTS }
            val wrongFivePointers = wrong.count { it.points == 5 }
            return ExamOutcome(
                score = score,
                total = questions.size,
                passMark = passMark,
                passed = errorPoints <= maxErrorPoints && wrongFivePointers < 2,
                wrongQuestionIds = wrong.map { it.id },
                errorPoints = errorPoints,
                maxErrorPoints = maxErrorPoints,
            )
        }
        return ExamOutcome(
            score = score,
            total = questions.size,
            passMark = passMark,
            passed = score >= passMark,
            wrongQuestionIds = wrong.map { it.id },
        )
    }

    private companion object {
        /** A question without points in a test scored in points counts as a middle one. */
        const val DEFAULT_POINTS = 3
    }
}
