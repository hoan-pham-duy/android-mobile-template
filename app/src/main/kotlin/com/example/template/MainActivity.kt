package com.example.template

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.template.core.data.util.NetworkMonitor
import com.example.template.core.designsystem.theme.TemplateTheme
import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import com.example.template.core.monitoring.AnalyticsTracker
import com.example.template.core.monitoring.jank.JankTracker
import com.example.template.ui.TemplateApp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var networkMonitor: NetworkMonitor

    @Inject lateinit var analyticsTracker: AnalyticsTracker

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Keep the splash screen until preferences (theme) are loaded to avoid a flash.
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value is MainActivityUiState.Loading }

        enableEdgeToEdge()
        lifecycle.addObserver(JankTracker(this))

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val preferences = (uiState as? MainActivityUiState.Success)?.userPreferences ?: UserPreferences()
            val darkTheme = when (preferences.themeConfig) {
                ThemeConfig.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                ThemeConfig.LIGHT -> false
                ThemeConfig.DARK -> true
            }

            TemplateTheme(darkTheme = darkTheme, dynamicColor = preferences.useDynamicColor) {
                TemplateApp(
                    networkMonitor = networkMonitor,
                    analyticsTracker = analyticsTracker,
                )
            }
        }
    }
}
