package com.drivetheory.app.domain.usecase.progress

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ProgressOverview
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.testutil.FakeBankRepository
import com.drivetheory.app.testutil.FakeProgressRepository
import com.drivetheory.app.testutil.bank
import com.drivetheory.app.testutil.questions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ObserveProgressOverviewUseCaseTest {

    @Test
    fun firstEmissionIsTheOverviewNotLoading() = runTest {
        // A restart (coming back to Home) must not flash a spinner: the flow never emits Loading itself.
        val useCase = ObserveProgressOverviewUseCase(
            FakeBankRepository(bank(questions("speed", 4) + questions("parking", 2))),
            FakeProgressRepository(),
        )
        val first = assertIs<ResultState.Success<ProgressOverview>>(useCase(Country.DK).first())
        assertEquals(6, first.data.totalQuestions)
        assertEquals(2, first.data.topics.size)
    }
}
