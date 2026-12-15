package com.drivetheory.app.ui.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.model.AppSettings
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import com.drivetheory.app.domain.usecase.settings.SetCountryUseCase
import com.drivetheory.app.domain.usecase.settings.SetLanguageUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** App-wide state: the chosen country and language. Null until DataStore has been read once. */
class RootViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val setCountry: SetCountryUseCase,
    private val setLanguage: SetLanguageUseCase,
) : ViewModel() {

    val settings: StateFlow<AppSettings?> = observeSettings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Stores the country, then calls [onSaved] (which opens Home). */
    fun onCountry(country: Country, onSaved: () -> Unit) {
        viewModelScope.launch {
            setCountry(country)
            onSaved()
        }
    }

    fun onLanguage(language: String) {
        viewModelScope.launch { setLanguage(language) }
    }
}
