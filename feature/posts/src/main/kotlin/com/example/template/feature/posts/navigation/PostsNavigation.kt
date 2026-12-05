package com.example.template.feature.posts.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.example.template.feature.posts.detail.PostDetailRoute
import com.example.template.feature.posts.list.PostsRoute
import kotlinx.serialization.Serializable

/** Type-safe destinations for this feature. */
@Serializable
data object PostsDestination

@Serializable
data class PostDetailDestination(val postId: Int)

fun NavController.navigateToPosts(navOptions: NavOptions? = null) = navigate(PostsDestination, navOptions)

fun NavController.navigateToPostDetail(postId: Int, navOptions: NavOptions? = null) =
    navigate(PostDetailDestination(postId), navOptions)

fun NavGraphBuilder.postsSection(onPostClick: (Int) -> Unit, onBackClick: () -> Unit) {
    composable<PostsDestination> {
        PostsRoute(onPostClick = onPostClick)
    }
    composable<PostDetailDestination> {
        PostDetailRoute(onBackClick = onBackClick)
    }
}
