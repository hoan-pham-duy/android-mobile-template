package com.example.template.core.testing

import com.example.template.core.monitoring.AnalyticsEvent
import com.example.template.core.monitoring.AnalyticsTracker

/** Captures analytics events so tests can assert on instrumentation. */
class RecordingAnalyticsTracker : AnalyticsTracker {
    private val _events = mutableListOf<AnalyticsEvent>()
    val events: List<AnalyticsEvent> get() = _events

    override fun logEvent(event: AnalyticsEvent) {
        _events += event
    }

    override fun setUserProperty(name: String, value: String?) = Unit

    override fun setCollectionEnabled(enabled: Boolean) = Unit

    fun hasEvent(type: String): Boolean = _events.any { it.type == type }
}
