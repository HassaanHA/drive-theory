package com.drivetheory.app.di

import org.koin.core.context.startKoin

/** Called once from iOSApp.swift before the first composition. */
fun initKoin() {
    startKoin {
        modules(appModule, targetModule)
    }
}
