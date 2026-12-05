package com.example.template.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.template.R
import com.example.template.feature.posts.navigation.PostsDestination
import com.example.template.feature.settings.navigation.SettingsDestination
import kotlin.reflect.KClass

/** Destinations shown in the bottom navigation bar. */
enum class TopLevelDestination(
    val icon: ImageVector,
    @StringRes val labelRes: Int,
    val route: KClass<*>,
) {
    POSTS(Icons.Filled.Home, R.string.nav_posts, PostsDestination::class),
    SETTINGS(Icons.Filled.Settings, R.string.nav_settings, SettingsDestination::class),
}
