package com.example.template.core.data.model

import com.example.template.core.database.model.PostEntity
import com.example.template.core.model.Post
import com.example.template.core.network.model.NetworkPost

internal fun NetworkPost.asEntity(syncedAt: Long) = PostEntity(
    id = id,
    userId = userId,
    title = title,
    body = body,
    syncedAt = syncedAt,
)

internal fun PostEntity.asExternalModel() = Post(
    id = id,
    userId = userId,
    title = title,
    body = body,
)
