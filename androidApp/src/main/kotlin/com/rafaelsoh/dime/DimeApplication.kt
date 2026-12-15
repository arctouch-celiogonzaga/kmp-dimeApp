package com.rafaelsoh.dime

import android.app.Application
import com.rafaelsoh.dime.di.appModule
import com.rafaelsoh.dime.settings.DimeSettings
import com.rafaelsoh.dime.time.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class DimeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@DimeApplication)
            modules(appModule)
        }
        CoroutineScope(SupervisorJob() + get<DispatcherProvider>().io).launch {
            get<DimeSettings>().prepareOnLaunch()
        }
    }
}
