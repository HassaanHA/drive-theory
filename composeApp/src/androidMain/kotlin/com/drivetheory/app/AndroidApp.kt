package com.drivetheory.app

import android.app.Application
import com.drivetheory.app.di.appModule
import com.drivetheory.app.di.targetModule
import com.drivetheory.app.widget.keepWidgetsUpdated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AndroidApp : Application() {

    /** Lives as long as the app process: background work that is not tied to a screen. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@AndroidApp)
            modules(appModule, targetModule)
        }
        keepWidgetsUpdated(this, appScope)
    }
}
