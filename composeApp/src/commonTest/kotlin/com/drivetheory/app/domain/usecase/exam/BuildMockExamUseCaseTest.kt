package com.drivetheory.app.domain.usecase.exam

import com.drivetheory.app.domain.model.Category
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ExamRules
import com.drivetheory.app.testutil.DK_RULES
import com.drivetheory.app.testutil.FakeBankRepository
import com.drivetheory.app.testutil.bank
import com.drivetheory.app.testutil.questions
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class BuildMockExamUseCaseTest {

    private fun build(bank: com.drivetheory.app.domain.model.Bank, seed: Int = 7) =
        BuildMockExamUseCase(FakeBankRepository(bank), Random(seed))

    @Test
    fun fullFormatWithCappedSignsAndNoRepeats() = runTest {
        val all = questions(Category.SIGNS, 50) + (1..5).flatMap { questions("topic$it", 20) }
        repeat(20) { seed ->
            val exam = build(bank(all), seed).invoke(Country.DK).getOrThrow()
            assertEquals(25, exam.questions.size)
            assertEquals(25, exam.questions.map { it.id }.toSet().size, "no question twice")
            assertEquals(6, exam.questions.count { it.isSign }, "exactly the sign cap when there are enough signs")
        }
    }

    @Test
    fun everyTopicIsCoveredBeforeAnyGetsASecondQuestion() = runTest {
        val all = questions(Category.SIGNS, 20) + (1..10).flatMap { questions("topic$it", 5) }
        val exam = build(bank(all)).invoke(Country.DK).getOrThrow()
        val topics = exam.questions.filterNot { it.isSign }.groupingBy { it.category }.eachCount()
        assertEquals(10, topics.size, "all 10 topics appear")
        // 19 topic slots over 10 topics: each topic gets 1 or 2.
        assertEquals(setOf(1, 2), topics.values.toSet())
    }

    @Test
    fun signsFillTheGapWhenTopicsRunOut() = runTest {
        val rules = ExamRules(questions = 12, minutes = 10, passMark = 10, maxSignQuestions = 2)
        val all = questions(Category.SIGNS, 10) + questions("speed", 5)
        val exam = build(bank(all, rules)).invoke(Country.DK).getOrThrow()
        assertEquals(12, exam.questions.size)
        assertEquals(12, exam.questions.map { it.id }.toSet().size)
        assertEquals(5, exam.questions.count { it.category == "speed" })
    }

    @Test
    fun smallBankGivesEveryQuestionOnce() = runTest {
        val all = questions(Category.SIGNS, 3) + questions("speed", 2)
        val exam = build(bank(all, DK_RULES)).invoke(Country.DK).getOrThrow()
        assertEquals(all.map { it.id }.toSet(), exam.questions.map { it.id }.toSet())
        assertEquals(5, exam.questions.size)
    }
}
