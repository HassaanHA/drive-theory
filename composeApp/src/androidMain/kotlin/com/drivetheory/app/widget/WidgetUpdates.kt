package com.drivetheory.app.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.drivetheory.app.domain.usecase.progress.ObserveStudySummaryUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

/**
 * Redraws the widgets on the home screen when what they show changes in the app (an answer, a new country, language
 * or test date). Between app uses the system refreshes them every hour (see progress_widget_info.xml), which also
 * turns the countdown over after midnight.
 */
@OptIn(FlowPreview::class)
fun keepWidgetsUpdated(context: Context, scope: CoroutineScope) {
    val appContext = context.applicationContext
    val observe = KoinPlatform.getKoin().get<ObserveStudySummaryUseCase>()
    scope.launch {
        // Also redraws once when the app starts: after an app update the home screen shows the widget's loading
        // view until someone draws it again.
        observe()
            .debounce(UPDATE_DEBOUNCE_MILLIS) // a quick run of answers redraws once
            .collect {
                try {
                    ProgressWidget().updateAll(appContext)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Not redrawn now: the hourly refresh catches up. Never a reason to crash the app.
                }
            }
    }
}

private const val UPDATE_DEBOUNCE_MILLIS = 1_500L
