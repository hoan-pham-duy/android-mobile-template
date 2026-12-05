package com.example.template.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StateViewsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun errorState_showsMessageAndInvokesRetry() {
        var retries = 0
        composeRule.setContent {
            ErrorState(message = "Oops", retryLabel = "Retry", onRetry = { retries++ })
        }

        composeRule.onNodeWithTag(StateViewTags.ERROR).assertIsDisplayed()
        composeRule.onNodeWithText("Oops").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertThat(retries).isEqualTo(1)
    }
}
