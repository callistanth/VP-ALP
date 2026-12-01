package com.example.studyfolder.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.studyfolder.ui.folder.FolderScreen
import com.example.studyfolder.ui.camera.CameraScreen
import com.example.studyfolder.ui.home.HomeScreen
import com.example.studyfolder.ui.newtask.NewTaskScreen
import com.example.studyfolder.ui.notes.NotesScreen
import com.example.studyfolder.ui.progress.ProgressScreen
import com.example.studyfolder.ui.theme.Cream

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedTab = backStackEntry?.destination?.toBottomTab()

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            if (selectedTab != null) {
                BottomNavBar(
                    selectedTab = selectedTab,
                    onTabClick = { tab -> navController.navigateToTab(tab) },
                    onCameraClick = { navController.navigate(AddTaskGraph) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeRoute> { HomeScreen() }
            composable<FolderRoute> { FolderScreen() }
            composable<NotesRoute> { NotesScreen() }
            composable<ProgressRoute> { ProgressScreen() }

            navigation<AddTaskGraph>(startDestination = CameraRoute) {
                composable<CameraRoute> { entry ->
                    val graphEntry = remember(entry) { navController.getBackStackEntry<AddTaskGraph>() }
                    CameraScreen(
                        onClose = { navController.popBackStack(AddTaskGraph, inclusive = true) },
                        onNext = { navController.navigate(NewTaskRoute) },
                        vm = viewModel(graphEntry),
                    )
                }
                composable<NewTaskRoute> { entry ->
                    val graphEntry = remember(entry) { navController.getBackStackEntry<AddTaskGraph>() }
                    NewTaskScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { navController.popBackStack(HomeRoute, inclusive = false) },
                        vm = viewModel(graphEntry),
                    )
                }
            }
        }
    }
}

private fun NavDestination.toBottomTab(): BottomTab? {
    return when {
        hasRoute<HomeRoute>() -> BottomTab.Home
        hasRoute<FolderRoute>() -> BottomTab.Folder
        hasRoute<NotesRoute>() -> BottomTab.Notes
        hasRoute<ProgressRoute>() -> BottomTab.Progress
        else -> null
    }
}

private fun NavHostController.navigateToTab(tab: BottomTab) {
    val route: Any = when (tab) {
        BottomTab.Home -> HomeRoute
        BottomTab.Folder -> FolderRoute
        BottomTab.Notes -> NotesRoute
        BottomTab.Progress -> ProgressRoute
    }
    navigate(route) {
        popUpTo(HomeRoute) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}