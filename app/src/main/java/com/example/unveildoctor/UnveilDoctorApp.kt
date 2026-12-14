package com.example.unveildoctor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class UnveilDoctorApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: UnveilDoctorApp
            private set
    }
}
