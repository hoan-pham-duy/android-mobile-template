package com.example.template.core.monitoring.logging

import android.util.Log
import com.example.template.core.monitoring.CrashReporter
import io.mockk.mockk
import io.mockk.verify
import java.io.IOException
import org.junit.Test

class CrashReportingTreeTest {

    private val crashReporter = mockk<CrashReporter>(relaxed = true)
    private val tree = CrashReportingTree(crashReporter)

    @Test
    fun `info logs become breadcrumbs only`() {
        tree.log(Log.INFO, "Tag", "hello", null)

        verify { crashReporter.log("I/Tag: hello") }
        verify(exactly = 0) { crashReporter.recordException(any(), any()) }
    }

    @Test
    fun `errors with throwable are recorded as non-fatals`() {
        val error = IOException("boom")

        tree.log(Log.ERROR, "Net", "request failed", error)

        verify { crashReporter.recordException(error, "request failed") }
    }

    @Test
    fun `warnings with throwable are not recorded as non-fatals`() {
        tree.log(Log.WARN, "Net", "retrying", IOException())

        verify(exactly = 0) { crashReporter.recordException(any(), any()) }
    }
}
