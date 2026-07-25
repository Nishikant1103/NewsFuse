package com.newsfuse.app.view.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.newsfuse.app.view.addfeed.AddFeedScreen
import com.newsfuse.app.view.newsdetail.NewsDetailScreen
import com.newsfuse.app.view.newsfeeds.NewsFeedsScreen
import com.newsfuse.app.view.newslist.NewsListScreen
import com.newsfuse.app.view.about.AboutScreen
import kotlinx.serialization.Serializable

@Composable
fun NFuseNavHost(navController: NavHostController, innerPadding: PaddingValues,
                 floatingActionClicked: () -> Unit) {
    NavHost(
        navController = navController,
        startDestination = Routes.NewsList,
    ) {
        composable<Routes.NewsList> {
            NewsListScreen(
                paddingValues = innerPadding,
                onNewsItemClicked = { newsId ->
                    navController.navigate(Routes.NewsDetail(newsId))
                }
            )
        }

        composable<Routes.NewsDetail> { backStackEntry ->
            val newsId =
                backStackEntry.arguments?.getInt("newsId") ?: -1
            if (newsId != -1) {
                NewsDetailScreen(
                    newsId,
                    paddingValues = innerPadding
                )
            }
        }

        composable<Routes.NewsFeeds> {
            NewsFeedsScreen(
                paddingValues = innerPadding,
                onFeedSelected = {
                    navController.popBackStack(Routes.NewsList, inclusive = false)
                },
                floatingActionClicked = floatingActionClicked
            )
        }

        composable<Routes.AddFeed> {
            AddFeedScreen(paddingValues = innerPadding, feedAdded = {
                navController.navigateUp()
            })
        }

        composable<Routes.About> {
            AboutScreen(paddingValues = innerPadding)
        }
    }
}

sealed class Routes {
    @Serializable
    object NewsList : Routes()

    @Serializable
    data class NewsDetail(val newsId: Int) : Routes()

    @Serializable
    object NewsFeeds : Routes()

    @Serializable
    object AddFeed : Routes()

    @Serializable
    object About : Routes()
}
