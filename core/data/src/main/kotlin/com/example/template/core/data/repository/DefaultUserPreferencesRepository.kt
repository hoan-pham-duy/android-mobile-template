package com.example.template.core.data.repository

import com.example.template.core.data.datastore.UserPreferencesDataSource
import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class DefaultUserPreferencesRepository @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserPreferencesRepository {

    override val userPreferences: Flow<UserPreferences> = dataSource.userPreferences

    override suspend fun setThemeConfig(themeConfig: ThemeConfig) = dataSource.setThemeConfig(themeConfig)

    override suspend fun setDynamicColor(enabled: Boolean) = dataSource.setDynamicColor(enabled)

    override suspend fun setTelemetryEnabled(enabled: Boolean) = dataSource.setTelemetryEnabled(enabled)
}
