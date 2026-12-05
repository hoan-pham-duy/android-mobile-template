package com.example.template.core.data.repository

import com.example.template.core.common.AppDispatchers
import com.example.template.core.common.Dispatcher
import com.example.template.core.common.result.suspendRunCatching
import com.example.template.core.data.model.asEntity
import com.example.template.core.data.model.asExternalModel
import com.example.template.core.database.dao.PostDao
import com.example.template.core.model.Post
import com.example.template.core.monitoring.PerformanceMonitor
import com.example.template.core.monitoring.trace
import com.example.template.core.network.PostsApi
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber

internal class OfflineFirstPostsRepository @Inject constructor(
    private val postsApi: PostsApi,
    private val postDao: PostDao,
    private val performanceMonitor: PerformanceMonitor,
    @Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    private val clock: Clock,
) : PostsRepository {

    override fun observePosts(): Flow<List<Post>> =
        postDao.observeAll().map { entities -> entities.map { it.asExternalModel() } }

    override fun observePost(id: Int): Flow<Post?> = postDao.observeById(id).map { it?.asExternalModel() }

    override suspend fun refresh(): Result<Unit> = withContext(ioDispatcher) {
        performanceMonitor.trace("posts_refresh") { trace ->
            suspendRunCatching {
                val now = clock.nowMillis()
                val posts = postsApi.getPosts()
                postDao.upsertAll(posts.map { it.asEntity(syncedAt = now) })
                postDao.deleteAllExcept(posts.map { it.id })
                trace.incrementMetric("post_count", posts.size.toLong())
                Timber.i("Synced %d posts", posts.size)
            }.onFailure { error ->
                trace.putAttribute("result", "failure")
                Timber.w(error, "Posts refresh failed")
            }
        }
    }
}
