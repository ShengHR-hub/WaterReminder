package com.example.waterreminder.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.ui.screen.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "首页", Icons.Default.Home)
    data object History : Screen("history", "记录", Icons.Default.History)
    data object Weather : Screen("weather", "天气", Icons.Default.WbSunny)
    data object Settings : Screen("settings", "设置", Icons.Default.Settings)
    data object Profile : Screen("profile", "我的", Icons.Default.Person)
    data object Login : Screen("login", "登录", Icons.Default.Home)
    data object DayDetail : Screen("day_detail/{date}", "", Icons.Default.Home)
}

@Composable
fun AppNavGraph(repository: WaterRepository) {
    val currentUser by repository.currentUser.collectAsState(initial = "")
    val navController = rememberNavController()

    if (currentUser.isEmpty()) {
        LoginScreen(repository = repository, onLoginSuccess = {})
    } else {
        val screens = listOf(Screen.Home, Screen.History, Screen.Weather, Screen.Profile)

        Scaffold(
            bottomBar = {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    screens.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        repository = repository,
                        onDayClick = { date ->
                            navController.navigate("day_detail/$date")
                        }
                    )
                }
                composable(Screen.History.route) {
                    HistoryScreen(
                        repository = repository,
                        onDayClick = { date ->
                            navController.navigate("day_detail/$date")
                        }
                    )
                }
                composable(Screen.Weather.route) {
                    WeatherScreen(repository)
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(repository)
                }
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        repository = repository,
                        onNavigateToSettings = {
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }

                // Day detail route with date parameter
                composable(
                    route = Screen.DayDetail.route,
                    arguments = listOf(navArgument("date") { type = NavType.StringType })
                ) { backStackEntry ->
                    val date = backStackEntry.arguments?.getString("date") ?: ""
                    DayDetailScreen(
                        date = date,
                        repository = repository,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
