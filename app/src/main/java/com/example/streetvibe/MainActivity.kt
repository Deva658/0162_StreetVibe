package com.example.streetvibe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.streetvibe.ui.theme.StreetvibeTheme
import com.example.streetvibe.uicontroller.StreetVibeNavApp
import com.example.streetvibe.uicontroller.route.DestinasiHome
import com.example.streetvibe.uicontroller.route.DestinasiLogin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as StreetVibeApp
        val startDestination = if (app.container.authRepository.isLoggedIn()) {
            DestinasiHome.route
        } else {
            DestinasiLogin.route
        }

        setContent {
            StreetvibeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StreetVibeNavApp(
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}