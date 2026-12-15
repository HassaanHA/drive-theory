package com.drivetheory.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.model.ProgressOverview
import com.drivetheory.app.domain.model.daysUntil
import com.drivetheory.app.domain.usecase.progress.GetTodayUseCase
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.domain.usecase.progress.ObserveProgressOverviewUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Progress of the selected country. Shared by Home and the topic list. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    observeSettings: ObserveSettingsUseCase,
    observeProgressOverview: ObserveProgressOverviewUseCase,
    today: GetTodayUseCase,
) : ViewModel() {

    /** Days to the member's test, null without a date. */
    val daysToTest: StateFlow<Int?> = observeSettings()
        .map { settings -> settings.testDate?.let { daysUntil(today(), it) } }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val overview: StateFlow<ResultState<ProgressOverview>> = observeSettings()
        .map { it.country }
        .distinctUntilChanged()
        .flatMapLatest { country ->
            if (country == null) flowOf(ResultState.Error(IllegalStateException("No country"))) else observeProgressOverview(country)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResultState.Loading)
}
