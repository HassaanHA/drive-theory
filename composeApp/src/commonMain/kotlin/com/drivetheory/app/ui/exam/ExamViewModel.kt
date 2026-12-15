package com.drivetheory.app.ui.exam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ExamOutcome
import com.drivetheory.app.domain.model.ExamRules
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.domain.usecase.exam.BuildMockExamUseCase
import com.drivetheory.app.domain.usecase.exam.GradeExamUseCase
import com.drivetheory.app.domain.usecase.exam.SaveExamResultUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

enum class ExamPhase { LOADING, MISSING, INTRO, RUNNING, RESULT }

data class ExamUiState(
    val phase: ExamPhase = ExamPhase.LOADING,
    val rules: ExamRules? = null,
    val questions: List<Question> = emptyList(),
    val index: Int = 0,
    val answers: Map<String, Set<Int>> = emptyMap(),
    val secondsLeft: Int = 0,
    val timeUp: Boolean = false,
    val outcome: ExamOutcome? = null,
) {
    val current: Question? get() = questions.getOrNull(index)
    val unanswered: Int get() = questions.count { answers[it.id].isNullOrEmpty() }
}

class ExamViewModel(
    private val observeSettings: ObserveSettingsUseCase,
    private val buildMockExam: BuildMockExamUseCase,
    private val gradeExam: GradeExamUseCase,
    private val saveExamResult: SaveExamResultUseCase,
    private val clock: Clock = Clock.System,
) : ViewModel() {

    private val _state = MutableStateFlow(ExamUiState())
    val state: StateFlow<ExamUiState> = _state.asStateFlow()

    private var country: Country? = null
    private var timer: Job? = null

    init {
        prepare()
    }

    private fun prepare() {
        timer?.cancel()
        viewModelScope.launch {
            _state.value = ExamUiState()
            val selectedCountry = observeSettings().first().country
            country = selectedCountry
            val exam = selectedCountry?.let { buildMockExam(it).getOrNull() }
            if (exam == null || exam.questions.isEmpty()) {
                _state.update { it.copy(phase = ExamPhase.MISSING) }
                return@launch
            }
            _state.update {
                it.copy(
                    phase = ExamPhase.INTRO,
                    rules = exam.rules,
                    questions = exam.questions,
                    secondsLeft = exam.rules.minutes * 60,
                )
            }
        }
    }

    fun onStart() {
        val rules = _state.value.rules ?: return
        if (_state.value.phase != ExamPhase.INTRO) return
        _state.update { it.copy(phase = ExamPhase.RUNNING) }
        // Count down to a fixed end time, not by ticks: ticks stop while the app is in the background or the phone
        // sleeps, and the test must end on time anyway.
        val deadline = clock.now() + rules.minutes.minutes
        timer = viewModelScope.launch {
            while (true) {
                val millisLeft = (deadline - clock.now()).inWholeMilliseconds
                val secondsLeft = ((millisLeft + 999) / 1_000).coerceAtLeast(0).toInt()
                _state.update { it.copy(secondsLeft = secondsLeft) }
                if (secondsLeft == 0) break
                delay(TICK_MILLIS)
            }
            submit(timeUp = true)
        }
    }

    /** [questionId] is the question the tapped option belongs to: a tap on the outgoing question is ignored. */
    fun onOptionClick(questionId: String, index: Int) {
        val question = _state.value.current ?: return
        if (question.id != questionId || _state.value.phase != ExamPhase.RUNNING) return
        _state.update {
            val old = it.answers[question.id].orEmpty()
            val new = if (question.isMultiSelect) {
                if (index in old) old - index else old + index
            } else {
                setOf(index)
            }
            it.copy(answers = it.answers + (question.id to new))
        }
    }

    fun onGoTo(index: Int) {
        _state.update { it.copy(index = index.coerceIn(0, (it.questions.size - 1).coerceAtLeast(0))) }
    }

    fun onNext() = onGoTo(_state.value.index + 1)

    fun onPrevious() = onGoTo(_state.value.index - 1)

    fun onSubmit() = submit(timeUp = false)

    private fun submit(timeUp: Boolean) {
        val current = _state.value
        val rules = current.rules ?: return
        if (current.phase != ExamPhase.RUNNING) return
        timer?.cancel()
        val outcome = gradeExam(current.questions, current.answers, rules)
        _state.update { it.copy(phase = ExamPhase.RESULT, outcome = outcome, timeUp = timeUp) }
        val selectedCountry = country ?: return
        viewModelScope.launch { saveExamResult(selectedCountry, outcome) }
    }

    fun onRetake() = prepare()

    private companion object {
        const val TICK_MILLIS = 250L
    }
}
