package com.drivetheory.app.ui.drive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.drive.DriveTimeline
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Cue
import com.drivetheory.app.domain.model.Drive
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.domain.usecase.drive.GetDrivesUseCase
import com.drivetheory.app.domain.usecase.practice.RecordAnswerUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DriveUiState(
    val loading: Boolean = true,
    val missing: Boolean = false,
    val country: Country? = null,
    val drive: Drive? = null,
    val timeline: DriveTimeline? = null,
    val playing: Boolean = false,
    /** The cue the drive has stopped at, while its questions are shown. */
    val cueIndex: Int? = null,
    val questionIndex: Int = 0,
    val selected: Set<Int> = emptySet(),
    val revealed: Boolean = false,
    val lastCorrect: Boolean = false,
    /** The next cue the drive will stop at. */
    val nextCue: Int = 0,
    /** Per question id, whether it was answered right on this run. */
    val results: Map<String, Boolean> = emptyMap(),
    val finished: Boolean = false,
    /** Bumped when the picture must jump to [DriveViewModel.position] (a seek or a restart). */
    val jumpTick: Int = 0,
    val cheerTick: Int = 0,
    val wrongTick: Int = 0,
) {
    val cue: Cue? get() = cueIndex?.let { drive?.cues?.getOrNull(it) }
    val question: Question? get() = cue?.questions?.getOrNull(questionIndex)
    val totalQuestions: Int get() = drive?.cues?.sumOf { it.questions.size } ?: 0
    val rightCount: Int get() = results.values.count { it }
}

/**
 * Plays one drive. The picture keeps its own clock while it plays (60 updates a second would be too many for a
 * state flow); it reports each cue it reaches and the end, and leaves its time in [position] for a rotation or a seek.
 */
class DriveViewModel(
    private val driveId: String,
    private val observeSettings: ObserveSettingsUseCase,
    private val getDrives: GetDrivesUseCase,
    private val recordAnswer: RecordAnswerUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DriveUiState())
    val state: StateFlow<DriveUiState> = _state.asStateFlow()

    /** Seconds into the drive, as last drawn. Not a state: it changes every frame. */
    var position: Float = 0f
        private set

    init {
        viewModelScope.launch {
            val country = observeSettings().first().country
            val drive = country?.let { c -> getDrives(c).getOrNull()?.firstOrNull { it.id == driveId } }
            if (country == null || drive == null) {
                _state.update { it.copy(loading = false, missing = true) }
                return@launch
            }
            val timeline = withContext(Dispatchers.Default) { DriveTimeline(drive) }
            _state.update { DriveUiState(loading = false, country = country, drive = drive, timeline = timeline) }
        }
    }

    fun onTick(time: Float) {
        position = time
    }

    fun onPlay() {
        if (_state.value.finished) {
            onRestart()
            return
        }
        _state.update { if (it.cueIndex != null || it.timeline == null) it else it.copy(playing = true) }
    }

    fun onPause(time: Float) {
        position = time
        _state.update { it.copy(playing = false) }
    }

    fun onCueReached(index: Int, time: Float) {
        position = time
        _state.update {
            if (index != it.nextCue) return@update it
            it.copy(
                playing = false,
                cueIndex = index,
                questionIndex = 0,
                selected = emptySet(),
                revealed = false,
                nextCue = index + 1,
            )
        }
    }

    fun onFinished(time: Float) {
        position = time
        _state.update { it.copy(playing = false, finished = true) }
    }

    /** Jumps to [time]. The drive stops again at every cue after that point, answered or not. */
    fun onSeek(time: Float) {
        val current = _state.value
        val timeline = current.timeline ?: return
        if (current.cueIndex != null) return
        val target = time.coerceIn(0f, timeline.duration)
        position = target
        val next = timeline.cueTimes.indexOfFirst { it > target + 0.05f }.let { if (it < 0) timeline.cueTimes.size else it }
        _state.update {
            it.copy(nextCue = next, finished = false, jumpTick = it.jumpTick + 1)
        }
    }

    fun onRestart() {
        position = 0f
        _state.update {
            it.copy(
                playing = true,
                cueIndex = null,
                questionIndex = 0,
                selected = emptySet(),
                revealed = false,
                nextCue = 0,
                results = emptyMap(),
                finished = false,
                jumpTick = it.jumpTick + 1,
            )
        }
    }

    /** [questionId] is the question the tapped option belongs to: a late tap on an old question is ignored. */
    fun onOptionClick(questionId: String, index: Int) {
        val current = _state.value
        val question = current.question ?: return
        if (question.id != questionId || current.revealed) return
        if (question.isMultiSelect) {
            _state.update { it.copy(selected = if (index in it.selected) it.selected - index else it.selected + index) }
        } else {
            _state.update { it.copy(selected = setOf(index)) }
            reveal()
        }
    }

    fun onCheck() {
        if (_state.value.selected.isNotEmpty()) reveal()
    }

    private fun reveal() {
        val before = _state.value
        val question = before.question ?: return
        if (before.revealed) return
        val correct = question.isAnsweredCorrectly(before.selected)
        _state.update {
            it.copy(
                revealed = true,
                lastCorrect = correct,
                results = it.results + (question.id to correct),
                cheerTick = if (correct) it.cheerTick + 1 else it.cheerTick,
                wrongTick = if (correct) it.wrongTick else it.wrongTick + 1,
            )
        }
        val country = before.country ?: return
        viewModelScope.launch { recordAnswer(country, question.id, correct) }
    }

    /** After an answer: the cue's next question, or back on the road. */
    fun onContinue() {
        _state.update {
            val cue = it.cue ?: return@update it
            if (!it.revealed) return@update it
            if (it.questionIndex + 1 < cue.questions.size) {
                it.copy(questionIndex = it.questionIndex + 1, selected = emptySet(), revealed = false)
            } else {
                it.copy(cueIndex = null, questionIndex = 0, selected = emptySet(), revealed = false, playing = true)
            }
        }
    }
}
