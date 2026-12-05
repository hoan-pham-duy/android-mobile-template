package com.example.template.core.testing.data

import com.example.template.core.model.Post

object PostsTestData {
    val posts = listOf(
        Post(id = 1, userId = 1, title = "First post", body = "Body of the first post"),
        Post(id = 2, userId = 1, title = "Second post", body = "Body of the second post"),
        Post(id = 3, userId = 2, title = "Third post", body = "Body of the third post"),
    )
}
