package com.drivetheory.app.domain.usecase.exam

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ExamRules
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.domain.repository.BankRepository
import kotlin.random.Random

data class MockExam(
    val rules: ExamRules,
    val questions: List<Question>,
)

/**
 * A mock test in the official format of the country: [ExamRules.questions] questions, of which at most
 * [ExamRules.maxSignQuestions] are sign questions. The rest is spread over the other topics round-robin, so every
 * topic is covered before any topic gets a second question.
 */
class BuildMockExamUseCase(
    private val bankRepository: BankRepository,
    private val random: Random = Random.Default,
) {
    suspend operator fun invoke(country: Country): Result<MockExam> = bankRepository.getBank(country).map { bank ->
        val rules = bank.exam
        val (signs, rest) = bank.questions.partition { it.isSign }
        val signCount = minOf(rules.maxSignQuestions, signs.size, rules.questions)
        val picked = signs.shuffled(random).take(signCount).toMutableList()

        val byTopic = rest.groupBy { it.category }.values.map { it.shuffled(random).toMutableList() }.shuffled(random)
        while (picked.size < rules.questions && byTopic.any { it.isNotEmpty() }) {
            for (pool in byTopic) {
                if (picked.size >= rules.questions) break
                if (pool.isNotEmpty()) picked += pool.removeAt(0)
            }
        }
        // A bank smaller than the format is still usable: fill with whatever is left, signs included.
        if (picked.size < rules.questions) {
            picked += signs.filterNot { it in picked }.shuffled(random).take(rules.questions - picked.size)
        }
        MockExam(rules = rules, questions = picked.shuffled(random))
    }
}
