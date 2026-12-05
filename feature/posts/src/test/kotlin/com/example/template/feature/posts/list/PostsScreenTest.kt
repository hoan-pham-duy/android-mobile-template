package com.example.template.feature.posts.list

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.template.core.designsystem.component.StateViewTags
import com.example.template.core.testing.data.PostsTestData
import com.example.template.feature.posts.R
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Compose UI tests that run on the JVM with Robolectric (no emulator needed). */
@RunWith(RobolectricTestRunner::class)
class PostsScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun string(id: Int) = composeRule.activity.getString(id)

    @Test
    fun loading_showsProgress() {
        composeRule.setContent {
            PostsScreen(PostsUiState.Loading, onRefresh = {}, onPostClick = {}, onRefreshErrorShown = {})
        }

        composeRule.onNodeWithTag(StateViewTags.LOADING).assertIsDisplayed()
    }

    @Test
    fun success_rendersPostsAndHandlesClicks() {
        var clicked: Int? = null
        composeRule.setContent {
            PostsScreen(
                uiState = PostsUiState.Success(PostsTestData.posts),
                onRefresh = {},
                onPostClick = { clicked = it },
                onRefreshErrorShown = {},
            )
        }

        composeRule.onNodeWithText(PostsTestData.posts.first().title).assertIsDisplayed()
        composeRule.onNodeWithTag(PostsTestTags.item(1)).performClick()

        assertThat(clicked).isEqualTo(1)
    }

    @Test
    fun error_showsMessageAndRetries() {
        var retried = false
        composeRule.setContent {
            PostsScreen(
                uiState = PostsUiState.Error(PostsError.Network),
                onRefresh = { retried = true },
                onPostClick = {},
                onRefreshErrorShown = {},
            )
        }

        composeRule.onNodeWithText(string(R.string.feature_posts_error_network)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.feature_posts_retry)).performClick()

        assertThat(retried).isTrue()
    }

    @Test
    fun emptySuccess_showsEmptyState() {
        composeRule.setContent {
            PostsScreen(PostsUiState.Success(emptyList()), onRefresh = {}, onPostClick = {}, onRefreshErrorShown = {})
        }

        composeRule.onNodeWithTag(StateViewTags.EMPTY).assertIsDisplayed()
    }
}
