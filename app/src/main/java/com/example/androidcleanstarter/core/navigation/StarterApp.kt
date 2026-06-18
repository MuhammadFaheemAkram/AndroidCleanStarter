package com.example.androidcleanstarter.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.androidcleanstarter.R
import com.example.androidcleanstarter.core.designsystem.component.StarterTopBar
import com.example.androidcleanstarter.feature.addtask.AddTaskRoute
import com.example.androidcleanstarter.feature.settings.SettingsRoute
import com.example.androidcleanstarter.feature.tasks.TasksRoute

private data class TopLevelDestination(
    val route: AppRoute,
    @param:StringRes val labelResId: Int,
    val icon: ImageVector,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(AppRoute.Tasks, R.string.tasks, Icons.Outlined.Checklist),
    TopLevelDestination(AppRoute.Settings, R.string.settings, Icons.Outlined.Settings),
)

@Composable
fun StarterApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTopLevelDestination = topLevelDestinations.firstOrNull { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route.route } == true
    }
    val isAddTaskDestination = currentDestination?.hierarchy?.any {
        it.route == AppRoute.AddTask.route
    } == true
    val title = when {
        currentTopLevelDestination != null -> stringResource(currentTopLevelDestination.labelResId)
        isAddTaskDestination -> stringResource(R.string.add_task)
        else -> stringResource(R.string.app_name)
    }

    Scaffold(
        topBar = {
            StarterTopBar(
                title = title,
                showBackButton = isAddTaskDestination,
                backContentDescription = stringResource(R.string.navigate_back),
                onBackClick = { navController.popBackStack() },
            )
        },
        bottomBar = {
            if (currentTopLevelDestination != null) {
                NavigationBar {
                    topLevelDestinations.forEach { destination ->
                        val label = stringResource(destination.labelResId)
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == destination.route.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route.route) {
                                    popUpTo(AppRoute.Tasks.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = label,
                                )
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Tasks.route,
        ) {
            composable(AppRoute.Tasks.route) {
                TasksRoute(
                    contentPadding = innerPadding,
                    onAddTask = { navController.navigate(AppRoute.AddTask.route) },
                )
            }
            composable(AppRoute.AddTask.route) {
                AddTaskRoute(
                    contentPadding = innerPadding,
                    onNavigateBack = { navController.popBackStack() },
                )
            }
            composable(AppRoute.Settings.route) {
                SettingsRoute(contentPadding = innerPadding)
            }
        }
    }
}
