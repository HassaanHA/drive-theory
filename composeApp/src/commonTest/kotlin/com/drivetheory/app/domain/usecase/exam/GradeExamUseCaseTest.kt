package com.drivetheory.app.domain.usecase.exam

import com.drivetheory.app.testutil.DK_RULES
import com.drivetheory.app.testutil.question
import com.drivetheory.app.testutil.questions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GradeExamUseCaseTest {

    private val grade = GradeExamUseCase()
    private val exam = questions("speed", 25)

    private fun answersWithMistakes(mistakes: Int): Map<String, Set<Int>> =
        exam.mapIndexed { i, q -> q.id to if (i < mistakes) setOf(1) else setOf(0) }.toMap()

    @Test
    fun danishFormatPassesWithFiveMistakes() {
        val outcome = grade(exam, answersWithMistakes(5), DK_RULES)
        assertEquals(20, outcome.score)
        assertEquals(25, outcome.total)
        assertTrue(outcome.passed)
    }

    @Test
    fun danishFormatFailsWithSixMistakes() {
        val outcome = grade(exam, answersWithMistakes(6), DK_RULES)
        assertEquals(19, outcome.score)
        assertFalse(outcome.passed)
        assertEquals(exam.take(6).map { it.id }, outcome.wrongQuestionIds)
    }

    @Test
    fun unansweredQuestionCountsAsWrong() {
        val answers = answersWithMistakes(0) - exam.first().id
        val outcome = grade(exam, answers, DK_RULES)
        assertEquals(24, outcome.score)
        assertEquals(listOf(exam.first().id), outcome.wrongQuestionIds)
    }

    @Test
    fun multiSelectNeedsExactlyTheRightOptions() {
        val q = question("multi", "safety", correct = setOf(0, 2))
        assertTrue(q.isMultiSelect)
        assertFalse(q.isAnsweredCorrectly(setOf(0)), "a subset of the right options is wrong")
        assertFalse(q.isAnsweredCorrectly(setOf(0, 1, 2)), "an extra wrong option makes it wrong")
        assertFalse(q.isAnsweredCorrectly(emptySet()))
        assertTrue(q.isAnsweredCorrectly(setOf(2, 0)))
    }

    @Test
    fun passMarkScalesUpWhenTheBankCannotFillTheTest() {
        // 20 of 25 is 80 %; for 12 questions that is 9.6, rounded up to 10.
        val short = exam.take(12)
        val nineRight = short.mapIndexed { i, q -> q.id to if (i < 3) setOf(1) else setOf(0) }.toMap()
        val outcome = grade(short, nineRight, DK_RULES)
        assertEquals(10, outcome.passMark)
        assertEquals(9, outcome.score)
        assertFalse(outcome.passed)
    }
}
