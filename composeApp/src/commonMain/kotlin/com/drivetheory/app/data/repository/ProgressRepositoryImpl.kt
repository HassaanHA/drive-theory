package com.drivetheory.app.data.repository

import com.drivetheory.app.data.datastore.PreferencesStore
import com.drivetheory.app.data.dto.StoredExamDto
import com.drivetheory.app.data.dto.StoredStatDto
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ExamRecord
import com.drivetheory.app.domain.model.ProgressSnapshot
import com.drivetheory.app.domain.model.QuestionStat
import com.drivetheory.app.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

class ProgressRepositoryImpl(
    private val store: PreferencesStore,
    private val json: Json,
) : ProgressRepository {

    private val statsSerializer = MapSerializer(String.serializer(), StoredStatDto.serializer())
    private val examsSerializer = ListSerializer(StoredExamDto.serializer())

    override fun observeProgress(country: Country): Flow<ProgressSnapshot> = combine(
        store.observe(PreferencesStore.statsKey(country.code)),
        store.observe(PreferencesStore.examsKey(country.code)),
    ) { statsJson, examsJson ->
        ProgressSnapshot(
            stats = decodeStats(statsJson).mapValues { (_, s) ->
                QuestionStat(correct = s.correct, wrong = s.wrong, lastCorrect = s.lastCorrect)
            },
            exams = decodeExams(examsJson).map {
                ExamRecord(score = it.score, total = it.total, passed = it.passed, takenAtEpochMs = it.takenAtEpochMs)
            },
        )
    }

    override suspend fun recordAnswer(country: Country, questionId: String, correct: Boolean) {
        store.update(PreferencesStore.statsKey(country.code)) { current ->
            val stats = decodeStats(current).toMutableMap()
            val old = stats[questionId] ?: StoredStatDto()
            stats[questionId] = StoredStatDto(
                correct = old.correct + if (correct) 1 else 0,
                wrong = old.wrong + if (correct) 0 else 1,
                lastCorrect = correct,
            )
            json.encodeToString(statsSerializer, stats)
        }
    }

    override suspend fun addExam(country: Country, record: ExamRecord) {
        store.update(PreferencesStore.examsKey(country.code)) { current ->
            val exams = decodeExams(current) + StoredExamDto(
                score = record.score,
                total = record.total,
                passed = record.passed,
                takenAtEpochMs = record.takenAtEpochMs,
            )
            json.encodeToString(examsSerializer, exams.takeLast(MAX_EXAMS_KEPT))
        }
    }

    override suspend fun reset(country: Country) {
        store.remove(PreferencesStore.statsKey(country.code), PreferencesStore.examsKey(country.code))
    }

    // A corrupt value reads as "no progress" instead of crashing the app.
    private fun decodeStats(value: String?): Map<String, StoredStatDto> =
        value?.let { runCatching { json.decodeFromString(statsSerializer, it) }.getOrNull() }.orEmpty()

    private fun decodeExams(value: String?): List<StoredExamDto> =
        value?.let { runCatching { json.decodeFromString(examsSerializer, it) }.getOrNull() }.orEmpty()

    private companion object {
        const val MAX_EXAMS_KEPT = 30
    }
}
