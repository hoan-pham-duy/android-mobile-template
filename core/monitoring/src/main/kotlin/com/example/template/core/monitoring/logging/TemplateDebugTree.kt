package com.example.template.core.monitoring.logging

import timber.log.Timber

/**
 * Debug-only tree. Tags each line with `(File.kt:42)#method` so Logcat lines are
 * clickable in Android Studio.
 */
class TemplateDebugTree : Timber.DebugTree() {
    override fun createStackElementTag(element: StackTraceElement): String =
        "(${element.fileName}:${element.lineNumber})#${element.methodName}"
}
