package com.example.template.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.template.core.database.model.PostEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY id ASC")
    fun observeAll(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    fun observeById(id: Int): Flow<PostEntity?>

    @Upsert
    suspend fun upsertAll(posts: List<PostEntity>)

    /** Removes rows that no longer exist on the server. */
    @Query("DELETE FROM posts WHERE id NOT IN (:ids)")
    suspend fun deleteAllExcept(ids: List<Int>)
}
