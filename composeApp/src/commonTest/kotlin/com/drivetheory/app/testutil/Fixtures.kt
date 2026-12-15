package com.drivetheory.app.testutil

import com.drivetheory.app.domain.model.AnswerOption
import com.drivetheory.app.domain.model.AppSettings
import com.drivetheory.app.domain.model.Bank
import com.drivetheory.app.domain.model.Category
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import com.drivetheory.app.domain.model.ExamRecord
import com.drivetheory.app.domain.model.ExamRules
import com.drivetheory.app.domain.model.Localized
import com.drivetheory.app.domain.model.ProgressSnapshot
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.domain.repository.BankRepository
import com.drivetheory.app.domain.repository.ProgressRepository
import com.drivetheory.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Clock
import kotlin.time.Instant

/** The Danish test format: 25 questions, 25 minutes, at most 5 mistakes. */
val DK_RULES = ExamRules(questions = 25, minutes = 25, passMark = 20, maxSignQuestions = 6)

fun loc(text: String): Localized = Localized(mapOf(Country.ENGLISH to text))

fun question(
    id: String,
    category: String,
    correct: Set<Int> = setOf(0),
    optionCount: Int = 4,
): Question = Question(
    id = id,
    category = category,
    image = if (category == Category.SIGNS) "signs/dk/$id.png" else null,
    text = loc("Question $id"),
    options = List(optionCount) { AnswerOption(text = loc("Option $it"), image = null) },
    correct = correct,
    explanation = loc("Because $id"),
    source = "Test",
)

/** [count] questions of one category, ids `<category>-<n>`. */
fun questions(category: String, count: Int): List<Question> = List(count) { question("$category-$it", category) }

fun bank(
    questions: List<Question>,
    rules: ExamRules = DK_RULES,
    country: Country = Country.DK,
): Bank = Bank(
    country = country,
    version = 1,
    languages = country.languages,
    exam = rules,
    categories = questions.map { it.category }.distinct().map { Category(key = it, name = loc(it)) },
    guide = emptyList(),
    questions = questions,
)

class FakeBankRepository(private val bank: Bank) : BankRepository {
    override suspend fun getBank(country: Country): Result<Bank> = Result.success(bank)
}

class FakeSettingsRepository(country: Country? = Country.DK) : SettingsRepository {
    val state = MutableStateFlow(AppSettings(country = country, language = country?.nativeLanguage ?: Country.ENGLISH))

    override fun observeSettings(): Flow<AppSettings> = state

    override suspend fun setCountry(country: Country) {
        state.value = state.value.copy(country = country)
    }

    override suspend fun setLanguage(language: String) {
        state.value = state.value.copy(language = language)
    }

    override suspend fun setTheme(theme: ThemeMode) {
        state.value = state.value.copy(theme = theme)
    }

    override suspend fun setTestDate(date: kotlinx.datetime.LocalDate?) {
        state.value = state.value.copy(testDate = date)
    }
}

/** A clock the test moves by hand. */
class FakeClock(var now: Instant = Instant.fromEpochMilliseconds(0)) : Clock {
    override fun now(): Instant = now
}

class FakeProgressRepository(initial: ProgressSnapshot = ProgressSnapshot.EMPTY) : ProgressRepository {
    val examsAdded = mutableListOf<ExamRecord>()
    val state = MutableStateFlow(initial)

    override fun observeProgress(country: Country): Flow<ProgressSnapshot> = state

    override suspend fun recordAnswer(country: Country, questionId: String, correct: Boolean) = Unit

    override suspend fun addExam(country: Country, record: ExamRecord) {
        examsAdded += record
    }

    override suspend fun reset(country: Country) {
        state.value = ProgressSnapshot.EMPTY
    }
}
