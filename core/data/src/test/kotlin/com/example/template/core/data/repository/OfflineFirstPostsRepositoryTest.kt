package com.example.template.core.data.repository

import app.cash.turbine.test
import com.example.template.core.data.testdoubles.FakePerformanceMonitor
import com.example.template.core.data.testdoubles.FakePostDao
import com.example.template.core.data.testdoubles.FakePostsApi
import com.example.template.core.model.Post
import com.example.template.core.network.model.NetworkPost
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

class OfflineFirstPostsRepositoryTest {

    private val api = FakePostsApi()
    private val dao = FakePostDao()
    private val performanceMonitor = FakePerformanceMonitor()
    private val repository = OfflineFirstPostsRepository(
        postsApi = api,
        postDao = dao,
        performanceMonitor = performanceMonitor,
        ioDispatcher = UnconfinedTestDispatcher(),
        clock = { 1_000L },
    )

    @Test
    fun `refresh stores network posts and exposes them as domain models`() = runTest {
        api.posts = listOf(networkPost(1), networkPost(2))

        val result = repository.refresh()

        assertThat(result.isSuccess).isTrue()
        repository.observePosts().test {
            assertThat(awaitItem()).containsExactly(post(1), post(2)).inOrder()
        }
        assertThat(performanceMonitor.startedTraces).containsExactly("posts_refresh")
    }

    @Test
    fun `refresh removes posts deleted on the server`() = runTest {
        api.posts = listOf(networkPost(1), networkPost(2))
        repository.refresh()

        api.posts = listOf(networkPost(2))
        repository.refresh()

        repository.observePosts().test {
            assertThat(awaitItem().map(Post::id)).containsExactly(2)
        }
    }

    @Test
    fun `refresh failure keeps cached data and returns failure`() = runTest {
        api.posts = listOf(networkPost(1))
        repository.refresh()

        api.error = IOException("offline")
        val result = repository.refresh()

        assertThat(result.exceptionOrNull()).isInstanceOf(IOException::class.java)
        repository.observePosts().test {
            assertThat(awaitItem()).containsExactly(post(1))
        }
    }

    @Test
    fun `observePost emits null for unknown id`() = runTest {
        repository.observePost(99).test {
            assertThat(awaitItem()).isNull()
        }
    }

    private fun networkPost(id: Int) = NetworkPost(id = id, userId = 1, title = "t$id", body = "b$id")

    private fun post(id: Int) = Post(id = id, userId = 1, title = "t$id", body = "b$id")
}
