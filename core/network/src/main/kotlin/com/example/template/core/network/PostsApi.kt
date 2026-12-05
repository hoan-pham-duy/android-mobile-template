package com.example.template.core.network

import com.example.template.core.network.model.NetworkPost
import retrofit2.http.GET
import retrofit2.http.Path

interface PostsApi {
    @GET("posts")
    suspend fun getPosts(): List<NetworkPost>

    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): NetworkPost
}
