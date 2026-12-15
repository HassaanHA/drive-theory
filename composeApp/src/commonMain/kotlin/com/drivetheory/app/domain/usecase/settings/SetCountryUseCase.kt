package com.drivetheory.app.domain.usecase.settings

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.repository.SettingsRepository

class SetCountryUseCase(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(country: Country) = settingsRepository.setCountry(country)
}
