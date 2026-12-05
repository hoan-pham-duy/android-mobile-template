package com.example.template.core.monitoring

interface AnalyticsTracker {
    fun logEvent(event: AnalyticsEvent)

    fun setUserProperty(name: String, value: String?)

    fun setCollectionEnabled(enabled: Boolean)
}

fun AnalyticsTracker.logScreenView(screenName: String) = logEvent(
    AnalyticsEvent(
        type = AnalyticsEvent.Types.SCREEN_VIEW,
        params = mapOf(AnalyticsEvent.Params.SCREEN_NAME to screenName),
    ),
)
