package com.drivetheory.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Redraws the widgets right after the app is updated. Android keeps showing the widget's loading view after an
 * update until the widget is drawn again, which would otherwise wait for the next hourly refresh.
 */
class WidgetRefreshReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            try {
                ProgressWidget().updateAll(appContext)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The hourly refresh catches up.
            } finally {
                pending.finish()
            }
        }
    }
}
