package com.example.template.feature.settings

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.common.AppConfig
import com.example.template.core.data.repository.UserPreferencesRepository
import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import com.example.template.core.monitoring.AnalyticsEvent
import com.example.template.core.monitoring.AnalyticsTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SettingsUiState {
    data object Loading : SettingsUiState

    data class Success(
        val preferences: UserPreferences,
        val versionName: String,
        val versionCode: Int,
        val supportsDynamicColor: Boolean,
    ) : SettingsUiState
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker,
    appConfig: AppConfig,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = userPreferencesRepository.userPreferences
        .map { prefs ->
            SettingsUiState.Success(
                preferences = prefs,
                versionName = appConfig.versionName,
                versionCode = appConfig.versionCode,
                supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SettingsUiState.Loading,
        )

    fun setThemeConfig(themeConfig: ThemeConfig) {
        viewModelScope.launch { userPreferencesRepository.setThemeConfig(themeConfig) }
        logSettingChanged("theme", themeConfig.name)
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setDynamicColor(enabled) }
        logSettingChanged("dynamic_color", enabled.toString())
    }

    fun setTelemetryEnabled(enabled: Boolean) {
        // Log before opting out so the opt-out itself is still recorded.
        logSettingChanged("telemetry", enabled.toString())
        viewModelScope.launch { userPreferencesRepository.setTelemetryEnabled(enabled) }
    }

    private fun logSettingChanged(name: String, value: String) {
        analyticsTracker.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.SETTING_CHANGED,
                params = mapOf(
                    AnalyticsEvent.Params.SETTING_NAME to name,
                    AnalyticsEvent.Params.SETTING_VALUE to value,
                ),
            ),
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
