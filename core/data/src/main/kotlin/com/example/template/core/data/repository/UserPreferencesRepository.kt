package com.example.template.core.data.repository

import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun setThemeConfig(themeConfig: ThemeConfig)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setTelemetryEnabled(enabled: Boolean)
}
