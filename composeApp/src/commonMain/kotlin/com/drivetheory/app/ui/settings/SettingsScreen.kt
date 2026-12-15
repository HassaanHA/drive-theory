package com.drivetheory.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.Alignment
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
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.staggeredEntrance
import com.drivetheory.app.ui.country.flagOf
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
    Scaffold(topBar = { AppTopBar(title = strings.settings, onBack = onBack) }) { padding ->
        val current = settings ?: return@Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(strings.country, style = MaterialTheme.typography.titleMedium, modifier = Modifier.staggeredEntrance(0))
            Country.entries.forEachIndexed { index, country ->
                ChoiceRow(
                    label = "${flagOf(country)}  ${strings.countryName(country)}",
                    selected = current.country == country,
                    onClick = { viewModel.onCountry(country) },
                    modifier = Modifier.staggeredEntrance(index + 1),
                )
            }
            VSpace(8.dp)
            Text(strings.language, style = MaterialTheme.typography.titleMedium, modifier = Modifier.staggeredEntrance(3))
            (current.country?.languages ?: listOf(Country.ENGLISH)).forEachIndexed { index, code ->
                ChoiceRow(
                    label = strings.languageName(code),
                    selected = current.language == code,
                    onClick = { viewModel.onLanguage(code) },
                    modifier = Modifier.staggeredEntrance(index + 4),
                )
            }
            VSpace(8.dp)
            Text(strings.appearance, style = MaterialTheme.typography.titleMedium, modifier = Modifier.staggeredEntrance(6))
            ThemeMode.entries.forEachIndexed { index, theme ->
                ChoiceRow(
                    label = strings.themeName(theme),
                    selected = current.theme == theme,
                    onClick = { viewModel.onTheme(theme) },
                    modifier = Modifier.staggeredEntrance(index + 7),
                )
            }
            VSpace(8.dp)
            Text(strings.testDate, style = MaterialTheme.typography.titleMedium, modifier = Modifier.staggeredEntrance(10))
            TestDateRow(
                date = current.testDate,
                onPick = { pickDate = true },
                onRemove = { viewModel.onTestDate(null) },
                modifier = Modifier.staggeredEntrance(11),
            )
            VSpace(12.dp)
            OutlinedButton(
                onClick = { confirmReset = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().staggeredEntrance(12),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                Text(strings.resetProgress, modifier = Modifier.padding(start = 8.dp))
            }
            VSpace(16.dp)
            Text(strings.about, style = MaterialTheme.typography.titleMedium)
            Text(strings.aboutBody, style = MaterialTheme.typography.bodyMedium)
            Text(
                strings.imageCredits,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PressableSurface(
        onClick = onClick,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            Box(modifier = Modifier.padding(start = 4.dp)) {
                Text(label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun TestDateRow(date: LocalDate?, onPick: () -> Unit, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    PressableSurface(
        onClick = onPick,
        color = if (date != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Event, contentDescription = null)
            Text(
                text = if (date == null) strings.testDateNotSet else strings.formatDate(date),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 10.dp),
            )
            if (date != null) {
                TextButton(onClick = onRemove) { Text(strings.removeTestDate) }
            }
        }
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
