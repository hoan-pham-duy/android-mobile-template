package com.example.template.core.monitoring.local

import android.os.SystemClock
import androidx.tracing.Trace
import com.example.template.core.monitoring.PerformanceMonitor
import com.example.template.core.monitoring.PerformanceTrace
import java.util.concurrent.atomic.AtomicInteger
import timber.log.Timber

/** Emits system-trace sections and logs durations; no remote backend. */
class TracingPerformanceMonitor : PerformanceMonitor {

    private val cookies = AtomicInteger()

    override fun startTrace(name: String): PerformanceTrace {
        val cookie = cookies.incrementAndGet()
        val startedAt = SystemClock.elapsedRealtime()
        Trace.beginAsyncSection(name, cookie)
        return object : PerformanceTrace {
            private val attributes = mutableMapOf<String, String>()
            private val metrics = mutableMapOf<String, Long>()

            override fun putAttribute(attribute: String, value: String) {
                attributes[attribute] = value
            }

            override fun incrementMetric(metric: String, by: Long) {
                metrics[metric] = (metrics[metric] ?: 0L) + by
            }

            override fun stop() {
                Trace.endAsyncSection(name, cookie)
                val elapsed = SystemClock.elapsedRealtime() - startedAt
                Timber.tag(TAG).d("%s took %dms attrs=%s metrics=%s", name, elapsed, attributes, metrics)
            }
        }
    }

    override fun setCollectionEnabled(enabled: Boolean) = Unit

    private companion object {
        const val TAG = "Perf"
    }
}
