package com.example.template.core.monitoring.firebase

import com.example.template.core.monitoring.CrashReporter
import com.google.firebase.crashlytics.FirebaseCrashlytics

internal class FirebaseCrashReporter(
    private val crashlytics: FirebaseCrashlytics = FirebaseCrashlytics.getInstance(),
) : CrashReporter {

    override fun recordException(throwable: Throwable, message: String?) {
        message?.let(crashlytics::log)
        crashlytics.recordException(throwable)
    }

    override fun log(message: String) = crashlytics.log(message)

    override fun setUserId(userId: String?) = crashlytics.setUserId(userId.orEmpty())

    override fun setCustomKey(key: String, value: String) = crashlytics.setCustomKey(key, value)

    override fun setCollectionEnabled(enabled: Boolean) = crashlytics.setCrashlyticsCollectionEnabled(enabled)
}
