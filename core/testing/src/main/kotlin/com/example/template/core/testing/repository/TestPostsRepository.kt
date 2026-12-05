package com.example.template.core.testing.repository

import com.example.template.core.data.repository.PostsRepository
import com.example.template.core.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Controllable [PostsRepository] for ViewModel and UI tests. */
class TestPostsRepository(initialPosts: List<Post> = emptyList()) : PostsRepository {

    private val posts = MutableStateFlow(initialPosts)

    /** Result returned by the next [refresh] calls. */
    var refreshResult: Result<Unit> = Result.success(Unit)

    /** Posts written to the cache when [refresh] succeeds; `null` leaves the cache as is. */
    var postsOnRefresh: List<Post>? = null

    var refreshCount = 0
        private set

    fun sendPosts(newPosts: List<Post>) {
        posts.value = newPosts
    }

    override fun observePosts(): Flow<List<Post>> = posts

    override fun observePost(id: Int): Flow<Post?> = posts.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun refresh(): Result<Unit> {
        refreshCount++
        if (refreshResult.isSuccess) postsOnRefresh?.let { posts.value = it }
        return refreshResult
    }
}
