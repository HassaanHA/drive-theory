package com.drivetheory.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.model.AppSettings
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import com.drivetheory.app.domain.usecase.progress.GetTodayUseCase
import com.drivetheory.app.domain.usecase.progress.ResetProgressUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import com.drivetheory.app.domain.usecase.settings.SetCountryUseCase
import com.drivetheory.app.domain.usecase.settings.SetLanguageUseCase
import com.drivetheory.app.domain.usecase.settings.SetTestDateUseCase
import com.drivetheory.app.domain.usecase.settings.SetThemeUseCase
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.dropInEntrance
import com.drivetheory.app.ui.strings.LocalStrings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class SettingsViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val setCountry: SetCountryUseCase,
    private val setLanguage: SetLanguageUseCase,
    private val resetProgress: ResetProgressUseCase,
    private val setTheme: SetThemeUseCase,
    private val setTestDate: SetTestDateUseCase,
    private val today: GetTodayUseCase,
) : ViewModel() {

    val settings: StateFlow<AppSettings?> = observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onCountry(country: Country) {
        viewModelScope.launch { setCountry(country) }
    }

    fun onLanguage(language: String) {
        viewModelScope.launch { setLanguage(language) }
    }

    fun onTheme(theme: ThemeMode) {
        viewModelScope.launch { setTheme(theme) }
    }

    /** Null removes the date. */
    fun onTestDate(date: LocalDate?) {
        viewModelScope.launch { setTestDate(date) }
    }

    fun today(): LocalDate = today.invoke()

    fun onReset() {
        val country = settings.value?.country ?: return
        viewModelScope.launch { resetProgress(country) }
    }
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    var pickDate by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { AppTopBar(title = strings.settings, onBack = onBack, showLanguageToggle = false) }) { padding ->
        val current = settings ?: return@Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SettingsHeader(country = current.country, language = current.language, modifier = Modifier.dropInEntrance(0))
            SettingsSection(title = strings.country, icon = Icons.Rounded.Public, index = 1) {
                CountryTiles(selected = current.country, onSelect = viewModel::onCountry)
            }
            SettingsSection(title = strings.language, icon = Icons.Rounded.Translate, index = 2) {
                val codes = current.country?.languages ?: listOf(Country.ENGLISH)
                SlidingSelector(
                    options = codes.map { it to strings.languageName(it) },
                    selected = current.language,
                    onSelect = viewModel::onLanguage,
                )
            }
            SettingsSection(title = strings.appearance, icon = Icons.Rounded.Palette, index = 3) {
                ThemeTiles(selected = current.theme, onSelect = viewModel::onTheme)
            }
            SettingsSection(title = strings.testDate, icon = Icons.Rounded.Flag, index = 4) {
                TestDateCard(
                    date = current.testDate,
                    today = viewModel.today(),
                    onPick = { pickDate = true },
                    onRemove = { viewModel.onTestDate(null) },
                )
            }
            ResetCard(onClick = { confirmReset = true }, modifier = Modifier.dropInEntrance(5))
            SettingsSection(title = strings.about, icon = Icons.Rounded.Info, index = 6) {
                Text(strings.aboutBody, style = MaterialTheme.typography.bodyMedium)
                VSpace(8.dp)
                Text(
                    strings.imageCredits,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    if (pickDate) {
        TestDateDialog(
            initial = settings?.testDate,
            today = viewModel.today(),
            onPick = { date ->
                pickDate = false
                viewModel.onTestDate(date)
            },
            onDismiss = { pickDate = false },
        )
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(strings.resetProgress) },
            text = { Text(strings.resetProgressBody) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        viewModel.onReset()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text(strings.reset) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(strings.cancel) } },
        )
    }
}

/** The Material date picker: only today and later can be picked. It works in UTC midnights; the app in local dates. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestDateDialog(initial: LocalDate?, today: LocalDate, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val todayMillis = today.toEpochDays() * MILLIS_PER_DAY
    val selectable = remember(todayMillis) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayMillis

            override fun isSelectableYear(year: Int) = year >= today.year
        }
    }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial?.takeIf { it >= today }?.let { it.toEpochDays() * MILLIS_PER_DAY },
        selectableDates = selectable,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = { state.selectedDateMillis?.let { onPick(LocalDate.fromEpochDays(it / MILLIS_PER_DAY)) } },
            ) { Text(strings.ok) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    ) {
        DatePicker(state = state)
    }
}

private const val MILLIS_PER_DAY = 86_400_000L
