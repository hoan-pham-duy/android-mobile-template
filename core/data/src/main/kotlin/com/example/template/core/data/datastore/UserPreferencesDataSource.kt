package com.example.template.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import timber.log.Timber

class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                Timber.e(error, "Failed to read user preferences")
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { prefs ->
            val defaults = UserPreferences()
            UserPreferences(
                themeConfig = prefs[Keys.THEME]
                    ?.let { name -> ThemeConfig.entries.firstOrNull { it.name == name } }
                    ?: defaults.themeConfig,
                useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: defaults.useDynamicColor,
                telemetryEnabled = prefs[Keys.TELEMETRY] ?: defaults.telemetryEnabled,
            )
        }

    suspend fun setThemeConfig(themeConfig: ThemeConfig) {
        dataStore.edit { it[Keys.THEME] = themeConfig.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setTelemetryEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.TELEMETRY] = enabled }
    }

    private object Keys {
        val THEME = stringPreferencesKey("theme_config")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val TELEMETRY = booleanPreferencesKey("telemetry_enabled")
    }
}
