package com.example.gamifiedroadsafetyawareness.firebase

import android.content.Context
import android.util.Log
import com.example.gamifiedroadsafetyawareness.R
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

/**
 * Guarantees Default [FirebaseApp] initialization across all Android OEMs (including
 * Transsion XOS / AppTurbo and AGP 9 resource packaging) where `FirebaseInitProvider`
 * may be deferred or `StringResourceValueReader` fails to resolve package resources.
 */
object FirebaseInitializer {

    private const val TAG = "FirebaseInitializer"
    private val lock = Any()

    fun ensureInitialized(context: Context): Boolean {
        val appContext = context.applicationContext ?: context
        synchronized(lock) {
            try {
                if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    return true
                }
            } catch (e: Throwable) {
                Log.w(TAG, "FirebaseApp.getApps check note: ${e.message}")
            }

            // 1. Standard resource-based initialization
            try {
                val app = FirebaseApp.initializeApp(appContext)
                if (app != null || FirebaseApp.getApps(appContext).isNotEmpty()) {
                    Log.i(TAG, "Default FirebaseApp initialized via context resources.")
                    return true
                }
            } catch (e: Throwable) {
                Log.w(TAG, "Standard FirebaseApp.initializeApp fallback triggered: ${e.message}")
            }

            // 2. Explicit FirebaseOptions initialization from compiled google-services R.string values
            return try {
                val appId = appContext.getString(R.string.google_app_id).trim()
                val apiKey = appContext.getString(R.string.google_api_key).trim()
                val projectId = appContext.getString(R.string.project_id).trim()
                val storageBucket = runCatching { appContext.getString(R.string.google_storage_bucket).trim() }.getOrDefault("")
                val senderId = runCatching { appContext.getString(R.string.gcm_defaultSenderId).trim() }.getOrDefault("")

                if (appId.isNotEmpty() && apiKey.isNotEmpty() && projectId.isNotEmpty()) {
                    val builder = FirebaseOptions.Builder()
                        .setApplicationId(appId)
                        .setApiKey(apiKey)
                        .setProjectId(projectId)
                    if (storageBucket.isNotEmpty()) {
                        builder.setStorageBucket(storageBucket)
                    }
                    if (senderId.isNotEmpty()) {
                        builder.setGcmSenderId(senderId)
                    }
                    FirebaseApp.initializeApp(appContext, builder.build())
                    Log.i(TAG, "Default FirebaseApp initialized explicitly via FirebaseOptions ($projectId).")
                    true
                } else {
                    Log.w(TAG, "Firebase R.string values blank; continuing in offline-first mode.")
                    false
                }
            } catch (e: Throwable) {
                // Handle race condition if initialized concurrently
                val initialized = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
                if (!initialized) {
                    Log.w(TAG, "Explicit FirebaseOptions init failed (offline-first fallback active): ${e.message}")
                }
                initialized
            }
        }
    }
}
