package com.drivetheory.app.domain.usecase.progress

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ProgressOverview
import com.drivetheory.app.domain.model.TopicProgress
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.domain.repository.BankRepository
import com.drivetheory.app.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** The bank of a country joined with the member's answers: totals, mistakes, per-topic progress, last exam. */
class ObserveProgressOverviewUseCase(
    private val bankRepository: BankRepository,
    private val progressRepository: ProgressRepository,
) {
    // No Loading emission here: the screen's StateFlow starts in Loading, and when it restarts (coming back to Home)
    // it should keep showing the last overview, not flash a spinner and lose its scroll position.
    operator fun invoke(country: Country): Flow<ResultState<ProgressOverview>> = flow {
        val bank = bankRepository.getBank(country).getOrElse {
            emit(ResultState.Error(it))
            return@flow
        }
        emitAll(
            progressRepository.observeProgress(country).map { progress ->
                val ids = bank.questions.mapTo(HashSet()) { it.id }
                // Stats of questions no longer in the bank (an older content version) are ignored.
                val stats = progress.stats.filterKeys { it in ids }
                val topics = bank.categories.mapNotNull { category ->
                    val inTopic = bank.questions.filter { it.category == category.key }
                    if (inTopic.isEmpty()) return@mapNotNull null
                    TopicProgress(
                        category = category,
                        total = inTopic.size,
                        answered = inTopic.count { it.id in stats },
                        lastCorrect = inTopic.count { stats[it.id]?.lastCorrect == true },
                    )
                }
                ResultState.Success(
                    ProgressOverview(
                        country = country,
                        exam = bank.exam,
                        totalQuestions = bank.questions.size,
                        answered = stats.size,
                        mistakes = stats.count { !it.value.lastCorrect },
                        topics = topics,
                        lastExam = progress.exams.lastOrNull(),
                    ),
                )
            },
        )
    }
}
