package com.example.template.core.model

data class UserPreferences(
    val themeConfig: ThemeConfig = ThemeConfig.FOLLOW_SYSTEM,
    val useDynamicColor: Boolean = true,
    /** User consent for crash reporting, analytics and performance monitoring. */
    val telemetryEnabled: Boolean = true,
)
