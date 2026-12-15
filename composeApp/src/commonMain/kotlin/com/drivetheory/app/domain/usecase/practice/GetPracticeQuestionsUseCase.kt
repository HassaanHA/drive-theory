package com.drivetheory.app.domain.usecase.practice

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.PracticeKind
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.domain.repository.BankRepository
import com.drivetheory.app.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.first
import kotlin.random.Random

/**
 * Builds a practice session.
 * - TOPIC: every question of the category; the ones never answered or last answered wrong come first.
 * - MISTAKES: every question whose last answer was wrong.
 * - QUICK: [QUICK_SIZE] random questions from the whole bank.
 */
class GetPracticeQuestionsUseCase(
    private val bankRepository: BankRepository,
    private val progressRepository: ProgressRepository,
    private val random: Random = Random.Default,
) {
    suspend operator fun invoke(
        country: Country,
        kind: PracticeKind,
        categoryKey: String?,
    ): Result<List<Question>> = bankRepository.getBank(country).map { bank ->
        val stats = progressRepository.observeProgress(country).first().stats
        when (kind) {
            PracticeKind.TOPIC -> bank.questions
                .filter { it.category == categoryKey }
                .shuffled(random)
                .sortedBy { q ->
                    val stat = stats[q.id]
                    if (stat == null || !stat.lastCorrect) 0 else 1
                }

            PracticeKind.MISTAKES -> bank.questions
                .filter { stats[it.id]?.lastCorrect == false }
                .shuffled(random)

            PracticeKind.QUICK -> bank.questions.shuffled(random).take(QUICK_SIZE)
        }
    }

    companion object {
        const val QUICK_SIZE = 20
    }
}
