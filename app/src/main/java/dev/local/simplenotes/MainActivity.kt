// Single activity. Sets the theme and the navigation between B1, B2, B4 and Settings.
package dev.local.simplenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.ui.browse.BrowseScreen
import dev.local.simplenotes.ui.read.ReadScreen
import dev.local.simplenotes.ui.settings.SettingsScreen
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.SimpleNotesTheme
import dev.local.simplenotes.ui.write.WriteScreen

/** B1. The `noteId` argument is optional, so this is also the route of a new note. */
private const val WRITE_ROUTE = "write?noteId={noteId}"

/** B2. */
private const val BROWSE_ROUTE = "browse"

/** Route of the whole graph. It gives the graph a real id for `popUpTo`. */
private const val ROOT_ROUTE = "root"

class MainActivity : ComponentActivity() {

    /**
     * Goes up by one in `onRestart()`. That is the moment the app comes back after being left
     * (Home, another app), and SPEC B1 wants a new blank note then. Rotation never calls it.
     */
    private val restartSignal = mutableIntStateOf(0)

    override fun onRestart() {
        super.onRestart()
        restartSignal.intValue += 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppGraph.init(this)
        setContent {
            val settings by AppGraph.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            SimpleNotesTheme(themeMode = settings.theme) {
                val navController = rememberNavController()
                val colors = LocalAppColors.current
                val restarts = restartSignal.intValue

                // New key for WriteViewModel: it forces a fresh, empty B1 (E-012).
                var noteSession by remember { mutableIntStateOf(0) }

                /** Opens a blank B1 and drops everything else from the back stack. */
                fun startFreshNote() {
                    navController.navigate(WRITE_ROUTE) {
                        popUpTo(navController.graph.id) { inclusive = false }
                    }
                }

                // SPEC B1: after the app was left, save the old note first, then start a new one.
                LaunchedEffect(restarts) {
                    if (restarts == 0) return@LaunchedEffect
                    AppGraph.notes.awaitBackgroundSaves()
                    noteSession += 1
                    startFreshNote()
                }

                // Clears the whole back stack. `graph.id` cannot fail to resolve (E-008).
                fun goToBrowse() {
                    navController.navigate(BROWSE_ROUTE) {
                        popUpTo(navController.graph.id) { inclusive = false }
                        launchSingleTop = true
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = WRITE_ROUTE,
                    route = ROOT_ROUTE,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background),
                ) {
                    composable(
                        route = WRITE_ROUTE,
                        arguments = listOf(
                            navArgument("noteId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        ),
                    ) { entry ->
                        WriteScreen(
                            noteId = entry.arguments?.getString("noteId"),
                            sessionKey = noteSession,
                            onOpenBrowse = { goToBrowse() },
                        )
                    }

                    composable(BROWSE_ROUTE) {
                        BrowseScreen(
                            onOpenNote = { id -> navController.navigate("read/$id") },
                            onOpenSettings = { navController.navigate("settings") },
                        )
                    }

                    composable(
                        route = "read/{noteId}",
                        arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
                    ) { entry ->
                        ReadScreen(
                            noteId = entry.arguments?.getString("noteId").orEmpty(),
                            onBack = { navController.popBackStack() },
                            onEdit = { id ->
                                navController.navigate("write?noteId=$id") {
                                    popUpTo(BROWSE_ROUTE)
                                    launchSingleTop = true
                                }
                            },
                        )
                    }

                    composable("settings") {
                        SettingsScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
