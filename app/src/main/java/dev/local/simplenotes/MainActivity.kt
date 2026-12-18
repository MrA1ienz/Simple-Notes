// Single activity. Sets the theme and the navigation between B1, B2, B4 and Settings.
package dev.local.simplenotes

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.data.settings.ThemeMode
import dev.local.simplenotes.ui.browse.BrowseScreen
import dev.local.simplenotes.ui.read.ReadScreen
import dev.local.simplenotes.ui.settings.SettingsScreen
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.LocalReduceMotion
import dev.local.simplenotes.ui.theme.Motion
import dev.local.simplenotes.ui.theme.SimpleNotesTheme
import dev.local.simplenotes.ui.write.WriteScreen

/** B1. The `noteId` argument is optional, so this is also the route of a new note. */
private const val WRITE_ROUTE = "write?noteId={noteId}"

/** Opens a NEW note. Never navigate to [WRITE_ROUTE] itself: its `{noteId}` text could arrive as the id. */
private const val NEW_NOTE_ROUTE = "write"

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

    /**
     * True when this Activity was rebuilt from saved state but NOT because of a rotation (the
     * process was killed, or Android destroyed the Activity in the background). The old back
     * stack comes back then, and SPEC B1 wants a blank note instead (E-018).
     */
    private var freshAfterRestore = false

    override fun onStop() {
        super.onStop()
        AppGraph.leftForRotation = isChangingConfigurations
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        freshAfterRestore = savedInstanceState != null && !AppGraph.leftForRotation
        AppGraph.leftForRotation = false
        enableEdgeToEdge()
        AppGraph.init(this)
        setContent {
            val settings by AppGraph.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())

            // Status/navigation bar icons follow the app theme, not the phone's theme (E-019).
            DisposableEffect(settings.theme) {
                val bars = if (settings.theme == ThemeMode.Light) {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose { }
            }

            SimpleNotesTheme(themeMode = settings.theme, style = settings.style) {
                val navController = rememberNavController()
                val colors = LocalAppColors.current
                val restarts = restartSignal.intValue

                /**
                 * Opens a blank B1 and drops everything else from the back stack. The old entry
                 * is popped, so its ViewModelStore goes with it and the new entry gets a new
                 * WriteViewModel with empty text (E-012, E-016).
                 */
                fun startFreshNote() {
                    navController.navigate(NEW_NOTE_ROUTE) {
                        popUpTo(navController.graph.id) { inclusive = false }
                    }
                }

                // SPEC B1: an Activity rebuilt after the process was killed starts a blank note too.
                LaunchedEffect(Unit) {
                    if (!freshAfterRestore) return@LaunchedEffect
                    freshAfterRestore = false
                    AppGraph.notes.awaitBackgroundSaves()
                    startFreshNote()
                }

                // SPEC B1: after the app was left, save the old note first, then start a new one.
                LaunchedEffect(restarts) {
                    if (restarts == 0) return@LaunchedEffect
                    AppGraph.notes.awaitBackgroundSaves()
                    startFreshNote()
                }

                // Clears the whole back stack. `graph.id` cannot fail to resolve (E-008).
                fun goToBrowse() {
                    navController.navigate(BROWSE_ROUTE) {
                        popUpTo(navController.graph.id) { inclusive = false }
                        launchSingleTop = true
                    }
                }

                // Screen changes: a short slide (1/8 of the screen) + fade, shared tokens; none when
                // Android's "Remove animations" is on.
                val reduce = LocalReduceMotion.current
                val fade = tween<Float>(Motion.DurationMs, easing = Motion.Easing)
                val slide = tween<IntOffset>(Motion.DurationMs, easing = Motion.Easing)
                val enterForward = if (reduce) EnterTransition.None
                    else slideInHorizontally(slide) { it / Motion.SlideFraction } + fadeIn(fade)
                val exitForward = if (reduce) ExitTransition.None
                    else slideOutHorizontally(slide) { -it / Motion.SlideFraction } + fadeOut(fade)
                val enterBack = if (reduce) EnterTransition.None
                    else slideInHorizontally(slide) { -it / Motion.SlideFraction } + fadeIn(fade)
                val exitBack = if (reduce) ExitTransition.None
                    else slideOutHorizontally(slide) { it / Motion.SlideFraction } + fadeOut(fade)

                NavHost(
                    navController = navController,
                    startDestination = WRITE_ROUTE,
                    route = ROOT_ROUTE,
                    enterTransition = { enterForward },
                    exitTransition = { exitForward },
                    popEnterTransition = { enterBack },
                    popExitTransition = { exitBack },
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
                            onOpenBrowse = { goToBrowse() },
                            onLeave = {
                                if (!navController.popBackStack()) this@MainActivity.finish()
                            },
                        )
                    }

                    composable(BROWSE_ROUTE) {
                        BrowseScreen(
                            onOpenNote = { id -> navController.navigate("read/$id") },
                            onOpenSettings = { navController.navigate("settings") },
                            // same path as a fresh app open: blank B1, back stack cleared
                            onNewNote = { startFreshNote() },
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
