package com.drivetheory.app.domain.repository

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ExamRecord
import com.drivetheory.app.domain.model.ProgressSnapshot
import kotlinx.coroutines.flow.Flow

/** Answers and exam results, per country, kept on the device. */
interface ProgressRepository {
    fun observeProgress(country: Country): Flow<ProgressSnapshot>

    suspend fun recordAnswer(country: Country, questionId: String, correct: Boolean)

    suspend fun addExam(country: Country, record: ExamRecord)

    suspend fun reset(country: Country)
}
