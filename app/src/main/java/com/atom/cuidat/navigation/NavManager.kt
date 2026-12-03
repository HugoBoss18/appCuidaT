package com.atom.cuidat.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.atom.cuidat.onBoardViews.MainOnBoarding
import com.atom.cuidat.views.AddView
import com.atom.cuidat.views.DetailView
import com.atom.cuidat.views.HomeView
import com.atom.cuidat.views.RecordsView

@Composable
fun NavManager(startDestination: String) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Routes.Onboarding.route) {
            MainOnBoarding(
                onFinish = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Onboarding.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(route = Routes.Home.route) {
            HomeView(
                onNavigateToRecords = {
                    navController.navigate(Routes.Records.route)
                },
                onNavigateToAdd = {
                    navController.navigate(Routes.Add.route)
                }
            )
        }

        composable(route = Routes.Records.route) {
            RecordsView(
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { id ->
                    navController.navigate(Routes.Detail.createRoute(id))
                }
            )
        }

        composable(
            route = Routes.Detail.route,
            arguments = listOf(
                navArgument(Routes.Detail.ARG_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getLong(Routes.Detail.ARG_ID) ?: 0L
            DetailView(
                recordId = recordId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = Routes.Add.route) {
            AddView(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
