package com.example.template.core.network.interceptor

import java.util.UUID
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds a unique `X-Request-ID` to every request so client logs and crash reports can
 * be correlated with backend logs.
 */
class RequestIdInterceptor(
    private val idGenerator: () -> String = { UUID.randomUUID().toString() },
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header(HEADER) != null) return chain.proceed(request)
        return chain.proceed(request.newBuilder().header(HEADER, idGenerator()).build())
    }

    companion object {
        const val HEADER = "X-Request-ID"
    }
}
