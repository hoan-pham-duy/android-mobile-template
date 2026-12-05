package com.example.template.feature.posts.list

import com.example.template.core.model.Post

sealed interface PostsUiState {
    data object Loading : PostsUiState

    /**
     * Content is available (possibly empty). [refreshError] is a transient error from
     * the last refresh, shown as a snackbar on top of cached content.
     */
    data class Success(
        val posts: List<Post>,
        val isRefreshing: Boolean = false,
        val refreshError: PostsError? = null,
    ) : PostsUiState

    /** Nothing cached and the first load failed. */
    data class Error(val error: PostsError) : PostsUiState
}

enum class PostsError {
    Network,
    Unknown,
}
