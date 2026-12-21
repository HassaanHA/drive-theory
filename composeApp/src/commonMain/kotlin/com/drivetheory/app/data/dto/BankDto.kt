package com.drivetheory.app.data.dto

import kotlinx.serialization.Serializable

/** The shape of `files/<country>/bank.json`, written by `tools/build_content.py`. */
@Serializable
data class BankDto(
    val country: String,
    val version: Int,
    val languages: List<String>,
    val exam: ExamDto,
    val categories: List<CategoryDto>,
    val guide: List<GuideStepDto> = emptyList(),
    val questions: List<QuestionDto>,
    val drives: List<DriveDto> = emptyList(),
)

@Serializable
data class ExamDto(
    val questions: Int,
    val minutes: Int,
    val passMark: Int,
    val maxSignQuestions: Int = 0,
    val maxErrorPoints: Int? = null,
)

@Serializable
data class CategoryDto(
    val key: String,
    val name: Map<String, String>,
)

@Serializable
data class GuideStepDto(
    val title: Map<String, String>,
    val body: Map<String, List<String>>,
    val link: String? = null,
)

@Serializable
data class QuestionDto(
    val id: String,
    val category: String,
    val image: String? = null,
    val question: Map<String, String>,
    val options: List<OptionDto>,
    val correct: List<Int>,
    val explanation: Map<String, String>,
    val source: String,
    val points: Int? = null,
)

@Serializable
data class OptionDto(
    val text: Map<String, String>,
    val image: String? = null,
)
