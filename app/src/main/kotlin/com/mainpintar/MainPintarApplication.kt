package com.mainpintar

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MainPintarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase, Crashlytics, etc.
    }
}

