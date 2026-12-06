
package com.example.gamewatch

import android.app.Application
import com.example.gamewatch.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GameWatchApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@GameWatchApp)
            modules(appModule)
        }
    }
}
