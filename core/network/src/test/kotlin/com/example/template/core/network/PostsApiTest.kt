package com.example.template.core.network

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class PostsApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: PostsApi

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val json = Json { ignoreUnknownKeys = true }
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(PostsApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `getPosts parses list and ignores unknown fields`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """[{"id":1,"userId":7,"title":"Hello","body":"World","extra":true}]""",
            ),
        )

        val posts = api.getPosts()

        assertThat(posts).hasSize(1)
        assertThat(posts.first().title).isEqualTo("Hello")
        assertThat(server.takeRequest().path).isEqualTo("/posts")
    }

    @Test(expected = HttpException::class)
    fun `getPost throws HttpException on server error`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        api.getPost(1)
    }
}
