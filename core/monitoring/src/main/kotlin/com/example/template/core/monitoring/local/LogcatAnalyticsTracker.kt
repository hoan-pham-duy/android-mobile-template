package com.example.template.core.monitoring.local

import com.example.template.core.monitoring.AnalyticsEvent
import com.example.template.core.monitoring.AnalyticsTracker
import timber.log.Timber

/** Logs analytics events to Logcat. Handy for verifying instrumentation locally. */
class LogcatAnalyticsTracker : AnalyticsTracker {

    override fun logEvent(event: AnalyticsEvent) {
        Timber.tag(TAG).d("event=%s params=%s", event.type, event.params)
    }

    override fun setUserProperty(name: String, value: String?) {
        Timber.tag(TAG).d("userProperty %s=%s", name, value)
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        Timber.tag(TAG).d("collectionEnabled=%s", enabled)
    }

    private companion object {
        const val TAG = "Analytics"
    }
}
