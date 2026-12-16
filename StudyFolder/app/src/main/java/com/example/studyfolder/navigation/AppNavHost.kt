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
import androidx.navigation.toRoute
import com.example.studyfolder.ui.camera.CameraScreen
import com.example.studyfolder.ui.folder.FolderScreen
import com.example.studyfolder.ui.folderdetail.FolderDetailScreen
import com.example.studyfolder.ui.home.HomeScreen
import com.example.studyfolder.ui.newtask.NewTaskScreen
import com.example.studyfolder.ui.notes.NotesScreen
import com.example.studyfolder.ui.progress.ProgressScreen
import com.example.studyfolder.ui.taskdetail.TaskDetailScreen
import com.example.studyfolder.ui.theme.Cream

/**
 * NavHost utama. NavController hanya dipakai di sini;
 * layar menerima callback (Best Practice 1, Week 6).
 */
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
            composable<HomeRoute> {
                HomeScreen(onTaskClick = { id -> navController.navigate(TaskDetailRoute(id)) })
            }
            composable<FolderRoute> {
                FolderScreen(onFolderClick = { id -> navController.navigate(FolderDetailRoute(id)) })
            }
            composable<NotesRoute> { NotesScreen() }
            composable<ProgressRoute> { ProgressScreen() }

            // 50%: isi folder (#7) dan detail tugas (#6). Argumen diambil dengan toRoute() (Week 6)
            composable<FolderDetailRoute> { entry ->
                val route = entry.toRoute<FolderDetailRoute>()
                FolderDetailScreen(
                    subjectId = route.subjectId,
                    onBack = { navController.popBackStack() },
                    onTaskClick = { id -> navController.navigate(TaskDetailRoute(id)) },
                )
            }
            composable<TaskDetailRoute> { entry ->
                val route = entry.toRoute<TaskDetailRoute>()
                TaskDetailScreen(
                    taskId = route.taskId,
                    onBack = { navController.popBackStack() },
                )
            }

            // Nested graph: alur Kamera -> Tugas baru
            navigation<AddTaskGraph>(startDestination = CameraRoute) {
                composable<CameraRoute> { entry ->
                    // BELUM DIAJARKAN: ambil back stack entry milik AddTaskGraph,
                    // supaya Kamera dan Tugas baru memakai AddTaskViewModel yang sama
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
                        // 50%: setelah simpan, tutup alur tambah tugas lalu buka detail tugas baru
                        onSaved = { id ->
                            navController.navigate(TaskDetailRoute(id)) {
                                popUpTo(AddTaskGraph) { inclusive = true }
                            }
                        },
                        vm = viewModel(graphEntry),
                    )
                }
            }
        }
    }
}

/** Tab yang sedang aktif, atau null kalau layar ini tidak menampilkan bar navigasi. */
private fun NavDestination.toBottomTab(): BottomTab? {
    // BELUM DIAJARKAN: hasRoute<Route>() mengecek route layar yang sedang tampil
    return when {
        hasRoute<HomeRoute>() -> BottomTab.Home
        hasRoute<FolderRoute>() -> BottomTab.Folder
        hasRoute<NotesRoute>() -> BottomTab.Notes
        hasRoute<ProgressRoute>() -> BottomTab.Progress
        else -> null
    }
}

/** Pindah tab tanpa menumpuk layar yang sama (popUpTo + launchSingleTop, Week 6). */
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
