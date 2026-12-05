package com.example.template.core.common.result

import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching] but rethrows [CancellationException] so structured
 * concurrency keeps working when a coroutine is cancelled.
 */
@Suppress("TooGenericExceptionCaught")
inline fun <T> suspendRunCatching(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (throwable: Throwable) {
    Result.failure(throwable)
}
