package com.drivetheory.app.di

import com.drivetheory.app.data.datastore.createDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val targetModule: Module = module {

    single { createDataStore(androidContext()) }
}
