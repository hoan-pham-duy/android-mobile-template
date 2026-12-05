package com.example.template.core.data.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UserPreferencesDataSourceTest {

    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder.builder().assureDeletion().build()

    private fun TestScope.createDataSource() = UserPreferencesDataSource(
        PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tmpFolder.newFile("test.preferences_pb") },
        ),
    )

    @Test
    fun `emits defaults when nothing stored`() = runTest(UnconfinedTestDispatcher()) {
        val dataSource = createDataSource()

        assertThat(dataSource.userPreferences.first()).isEqualTo(UserPreferences())
    }

    @Test
    fun `persists every preference`() = runTest(UnconfinedTestDispatcher()) {
        val dataSource = createDataSource()

        dataSource.setThemeConfig(ThemeConfig.DARK)
        dataSource.setDynamicColor(false)
        dataSource.setTelemetryEnabled(false)

        assertThat(dataSource.userPreferences.first()).isEqualTo(
            UserPreferences(
                themeConfig = ThemeConfig.DARK,
                useDynamicColor = false,
                telemetryEnabled = false,
            ),
        )
    }
}
