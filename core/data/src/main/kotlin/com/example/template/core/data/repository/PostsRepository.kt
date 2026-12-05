package com.example.template.core.data.repository

import com.example.template.core.model.Post
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first: the database is the single source of truth. UI observes [observePosts]
 * and triggers [refresh] to sync from the network.
 */
interface PostsRepository {
    fun observePosts(): Flow<List<Post>>

    fun observePost(id: Int): Flow<Post?>

    /** Syncs posts from the network into the local cache. */
    suspend fun refresh(): Result<Unit>
}
