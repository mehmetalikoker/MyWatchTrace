package com.example.mywatchtrace

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.mywatchtrace.ui.MainScreen
import com.example.mywatchtrace.ui.WatchViewModel
import com.example.mywatchtrace.ui.screens.SplashScreen
import com.example.mywatchtrace.ui.theme.GamePalette
import com.example.mywatchtrace.ui.theme.MyWatchTraceTheme

class MainActivity : ComponentActivity() {

    private val watchViewModel: WatchViewModel by viewModels {
        WatchViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by watchViewModel.themeMode.collectAsState()
            val gamePalette = GamePalette.fromKey(themeMode)
            val darkTheme = when {
                gamePalette != null || themeMode == "Dark" -> true
                themeMode == "Light" -> false
                else -> isSystemInDarkTheme()
            }

            // Durum çubuğu simgeleri telefonun değil, uygulamanın temasına uysun
            DisposableEffect(darkTheme) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }

            MyWatchTraceTheme(darkTheme = darkTheme, gamePalette = gamePalette) {
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    val splashUri by watchViewModel.splashImageUri.collectAsState()
                    SplashScreen(
                        splashImageUri = splashUri,
                        onTimeout = { showSplash = false }
                    )
                } else {
                    MainScreen(viewModel = watchViewModel)
                }
            }
        }
    }
}
