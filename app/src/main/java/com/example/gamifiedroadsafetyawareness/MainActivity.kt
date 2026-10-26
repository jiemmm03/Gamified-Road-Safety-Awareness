package com.example.gamifiedroadsafetyawareness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.gamifiedroadsafetyawareness.ui.screens.lto.LtoDrivingQuizApp
import com.example.gamifiedroadsafetyawareness.ui.theme.GamifiedRoadSafetyAwarenessTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GamifiedRoadSafetyAwarenessTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LtoDrivingQuizApp()
                }
            }
        }
    }
}