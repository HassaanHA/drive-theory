package com.drivetheory.app.domain.usecase.settings

import com.drivetheory.app.domain.repository.SettingsRepository

class SetLanguageUseCase(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(language: String) = settingsRepository.setLanguage(language)
}
