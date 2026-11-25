package com.wildtrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wildtrack.app.ui.WildTrackNavHost
import com.wildtrack.app.ui.theme.WildTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WildTrackApp).container
        setContent {
            WildTrackTheme {
                WildTrackNavHost(repository = container.repository, animalIndex = container.animalIndex, favorites = container.favorites)
            }
        }
    }
}
