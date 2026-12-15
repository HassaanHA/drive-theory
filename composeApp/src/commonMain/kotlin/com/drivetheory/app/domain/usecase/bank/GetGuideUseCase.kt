package com.drivetheory.app.domain.usecase.bank

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.GuideStep
import com.drivetheory.app.domain.repository.BankRepository

/** The "how to get your licence" steps of a country. */
class GetGuideUseCase(
    private val bankRepository: BankRepository,
) {
    suspend operator fun invoke(country: Country): Result<List<GuideStep>> =
        bankRepository.getBank(country).map { it.guide }
}
