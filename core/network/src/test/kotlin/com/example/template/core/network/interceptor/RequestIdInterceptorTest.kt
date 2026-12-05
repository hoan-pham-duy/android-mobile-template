package com.example.template.core.network.interceptor

import com.google.common.truth.Truth.assertThat
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test

class RequestIdInterceptorTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `adds request id header when missing`() {
        server.enqueue(MockResponse())
        val client = OkHttpClient.Builder()
            .addInterceptor(RequestIdInterceptor { "fixed-id" })
            .build()

        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

        assertThat(server.takeRequest().getHeader(RequestIdInterceptor.HEADER)).isEqualTo("fixed-id")
    }

    @Test
    fun `keeps existing request id`() {
        server.enqueue(MockResponse())
        val client = OkHttpClient.Builder()
            .addInterceptor(RequestIdInterceptor { "generated" })
            .build()
        val request = Request.Builder()
            .url(server.url("/"))
            .header(RequestIdInterceptor.HEADER, "upstream")
            .build()

        client.newCall(request).execute().close()

        assertThat(server.takeRequest().getHeader(RequestIdInterceptor.HEADER)).isEqualTo("upstream")
    }
}
