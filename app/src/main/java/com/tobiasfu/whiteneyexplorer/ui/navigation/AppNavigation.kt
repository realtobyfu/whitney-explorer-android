package com.tobiasfu.whiteneyexplorer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tobiasfu.whiteneyexplorer.ui.screens.ArtworkDetailScreen
import com.tobiasfu.whiteneyexplorer.ui.screens.CollectionScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "collection"
    ) {
        composable("collection") {
            CollectionScreen(
                onArtworkClick = { artworkId ->
                    navController.navigate("artwork/$artworkId")
                }
            )
        }

        composable(
            route = "artwork/{artworkId}",
            arguments = listOf(
                navArgument("artworkId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val artworkId = backStackEntry.arguments?.getString("artworkId") ?: ""
            ArtworkDetailScreen(
                artworkId = artworkId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
