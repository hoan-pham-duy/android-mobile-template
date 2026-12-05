package com.example.template.core.common

/**
 * Build-time configuration provided by the app module (from BuildConfig) so that
 * library modules never depend on the app's generated BuildConfig class.
 */
data class AppConfig(
    val applicationId: String,
    val versionName: String,
    val versionCode: Int,
    val buildType: String,
    val flavor: String,
    val baseUrl: String,
    val isDebug: Boolean,
    val firebaseEnabled: Boolean,
)
