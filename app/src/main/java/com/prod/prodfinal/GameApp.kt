package com.prod.prodfinal

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.prod.prodfinal.core.design.theme.DarkBackground
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.ui.components.GameBottomNavigation
import com.prod.prodfinal.navigation.NavGraph
import com.prod.prodfinal.navigation.Screen

@Composable
fun GameApp() {
    PRODFinalTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DarkBackground
        ) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            val showBottomBar = when {
                currentRoute == null -> false
                currentRoute == Screen.MatchGame.route -> false
                currentRoute.startsWith("result") -> false
                currentRoute == Screen.Debug.route -> true
                currentRoute == Screen.Deck.route -> true
                currentRoute == Screen.Collection.route -> true
                currentRoute == Screen.Profile.route -> true
                currentRoute.startsWith("match") -> true
                else -> false
            }

            Scaffold(
                containerColor = DarkBackground,
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    if (showBottomBar) {
                        GameBottomNavigation(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                navController.navigate(route) {
                                    popUpTo(Screen.Match.createRoute()) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            ) { paddingValues ->
                NavGraph(
                    navController = navController,
                    modifier = Modifier
                        .padding(paddingValues)
                        .then(if (!showBottomBar) Modifier.navigationBarsPadding() else Modifier)
                )
            }
        }
    }
}
