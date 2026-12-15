package com.drivetheory.app.domain.repository

import com.drivetheory.app.domain.model.Bank
import com.drivetheory.app.domain.model.Country

/** The bundled question bank of a country. Read once per process, then served from memory. */
interface BankRepository {
    suspend fun getBank(country: Country): Result<Bank>
}
