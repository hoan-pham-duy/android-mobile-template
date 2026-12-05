package com.example.template.core.data.util

import kotlinx.coroutines.flow.Flow

/** Reports whether the device currently has internet connectivity. */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
