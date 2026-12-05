package com.example.template.core.monitoring

/** Abstraction over custom performance traces (Firebase Performance by default). */
interface PerformanceMonitor {
    fun startTrace(name: String): PerformanceTrace

    fun setCollectionEnabled(enabled: Boolean)
}

interface PerformanceTrace {
    fun putAttribute(attribute: String, value: String)

    fun incrementMetric(metric: String, by: Long = 1)

    fun stop()
}

/**
 * Measures [block] as a trace called [name]. Inline, so [block] may call suspend
 * functions when used from a coroutine.
 */
inline fun <T> PerformanceMonitor.trace(name: String, block: (PerformanceTrace) -> T): T {
    val trace = startTrace(name)
    try {
        return block(trace)
    } finally {
        trace.stop()
    }
}
