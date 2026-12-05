package com.example.template.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UserPreferencesTest {

    @Test
    fun `defaults follow system theme with telemetry enabled`() {
        val prefs = UserPreferences()

        assertThat(prefs.themeConfig).isEqualTo(ThemeConfig.FOLLOW_SYSTEM)
        assertThat(prefs.useDynamicColor).isTrue()
        assertThat(prefs.telemetryEnabled).isTrue()
    }
}
