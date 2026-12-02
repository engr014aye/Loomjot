package com.humairabibi.loomjot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.humairabibi.loomjot.presentation.checklists.ChecklistsScreen
import com.humairabibi.loomjot.presentation.components.GlassBottomBar
import com.humairabibi.loomjot.presentation.editor.NoteEditorScreen
import com.humairabibi.loomjot.presentation.editor.NoteEditorViewModel
import com.humairabibi.loomjot.presentation.navigation.Screen
import com.humairabibi.loomjot.presentation.notes.NotesScreen
import com.humairabibi.loomjot.presentation.notes.NotesViewModel
import com.humairabibi.loomjot.presentation.settings.SettingsScreen
import com.humairabibi.loomjot.presentation.theme.AccentIndigo
import com.humairabibi.loomjot.presentation.theme.AccentIndigoLight
import com.humairabibi.loomjot.presentation.theme.CanvasBackground
import com.humairabibi.loomjot.presentation.theme.LoomJotTheme
import com.humairabibi.loomjot.presentation.theme.SurfaceCard
import com.humairabibi.loomjot.presentation.theme.TextPrimary
import com.humairabibi.loomjot.presentation.theme.TextSecondary
import com.humairabibi.loomjot.presentation.theme.TextTertiary
import com.humairabibi.loomjot.presentation.trash.TrashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val app = application as LoomJotApplication
        val noteRepository = app.noteRepository
        val userPreferencesRepository = app.userPreferencesRepository

        setContent {
            LoomJotTheme {
                LoomJotMainApp(
                    noteRepository = noteRepository,
                    userPreferencesRepository = userPreferencesRepository
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoomJotMainApp(
    noteRepository: com.humairabibi.loomjot.data.repository.NoteRepository,
    userPreferencesRepository: com.humairabibi.loomjot.data.preferences.UserPreferencesRepository
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    val notesViewModel: NotesViewModel = viewModel(
        factory = NotesViewModel.Factory(noteRepository, userPreferencesRepository)
    )

    var showCreateSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val currentScreen = when {
        currentRoute == Screen.Notes.route -> Screen.Notes
        currentRoute == Screen.Checklists.route -> Screen.Checklists
        currentRoute == Screen.Trash.route -> Screen.Trash
        currentRoute == Screen.Settings.route -> Screen.Settings
        else -> null
    }

    val isTopLevelScreen = currentScreen != null
    val showFab = currentScreen == Screen.Notes || currentScreen == Screen.Checklists

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = CanvasBackground,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        bottomBar = {
            if (currentScreen != null) {
                GlassBottomBar(
                    currentScreen = currentScreen,
                    onTabSelected = { targetScreen ->
                        navController.navigate(targetScreen.route) {
                            popUpTo(Screen.Notes.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onFabClick = { showCreateSheet = true },
                    showFab = showFab,
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Notes.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Notes.route) {
                NotesScreen(
                    viewModel = notesViewModel,
                    onNoteClick = { noteId ->
                        navController.navigate(Screen.Editor.createRoute(noteId = noteId))
                    },
                    onCreateClick = { showCreateSheet = true },
                    snackbarHostState = snackbarHostState
                )
            }

            composable(Screen.Checklists.route) {
                ChecklistsScreen(
                    viewModel = notesViewModel,
                    onNoteClick = { noteId ->
                        navController.navigate(Screen.Editor.createRoute(noteId = noteId, asChecklist = true))
                    },
                    onCreateChecklistClick = {
                        navController.navigate(Screen.Editor.createRoute(asChecklist = true))
                    },
                    snackbarHostState = snackbarHostState
                )
            }

            composable(Screen.Trash.route) {
                TrashScreen(
                    repository = noteRepository,
                    snackbarHostState = snackbarHostState
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    preferencesRepository = userPreferencesRepository,
                    repository = noteRepository
                )
            }

            composable(
                route = Screen.Editor.route,
                arguments = listOf(
                    navArgument("noteId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    },
                    navArgument("asChecklist") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getLong("noteId") ?: -1L
                val asChecklist = backStackEntry.arguments?.getBoolean("asChecklist") ?: false

                val editorViewModel: NoteEditorViewModel = viewModel(
                    key = "editor_$noteId",
                    factory = NoteEditorViewModel.Factory(noteRepository, noteId, asChecklist)
                )

                NoteEditorScreen(
                    viewModel = editorViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }

    // Modal creation bottom sheet
    if (showCreateSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCreateSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Create New",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Option 1: Quick Text Note
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showCreateSheet = false
                            navController.navigate(Screen.Editor.createRoute(asChecklist = false))
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AccentIndigoLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = AccentIndigo,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Quick Text Note",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Jot down thoughts, ideas, or reminders",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = TextTertiary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Option 2: Interactive Checklist
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showCreateSheet = false
                            navController.navigate(Screen.Editor.createRoute(asChecklist = true))
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Checklist,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Interactive Checklist",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Organize to-dos, shopping lists, and tasks",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = TextTertiary
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
