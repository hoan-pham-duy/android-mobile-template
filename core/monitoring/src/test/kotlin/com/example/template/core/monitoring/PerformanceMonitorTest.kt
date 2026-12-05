package com.example.template.core.monitoring

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PerformanceMonitorTest {

    private class RecordingTrace : PerformanceTrace {
        var stopped = false
        override fun putAttribute(attribute: String, value: String) = Unit
        override fun incrementMetric(metric: String, by: Long) = Unit
        override fun stop() {
            stopped = true
        }
    }

    private class RecordingMonitor : PerformanceMonitor {
        val lastTrace = RecordingTrace()
        override fun startTrace(name: String): PerformanceTrace = lastTrace
        override fun setCollectionEnabled(enabled: Boolean) = Unit
    }

    @Test
    fun `trace stops after block returns`() {
        val monitor = RecordingMonitor()

        val result = monitor.trace("op") { 7 }

        assertThat(result).isEqualTo(7)
        assertThat(monitor.lastTrace.stopped).isTrue()
    }

    @Test
    fun `trace stops when block throws`() {
        val monitor = RecordingMonitor()

        runCatching { monitor.trace("op") { error("fail") } }

        assertThat(monitor.lastTrace.stopped).isTrue()
    }
}
