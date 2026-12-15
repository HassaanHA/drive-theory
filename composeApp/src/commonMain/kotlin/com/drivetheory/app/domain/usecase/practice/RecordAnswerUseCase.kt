package com.drivetheory.app.domain.usecase.practice

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.repository.ProgressRepository

class RecordAnswerUseCase(
    private val progressRepository: ProgressRepository,
) {
    suspend operator fun invoke(country: Country, questionId: String, correct: Boolean) =
        progressRepository.recordAnswer(country, questionId, correct)
}
