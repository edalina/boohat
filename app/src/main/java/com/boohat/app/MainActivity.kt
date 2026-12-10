package com.boohat.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import com.boohat.app.ui.BooHatRoot
import com.boohat.app.ui.theme.BooHatTheme
import com.boohat.app.ui.theme.isDark
import com.boohat.app.ui.theme.resolved

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val settings = (application as BooHatApp).settings
        setContent {
            val mode = settings.themeMode.resolved()
            val dark = mode.isDark
            // Light status/navigation bar icons on the dark theme, dark icons on the light theme.
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            BooHatTheme(mode = mode, accent = settings.accent) {
                BooHatRoot()
            }
        }
    }
}
