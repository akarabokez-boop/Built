package com.household.tasks.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.household.tasks.ui.screens.AssignmentsScreen
import com.household.tasks.ui.screens.HomeScreen
import com.household.tasks.ui.screens.MembersScreen
import com.household.tasks.ui.screens.TasksScreen
import com.household.tasks.ui.viewmodel.HouseholdViewModel

object Routes {
    const val HOME = "home"
    const val MEMBERS = "members"
    const val TASKS = "tasks"
    const val ASSIGNMENTS = "assignments"
}

@Composable
fun HouseholdNavigation(
    viewModel: HouseholdViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToMembers = { navController.navigate(Routes.MEMBERS) },
                onNavigateToTasks = { navController.navigate(Routes.TASKS) },
                onNavigateToAssignments = { navController.navigate(Routes.ASSIGNMENTS) }
            )
        }
        composable(Routes.MEMBERS) {
            MembersScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.TASKS) {
            TasksScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ASSIGNMENTS) {
            AssignmentsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
