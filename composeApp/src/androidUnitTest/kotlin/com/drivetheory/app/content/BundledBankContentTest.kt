package com.drivetheory.app.content

import com.drivetheory.app.data.dto.BankDto
import com.drivetheory.app.data.dto.QuestionDto
import com.drivetheory.app.data.mapper.toDomain
import com.drivetheory.app.domain.model.Bank
import com.drivetheory.app.domain.model.Category
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.usecase.bank.GetSignsUseCase
import com.drivetheory.app.domain.usecase.exam.BuildMockExamUseCase
import com.drivetheory.app.testutil.FakeBankRepository
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Checks the real bundled banks (`files/<country>/bank.json`), as the app reads them: every question loads, is
 * answerable, is complete in every language and points only at images the app ships.
 */
class BundledBankContentTest {

    private val json = Json { ignoreUnknownKeys = true }

    // Gradle runs unit tests from the module folder; an IDE run may start from the project root.
    private val resources: File = listOf("src/commonMain/composeResources", "composeApp/src/commonMain/composeResources")
        .map(::File)
        .firstOrNull { it.isDirectory }
        ?: fail("composeResources folder not found from ${File(".").absolutePath}")

    private fun readDto(country: Country): BankDto =
        json.decodeFromString(BankDto.serializer(), File(resources, "files/${country.code}/bank.json").readText())

    private fun readBank(country: Country): Bank = readDto(country).toDomain(country)

    private fun assertNoProblems(what: String, problems: List<String>) {
        assertTrue(problems.isEmpty(), "$what: ${problems.size} problem(s)\n" + problems.take(30).joinToString("\n"))
    }

    @Test
    fun everyCountryHasAtLeast1000Questions() {
        Country.entries.forEach { country ->
            val count = readBank(country).questions.size
            assertTrue(count >= 1000, "${country.code}: only $count questions")
        }
    }

