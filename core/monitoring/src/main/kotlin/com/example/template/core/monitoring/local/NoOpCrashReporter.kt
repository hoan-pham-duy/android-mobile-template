package com.example.template.core.monitoring.local

import com.example.template.core.monitoring.CrashReporter

/**
 * Used when Firebase is not configured (local builds, CI, tests). Debug builds still
 * print everything to Logcat through Timber.
 */
class NoOpCrashReporter : CrashReporter {
    override fun recordException(throwable: Throwable, message: String?) = Unit

    override fun log(message: String) = Unit

    override fun setUserId(userId: String?) = Unit

    override fun setCustomKey(key: String, value: String) = Unit

    override fun setCollectionEnabled(enabled: Boolean) = Unit
}
