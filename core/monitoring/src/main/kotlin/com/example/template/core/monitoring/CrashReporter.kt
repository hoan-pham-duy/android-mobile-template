package com.example.template.core.monitoring

/** Abstraction over a crash reporting backend (Firebase Crashlytics by default). */
interface CrashReporter {
    /** Records a non-fatal exception. */
    fun recordException(throwable: Throwable, message: String? = null)

    /** Adds a breadcrumb that is attached to the next crash/non-fatal report. */
    fun log(message: String)

    fun setUserId(userId: String?)

    fun setCustomKey(key: String, value: String)

    fun setCollectionEnabled(enabled: Boolean)
}
