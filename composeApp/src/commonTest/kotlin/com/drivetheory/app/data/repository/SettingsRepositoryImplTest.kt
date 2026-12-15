package com.drivetheory.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.drivetheory.app.data.datastore.PreferencesStore
import com.drivetheory.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

class SettingsRepositoryImplTest {

    private class MemoryDataStore(initial: Preferences = emptyPreferences()) : DataStore<Preferences> {
        private val state = MutableStateFlow(initial)
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    private fun repository(dataStore: DataStore<Preferences>) =
        SettingsRepositoryImpl(PreferencesStore(dataStore, retryDelayMillis = { 10 }))

    @Test
    fun nothingStoredFollowsThePhone() = runTest {
        assertEquals(ThemeMode.SYSTEM, repository(MemoryDataStore()).observeSettings().first().theme)
    }

    @Test
    fun chosenThemeIsReadBack() = runTest {
        val repo = repository(MemoryDataStore())
        repo.setTheme(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, repo.observeSettings().first().theme)
        repo.setTheme(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, repo.observeSettings().first().theme)
    }

    @Test
    fun testDateIsStoredAndRemoved() = runTest {
        val repo = repository(MemoryDataStore())
        repo.setTestDate(LocalDate(2027, 1, 15))
        assertEquals(LocalDate(2027, 1, 15), repo.observeSettings().first().testDate)
        repo.setTestDate(null)
        assertNull(repo.observeSettings().first().testDate)
    }

    @Test
    fun unreadableTestDateIsNoDate() = runTest {
        val stored = mutablePreferencesOf(stringPreferencesKey(PreferencesStore.KEY_TEST_DATE) to "15/01/2027")
        assertNull(repository(MemoryDataStore(stored)).observeSettings().first().testDate)
    }

    @Test
    fun unknownStoredValueFollowsThePhone() = runTest {
        val stored = mutablePreferencesOf(stringPreferencesKey(PreferencesStore.KEY_THEME) to "SEPIA")
        assertEquals(ThemeMode.SYSTEM, repository(MemoryDataStore(stored)).observeSettings().first().theme)
    }
}
