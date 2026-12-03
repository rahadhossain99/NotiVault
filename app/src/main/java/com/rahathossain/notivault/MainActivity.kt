package com.rahathossain.notivault

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.rahathossain.notivault.data.ThemeMode
import com.rahathossain.notivault.data.ThemePreferencesRepository
import com.rahathossain.notivault.ui.NotiVaultApp
import com.rahathossain.notivault.ui.theme.NotiVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val themeRepo = ThemePreferencesRepository.getInstance(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )

        setContent {
            val settings by themeRepo.settings.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> systemDark
            }

            LaunchedEffect(isDark) {
                if (isDark) {
                    val darkScrim = Color.parseColor("#0E1117")
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(darkScrim),
                        navigationBarStyle = SystemBarStyle.dark(darkScrim)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
                        navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
                    )
                }
            }

            NotiVaultTheme(settings = settings) {
                NotiVaultApp()
            }
        }
    }
}
