package com.drivetheory.app.domain.usecase.progress

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.repository.ProgressRepository

class ResetProgressUseCase(
    private val progressRepository: ProgressRepository,
) {
    suspend operator fun invoke(country: Country) = progressRepository.reset(country)
}
