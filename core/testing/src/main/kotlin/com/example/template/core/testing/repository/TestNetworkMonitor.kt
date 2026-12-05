package com.example.template.core.testing.repository

import com.example.template.core.data.util.NetworkMonitor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class TestNetworkMonitor(online: Boolean = true) : NetworkMonitor {
    private val state = MutableStateFlow(online)

    override val isOnline: Flow<Boolean> = state

    fun setConnected(connected: Boolean) {
        state.value = connected
    }
}
