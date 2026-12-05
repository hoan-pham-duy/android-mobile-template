package com.example.template.core.monitoring.firebase

import androidx.tracing.Trace
import com.example.template.core.monitoring.PerformanceMonitor
import com.example.template.core.monitoring.PerformanceTrace
import com.google.firebase.perf.FirebasePerformance
import java.util.concurrent.atomic.AtomicInteger

/**
 * Sends custom traces to Firebase Performance and mirrors them as async system-trace
 * sections, so they also show up in Android Studio's profiler / Perfetto.
 */
internal class FirebasePerformanceMonitor(
    private val performance: FirebasePerformance = FirebasePerformance.getInstance(),
) : PerformanceMonitor {

    private val cookies = AtomicInteger()

    override fun startTrace(name: String): PerformanceTrace {
        val cookie = cookies.incrementAndGet()
        Trace.beginAsyncSection(name, cookie)
        val trace = performance.newTrace(name).apply { start() }
        return object : PerformanceTrace {
            override fun putAttribute(attribute: String, value: String) = trace.putAttribute(attribute, value)

            override fun incrementMetric(metric: String, by: Long) = trace.incrementMetric(metric, by)

            override fun stop() {
                trace.stop()
                Trace.endAsyncSection(name, cookie)
            }
        }
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        performance.isPerformanceCollectionEnabled = enabled
    }
}
