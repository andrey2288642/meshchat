package com.meshmessenger.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.meshmessenger.feature.auth.navigation.AuthNavGraph
import com.meshmessenger.feature.chat.navigation.ChatNavGraph
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity - Entry point for the application
 * Handles navigation between auth and main app screens
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen
        installSplashScreen()
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
        super.onCreate(savedInstanceState)
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    // Navigation graph will be set up based on auth state
                    // For now, start with auth flow
                    AuthNavGraph(navController = navController)
                }
            }
        }
    }
}
