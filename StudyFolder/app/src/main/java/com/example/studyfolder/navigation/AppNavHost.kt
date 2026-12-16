package com.example.studyfolder.navigation

import androidx.compose.runtime.LaunchedEffect
import com.example.studyfolder.ui.auth.LoginScreen
import com.example.studyfolder.data.AuthRepository
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyfolder.ui.folderdetail.FolderTab
import com.example.studyfolder.ui.newtask.SavePhotosScreen
import com.example.studyfolder.ui.newtask.AddTaskViewModel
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
import com.example.studyfolder.ui.notes.NoteEditorScreen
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

    // Sudah login -> mulai di Beranda. Belum -> mulai di layar Masuk.
    val loggedIn by AuthRepository.loggedIn.collectAsStateWithLifecycle()
    val startDestination: Any = remember { if (AuthRepository.loggedIn.value) HomeRoute else LoginRoute }
    // Setelah logout (atau token habis), tutup semua layar dan kembali ke Masuk
    LaunchedEffect(loggedIn) {
        if (!loggedIn && navController.currentDestination?.hasRoute<LoginRoute>() == false) {
            navController.navigate(LoginRoute) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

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
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<LoginRoute> {
                LoginScreen(
                    onLoggedIn = {
                        navController.navigate(HomeRoute) {
                            popUpTo(LoginRoute) { inclusive = true }
                        }
                    },
                )
            }
            composable<HomeRoute> {
                HomeScreen(onTaskClick = { id -> navController.navigate(TaskDetailRoute(id)) })
            }
            composable<FolderRoute> {
                FolderScreen(onFolderClick = { id -> navController.navigate(FolderDetailRoute(id)) })
            }
            composable<NotesRoute> {
                NotesScreen(
                    onOpenNote = { id -> navController.navigate(NoteEditorRoute(noteId = id)) },
                    onNewNote = { subjectId -> navController.navigate(NoteEditorRoute(subjectId = subjectId)) },
                )
            }
            composable<NoteEditorRoute> { entry ->
                val route = entry.toRoute<NoteEditorRoute>()
                NoteEditorScreen(
                    noteId = route.noteId,
                    subjectId = route.subjectId,
                    onBack = { navController.popBackStack() },
                )
            }
            composable<ProgressRoute> { ProgressScreen() }

            // 50%: isi folder (#7) dan detail tugas (#6). Argumen diambil dengan toRoute() (Week 6)
            composable<FolderDetailRoute> { entry ->
                val route = entry.toRoute<FolderDetailRoute>()
                FolderDetailScreen(
                    subjectId = route.subjectId,
                    onBack = { navController.popBackStack() },
                    onTaskClick = { id -> navController.navigate(TaskDetailRoute(id)) },
                    onNoteClick = { id -> navController.navigate(NoteEditorRoute(noteId = id)) },
                    initialTab = FolderTab.entries.getOrElse(route.tab) { FolderTab.Tasks },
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
                        // Setelah memotret: pilih Tugas, Catatan, atau Foto saja
                        onChooseTask = { navController.navigate(NewTaskRoute) },
                        onChooseNote = { navController.navigate(NewNoteFromCameraRoute) },
                        onChoosePhotoOnly = { navController.navigate(SavePhotosRoute) },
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
                // Kamera -> Catatan: foto kamera jadi lampiran catatan baru
                composable<NewNoteFromCameraRoute> { entry ->
                    val graphEntry = remember(entry) { navController.getBackStackEntry<AddTaskGraph>() }
                    val cameraVm: AddTaskViewModel = viewModel(graphEntry)
                    val cameraState by cameraVm.uiState.collectAsStateWithLifecycle()
                    NoteEditorScreen(
                        noteId = 0,
                        subjectId = cameraState.selectedSubjectId ?: 0,
                        initialPhotos = cameraState.photoPaths,
                        onBack = { navController.popBackStack() },
                        onFinished = {
                            cameraVm.discard() // foto sudah ter-upload, salinan lokal dihapus
                            navController.navigate(NotesRoute) {
                                popUpTo(AddTaskGraph) { inclusive = true }
                            }
                        },
                    )
                }
                // Kamera -> Foto saja: langsung simpan ke folder, lalu buka tab Foto di folder itu
                composable<SavePhotosRoute> { entry ->
                    val graphEntry = remember(entry) { navController.getBackStackEntry<AddTaskGraph>() }
                    SavePhotosScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { subjectId ->
                            navController.navigate(FolderDetailRoute(subjectId, tab = 2)) {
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
