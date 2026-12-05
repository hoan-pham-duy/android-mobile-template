package com.example.template.core.common.result

import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import org.junit.Test

class SuspendRunCatchingTest {

    @Test
    fun `returns success when block completes`() {
        val result = suspendRunCatching { 42 }

        assertThat(result.getOrNull()).isEqualTo(42)
    }

    @Test
    fun `wraps regular exceptions in failure`() {
        val result = suspendRunCatching { throw IOException("boom") }

        assertThat(result.exceptionOrNull()).isInstanceOf(IOException::class.java)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows cancellation`() {
        suspendRunCatching { throw CancellationException("cancelled") }
    }
}
