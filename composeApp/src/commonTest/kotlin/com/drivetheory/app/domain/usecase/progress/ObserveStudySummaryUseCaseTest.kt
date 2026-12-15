package com.drivetheory.app.domain.usecase.progress

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ProgressSnapshot
import com.drivetheory.app.domain.model.QuestionStat
import com.drivetheory.app.testutil.FakeBankRepository
import com.drivetheory.app.testutil.FakeClock
import com.drivetheory.app.testutil.FakeProgressRepository
import com.drivetheory.app.testutil.FakeSettingsRepository
import com.drivetheory.app.testutil.bank
import com.drivetheory.app.testutil.questions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ObserveStudySummaryUseCaseTest {

    /** 2026-12-13, noon UTC. */
    private val clock = FakeClock(kotlin.time.Instant.parse("2026-12-13T12:00:00Z"))
    private val today = GetTodayUseCase(clock) { TimeZone.UTC }

    private fun useCase(settings: FakeSettingsRepository, progress: ProgressSnapshot = ProgressSnapshot.EMPTY) =
        ObserveStudySummaryUseCase(
            settings,
            ObserveProgressOverviewUseCase(FakeBankRepository(bank(questions("speed", 10))), FakeProgressRepository(progress)),
            today,
        )

    @Test
    fun countsAnsweredQuestionsAndReadiness() = runTest {
        val stats = mapOf(
            "speed-0" to QuestionStat(correct = 1, wrong = 0, lastCorrect = true),
            "speed-1" to QuestionStat(correct = 1, wrong = 0, lastCorrect = true),
            "speed-2" to QuestionStat(correct = 0, wrong = 1, lastCorrect = false),
        )
        val summary = useCase(FakeSettingsRepository(Country.DK), ProgressSnapshot(stats, emptyList()))().first()
        assertEquals(Country.DK, summary.country)
        assertEquals("da", summary.language)
        assertEquals(3, summary.answered)
        assertEquals(10, summary.totalQuestions)
        assertEquals(20, summary.readinessPercent) // 2 of 10 right the last time
    }

    @Test
    fun countsDaysToTheTest() = runTest {
        val settings = FakeSettingsRepository(Country.DK)
        settings.setTestDate(LocalDate(2026, 12, 25))
        assertEquals(12, useCase(settings)().first().daysToTest)
        settings.setTestDate(LocalDate(2026, 12, 13))
        assertEquals(0, useCase(settings)().first().daysToTest)
    }

    @Test
    fun aPassedOrMissingTestDateHasNoCountdown() = runTest {
        val settings = FakeSettingsRepository(Country.DK)
        assertNull(useCase(settings)().first().daysToTest)
        settings.setTestDate(LocalDate(2026, 12, 12))
        assertNull(useCase(settings)().first().daysToTest)
    }

    @Test
    fun noCountryYetStillGivesASummary() = runTest {
        val summary = useCase(FakeSettingsRepository(country = null))().first()
        assertNull(summary.country)
        assertEquals(0, summary.totalQuestions)
    }
}
