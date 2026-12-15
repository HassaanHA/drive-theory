package com.drivetheory.app.domain.repository

import com.drivetheory.app.domain.model.AppSettings
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>

    suspend fun setCountry(country: Country)

    suspend fun setLanguage(language: String)

    suspend fun setTheme(theme: ThemeMode)

    /** Null removes the date. */
    suspend fun setTestDate(date: LocalDate?)
}
