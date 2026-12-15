package com.drivetheory.app.ui.widget

import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.StudySummary
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WidgetSnapshotTest {

    private val today = LocalDate(2026, 12, 13)

    private fun summary(country: Country? = Country.DK, testDate: LocalDate? = null, language: String = "en") =
        StudySummary(language, country, answered = 312, totalQuestions = 1018, readinessPercent = 27, testDate = testDate, today = today)

    @Test
    fun showsCountryLanguageAndProgress() {
        val snapshot = summary().toWidgetSnapshot()
        assertEquals("🇩🇰 Denmark · English", snapshot.title)
        assertEquals("312 of 1018 questions answered", snapshot.progress)
        assertEquals(27, snapshot.readinessPercent)
    }

    @Test
    fun countdownTurnsOverEachDayAndEndsAfterTheTest() {
        val snapshot = summary(testDate = LocalDate(2026, 12, 15)).toWidgetSnapshot(days = 5)
        assertEquals("2 days to your test", snapshot.countdownOn(LocalDate(2026, 12, 13)))
        assertEquals("1 day to your test", snapshot.countdownOn(LocalDate(2026, 12, 14)))
        assertEquals("Test day is today – good luck!", snapshot.countdownOn(LocalDate(2026, 12, 15)))
        // After the test the widget asks for a new date instead of counting below zero.
        assertEquals("Add your test date in Settings", snapshot.countdownOn(LocalDate(2026, 12, 16)))
    }

    @Test
    fun withoutCountryItAsksToPickOne() {
        val snapshot = summary(country = null).toWidgetSnapshot()
        assertEquals("Open the app and pick your country", snapshot.countdownOn(today))
        assertTrue(snapshot.progress.isEmpty())
    }

    @Test
    fun usesTheAppLanguage() {
        val snapshot = summary(language = "da", testDate = LocalDate(2026, 12, 20)).toWidgetSnapshot()
        assertEquals("7 dage til din prøve", snapshot.countdownOn(today))
    }

    @Test
    fun survivesTheJsonTripToTheIosWidget() {
        val snapshot = summary(testDate = LocalDate(2026, 12, 20)).toWidgetSnapshot(days = 3)
        assertEquals(snapshot, Json.decodeFromString<WidgetSnapshot>(Json.encodeToString(snapshot)))
    }
}
