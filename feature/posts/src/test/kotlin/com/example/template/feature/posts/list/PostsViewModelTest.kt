package com.example.template.feature.posts.list

import com.example.template.core.monitoring.AnalyticsEvent
import com.example.template.core.testing.MainDispatcherRule
import com.example.template.core.testing.RecordingAnalyticsTracker
import com.example.template.core.testing.data.PostsTestData
import com.example.template.core.testing.repository.TestPostsRepository
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class PostsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = TestPostsRepository()
    private val analytics = RecordingAnalyticsTracker()

    private fun TestScope.createSubscribedViewModel(): PostsViewModel {
        val viewModel = PostsViewModel(repository, analytics)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun `initial load shows posts from repository`() = runTest {
        repository.postsOnRefresh = PostsTestData.posts

        val viewModel = createSubscribedViewModel()

        assertThat(viewModel.uiState.value).isEqualTo(PostsUiState.Success(PostsTestData.posts))
        assertThat(repository.refreshCount).isEqualTo(1)
    }

    @Test
    fun `network failure without cache shows error state`() = runTest {
        repository.refreshResult = Result.failure(IOException("offline"))

        val viewModel = createSubscribedViewModel()

        assertThat(viewModel.uiState.value).isEqualTo(PostsUiState.Error(PostsError.Network))
    }

    @Test
    fun `failure with cached posts keeps content and exposes refresh error`() = runTest {
        repository.sendPosts(PostsTestData.posts)
        repository.refreshResult = Result.failure(IllegalStateException("boom"))

        val viewModel = createSubscribedViewModel()

        val state = viewModel.uiState.value as PostsUiState.Success
        assertThat(state.posts).isEqualTo(PostsTestData.posts)
        assertThat(state.refreshError).isEqualTo(PostsError.Unknown)

        viewModel.onRefreshErrorShown()

        assertThat((viewModel.uiState.value as PostsUiState.Success).refreshError).isNull()
    }

    @Test
    fun `empty repository after successful refresh shows empty success`() = runTest {
        val viewModel = createSubscribedViewModel()

        assertThat(viewModel.uiState.value).isEqualTo(PostsUiState.Success(emptyList()))
    }

    @Test
    fun `retry after failure recovers and logs refresh event`() = runTest {
        repository.refreshResult = Result.failure(IOException())
        val viewModel = createSubscribedViewModel()

        repository.refreshResult = Result.success(Unit)
        repository.postsOnRefresh = PostsTestData.posts
        viewModel.onRefresh()

        assertThat(viewModel.uiState.value).isEqualTo(PostsUiState.Success(PostsTestData.posts))
        assertThat(analytics.hasEvent(AnalyticsEvent.Types.REFRESH)).isTrue()
    }

    @Test
    fun `post click logs select_content with item id`() = runTest {
        val viewModel = createSubscribedViewModel()

        viewModel.onPostClick(2)

        val event = analytics.events.single { it.type == AnalyticsEvent.Types.SELECT_CONTENT }
        assertThat(event.params[AnalyticsEvent.Params.ITEM_ID]).isEqualTo("2")
    }
}
