package com.example.androidcleanstarter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.androidcleanstarter.core.designsystem.theme.AndroidCleanStarterTheme
import com.example.androidcleanstarter.core.navigation.StarterApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidCleanStarterTheme {
                StarterApp()
            }
        }
    }
}
