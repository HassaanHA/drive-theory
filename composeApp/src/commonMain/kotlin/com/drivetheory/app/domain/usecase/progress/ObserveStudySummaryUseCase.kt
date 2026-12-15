package com.drivetheory.app.domain.usecase.progress

import com.drivetheory.app.domain.model.ProgressOverview
import com.drivetheory.app.domain.model.StudySummary
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.domain.repository.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

/**
 * Where the member is: country, language, questions answered, readiness and the days to their test. Feeds the
 * home-screen widget on both platforms and the countdown on Home.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ObserveStudySummaryUseCase(
    private val settingsRepository: SettingsRepository,
    private val observeProgressOverview: ObserveProgressOverviewUseCase,
    private val today: GetTodayUseCase,
) {
    operator fun invoke(): Flow<StudySummary> = settingsRepository.observeSettings()
        .flatMapLatest { settings ->
            val country = settings.country
            if (country == null) {
                flowOf(StudySummary(settings.language, null, 0, 0, 0, settings.testDate, today()))
            } else {
                observeProgressOverview(country).map { result ->
                    // A bank that cannot be read shows the country with zero counts instead of no widget at all.
                    val overview: ProgressOverview? = (result as? ResultState.Success)?.data
                    StudySummary(
                        language = settings.language,
                        country = country,
                        answered = overview?.answered ?: 0,
                        totalQuestions = overview?.totalQuestions ?: 0,
                        readinessPercent = ((overview?.readiness ?: 0f) * 100).roundToInt(),
                        testDate = settings.testDate,
                        today = today(),
                    )
                }
            }
        }
        .distinctUntilChanged()
}
