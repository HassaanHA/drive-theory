package com.drivetheory.app.data.mapper

import com.drivetheory.app.data.dto.BankDto
import com.drivetheory.app.data.dto.QuestionDto
import com.drivetheory.app.domain.model.AnswerOption
import com.drivetheory.app.domain.model.Bank
import com.drivetheory.app.domain.model.Category
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ExamRules
import com.drivetheory.app.domain.model.GuideStep
import com.drivetheory.app.domain.model.Localized
import com.drivetheory.app.domain.model.Question

fun BankDto.toDomain(country: Country): Bank = Bank(
    country = country,
    version = version,
    languages = languages,
    exam = ExamRules(
        questions = exam.questions,
        minutes = exam.minutes,
        passMark = exam.passMark,
        maxSignQuestions = exam.maxSignQuestions,
        maxErrorPoints = exam.maxErrorPoints,
    ),
    categories = categories.map { Category(key = it.key, name = Localized(it.name)) },
    guide = guide.map { GuideStep(title = Localized(it.title), body = it.body, link = it.link) },
    // A question whose right answer points outside its options would be unanswerable: drop it rather than show it.
    questions = questions.mapNotNull { it.toDomainOrNull() },
).let { bank ->
    val byId = bank.questions.associateBy { it.id }
    bank.copy(drives = drives.mapNotNull { it.toDomainOrNull(byId) })
}

private fun QuestionDto.toDomainOrNull(): Question? {
    val correctSet = correct.toSet()
    if (options.size < 2 || correctSet.isEmpty() || correctSet.any { it !in options.indices }) return null
    return Question(
        id = id,
        category = category,
        image = image,
        text = Localized(question),
        options = options.map { AnswerOption(text = Localized(it.text), image = it.image) },
        correct = correctSet,
        explanation = Localized(explanation),
        source = source,
        points = points?.coerceIn(2, 5),
    )
}
