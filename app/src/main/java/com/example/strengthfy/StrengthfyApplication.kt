package com.example.strengthfy

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import com.example.strengthfy.koin.modules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class StrengthfyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@StrengthfyApplication)
            modules(
                modules
            )
        }
    }

}