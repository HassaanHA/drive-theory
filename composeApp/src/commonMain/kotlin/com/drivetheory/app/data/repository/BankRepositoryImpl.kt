package com.drivetheory.app.data.repository

import com.drivetheory.app.data.mapper.toDomain
import com.drivetheory.app.data.source.BankDataSource
import com.drivetheory.app.domain.model.Bank
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.repository.BankRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class BankRepositoryImpl(
    private val dataSource: BankDataSource,
) : BankRepository {

    private val mutex = Mutex()
    private val cache = mutableMapOf<Country, Bank>()

    override suspend fun getBank(country: Country): Result<Bank> = mutex.withLock {
        cache[country]?.let { return@withLock Result.success(it) }
        try {
            val bank = dataSource.read(country.code).toDomain(country)
            cache[country] = bank
            Result.success(bank)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // A missing or broken bank file is not cached, so a fixed build or a retry can still load it.
            Result.failure(e)
        }
    }
}
