package com.example.template.feature.posts.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.template.core.designsystem.component.EmptyState
import com.example.template.core.designsystem.component.LoadingState
import com.example.template.core.designsystem.theme.TemplateTheme
import com.example.template.core.model.Post
import com.example.template.feature.posts.R

object PostDetailTestTags {
    const val CONTENT = "postDetail:content"
    const val BACK = "postDetail:back"
}

@Composable
internal fun PostDetailRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PostDetailScreen(uiState = uiState, onBackClick = onBackClick, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PostDetailScreen(uiState: PostDetailUiState, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feature_posts_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag(PostDetailTestTags.BACK)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.feature_posts_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        val contentModifier = Modifier
            .padding(padding)
            .fillMaxSize()
        when (uiState) {
            PostDetailUiState.Loading -> LoadingState(contentModifier)
            PostDetailUiState.NotFound -> EmptyState(
                message = stringResource(R.string.feature_posts_detail_not_found),
                modifier = contentModifier,
            )
            is PostDetailUiState.Success -> PostContent(uiState.post, contentModifier)
        }
    }
}

@Composable
private fun PostContent(post: Post, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(16.dp)
            .testTag(PostDetailTestTags.CONTENT),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = post.title, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = stringResource(R.string.feature_posts_author, post.userId),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = post.body, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview
@Composable
private fun PostDetailScreenPreview() {
    TemplateTheme(dynamicColor = false) {
        PostDetailScreen(
            uiState = PostDetailUiState.Success(
                Post(id = 1, userId = 3, title = "A title", body = "Some body text"),
            ),
            onBackClick = {},
        )
    }
}
