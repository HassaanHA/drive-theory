package com.drivetheory.app.widget

import com.drivetheory.app.domain.usecase.progress.ObserveStudySummaryUseCase
import com.drivetheory.app.ui.widget.toWidgetSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.koin.mp.KoinPlatform
import platform.Foundation.NSUserDefaults

/** The App Group the app and its widget extension share. Must match both targets' entitlements in Xcode. */
const val WIDGET_APP_GROUP = "group.com.drivetheory.app"

/** The key of the widget's JSON (a [com.drivetheory.app.ui.widget.WidgetSnapshot]) in the shared defaults. */
const val WIDGET_SNAPSHOT_KEY = "widgetSnapshot"

/** Countdown texts written ahead, so the widget stays right for this many days without the app being opened. */
private const val COUNTDOWN_DAYS = 60

/**
 * Called once from Swift at start (iOSApp.swift). Writes what the widget shows to the shared App Group whenever it
 * changes, then calls [onChange] so Swift can ask WidgetKit to redraw. Without the App Group (before the widget
 * target is set up in Xcode) the write lands in a local file and nothing else happens.
 */
@OptIn(FlowPreview::class)
fun startWidgetUpdates(onChange: () -> Unit) {
    val koin = KoinPlatform.getKoin()
    val observe = koin.get<ObserveStudySummaryUseCase>()
    val json = koin.get<Json>()
    MainScope().launch {
        observe()
            .map { it.toWidgetSnapshot(days = COUNTDOWN_DAYS) }
            .distinctUntilChanged()
            .debounce(UPDATE_DEBOUNCE_MILLIS)
            .collect { snapshot ->
                try {
                    NSUserDefaults(suiteName = WIDGET_APP_GROUP).setObject(json.encodeToString(snapshot), forKey = WIDGET_SNAPSHOT_KEY)
                    onChange()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // The widget keeps its last texts. Never a reason to crash the app.
                }
            }
    }
}

private const val UPDATE_DEBOUNCE_MILLIS = 1_000L
