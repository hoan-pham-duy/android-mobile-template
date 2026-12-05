package com.example.template.core.data.testdoubles

import com.example.template.core.database.dao.PostDao
import com.example.template.core.database.model.PostEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakePostDao : PostDao {
    private val rows = MutableStateFlow<Map<Int, PostEntity>>(emptyMap())

    override fun observeAll(): Flow<List<PostEntity>> = rows.map { it.values.sortedBy(PostEntity::id) }

    override fun observeById(id: Int): Flow<PostEntity?> = rows.map { it[id] }

    override suspend fun upsertAll(posts: List<PostEntity>) {
        rows.update { current -> current + posts.associateBy(PostEntity::id) }
    }

    override suspend fun deleteAllExcept(ids: List<Int>) {
        rows.update { current -> current.filterKeys { it in ids } }
    }
}
