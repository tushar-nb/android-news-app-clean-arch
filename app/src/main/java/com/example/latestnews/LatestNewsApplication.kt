package com.example.latestnews

import android.app.Application
import com.example.latestnews.di.databaseModule
import com.example.latestnews.di.networkModule
import com.example.latestnews.di.repositoryModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LatestNewsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LatestNewsApplication)
            modules(
                databaseModule,
                networkModule,
                repositoryModule
            )
        }
    }
}
