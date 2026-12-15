package com.drivetheory.app.domain.model.common

sealed interface ResultState<out T> {
    data object Loading : ResultState<Nothing>

    data class Success<T>(val data: T) : ResultState<T>

    data class Error(val cause: Throwable) : ResultState<Nothing>
}
