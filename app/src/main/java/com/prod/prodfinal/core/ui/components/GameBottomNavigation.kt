package com.prod.prodfinal.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.InactiveIcon
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.navigation.Screen

private data class NavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

private val navItems = listOf(
    NavItem(Screen.Debug.route, Icons.Default.BugReport, "Отладка"),
    NavItem(Screen.Deck.route, Icons.Default.CollectionsBookmark, "Колода"),
    NavItem(Screen.Match.createRoute(), Icons.Default.SportsEsports, "Матч"),
    NavItem(Screen.Collection.route, Icons.Default.Style, "Карты"),
    NavItem(Screen.Profile.route, Icons.Default.AccountCircle, "Профиль")
)

@Composable
fun GameBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        NavigationBar(
            containerColor = DarkBackground,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            navItems.forEach { item ->
                val selected = when {
                    item.route.startsWith("match") -> currentRoute?.startsWith("match") == true
                    else -> currentRoute == item.route
                }
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 1f,
                    animationSpec = tween(200)
                )

                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(item.route) },
                    icon = {
                        Box(
                            modifier = Modifier.size(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.scale(scale)
                            )
                        }
                    },
                    alwaysShowLabel = false,
                    label = {
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryYellow,
                        unselectedIconColor = InactiveIcon,
                        selectedTextColor = PrimaryYellow,
                        unselectedTextColor = InactiveIcon,
                        indicatorColor = PrimaryYellow.copy(alpha = 0.12f)
                    )
                )
            }
        }
        Spacer(
            modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GameBottomNavigationPreview() {
    PRODFinalTheme {
        GameBottomNavigation(
            currentRoute = Screen.Match.createRoute(),
            onNavigate = { }
        )
    }
}
