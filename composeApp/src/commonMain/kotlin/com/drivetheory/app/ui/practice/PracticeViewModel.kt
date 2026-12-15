package com.drivetheory.app.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Localized
import com.drivetheory.app.domain.model.PracticeKind
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.domain.usecase.bank.GetBankUseCase
import com.drivetheory.app.domain.usecase.practice.GetPracticeQuestionsUseCase
import com.drivetheory.app.domain.usecase.practice.RecordAnswerUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeArgs(
    val kind: PracticeKind,
    val categoryKey: String?,
)

data class PracticeUiState(
    val loading: Boolean = true,
    val missing: Boolean = false,
    val kind: PracticeKind = PracticeKind.QUICK,
    val topicName: Localized? = null,
    val questions: List<Question> = emptyList(),
    val index: Int = 0,
    val selected: Set<Int> = emptySet(),
    val revealed: Boolean = false,
    val lastCorrect: Boolean = false,
    val correctCount: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val finished: Boolean = false,
    /** Bumped on every right answer: drives the confetti burst. */
    val cheerTick: Int = 0,
    /** Bumped on every wrong answer: drives the shake. */
    val wrongTick: Int = 0,
) {
    val current: Question? get() = questions.getOrNull(index)
}

class PracticeViewModel(
    private val args: PracticeArgs,
    private val observeSettings: ObserveSettingsUseCase,
    private val getBank: GetBankUseCase,
    private val getPracticeQuestions: GetPracticeQuestionsUseCase,
    private val recordAnswer: RecordAnswerUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PracticeUiState(kind = args.kind))
    val state: StateFlow<PracticeUiState> = _state.asStateFlow()

    private var country: Country? = null

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { PracticeUiState(kind = args.kind) }
            val selectedCountry = observeSettings().first().country
            country = selectedCountry
            if (selectedCountry == null) {
                _state.update { it.copy(loading = false, missing = true) }
                return@launch
            }
            val topicName = args.categoryKey?.let { key ->
                getBank(selectedCountry).getOrNull()?.categories?.firstOrNull { it.key == key }?.name
            }
            getPracticeQuestions(selectedCountry, args.kind, args.categoryKey)
                .onSuccess { questions ->
                    _state.update { it.copy(loading = false, questions = questions, topicName = topicName) }
                }
                .onFailure { _state.update { it.copy(loading = false, missing = true) } }
        }
    }

    /** [questionId] is the question the tapped option belongs to: a tap on the outgoing question is ignored. */
    fun onOptionClick(questionId: String, index: Int) {
        val current = _state.value
        val question = current.current ?: return
        if (question.id != questionId || current.revealed) return
        if (question.isMultiSelect) {
            _state.update {
                it.copy(selected = if (index in it.selected) it.selected - index else it.selected + index)
            }
        } else {
            _state.update { it.copy(selected = setOf(index)) }
            reveal()
        }
    }

    /** Multi-select questions are checked with a button once the member has ticked their options. */
    fun onCheck() {
        if (_state.value.selected.isNotEmpty()) reveal()
    }

    private fun reveal() {
        val before = _state.value
        val question = before.current ?: return
        if (before.revealed) return
        val correct = question.isAnsweredCorrectly(before.selected)
        _state.update {
            val streak = if (correct) it.streak + 1 else 0
            it.copy(
                revealed = true,
                lastCorrect = correct,
                correctCount = it.correctCount + if (correct) 1 else 0,
                streak = streak,
                bestStreak = maxOf(it.bestStreak, streak),
                cheerTick = if (correct) it.cheerTick + 1 else it.cheerTick,
                wrongTick = if (correct) it.wrongTick else it.wrongTick + 1,
            )
        }
        val selectedCountry = country ?: return
        viewModelScope.launch { recordAnswer(selectedCountry, question.id, correct) }
    }

    fun onNext() {
        _state.update {
            // Only from an answered question: a second tap while the button animates away must not skip one.
            if (!it.revealed || it.finished) return@update it
            if (it.index + 1 < it.questions.size) {
                it.copy(index = it.index + 1, selected = emptySet(), revealed = false)
            } else {
                it.copy(finished = true)
            }
        }
    }

    fun onRestart() = load()
}
