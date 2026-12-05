package com.example.template.feature.settings

import com.example.template.core.common.AppConfig
import com.example.template.core.model.ThemeConfig
import com.example.template.core.monitoring.AnalyticsEvent
import com.example.template.core.testing.MainDispatcherRule
import com.example.template.core.testing.RecordingAnalyticsTracker
import com.example.template.core.testing.repository.TestUserPreferencesRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// Robolectric provides a real Build.VERSION for the dynamic-color check.
@RunWith(RobolectricTestRunner::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = TestUserPreferencesRepository()
    private val analytics = RecordingAnalyticsTracker()
    private val appConfig = AppConfig(
        applicationId = "com.example.template",
        versionName = "1.2.3",
        versionCode = 42,
        buildType = "debug",
        flavor = "dev",
        baseUrl = "https://example.com/",
        isDebug = true,
        firebaseEnabled = false,
    )

    private fun TestScope.createSubscribedViewModel(): SettingsViewModel {
        val viewModel = SettingsViewModel(repository, analytics, appConfig)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun `exposes preferences and version`() = runTest {
        val viewModel = createSubscribedViewModel()

        val state = viewModel.uiState.value as SettingsUiState.Success
        assertThat(state.versionName).isEqualTo("1.2.3")
        assertThat(state.versionCode).isEqualTo(42)
        assertThat(state.preferences.themeConfig).isEqualTo(ThemeConfig.FOLLOW_SYSTEM)
    }

    @Test
    fun `changing theme persists and logs analytics`() = runTest {
        val viewModel = createSubscribedViewModel()

        viewModel.setThemeConfig(ThemeConfig.DARK)

        val state = viewModel.uiState.value as SettingsUiState.Success
        assertThat(state.preferences.themeConfig).isEqualTo(ThemeConfig.DARK)
        assertThat(analytics.hasEvent(AnalyticsEvent.Types.SETTING_CHANGED)).isTrue()
    }

    @Test
    fun `opting out of telemetry persists`() = runTest {
        val viewModel = createSubscribedViewModel()

        viewModel.setTelemetryEnabled(false)

        val state = viewModel.uiState.value as SettingsUiState.Success
        assertThat(state.preferences.telemetryEnabled).isFalse()
    }
}
