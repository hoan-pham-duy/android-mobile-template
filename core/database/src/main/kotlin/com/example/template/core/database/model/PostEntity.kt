package com.example.template.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "user_id") val userId: Int,
    val title: String,
    val body: String,
    /** Epoch millis of the last successful sync; useful for cache invalidation. */
    @ColumnInfo(name = "synced_at") val syncedAt: Long,
)
