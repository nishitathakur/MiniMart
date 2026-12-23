package com.example.minimart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.minimart.ui.navigation.MiniMartNavHost
import com.example.minimart.ui.theme.MiniMartTheme
import com.example.minimart.ui.theme.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val savedDarkMode by themeViewModel.darkMode.collectAsStateWithLifecycle()
            val darkTheme = savedDarkMode ?: isSystemInDarkTheme()

            LaunchedEffect(darkTheme) {
                val style = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT){ darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            MiniMartTheme(darkTheme = darkTheme) {
                MiniMartNavHost(
                    darkTheme = darkTheme,
                    onToggleTheme = { themeViewModel.setDarkMode(!darkTheme) }
                )

            }
        }
    }
}
