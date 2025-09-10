package com.softwama.notasestudiantes

import android.app.Application
import com.softwama.notasestudiantes.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NotaApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@NotaApp)
            modules(appModule)
        }
    }
}
