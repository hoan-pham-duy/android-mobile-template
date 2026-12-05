package com.example.template

import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences
import com.example.template.core.testing.MainDispatcherRule
import com.example.template.core.testing.repository.TestUserPreferencesRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class MainActivityViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `emits stored preferences`() = runTest {
        val prefs = UserPreferences(themeConfig = ThemeConfig.DARK)
        val viewModel = MainActivityViewModel(TestUserPreferencesRepository(prefs))

        assertThat(viewModel.uiState.value).isEqualTo(MainActivityUiState.Success(prefs))
    }
}
