package com.drivetheory.app.domain.usecase.settings

import com.drivetheory.app.domain.repository.SettingsRepository
import kotlinx.datetime.LocalDate

class SetTestDateUseCase(
    private val settingsRepository: SettingsRepository,
) {
    /** Null removes the date. */
    suspend operator fun invoke(date: LocalDate?) = settingsRepository.setTestDate(date)
}
