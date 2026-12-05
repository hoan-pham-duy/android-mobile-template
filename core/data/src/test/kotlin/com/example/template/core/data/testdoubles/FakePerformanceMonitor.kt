package com.example.template.core.data.testdoubles

import com.example.template.core.monitoring.PerformanceMonitor
import com.example.template.core.monitoring.PerformanceTrace

class FakePerformanceMonitor : PerformanceMonitor {
    val startedTraces = mutableListOf<String>()

    override fun startTrace(name: String): PerformanceTrace {
        startedTraces += name
        return object : PerformanceTrace {
            override fun putAttribute(attribute: String, value: String) = Unit
            override fun incrementMetric(metric: String, by: Long) = Unit
            override fun stop() = Unit
        }
    }

    override fun setCollectionEnabled(enabled: Boolean) = Unit
}
