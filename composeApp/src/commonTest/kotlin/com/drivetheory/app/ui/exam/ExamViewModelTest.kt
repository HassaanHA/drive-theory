package com.drivetheory.app.ui.exam

import com.drivetheory.app.domain.model.Category
import com.drivetheory.app.domain.usecase.exam.BuildMockExamUseCase
import com.drivetheory.app.domain.usecase.exam.GradeExamUseCase
import com.drivetheory.app.domain.usecase.exam.SaveExamResultUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import com.drivetheory.app.testutil.FakeBankRepository
import com.drivetheory.app.testutil.FakeClock
import com.drivetheory.app.testutil.FakeProgressRepository
import com.drivetheory.app.testutil.FakeSettingsRepository
import com.drivetheory.app.testutil.bank
import com.drivetheory.app.testutil.questions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class ExamViewModelTest {

    private val clock = FakeClock()
    private val progress = FakeProgressRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    /** A started 25-minute Danish mock test. */
    private fun TestScope.startedExam(): ExamViewModel {
        val bankRepository = FakeBankRepository(bank(questions(Category.SIGNS, 10) + questions("speed", 30)))
        val vm = ExamViewModel(
            observeSettings = ObserveSettingsUseCase(FakeSettingsRepository()),
            buildMockExam = BuildMockExamUseCase(bankRepository, Random(1)),
            gradeExam = GradeExamUseCase(),
            saveExamResult = SaveExamResultUseCase(progress, clock),
            clock = clock,
        )
        runCurrent()
        assertEquals(ExamPhase.INTRO, vm.state.value.phase)
        vm.onStart()
        runCurrent()
        assertEquals(ExamPhase.RUNNING, vm.state.value.phase)
        return vm
    }

    @Test
    fun countdownFollowsTheClock() = runTest {
        val vm = startedExam()
        assertEquals(25 * 60, vm.state.value.secondsLeft)
        clock.now += 90.seconds
        advanceTimeBy(300)
        assertEquals(25 * 60 - 90, vm.state.value.secondsLeft)
        vm.onSubmit()
        runCurrent()
    }

    @Test
    fun testEndsOnTimeEvenIfTheAppWasInTheBackground() = runTest {
        val vm = startedExam()
        // No ticks ran while the app was suspended, but the real time is past the end.
        clock.now += 26.minutes
        advanceTimeBy(300)
        runCurrent()
        assertEquals(ExamPhase.RESULT, vm.state.value.phase)
        assertTrue(vm.state.value.timeUp)
        assertEquals(1, progress.examsAdded.size, "the result is saved once")
    }

    @Test
    fun tapOnTheOutgoingQuestionIsIgnored() = runTest {
        val vm = startedExam()
        val first = vm.state.value.current!!
        vm.onNext()
        vm.onOptionClick(first.id, 2)
        assertTrue(vm.state.value.answers.isEmpty())
        vm.onOptionClick(vm.state.value.current!!.id, 2)
        assertEquals(setOf(2), vm.state.value.answers[vm.state.value.current!!.id])
        vm.onSubmit()
        runCurrent()
    }
}
