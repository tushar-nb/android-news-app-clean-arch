package com.example.latestnews.di

import com.example.latestnews.data.local.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single { AppDatabase.getInstance(androidContext()) }
    single { get<AppDatabase>().userDao() }
    single { get<AppDatabase>().articleDao() }
}
