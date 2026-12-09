// Single activity. Sets the theme and the navigation between B1, B2, B4 and Settings.
package dev.local.simplenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navArgument
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.ui.browse.BrowseScreen
import dev.local.simplenotes.ui.read.ReadScreen
import dev.local.simplenotes.ui.settings.SettingsScreen
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.SimpleNotesTheme
import dev.local.simplenotes.ui.write.WriteScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppGraph.init(this)
        setContent {
            val settings by AppGraph.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            SimpleNotesTheme(themeMode = settings.theme) {
                val navController = rememberNavController()
                val colors = LocalAppColors.current

                fun goToBrowse() {
                    navController.navigate("browse") {
                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        launchSingleTop = true
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "write",
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background),
                ) {
                    composable(
                        route = "write?noteId={noteId}",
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
                            onOpenBrowse = { goToBrowse() },
                        )
                    }

                    composable("browse") {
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
                                    popUpTo("browse")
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
