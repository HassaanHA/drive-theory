package com.drivetheory.app.domain.usecase.practice

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.PracticeKind
import com.drivetheory.app.domain.model.ProgressSnapshot
import com.drivetheory.app.domain.model.QuestionStat
import com.drivetheory.app.testutil.FakeBankRepository
import com.drivetheory.app.testutil.FakeProgressRepository
import com.drivetheory.app.testutil.bank
import com.drivetheory.app.testutil.questions
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetPracticeQuestionsUseCaseTest {

    private val speed = questions("speed", 6)
    private val parking = questions("parking", 30)

    // speed-0 and speed-1 right last time, speed-2 wrong last time, the rest never answered.
    private val progress = ProgressSnapshot(
        stats = mapOf(
            "speed-0" to QuestionStat(correct = 1, wrong = 0, lastCorrect = true),
            "speed-1" to QuestionStat(correct = 2, wrong = 1, lastCorrect = true),
            "speed-2" to QuestionStat(correct = 1, wrong = 1, lastCorrect = false),
            "parking-4" to QuestionStat(correct = 0, wrong = 1, lastCorrect = false),
        ),
        exams = emptyList(),
    )

    private val useCase = GetPracticeQuestionsUseCase(
        bankRepository = FakeBankRepository(bank(speed + parking)),
        progressRepository = FakeProgressRepository(progress),
        random = Random(3),
    )

    @Test
    fun topicPutsUnansweredAndWrongFirst() = runTest {
        val result = useCase(Country.DK, PracticeKind.TOPIC, "speed").getOrThrow()
        assertEquals(speed.map { it.id }.toSet(), result.map { it.id }.toSet(), "only that topic, all of it")
        assertEquals(setOf("speed-0", "speed-1"), result.takeLast(2).map { it.id }.toSet(), "right ones last")
    }

    @Test
    fun mistakesAreTheQuestionsLastAnsweredWrong() = runTest {
        val result = useCase(Country.DK, PracticeKind.MISTAKES, null).getOrThrow()
        assertEquals(setOf("speed-2", "parking-4"), result.map { it.id }.toSet())
    }

    @Test
    fun quickIsALimitedRandomSet() = runTest {
        val result = useCase(Country.DK, PracticeKind.QUICK, null).getOrThrow()
        assertEquals(GetPracticeQuestionsUseCase.QUICK_SIZE, result.size)
        assertEquals(result.size, result.map { it.id }.toSet().size)
    }

    @Test
    fun unknownTopicGivesAnEmptySession() = runTest {
        val result = useCase(Country.DK, PracticeKind.TOPIC, "no-such-topic").getOrThrow()
        assertTrue(result.isEmpty())
    }
}
