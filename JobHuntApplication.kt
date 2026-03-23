package com.example.jobhunt.jobHuntApp
import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class JobHunterApplication : Application() {
    override fun onCreate() {
        super.onCreate()

    }
}
