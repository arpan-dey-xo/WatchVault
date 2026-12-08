package com.example.watchvault.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.watchvault.ui.screens.AnimeDetailsScreen
import com.example.watchvault.ui.screens.ExploreScreen
import com.example.watchvault.ui.screens.HomeScreen
import com.example.watchvault.ui.screens.LibraryScreen
import com.example.watchvault.ui.screens.ProfileScreen
import com.example.watchvault.ui.theme.CyanAccent
import com.example.watchvault.ui.theme.NavyBackground
import com.example.watchvault.ui.theme.NavySurface
import com.example.watchvault.ui.theme.TextSecondary
import com.example.watchvault.ui.theme.VioletContainer
import com.example.watchvault.ui.theme.VioletPrimary
import com.example.watchvault.viewmodel.WatchVaultViewModel

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val LIBRARY = "library"
    const val PROFILE = "profile"
    const val DETAILS = "details/{animeId}"

    fun details(animeId: Int): String = "details/$animeId"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "Home", Icons.Rounded.Home),
    BottomNavItem(Routes.EXPLORE, "Explore", Icons.Rounded.Search),
    BottomNavItem(Routes.LIBRARY, "Library", Icons.Rounded.Bookmarks),
    BottomNavItem(Routes.PROFILE, "Stats", Icons.Rounded.BarChart)
)

@Composable
fun WatchVaultApp(
    viewModel: WatchVaultViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = NavyBackground,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = NavySurface
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyanAccent,
                                selectedTextColor = CyanAccent,
                                indicatorColor = VioletContainer,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onAnimeClick = { animeId -> navController.navigate(Routes.details(animeId)) },
                    onSearchSubmit = { query ->
                        viewModel.searchAnime(query)
                        navigateToTab(Routes.EXPLORE)
                    },
                    onOpenLibrary = { navigateToTab(Routes.LIBRARY) },
                    onOpenExplore = { navigateToTab(Routes.EXPLORE) }
                )
            }
            composable(Routes.EXPLORE) {
                ExploreScreen(
                    viewModel = viewModel,
                    onAnimeClick = { animeId -> navController.navigate(Routes.details(animeId)) }
                )
            }
            composable(Routes.LIBRARY) {
                LibraryScreen(
                    viewModel = viewModel,
                    onAnimeClick = { animeId -> navController.navigate(Routes.details(animeId)) },
                    onExploreClick = { navigateToTab(Routes.EXPLORE) }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(viewModel = viewModel)
            }
            composable(
                route = Routes.DETAILS,
                arguments = listOf(navArgument("animeId") { type = NavType.IntType })
            ) { entry ->
                val animeId = entry.arguments?.getInt("animeId") ?: return@composable
                AnimeDetailsScreen(
                    animeId = animeId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
