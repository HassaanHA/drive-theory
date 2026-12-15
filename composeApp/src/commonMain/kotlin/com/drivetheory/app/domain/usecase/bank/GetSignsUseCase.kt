package com.drivetheory.app.domain.usecase.bank

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.SignEntry
import com.drivetheory.app.domain.repository.BankRepository

/**
 * The road-sign library: one entry per sign-meaning question (`<country>-sign-<code>`), whose image is the sign, whose
 * right option is its name and whose explanation is its meaning.
 */
class GetSignsUseCase(
    private val bankRepository: BankRepository,
) {
    suspend operator fun invoke(country: Country): Result<List<SignEntry>> =
        bankRepository.getBank(country).map { bank ->
            val prefix = "${country.code}-sign-"
            bank.questions.mapNotNull { q ->
                val image = q.image
                val rightIndex = q.correct.singleOrNull()
                if (!q.id.startsWith(prefix) || image == null || rightIndex == null) return@mapNotNull null
                SignEntry(
                    code = q.id.removePrefix(prefix),
                    image = image,
                    name = q.options[rightIndex].text,
                    meaning = q.explanation,
                )
            }
        }
}
