package com.drivetheory.app.domain.usecase.settings

import com.drivetheory.app.domain.model.ThemeMode
import com.drivetheory.app.domain.repository.SettingsRepository

class SetThemeUseCase(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(theme: ThemeMode) = settingsRepository.setTheme(theme)
}
