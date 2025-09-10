package com.softwama.notasestudiantes.di

import com.softwama.notasestudiantes.features.nota.DBHelper
import org.koin.dsl.module

val appModule = module {
    single { DBHelper(get()) }
}
