package com.drivetheory.app.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PreferencesStoreTest {

    /** Each collection of [data] plays the next step of [steps]: emit values, fail, or both. */
    private class ScriptedDataStore(
        vararg steps: suspend FlowCollector<Preferences>.() -> Unit,
    ) : DataStore<Preferences> {
        private val remaining = steps.toMutableList()

        override val data: Flow<Preferences> = flow { remaining.removeAt(0).invoke(this) }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            error("not used")
    }

    private val country = stringPreferencesKey(PreferencesStore.KEY_COUNTRY)

    private fun store(dataStore: DataStore<Preferences>) = PreferencesStore(dataStore, retryDelayMillis = { 10 })

    @Test
    fun firstReadFailureStartsEmptyThenPicksUpTheFile() = runTest {
        val dataStore = ScriptedDataStore(
            { error("disk read failed") },
            {
                emit(preferencesOf(country to "dk"))
                awaitCancellation()
            },
        )
        val seen = store(dataStore).observe(PreferencesStore.KEY_COUNTRY).take(2).toList()
        assertEquals(listOf(null, "dk"), seen)
    }

    @Test
    fun laterReadFailureKeepsWhatIsShownAndRecovers() = runTest {
        val dataStore = ScriptedDataStore(
            {
                emit(preferencesOf(country to "dk"))
                error("disk read failed")
            },
            {
                emit(preferencesOf(country to "se"))
                awaitCancellation()
            },
        )
        // No reset to "nothing stored" (null) between the two real values.
        val seen = store(dataStore).observe(PreferencesStore.KEY_COUNTRY).take(2).toList()
        assertEquals(listOf("dk", "se"), seen)
    }
}
