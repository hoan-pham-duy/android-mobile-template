package com.example.template.core.data.testdoubles

import com.example.template.core.network.PostsApi
import com.example.template.core.network.model.NetworkPost

class FakePostsApi : PostsApi {
    var posts: List<NetworkPost> = emptyList()
    var error: Throwable? = null

    override suspend fun getPosts(): List<NetworkPost> {
        error?.let { throw it }
        return posts
    }

    override suspend fun getPost(id: Int): NetworkPost {
        error?.let { throw it }
        return posts.first { it.id == id }
    }
}
