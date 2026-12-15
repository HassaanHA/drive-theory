package com.drivetheory.app.data.mapper

import com.drivetheory.app.data.dto.BankDto
import com.drivetheory.app.data.dto.CategoryDto
import com.drivetheory.app.data.dto.ExamDto
import com.drivetheory.app.data.dto.OptionDto
import com.drivetheory.app.data.dto.QuestionDto
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Localized
import kotlin.test.Test
import kotlin.test.assertEquals

class BankMapperTest {

    private fun dto(id: String, optionCount: Int = 3, correct: List<Int> = listOf(0)) = QuestionDto(
        id = id,
        category = "speed",
        question = mapOf("da" to "Spørgsmål", "en" to "Question"),
        options = List(optionCount) { OptionDto(text = mapOf("en" to "Option $it")) },
        correct = correct,
        explanation = mapOf("en" to "Because"),
        source = "Test",
    )

    private fun bankDto(vararg questions: QuestionDto) = BankDto(
        country = "dk",
        version = 1,
        languages = listOf("da", "en"),
        exam = ExamDto(questions = 25, minutes = 25, passMark = 20, maxSignQuestions = 6),
        categories = listOf(CategoryDto(key = "speed", name = mapOf("en" to "Speed"))),
        questions = questions.toList(),
    )

    @Test
    fun unanswerableQuestionsAreDropped() {
        val bank = bankDto(
            dto("ok"),
            dto("multi", correct = listOf(0, 2)),
            dto("out-of-range", correct = listOf(3)),
            dto("no-answer", correct = emptyList()),
            dto("one-option", optionCount = 1),
        ).toDomain(Country.DK)
        assertEquals(listOf("ok", "multi"), bank.questions.map { it.id })
        assertEquals(setOf(0, 2), bank.questions[1].correct)
    }

    @Test
    fun localizedFallsBackToEnglishThenAnyLanguage() {
        val both = Localized(mapOf("da" to "Hej", "en" to "Hello"))
        assertEquals("Hej", both["da"])
        assertEquals("Hello", both["sv"])
        assertEquals("Hej", Localized(mapOf("da" to "Hej"))["sv"])
        assertEquals("", Localized(emptyMap())["en"])
    }
}
