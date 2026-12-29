package com.framecraft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.framecraft.app.core.navigation.FrameCraftNavHost
import com.framecraft.app.ui.theme.FrameCraftTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as FrameCraftApplication).container
        setContent {
            FrameCraftTheme {
                FrameCraftNavHost(container = container)
            }
        }
    }
}
