package com.example.template.core.network.interceptor

import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber

/**
 * Logs one structured line per HTTP call: method, path, status, duration and size.
 * Failures are logged as warnings so they become crash-report breadcrumbs in release.
 * (Firebase Performance additionally auto-instruments OkHttp when enabled.)
 */
class NetworkMetricsInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val requestId = request.header(RequestIdInterceptor.HEADER).orEmpty()
        val startNs = System.nanoTime()
        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            Timber.tag(TAG).w(
                e,
                "%s %s failed after %dms id=%s",
                request.method,
                request.url.encodedPath,
                elapsedMs(startNs),
                requestId,
            )
            throw e
        }
        val size = response.body?.contentLength() ?: -1L
        val line = "${request.method} ${request.url.encodedPath} -> ${response.code} " +
            "in ${elapsedMs(startNs)}ms ($size bytes) id=$requestId"
        if (response.isSuccessful) {
            Timber.tag(TAG).i(line)
        } else {
            Timber.tag(TAG).w(line)
        }
        return response
    }

    private fun elapsedMs(startNs: Long) = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs)

    private companion object {
        const val TAG = "Http"
    }
}
