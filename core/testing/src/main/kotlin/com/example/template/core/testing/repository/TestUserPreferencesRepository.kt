package com.example.template.core.testing.repository

import com.example.template.core.data.repository.UserPreferencesRepository
import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class TestUserPreferencesRepository(
    initial: UserPreferences = UserPreferences(),
) : UserPreferencesRepository {

    private val state = MutableStateFlow(initial)

    override val userPreferences: Flow<UserPreferences> = state

    override suspend fun setThemeConfig(themeConfig: ThemeConfig) {
        state.update { it.copy(themeConfig = themeConfig) }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        state.update { it.copy(useDynamicColor = enabled) }
    }

    override suspend fun setTelemetryEnabled(enabled: Boolean) {
        state.update { it.copy(telemetryEnabled = enabled) }
    }
}
