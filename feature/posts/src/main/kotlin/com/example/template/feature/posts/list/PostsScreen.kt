package com.example.template.feature.posts.list

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.template.core.designsystem.component.EmptyState
import com.example.template.core.designsystem.component.ErrorState
import com.example.template.core.designsystem.component.LoadingState
import com.example.template.core.designsystem.theme.TemplateTheme
import com.example.template.core.model.Post
import com.example.template.feature.posts.R

object PostsTestTags {
    const val LIST = "posts:list"

    fun item(id: Int) = "posts:item:$id"
}

@Composable
internal fun PostsRoute(
    onPostClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PostsScreen(
        uiState = uiState,
        onRefresh = viewModel::onRefresh,
        onPostClick = { id ->
            viewModel.onPostClick(id)
            onPostClick(id)
        },
        onRefreshErrorShown = viewModel::onRefreshErrorShown,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PostsScreen(
    uiState: PostsUiState,
    onRefresh: () -> Unit,
    onPostClick: (Int) -> Unit,
    onRefreshErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val refreshError = (uiState as? PostsUiState.Success)?.refreshError
    val refreshErrorMessage = refreshError?.let { stringResource(it.messageRes) }
    LaunchedEffect(refreshErrorMessage) {
        if (refreshErrorMessage != null) {
            snackbarHostState.showSnackbar(refreshErrorMessage)
            onRefreshErrorShown()
        }
    }

    Scaffold(
        modifier = modifier,
        // The app-level scaffold already handles the bottom insets.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.feature_posts_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val contentModifier = Modifier
            .padding(padding)
            .fillMaxSize()
        when (uiState) {
            PostsUiState.Loading -> LoadingState(contentModifier)
            is PostsUiState.Error -> ErrorState(
                message = stringResource(uiState.error.messageRes),
                retryLabel = stringResource(R.string.feature_posts_retry),
                onRetry = onRefresh,
                modifier = contentModifier,
            )
            is PostsUiState.Success -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = contentModifier,
            ) {
                if (uiState.posts.isEmpty()) {
                    EmptyState(message = stringResource(R.string.feature_posts_empty))
                } else {
                    PostsList(posts = uiState.posts, onPostClick = onPostClick)
                }
            }
        }
    }
}

@Composable
private fun PostsList(posts: List<Post>, onPostClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag(PostsTestTags.LIST),
    ) {
        items(items = posts, key = Post::id) { post ->
            ListItem(
                headlineContent = {
                    Text(text = post.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                },
                supportingContent = {
                    Text(text = post.body, maxLines = 2, overflow = TextOverflow.Ellipsis)
                },
                modifier = Modifier
                    .clickable { onPostClick(post.id) }
                    .testTag(PostsTestTags.item(post.id)),
            )
            HorizontalDivider()
        }
    }
}

@get:StringRes
internal val PostsError.messageRes: Int
    get() = when (this) {
        PostsError.Network -> R.string.feature_posts_error_network
        PostsError.Unknown -> R.string.feature_posts_error_unknown
    }

@Preview
@Composable
private fun PostsScreenPreview() {
    TemplateTheme(dynamicColor = false) {
        PostsScreen(
            uiState = PostsUiState.Success(
                posts = listOf(
                    Post(id = 1, userId = 1, title = "Hello", body = "First post body"),
                    Post(id = 2, userId = 1, title = "World", body = "Second post body"),
                ),
            ),
            onRefresh = {},
            onPostClick = {},
            onRefreshErrorShown = {},
        )
    }
}
