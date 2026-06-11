package com.biolagoon.monitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.biolagoon.monitor.navigation.BioLagoonNavHost
import com.biolagoon.monitor.ui.theme.BioLagoonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BioLagoonTheme {
                BioLagoonNavHost()
            }
        }
    }
}
