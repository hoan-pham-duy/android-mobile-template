package com.example.template

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.template.core.testing.data.PostsTestData
import com.example.template.feature.posts.detail.PostDetailTestTags
import com.example.template.feature.posts.list.PostsTestTags
import com.example.template.feature.settings.SettingsTestTags
import com.example.template.navigation.TopLevelDestination
import com.example.template.ui.TemplateAppTestTags
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** End-to-end navigation tests running the real app with a faked data layer. */
@HiltAndroidTest
class MainActivityTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val firstPost = PostsTestData.posts.first()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun launch_showsPostsList() {
        composeRule.onNodeWithTag(PostsTestTags.LIST).assertIsDisplayed()
        composeRule.onNodeWithText(firstPost.title).assertIsDisplayed()
    }

    @Test
    fun clickingPost_opensDetail_andBackReturnsToList() {
        composeRule.onNodeWithTag(PostsTestTags.item(firstPost.id)).performClick()

        composeRule.onNodeWithTag(PostDetailTestTags.CONTENT).assertIsDisplayed()
        composeRule.onNodeWithText(firstPost.body).assertIsDisplayed()

        composeRule.onNodeWithTag(PostDetailTestTags.BACK).performClick()

        composeRule.onNodeWithTag(PostsTestTags.LIST).assertIsDisplayed()
    }

    @Test
    fun bottomNavigation_opensSettings() {
        composeRule.onNodeWithTag(TemplateAppTestTags.navItem(TopLevelDestination.SETTINGS)).performClick()

        composeRule.onNodeWithTag(SettingsTestTags.TELEMETRY).assertIsDisplayed()
    }
}
