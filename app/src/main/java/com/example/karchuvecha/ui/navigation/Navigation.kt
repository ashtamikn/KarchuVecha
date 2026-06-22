package com.example.karchuvecha.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.karchuvecha.ui.screens.AddExpenseScreen
import com.example.karchuvecha.ui.screens.CategoriesScreen
import com.example.karchuvecha.ui.screens.ExpensesScreen
import com.example.karchuvecha.ui.screens.ScheduleScreen
import com.example.karchuvecha.ui.screens.SplashScreen
import com.example.karchuvecha.ui.screens.SummaryScreen
import com.example.karchuvecha.ui.screens.TrackerScreen
import com.example.karchuvecha.ui.viewmodel.ExpenseViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector?) {
    object Splash : Screen("splash", "Splash", null)
    object AddExpense : Screen("add_expense", "Add", Icons.Default.Add)
    object Expenses : Screen("expenses", "Expenses", Icons.Default.List)
    object Categories : Screen("categories", "Categories", Icons.Default.Category)
    object Summary : Screen("summary", "Summary", Icons.Default.PieChart)
    object Schedule : Screen("schedule", "Schedule", Icons.Default.Schedule)
    object Tracker : Screen("tracker", "Tracker", Icons.Default.CheckCircle)
}

val bottomNavItems = listOf(
    Screen.AddExpense,
    Screen.Expenses,
    Screen.Categories,
    Screen.Summary,
    Screen.Schedule,
    Screen.Tracker
)

@Composable
fun AppNavigation(viewModel: ExpenseViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute != Screen.Splash.route) {
                NavigationBar {
                    val currentDestination = navBackStackEntry?.destination

                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(Screen.AddExpense.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.AddExpense.route) {
                AddExpenseScreen(
                    viewModel = viewModel,
                    onExpenseAdded = {
                        navController.navigate(Screen.Summary.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Screen.Expenses.route) {
                ExpensesScreen(viewModel = viewModel)
            }
            composable(Screen.Categories.route) {
                CategoriesScreen(viewModel = viewModel)
            }
            composable(Screen.Summary.route) {
                SummaryScreen(viewModel = viewModel)
            }
            composable(Screen.Schedule.route) {
                ScheduleScreen(viewModel = viewModel)
            }
            composable(Screen.Tracker.route) {
                TrackerScreen(viewModel = viewModel)
            }
        }
    }
}
