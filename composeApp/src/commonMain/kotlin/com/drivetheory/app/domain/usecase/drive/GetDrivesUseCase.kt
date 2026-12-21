package com.drivetheory.app.domain.usecase.drive

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Drive
import com.drivetheory.app.domain.repository.BankRepository

/** The drawn drives of a country, in the order of their script files. */
class GetDrivesUseCase(
    private val bankRepository: BankRepository,
) {
    suspend operator fun invoke(country: Country): Result<List<Drive>> =
        bankRepository.getBank(country).map { it.drives }
}
