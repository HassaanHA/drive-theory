package com.drivetheory.app.domain.usecase.settings

import com.drivetheory.app.domain.model.AppSettings
import com.drivetheory.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = settingsRepository.observeSettings()
}
