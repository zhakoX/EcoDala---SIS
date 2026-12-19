package com.ecodala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.SideEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import com.ecodala.core.logging.AppLogger
import com.ecodala.core.localization.EcoLocalization
import com.ecodala.core.navigation.EcoDalaApp
import com.ecodala.core.domain.repository.SettingsRepository
import org.koin.android.ext.android.inject
import com.ecodala.core.ui.theme.EcoDalaTheme

class MainActivity : ComponentActivity() {
    private val settingsRepository: SettingsRepository by inject()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLogger.d("MainActivity onCreate")
        enableEdgeToEdge()

        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()

            LaunchedEffect(settings.appLanguageTag) {
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(settings.appLanguageTag)
                )
            }

            EcoLocalization(languageTag = settings.appLanguageTag) {
                EcoDalaTheme(darkTheme = settings.darkModeEnabled) {
                    SideEffect {
                        WindowCompat.getInsetsController(window, window.decorView).apply {
                            isAppearanceLightStatusBars = !settings.darkModeEnabled
                            isAppearanceLightNavigationBars = !settings.darkModeEnabled
                        }
                    }

                    EcoDalaApp()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AppLogger.d("MainActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        AppLogger.d("MainActivity onResume")
    }

    override fun onPause() {
        super.onPause()
        AppLogger.d("MainActivity onPause")
    }

    override fun onStop() {
        super.onStop()
        AppLogger.d("MainActivity onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        AppLogger.d("MainActivity onDestroy")
    }
}
