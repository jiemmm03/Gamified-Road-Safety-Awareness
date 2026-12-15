package com.example.gamifiedroadsafetyawareness

import android.app.Application
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseInitializer

class RoadSafeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseInitializer.ensureInitialized(this)
    }
}
