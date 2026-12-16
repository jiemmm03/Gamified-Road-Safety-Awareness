package com.example.gamifiedroadsafetyawareness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseInitializer
import com.example.gamifiedroadsafetyawareness.ui.RoadSafetyApp
import com.example.gamifiedroadsafetyawareness.ui.theme.GamifiedRoadSafetyAwarenessTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var keepSystemSplash = true
        splashScreen.setKeepOnScreenCondition { keepSystemSplash }

        super.onCreate(savedInstanceState)
        com.example.gamifiedroadsafetyawareness.model.DateTimeService.init(applicationContext)
        FirebaseInitializer.ensureInitialized(applicationContext)
        enableEdgeToEdge()
        setContent {
            SideEffect {
                keepSystemSplash = false
            }
            GamifiedRoadSafetyAwarenessTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RoadSafetyApp()
                }
            }
        }
    }
}