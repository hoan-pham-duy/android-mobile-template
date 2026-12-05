package com.example.template.feature.posts.detail

import androidx.lifecycle.SavedStateHandle
import com.example.template.core.testing.MainDispatcherRule
import com.example.template.core.testing.data.PostsTestData
import com.example.template.core.testing.repository.TestPostsRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class PostDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = TestPostsRepository(PostsTestData.posts)

    private fun viewModelFor(postId: Int) = PostDetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf(PostDetailViewModel.POST_ID_ARG to postId)),
        postsRepository = repository,
    )

    @Test
    fun `emits success for existing post`() = runTest {
        val viewModel = viewModelFor(2)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertThat(viewModel.uiState.value).isEqualTo(PostDetailUiState.Success(PostsTestData.posts[1]))
    }

    @Test
    fun `emits not found for unknown post`() = runTest {
        val viewModel = viewModelFor(404)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertThat(viewModel.uiState.value).isEqualTo(PostDetailUiState.NotFound)
    }
}
