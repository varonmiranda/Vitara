package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.VitaraApp
import com.example.ui.theme.VitaraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as VitaraApplication).container
        setContent {
            val darkMode by container.vitaraRepository.darkMode
                .collectAsStateWithLifecycle(initialValue = false)

            VitaraTheme(darkTheme = darkMode) {
                VitaraApp(container = container)
            }
        }
    }
}
