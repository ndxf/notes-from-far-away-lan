package com.aakhalid.nfal.app

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.aakhalid.nfal.app.ui.screens.*
import com.aakhalid.nfal.app.ui.theme.NfalTheme
import com.aakhalid.nfal.app.ui.viewmodel.AuthUiState
import com.aakhalid.nfal.app.ui.viewmodel.AuthViewModel
import com.aakhalid.nfal.app.ui.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

// ─── Navigation route constants ────────────────────────────────────────────────

private object Routes {
    const val SERVER_SETUP  = "server_setup"
    const val LOGIN         = "login"
    const val HOME          = "home"
    const val NOTE_VIEWER   = "note_viewer/{noteId}"
    const val NOTE_EDITOR   = "note_editor/{noteId}"
    const val SETTINGS      = "settings"

    fun noteViewer(id: String) = "note_viewer/$id"
    fun noteEditor(id: String) = "note_editor/$id"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        // Splash screen keeps the window open until the auth check resolves
        var splashVisible = true
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { splashVisible }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val authVm: AuthViewModel = hiltViewModel()
            val authState by authVm.uiState.collectAsState()

            // Resolve initial theme from system default until prefs load
            val darkTheme by remember { mutableStateOf(true) }

            NfalTheme(darkTheme = darkTheme) {
                when (authState) {
                    AuthUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    else -> {
                        splashVisible = false
                        AppNavHost(
                            authVm     = authVm,
                            authState  = authState,
                            darkTheme  = darkTheme,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(
    authVm: AuthViewModel,
    authState: AuthUiState,
    darkTheme: Boolean,
) {
    val navController = rememberNavController()
    val homeVm: HomeViewModel = hiltViewModel()
    val homeState by homeVm.uiState.collectAsState()

    // Apply the persisted theme from HomeViewModel once it loads
    val isDark = if (authState == AuthUiState.Authenticated) homeState.theme == "dark" else darkTheme

    val startDestination = when (authState) {
        AuthUiState.NeedsSetup -> Routes.SERVER_SETUP
        AuthUiState.NeedsLogin -> Routes.LOGIN
        else                   -> Routes.HOME
    }

    NfalTheme(darkTheme = isDark) {
        NavHost(
            navController    = navController,
            startDestination = startDestination,
        ) {
            composable(Routes.SERVER_SETUP) {
                ServerSetupScreen(
                    onAuthenticated = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SERVER_SETUP) { inclusive = true }
                        }
                    },
                    vm = authVm,
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    onAuthenticated = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    vm = authVm,
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    onNoteClick = { note ->
                        navController.navigate(Routes.noteViewer(note.id))
                    },
                    onNoteCreate = { note ->
                        // Navigate straight to editor for new notes
                        navController.navigate(Routes.noteEditor(note.id))
                    },
                    onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                    onSessionExpired = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    vm = homeVm,
                )
            }

            composable(
                route     = Routes.NOTE_VIEWER,
                arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
            ) { backStack ->
                val noteId = backStack.arguments!!.getString("noteId")!!
                NoteViewerScreen(
                    noteId   = noteId,
                    isOnline = homeState.isOnline,
                    onBack   = { navController.popBackStack() },
                    onEditRequest = { id ->
                        navController.navigate(Routes.noteEditor(id))
                    },
                    onDeleted = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    },
                    homeVm = homeVm,
                )
            }

            composable(
                route     = Routes.NOTE_EDITOR,
                arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
            ) {
                NoteEditorScreen(
                    noteId = it.arguments!!.getString("noteId")!!,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onBack   = { navController.popBackStack() },
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    homeVm = homeVm,
                    authVm = authVm,
                )
            }
        }
    }
}
