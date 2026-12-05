package com.example.template.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/** Sends `AppName/1.2.3 (Android 14; build 42)` so the backend can segment by version. */
class UserAgentInterceptor(private val userAgent: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request().newBuilder().header("User-Agent", userAgent).build())
}
