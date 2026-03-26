package com.prod.prodfinal.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.prod.prodfinal.debug.AdminPanelScreen
import com.prod.prodfinal.debug.AppLogsScreen
import com.prod.prodfinal.debug.DebugPanelScreen
import com.prod.prodfinal.feature.auth.AuthScreen
import com.prod.prodfinal.feature.auth.splash.SplashScreen
import com.prod.prodfinal.feature.collection.CardDetailScreen
import com.prod.prodfinal.feature.collection.CollectionScreen
import com.prod.prodfinal.feature.deck.DeckScreen
import com.prod.prodfinal.feature.ecosystem.EcosystemScreen
import com.prod.prodfinal.feature.friends.FriendProfileScreen
import com.prod.prodfinal.feature.friends.FriendlyMatchScreen
import com.prod.prodfinal.feature.friends.FriendsScreen
import com.prod.prodfinal.feature.match.MatchHomeScreen
import com.prod.prodfinal.feature.match.MatchScreen
import com.prod.prodfinal.feature.profile.ProfileScreen
import com.prod.prodfinal.feature.progress.ProgressScreen
import com.prod.prodfinal.feature.result.ResultScreen
import com.prod.prodfinal.feature.shop.ShopScreen
import com.prod.prodfinal.feature.tutorial.TutorialScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier,
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 4 } },
        exitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 4 } },
        popEnterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 4 } },
        popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 4 } }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onAuthenticated = {
                    navController.navigate(Screen.Match.createRoute()) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNotAuthenticated = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onHasActiveMatch = {
                    navController.navigate(Screen.MatchGame.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNeedsTutorial = {
                    navController.navigate(Screen.Tutorial.createRoute(fromFirstLaunch = true)) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = { needsTutorial ->
                    if (needsTutorial) {
                        navController.navigate(Screen.Tutorial.createRoute(fromFirstLaunch = true)) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Match.createRoute()) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Debug.route) {
            DebugPanelScreen(
                onNavigateBack = { navController.navigate(Screen.Match.createRoute()) { popUpTo(0) } },
                onNavigateToAdminPanel = { navController.navigate(Screen.AdminPanel.route) },
                onNavigateToLogs = { navController.navigate(Screen.AppLogs.route) }
            )
        }

        composable(Screen.AppLogs.route) {
            AppLogsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Deck.route) {
            DeckScreen()
        }

        composable(
            route = Screen.Match.route,
            arguments = listOf(navArgument("fromTutorial") { type = NavType.BoolType; defaultValue = false })
        ) { backStackEntry ->
            val fromTutorial = backStackEntry.arguments?.getBoolean("fromTutorial", false) ?: false
            MatchHomeScreen(
                fromTutorial = fromTutorial,
                onNavigateToMatch = { navController.navigate(Screen.MatchGame.route) },
                onNavigateToTutorial = { navController.navigate(Screen.Tutorial.createRoute(fromFirstLaunch = false)) },
                onNavigateToDeck = {
                    navController.navigate(Screen.Deck.route) {
                        popUpTo(Screen.Match.createRoute()) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(Screen.MatchGame.route) {
            MatchScreen(
                onNavigateToResult = { won, playerScore, enemyScore ->
                    navController.navigate(Screen.Result.createRoute(won, playerScore, enemyScore)) {
                        popUpTo(Screen.Match.createRoute()) { inclusive = true }
                    }
                },
                onNoMatch = {
                    navController.navigate(Screen.Match.createRoute()) {
                        popUpTo(Screen.MatchGame.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Collection.route) {
            CollectionScreen(
                onNavigateToCardDetail = { cardId ->
                    navController.navigate(Screen.CardDetail.createRoute(cardId))
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                onNavigateToFriends = { navController.navigate(Screen.Friends.route) },
                onNavigateToShop = { navController.navigate(Screen.Shop.route) },
                onNavigateToEcosystem = { navController.navigate(Screen.Ecosystem.route) },
                onNavigateToPlayerProfile = { entry ->
                    navController.navigate(
                        Screen.PlayerProfile.createRoute(
                            userId = entry.userId,
                            username = entry.username,
                            rating = entry.rating,
                            wins = entry.wins,
                            losses = entry.losses,
                            winRate = entry.winRate,
                            rankTitle = entry.rankTitle ?: ""
                        )
                    )
                },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.CardDetail.route,
            arguments = listOf(navArgument("cardId") { type = NavType.StringType })
        ) {
            CardDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("won") { type = NavType.BoolType },
                navArgument("playerScore") { type = NavType.IntType },
                navArgument("enemyScore") { type = NavType.IntType }
            )
        ) {
            ResultScreen(
                onBackToProfile = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Match.createRoute()) { inclusive = true }
                    }
                },
                onPlayAgain = {
                    navController.navigate(Screen.Match.createRoute()) {
                        popUpTo(Screen.Result.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Progress.route) {
            ProgressScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Ecosystem.route) {
            EcosystemScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Friends.route) {
            FriendsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToFriendProfile = { userId -> navController.navigate(Screen.PlayerProfile.createRoute(userId)) },
                onNavigateToFriendlyMatch = { userId -> navController.navigate(Screen.FriendlyMatch.createRoute(userId)) }
            )
        }

        composable(
            route = Screen.FriendProfile.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) {
            FriendProfileScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PlayerProfile.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("username") { type = NavType.StringType; defaultValue = "" },
                navArgument("rating") { type = NavType.IntType; defaultValue = 0 },
                navArgument("wins") { type = NavType.IntType; defaultValue = 0 },
                navArgument("losses") { type = NavType.IntType; defaultValue = 0 },
                navArgument("winRate") { type = NavType.FloatType; defaultValue = 0f },
                navArgument("rankTitle") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            com.prod.prodfinal.feature.friends.PlayerProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToFriendlyMatch = { userId -> navController.navigate(Screen.FriendlyMatch.createRoute(userId)) },
                viewModel = hiltViewModel(backStackEntry)
            )
        }

        composable(Screen.AdminPanel.route) {
            AdminPanelScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Shop.route) {
            ShopScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }


        composable(
            route = Screen.Tutorial.route,
            arguments = listOf(navArgument("fromFirstLaunch") { type = NavType.BoolType; defaultValue = false })
        ) { backStackEntry ->
            val fromFirstLaunch = backStackEntry.arguments?.getBoolean("fromFirstLaunch", false) ?: false
            TutorialScreen(
                fromFirstLaunch = fromFirstLaunch,
                onNavigateBack = { navController.popBackStack() },
                onComplete = {
                    navController.navigate(Screen.Match.createRoute(fromTutorial = true)) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.FriendlyMatch.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) {
            FriendlyMatchScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMatch = {
                    navController.navigate(Screen.MatchGame.route) {
                        popUpTo(Screen.Match.createRoute()) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
