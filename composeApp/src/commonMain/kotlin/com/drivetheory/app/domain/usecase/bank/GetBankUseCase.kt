package com.drivetheory.app.domain.usecase.bank

import com.drivetheory.app.domain.model.Bank
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.repository.BankRepository

class GetBankUseCase(
    private val bankRepository: BankRepository,
) {
    suspend operator fun invoke(country: Country): Result<Bank> = bankRepository.getBank(country)
}