    @Test
    fun noQuestionIsDroppedAndIdsAreUnique() {
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val bank = dto.toDomain(country)
            val dropped = dto.questions.map { it.id } - bank.questions.map { it.id }.toSet()
            assertNoProblems("${country.code} unanswerable questions", dropped)
            val duplicates = bank.questions.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys.toList()
            assertNoProblems("${country.code} duplicate ids", duplicates)
        }
    }

    @Test
    fun bankLanguagesMatchTheCountry() {
        Country.entries.forEach { country ->
            assertEquals(country.languages, readDto(country).languages, country.code)
        }
    }

    @Test
    fun everyTextExistsInEveryLanguage() {
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val problems = buildList {
                dto.questions.forEach { q ->
                    dto.languages.forEach { lang ->
                        if (q.question[lang].isNullOrBlank()) add("${q.id}: question missing $lang")
                        if (q.explanation[lang].isNullOrBlank()) add("${q.id}: explanation missing $lang")
                        q.options.forEachIndexed { i, o ->
                            if (o.image == null && o.text[lang].isNullOrBlank()) add("${q.id}: option $i missing $lang")
                        }
                    }
                    if (q.source.isBlank()) add("${q.id}: no source")
                }
                dto.categories.forEach { c ->
                    dto.languages.filter { c.name[it].isNullOrBlank() }.forEach { add("category ${c.key}: missing $it") }
                }
            }
            assertNoProblems("${country.code} missing texts", problems)
        }
    }

    @Test
    fun everyReferencedImageIsBundled() {
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val images = dto.questions.flatMap { q -> listOfNotNull(q.image) + q.options.mapNotNull { it.image } }
            val missing = images.distinct().filterNot { File(resources, "files/$it").isFile }
            assertNoProblems("${country.code} missing images", missing)
        }
    }

    @Test
    fun optionsAreDistinctAndAtMostFour() {
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val problems = buildList {
                dto.questions.forEach { q ->
                    if (q.options.size !in 2..4) add("${q.id}: ${q.options.size} options")
                    dto.languages.forEach { lang ->
                        val keys = q.options.map { o -> o.image ?: o.text[lang].orEmpty().trim().lowercase() }
                        if (keys.toSet().size != keys.size) add("${q.id}: two options are the same in $lang")
                    }
                }
            }
            assertNoProblems("${country.code} options", problems)
        }
    }

    @Test
    fun categoriesAndExamRulesAreConsistent() {
        Country.entries.forEach { country ->
            val bank = readBank(country)
            val keys = bank.categories.map { it.key }.toSet()
            val unknown = bank.questions.filter { it.category !in keys }.map { "${it.id}: ${it.category}" }
            assertNoProblems("${country.code} unknown categories", unknown)
            val empty = keys.filter { key -> bank.questions.none { it.category == key } }
            assertNoProblems("${country.code} empty categories", empty)
            with(bank.exam) {
                assertTrue(questions > 0 && minutes > 0, "${country.code}: exam format")
                // A test scored in error points (Germany) has no pass mark: the error-point limit decides instead.
                val limit = maxErrorPoints
                if (limit == null) {
                    assertTrue(passMark in 1..questions, "${country.code}: pass mark $passMark of $questions")
                } else {
                    assertTrue(limit in 0 until questions * 5, "${country.code}: error-point limit $limit")
                    val unscored = bank.questions.filter { it.points == null }.map { it.id }
                    assertNoProblems("${country.code} questions without error points", unscored)
                }
                assertTrue(maxSignQuestions in 0..questions, "${country.code}: sign cap $maxSignQuestions")
            }
        }
    }

    @Test
    fun mockExamFillsTheOfficialFormat() = runTest {
        Country.entries.forEach { country ->
            val bank = readBank(country)
            val exam = BuildMockExamUseCase(FakeBankRepository(bank), Random(1)).invoke(country).getOrThrow()
            assertEquals(bank.exam.questions, exam.questions.size, country.code)
            assertEquals(exam.questions.size, exam.questions.map { it.id }.toSet().size, "${country.code}: repeats")
            assertTrue(exam.questions.count { it.isSign } <= bank.exam.maxSignQuestions, "${country.code}: sign cap")
        }
    }

    @Test
    fun signLibraryHasEverySignQuestion() = runTest {
        Country.entries.forEach { country ->
            val bank = readBank(country)
            val signs = GetSignsUseCase(FakeBankRepository(bank)).invoke(country).getOrThrow()
            val meaningQuestions = bank.questions.count { it.id.startsWith("${country.code}-sign-") }
            assertTrue(signs.isNotEmpty(), "${country.code}: no signs")
            assertEquals(meaningQuestions, signs.size, "${country.code}: sign entries")
            assertTrue(bank.questions.filter { it.category == Category.SIGNS }.all { it.image != null || it.hasImageOptions })
        }
    }

    /** Hand-written questions with one right answer and text options only (generated sign questions excluded). */
    private fun oneAnswerTextQuestions(dto: BankDto): List<QuestionDto> = dto.questions.filter { q ->
        !q.id.contains("-sign-") && !q.id.contains("-signr-") && q.correct.size == 1 && q.options.none { it.image != null }
    }

    @Test
    fun noQuestionGivesItsAnswerAwayByLength() {
        // Same rule as tools/check_content.py: the right answer may be at most 1.3x the longest wrong one.
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val problems = buildList {
                oneAnswerTextQuestions(dto).forEach { q ->
                    dto.languages.forEach { lang ->
                        val lengths = q.options.map { it.text[lang].orEmpty().length }
                        val right = lengths[q.correct.single()]
                        val longestWrong = lengths.filterIndexed { i, _ -> i != q.correct.single() }.max()
                        if (right > LONG_RATIO * longestWrong) add("${q.id} ($lang): right $right vs wrong $longestWrong")
                    }
                }
            }
            assertNoProblems("${country.code} right answer clearly the longest", problems)
        }
    }

    @Test
    fun rightAnswerIsNotUsuallyTheLongestOption() {
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val questions = oneAnswerTextQuestions(dto)
            val lang = dto.languages.first()
            val longest = questions.count { q ->
                val lengths = q.options.map { it.text[lang].orEmpty().length }
                lengths.count { it == lengths.max() } == 1 && lengths[q.correct.single()] == lengths.max()
            }
            val share = longest * 100 / questions.size
            assertTrue(share <= MAX_LONGEST_SHARE, "${country.code}: right answer is the longest in $share% of questions")
        }
    }

    @Test
    fun noQuestionIsAskedTwice() {
        Country.entries.forEach { country ->
            val dto = readDto(country)
            val words = Regex("[\\p{L}0-9]+")
            val repeats = dto.questions
                .groupBy { q -> q.image to words.findAll(q.question["en"].orEmpty().lowercase()).joinToString(" ") { it.value } }
                .values
                .filter { it.size > 1 }
                .map { same -> same.joinToString { it.id } }
            assertNoProblems("${country.code} same question twice", repeats)
        }
    }

    @Test
    fun guideHasStepsInEveryLanguage() {
        // Read the raw file: the domain model falls back to English, which would hide a missing translation.
        Country.entries.forEach { country ->
            val dto = readDto(country)
            assertTrue(dto.guide.size >= 5, "${country.code}: only ${dto.guide.size} guide steps")
            val problems = dto.guide.flatMapIndexed { i, step ->
                dto.languages.flatMap { lang ->
                    listOfNotNull(
                        "step $i: title missing $lang".takeIf { step.title[lang].isNullOrBlank() },
                        "step $i: body missing $lang".takeIf { step.body[lang].orEmpty().none { it.isNotBlank() } },
                    )
                }
            }
            assertNoProblems("${country.code} guide", problems)
        }
    }

    private companion object {
        const val LONG_RATIO = 1.3
        /** By chance a right answer is the longest of four about a quarter of the time. */
        const val MAX_LONGEST_SHARE = 40
    }
}
