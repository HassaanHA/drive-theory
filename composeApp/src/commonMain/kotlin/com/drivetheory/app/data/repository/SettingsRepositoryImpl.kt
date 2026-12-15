package com.drivetheory.app.data.repository

import com.drivetheory.app.data.datastore.PreferencesStore
import com.drivetheory.app.domain.model.AppSettings
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import com.drivetheory.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.datetime.LocalDate

class SettingsRepositoryImpl(
    private val store: PreferencesStore,
) : SettingsRepository {

    override fun observeSettings(): Flow<AppSettings> = combine(
        store.observe(PreferencesStore.KEY_COUNTRY),
        store.observe(PreferencesStore.KEY_LANGUAGE),
        store.observe(PreferencesStore.KEY_THEME),
        store.observe(PreferencesStore.KEY_TEST_DATE),
    ) { countryCode, language, theme, testDate ->
        val country = Country.fromCode(countryCode)
        // A stored language the country does not offer (e.g. Swedish after switching to Denmark) falls back to the
        // country's own language.
        val resolved = when {
            country == null -> language ?: Country.ENGLISH
            language != null && language in country.languages -> language
            else -> country.nativeLanguage
        }
        AppSettings(
            country = country,
            language = resolved,
            theme = ThemeMode.fromStored(theme),
            // A value that does not parse is treated as no date, never as a crash.
            testDate = testDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        )
    }.distinctUntilChanged()

    override suspend fun setCountry(country: Country) {
        store.write(PreferencesStore.KEY_COUNTRY, country.code)
    }

    override suspend fun setLanguage(language: String) {
        store.write(PreferencesStore.KEY_LANGUAGE, language)
    }

    override suspend fun setTheme(theme: ThemeMode) {
        store.write(PreferencesStore.KEY_THEME, theme.name)
    }

    override suspend fun setTestDate(date: LocalDate?) {
        if (date == null) {
            store.remove(PreferencesStore.KEY_TEST_DATE)
        } else {
            store.write(PreferencesStore.KEY_TEST_DATE, date.toString())
        }
    }
}
