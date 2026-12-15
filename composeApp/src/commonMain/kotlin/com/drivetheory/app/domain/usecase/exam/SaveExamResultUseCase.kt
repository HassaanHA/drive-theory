package com.drivetheory.app.domain.usecase.exam

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ExamOutcome
import com.drivetheory.app.domain.model.ExamRecord
import com.drivetheory.app.domain.repository.ProgressRepository
import kotlin.time.Clock

class SaveExamResultUseCase(
    private val progressRepository: ProgressRepository,
    private val clock: Clock = Clock.System,
) {
    suspend operator fun invoke(country: Country, outcome: ExamOutcome) = progressRepository.addExam(
        country = country,
        record = ExamRecord(
            score = outcome.score,
            total = outcome.total,
            passed = outcome.passed,
            takenAtEpochMs = clock.now().toEpochMilliseconds(),
        ),
    )
}
