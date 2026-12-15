package com.drivetheory.app.ui.widget

import com.drivetheory.app.domain.model.StudySummary
import com.drivetheory.app.domain.model.daysUntil
import com.drivetheory.app.ui.country.flagOf
import com.drivetheory.app.ui.strings.stringsFor
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable

/**
 * The texts of the home-screen widget, ready to show, in the member's app language. Built here once so the Android
 * widget and the iOS widget (Swift, reading this as JSON) say exactly the same thing.
 */
@Serializable
data class WidgetSnapshot(
    val title: String,
    val progress: String,
    val readinessPercent: Int,
    val readinessLabel: String,
    /** Countdown per day ("2026-12-14" to "32 days to your test"), so the widget turns over at midnight by itself. */
    val countdownByDay: Map<String, String>,
    /** Shown on days not in [countdownByDay]: no country yet, no test date, or the date has passed. */
    val countdownFallback: String,
) {
    fun countdownOn(day: LocalDate): String = countdownByDay[day.toString()] ?: countdownFallback
}

/** [days]: how many days, from today, get their own countdown text. */
fun StudySummary.toWidgetSnapshot(days: Int = 1): WidgetSnapshot {
    val strings = stringsFor(language)
    val picked = country
    val date = testDate
    val byDay = if (picked == null || date == null) {
        emptyMap()
    } else {
        (0 until days).mapNotNull { offset ->
            val day = today.plus(offset, DateTimeUnit.DAY)
            daysUntil(day, date)?.let { day.toString() to strings.daysToTest(it) }
        }.toMap()
    }
    return WidgetSnapshot(
        title = if (picked == null) {
            strings.appName
        } else {
            "${flagOf(picked)} ${strings.countryName(picked)} · ${strings.languageName(language)}"
        },
        progress = if (picked == null) "" else strings.answeredOf(answered, totalQuestions),
        readinessPercent = readinessPercent,
        readinessLabel = strings.readyMeterLabel,
        countdownByDay = byDay,
        countdownFallback = if (picked == null) strings.widgetPickCountry else strings.widgetSetTestDate,
    )
}
