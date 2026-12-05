package com.example.template.core.monitoring

import javax.inject.Inject
import javax.inject.Singleton

/** Applies the user's telemetry consent to every monitoring backend at once. */
@Singleton
class TelemetryController @Inject constructor(
    private val crashReporter: CrashReporter,
    private val analyticsTracker: AnalyticsTracker,
    private val performanceMonitor: PerformanceMonitor,
) {
    fun setEnabled(enabled: Boolean) {
        crashReporter.setCollectionEnabled(enabled)
        analyticsTracker.setCollectionEnabled(enabled)
        performanceMonitor.setCollectionEnabled(enabled)
    }
}
