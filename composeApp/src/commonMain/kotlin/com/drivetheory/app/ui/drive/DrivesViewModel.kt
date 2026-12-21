package com.drivetheory.app.ui.drive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.drive.DriveTimeline
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Drive
import com.drivetheory.app.domain.repository.ProgressRepository
import com.drivetheory.app.domain.usecase.drive.GetDrivesUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

/** One drive in the list: how long it takes and how many of its questions were last answered right. */
data class DriveSummary(
    val drive: Drive,
    val minutes: Int,
    val questions: Int,
    val right: Int,
)

data class DrivesUiState(
    val loading: Boolean = true,
    val missing: Boolean = false,
    val country: Country? = null,
    val drives: List<DriveSummary> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class DrivesViewModel(
    observeSettings: ObserveSettingsUseCase,
    getDrives: GetDrivesUseCase,
    progressRepository: ProgressRepository,
) : ViewModel() {

    val state: StateFlow<DrivesUiState> = observeSettings()
        .map { it.country }
        .distinctUntilChanged()
        .flatMapLatest { country ->
            if (country == null) return@flatMapLatest flowOf(DrivesUiState(loading = false, missing = true))
            flow {
                val drives = getDrives(country).getOrNull()
                if (drives == null) {
                    emit(DrivesUiState(loading = false, missing = true, country = country))
                    return@flow
                }
                // Simulating a drive takes a few milliseconds each: off the main thread.
                val minutes = withContext(Dispatchers.Default) {
                    drives.associate { it.id to (DriveTimeline(it).duration / 60f) }
                }
                progressRepository.observeProgress(country).collect { progress ->
                    emit(
                        DrivesUiState(
                            loading = false,
                            country = country,
                            drives = drives.map { drive ->
                                val ids = drive.cues.flatMap { cue -> cue.questions.map { it.id } }.distinct()
                                DriveSummary(
                                    drive = drive,
                                    minutes = kotlin.math.max(1, kotlin.math.round(minutes[drive.id] ?: 1f).toInt()),
                                    questions = ids.size,
                                    right = ids.count { progress.stats[it]?.lastCorrect == true },
                                )
                            },
                        ),
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DrivesUiState())
}
