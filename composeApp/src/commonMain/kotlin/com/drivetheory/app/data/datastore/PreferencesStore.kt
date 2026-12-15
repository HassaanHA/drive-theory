package com.drivetheory.app.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.withContext

/**
 * Thin wrapper over the one DataStore file: the chosen country and language, and per-country progress stored as
 * JSON strings. Nothing here is personal data – there is no account.
 */
class PreferencesStore(
    private val dataStore: DataStore<Preferences>,
    private val retryDelayMillis: (attempt: Long) -> Long = ::defaultRetryDelay,
) {

    /**
     * The stored values, kept alive through read errors (a failing disk). Before anything was read, a failure starts
     * the app with nothing stored, so it never waits forever. After that, a failure keeps what the screens already
     * show instead of resetting them. Either way it reads again after a pause, so the screens follow the file again
     * once it can be read.
     */
    private val data: Flow<Preferences> = flow {
        var emitted = false
        emitAll(
            dataStore.data
                .onEach { emitted = true }
                .retryWhen { cause, attempt ->
                    if (cause is CancellationException) return@retryWhen false
                    if (!emitted) {
                        emitted = true
                        emit(emptyPreferences())
                    }
                    delay(retryDelayMillis(attempt))
                    true
                },
        )
    }

    fun observe(key: String): Flow<String?> =
        data.map { it[stringPreferencesKey(key)] }.distinctUntilChanged()

    suspend fun write(key: String, value: String) {
        safeEdit { it[stringPreferencesKey(key)] = value }
    }

    /** Reads, transforms and writes one value in a single DataStore transaction, so two quick answers never race. */
    suspend fun update(key: String, transform: (String?) -> String) {
        val prefKey = stringPreferencesKey(key)
        safeEdit { it[prefKey] = transform(it[prefKey]) }
    }

    suspend fun remove(vararg keys: String) {
        safeEdit { prefs -> keys.forEach { prefs.remove(stringPreferencesKey(it)) } }
    }

    /**
     * Every write goes through here. It runs to the end even when the screen that asked for it closes (an exam
     * result saved as the member leaves), and a failed write (disk full) is skipped instead of crashing the app.
     */
    private suspend fun safeEdit(transform: (MutablePreferences) -> Unit) {
        withContext(NonCancellable) {
            try {
                dataStore.edit { transform(it) }
            } catch (e: Exception) {
                // Not saved. Nothing to show: the app keeps working with what is already stored.
            }
        }
    }

    companion object {
        const val KEY_COUNTRY = "country"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_TEST_DATE = "test_date"

        fun statsKey(countryCode: String) = "stats_$countryCode"

        fun examsKey(countryCode: String) = "exams_$countryCode"

        /** 0.5 s, 1 s, 2 s … up to 30 s between read attempts. */
        fun defaultRetryDelay(attempt: Long): Long = minOf(30_000L, 500L shl attempt.coerceAtMost(6).toInt())
    }
}
