package com.household.tasks.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.household.tasks.ui.screens.AssignmentsScreen
import com.household.tasks.ui.screens.HomeScreen
import com.household.tasks.ui.screens.MembersScreen
import com.household.tasks.ui.screens.TasksScreen
import com.household.tasks.ui.viewmodel.HouseholdViewModel

sealed class BottomNavItem(val route: String, val label: String, val emoji: String) {
    object Home : BottomNavItem("home", "Accueil", "\uD83C\uDFE0")
    object Members : BottomNavItem("members", "Membres", "\uD83D\uDC65")
    object Tasks : BottomNavItem("tasks", "Tâches", "\uD83D\uDCCB")
    object Assignments : BottomNavItem("assignments", "Répartition", "\uD83D\uDCCA")
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Members,
    BottomNavItem.Tasks,
    BottomNavItem.Assignments
)

@Composable
fun HouseholdNavigation(viewModel: HouseholdViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = androidx.compose.ui.unit.Dp(0f)
            ) {
                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    val activeColor = when (item) {
                        is BottomNavItem.Home -> Color(0xFF4CAF50)
                        is BottomNavItem.Members -> Color(0xFF4CAF50)
                        is BottomNavItem.Tasks -> Color(0xFF2196F3)
                        is BottomNavItem.Assignments -> Color(0xFFFF9800)
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Text(
                                item.emoji,
                                fontSize = 22.sp
                            )
                        },
                        label = {
                            Text(
                                item.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = activeColor,
                            selectedTextColor = activeColor,
                            unselectedIconColor = Color(0xFF999999),
                            unselectedTextColor = Color(0xFF999999),
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(BottomNavItem.Home.route) {
                HomeScreen(viewModel = viewModel)
            }
            composable(BottomNavItem.Members.route) {
                MembersScreen(viewModel = viewModel)
            }
            composable(BottomNavItem.Tasks.route) {
                TasksScreen(viewModel = viewModel)
            }
            composable(BottomNavItem.Assignments.route) {
                AssignmentsScreen(viewModel = viewModel)
            }
        }
    }
}
