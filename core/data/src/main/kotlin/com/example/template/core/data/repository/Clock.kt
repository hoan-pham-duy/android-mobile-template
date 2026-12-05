package com.example.template.core.data.repository

import javax.inject.Inject

/** Injectable time source so time-dependent logic is testable. */
fun interface Clock {
    fun nowMillis(): Long
}

internal class SystemClock @Inject constructor() : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}
