package com.example.template.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.template.R
import com.example.template.core.data.util.NetworkMonitor
import com.example.template.core.monitoring.AnalyticsTracker
import com.example.template.core.monitoring.logScreenView
import com.example.template.navigation.TemplateNavHost
import com.example.template.navigation.TopLevelDestination
import com.example.template.navigation.isInHierarchy
import com.example.template.navigation.navigateToTopLevel
import com.example.template.navigation.screenName
import timber.log.Timber

object TemplateAppTestTags {
    fun navItem(destination: TopLevelDestination) = "nav:${destination.name}"
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TemplateApp(
    networkMonitor: NetworkMonitor,
    analyticsTracker: AnalyticsTracker,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val isOnline by networkMonitor.isOnline.collectAsStateWithLifecycle(initialValue = true)
    val offlineMessage = stringResource(R.string.app_offline)

    // Restarting on change cancels (and dismisses) the snackbar when we're back online.
    LaunchedEffect(isOnline) {
        if (!isOnline) {
            snackbarHostState.showSnackbar(offlineMessage, duration = SnackbarDuration.Indefinite)
        }
    }

    // Screen-view analytics + breadcrumbs for every navigation.
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { entry ->
            val screen = entry.destination.screenName()
            Timber.i("Navigated to %s", screen)
            analyticsTracker.logScreenView(screen)
        }
    }

    val currentDestination = navController.currentBackStackEntryAsState().value?.destination
    val showBottomBar = TopLevelDestination.entries.any { currentDestination.isInHierarchy(it.route) }

    Scaffold(
        // Expose Compose test tags as view resource-ids for Maestro / UiAutomator.
        modifier = modifier.semantics { testTagsAsResourceId = true },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination.isInHierarchy(destination.route),
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(stringResource(destination.labelRes)) },
                            modifier = Modifier.testTag(TemplateAppTestTags.navItem(destination)),
                        )
                    }
                }
            }
        },
    ) { padding ->
        TemplateNavHost(
            navController = navController,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        )
    }
}
