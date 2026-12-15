package com.drivetheory.app.domain.usecase.exam

import com.drivetheory.app.domain.model.ExamOutcome
import com.drivetheory.app.domain.model.ExamRules
import com.drivetheory.app.domain.model.Question

/** Pure grading: an unanswered question counts as wrong. */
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
        return ExamOutcome(
            score = score,
            total = questions.size,
            passMark = passMark,
            passed = score >= passMark,
            wrongQuestionIds = wrong.map { it.id },
        )
    }
}
