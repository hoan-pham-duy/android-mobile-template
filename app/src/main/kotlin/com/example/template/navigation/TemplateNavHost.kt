package com.example.template.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
import com.example.template.feature.posts.navigation.PostsDestination
import com.example.template.feature.posts.navigation.navigateToPostDetail
import com.example.template.feature.posts.navigation.navigateToPosts
import com.example.template.feature.posts.navigation.postsSection
import com.example.template.feature.settings.navigation.navigateToSettings
import com.example.template.feature.settings.navigation.settingsScreen
import kotlin.reflect.KClass

@Composable
fun TemplateNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = PostsDestination,
        modifier = modifier,
    ) {
        postsSection(
            onPostClick = { postId -> navController.navigateToPostDetail(postId) },
            onBackClick = { navController.popBackStack() },
        )
        settingsScreen()
    }
}

/** Navigates to a top-level destination, keeping one copy and restoring its state. */
fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    val options = navOptions {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    when (destination) {
        TopLevelDestination.POSTS -> navigateToPosts(options)
        TopLevelDestination.SETTINGS -> navigateToSettings(options)
    }
}

fun NavDestination?.isInHierarchy(route: KClass<*>): Boolean = this?.hierarchy?.any { it.hasRoute(route) } ?: false

/** Converts a type-safe route string to a short screen name for analytics. */
fun NavDestination.screenName(): String =
    route.orEmpty().substringBefore('/').substringBefore('?').substringAfterLast('.')
