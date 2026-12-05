package com.example.template.feature.posts.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.data.repository.PostsRepository
import com.example.template.core.model.Post
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState

    data object NotFound : PostDetailUiState

    data class Success(val post: Post) : PostDetailUiState
}

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    postsRepository: PostsRepository,
) : ViewModel() {

    // Type-safe navigation stores route properties under their names.
    private val postId: Int = checkNotNull(savedStateHandle[POST_ID_ARG]) {
        "PostDetailViewModel requires a '$POST_ID_ARG' argument"
    }

    val uiState: StateFlow<PostDetailUiState> = postsRepository.observePost(postId)
        .map { post -> if (post == null) PostDetailUiState.NotFound else PostDetailUiState.Success(post) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = PostDetailUiState.Loading,
        )

    internal companion object {
        /** Must match the property name in [com.example.template.feature.posts.navigation.PostDetailDestination]. */
        const val POST_ID_ARG = "postId"
        private const val STOP_TIMEOUT_MS = 5_000L
    }
}
