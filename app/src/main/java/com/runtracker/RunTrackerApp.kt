package com.runtracker

import android.app.Application
import com.runtracker.data.remote.AppwriteClient
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RunTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inisialisasi Appwrite saat aplikasi pertama kali dibuka
        AppwriteClient.initialize(this)
    }
}
