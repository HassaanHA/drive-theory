package com.drivetheory.app.domain.usecase.progress

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/** Today's date where the member is (the phone's time zone). */
class GetTodayUseCase(
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    operator fun invoke(): LocalDate = clock.now().toLocalDateTime(timeZone()).date
}
