package com.example.template.feature.posts.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.data.repository.PostsRepository
import com.example.template.core.monitoring.AnalyticsEvent
import com.example.template.core.monitoring.AnalyticsTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val postsRepository: PostsRepository,
    private val analyticsTracker: AnalyticsTracker,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val refreshError = MutableStateFlow<PostsError?>(null)

    val uiState: StateFlow<PostsUiState> = combine(
        postsRepository.observePosts(),
        isRefreshing,
        refreshError,
    ) { posts, refreshing, error ->
        when {
            posts.isNotEmpty() -> PostsUiState.Success(posts, refreshing, error)
            refreshing -> PostsUiState.Loading
            error != null -> PostsUiState.Error(error)
            else -> PostsUiState.Success(posts = emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = PostsUiState.Loading,
    )

    init {
        load()
    }

    /** User pulled to refresh or tapped retry. */
    fun onRefresh() {
        analyticsTracker.logEvent(AnalyticsEvent(AnalyticsEvent.Types.REFRESH))
        load()
    }

    fun onPostClick(postId: Int) {
        analyticsTracker.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.SELECT_CONTENT,
                params = mapOf(
                    AnalyticsEvent.Params.CONTENT_TYPE to "post",
                    AnalyticsEvent.Params.ITEM_ID to postId.toString(),
                ),
            ),
        )
    }

    fun onRefreshErrorShown() {
        refreshError.value = null
    }

    private fun load() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            postsRepository.refresh()
                .onSuccess { refreshError.value = null }
                .onFailure { refreshError.value = it.toPostsError() }
            isRefreshing.value = false
        }
    }

    private fun Throwable.toPostsError(): PostsError =
        if (this is IOException) PostsError.Network else PostsError.Unknown

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
