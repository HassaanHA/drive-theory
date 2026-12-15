package com.drivetheory.app.ui.practice

import com.drivetheory.app.domain.model.PracticeKind
import com.drivetheory.app.domain.usecase.bank.GetBankUseCase
import com.drivetheory.app.domain.usecase.practice.GetPracticeQuestionsUseCase
import com.drivetheory.app.domain.usecase.practice.RecordAnswerUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import com.drivetheory.app.testutil.FakeBankRepository
import com.drivetheory.app.testutil.FakeProgressRepository
import com.drivetheory.app.testutil.FakeSettingsRepository
import com.drivetheory.app.testutil.bank
import com.drivetheory.app.testutil.questions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(count: Int = 3): PracticeViewModel {
        val bankRepository = FakeBankRepository(bank(questions("speed", count)))
        val progress = FakeProgressRepository()
        return PracticeViewModel(
            args = PracticeArgs(PracticeKind.TOPIC, "speed"),
            observeSettings = ObserveSettingsUseCase(FakeSettingsRepository()),
            getBank = GetBankUseCase(bankRepository),
            getPracticeQuestions = GetPracticeQuestionsUseCase(bankRepository, progress, Random(1)),
            recordAnswer = RecordAnswerUseCase(progress),
        )
    }

    @Test
    fun doubleTapOnNextDoesNotSkipAQuestion() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.onOptionClick(vm.state.value.current!!.id, 0)
        vm.onNext()
        vm.onNext()
        assertEquals(1, vm.state.value.index)
        assertFalse(vm.state.value.revealed)
        assertFalse(vm.state.value.finished)
    }

    @Test
    fun doubleTapOnTheLastNextFinishesOnce() = runTest {
        val vm = viewModel(count = 1)
        advanceUntilIdle()
        vm.onOptionClick(vm.state.value.current!!.id, 0)
        vm.onNext()
        vm.onNext()
        assertTrue(vm.state.value.finished)
        assertEquals(1, vm.state.value.correctCount)
    }

    @Test
    fun tapOnTheOutgoingQuestionIsIgnored() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        val first = vm.state.value.current!!
        vm.onOptionClick(first.id, 0)
        vm.onNext()
        vm.onOptionClick(first.id, 1)
        assertFalse(vm.state.value.revealed, "the new question must not be answered by a tap on the old one")
        assertTrue(vm.state.value.selected.isEmpty())
    }
}
