package com.example.minimart.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.minimart.ui.screens.detail.DetailScreen
import com.example.minimart.ui.screens.favorites.FavoritesScreen
import com.example.minimart.ui.screens.home.HomeScreen

private val tabs = listOf(
    Triple("home", "Home", Icons.Default.Home),
    Triple("favorites", "Favourites", Icons.Default.Favorite),
)

@Composable
fun MiniMartNavHost(darkTheme: Boolean,onToggleTheme: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val openProduct: (Int) -> Unit = { id ->
        navController.navigate("detail/$id") { launchSingleTop = true }
    }

    Scaffold(
        bottomBar = {
            if (tabs.any { it.first == currentRoute }) {
                ShortNavigationBar {
                    tabs.forEach { (route, label, icon) ->
                        ShortNavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(
                                        navController.graph.findStartDestination().id
                                    ) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(text = label)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    onProductClick = openProduct,
                    darkTheme = darkTheme,
                    onToggleTheme = onToggleTheme
                )
            }

            composable("favorites") {
                FavoritesScreen(onProductClick = openProduct)
            }

            composable(
                route = "detail/{productId}",
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.IntType
                    }
                )
            ) {
                DetailScreen(
                    onBack = { navController.navigateUp() }
                )
            }
        }
    }
}
