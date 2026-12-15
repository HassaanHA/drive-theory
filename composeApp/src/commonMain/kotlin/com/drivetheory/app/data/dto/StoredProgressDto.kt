package com.drivetheory.app.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One question's stats as stored in DataStore. Short names keep the stored JSON small. */
@Serializable
data class StoredStatDto(
    @SerialName("c") val correct: Int = 0,
    @SerialName("w") val wrong: Int = 0,
    @SerialName("l") val lastCorrect: Boolean = false,
)

@Serializable
data class StoredExamDto(
    @SerialName("s") val score: Int,
    @SerialName("t") val total: Int,
    @SerialName("p") val passed: Boolean,
    @SerialName("at") val takenAtEpochMs: Long,
)
