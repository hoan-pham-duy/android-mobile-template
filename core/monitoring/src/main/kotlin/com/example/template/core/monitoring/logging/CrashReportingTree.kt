package com.example.template.core.monitoring.logging

import android.util.Log
import com.example.template.core.monitoring.CrashReporter
import timber.log.Timber

/**
 * Release tree. Nothing is written to Logcat; instead INFO+ lines become crash-report
 * breadcrumbs and ERROR lines with a throwable become non-fatal reports.
 */
class CrashReportingTree(
    private val crashReporter: CrashReporter,
) : Timber.Tree() {

    override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Log.INFO

    // Widened to public so the mapping can be unit tested directly.
    public override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        crashReporter.log("${priority.toLevel()}/${tag.orEmpty()}: $message")
        if (t != null && priority >= Log.ERROR) {
            crashReporter.recordException(t, message)
        }
    }

    private fun Int.toLevel(): String = when (this) {
        Log.INFO -> "I"
        Log.WARN -> "W"
        Log.ERROR -> "E"
        Log.ASSERT -> "A"
        else -> "D"
    }
}
