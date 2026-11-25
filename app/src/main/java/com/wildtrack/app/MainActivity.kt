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
        val repository = (application as WildTrackApp).container.repository
        setContent {
            WildTrackTheme {
                WildTrackNavHost(repository = repository)
            }
        }
    }
}
