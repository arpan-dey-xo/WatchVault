package com.example.watchvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.watchvault.ui.navigation.WatchVaultApp
import com.example.watchvault.ui.theme.WatchVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WatchVaultTheme {
                WatchVaultApp()
            }
        }
    }
}
