// Fade + tiny rise for the dialogs (action panel, rename, delete, ...), in and out, using the shared
// motion tokens. The dialogs stay real AlertDialogs (same look); only their window is animated.
// With "Remove animations" on they appear and disappear instantly.
package dev.local.simplenotes.ui.theme

import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

@Stable
class DialogMotionState {
    val progress = Animatable(0f)
    var closing by mutableStateOf(false)
}

private val LocalDialogMotion = staticCompositionLocalOf<DialogMotionState?> { null }

/**
 * Shows [content] for the non-null [target] and keeps it on screen while it fades out after
 * [target] turns null. Call [DialogWindowMotion] once inside the dialog's own slots.
 */
@Composable
fun <T : Any> AnimatedDialogHost(target: T?, content: @Composable (T) -> Unit) {
    val state = remember { DialogMotionState() }
    var shown by remember { mutableStateOf<T?>(null) }
    if (target != null) shown = target
    val reduce = LocalReduceMotion.current
    LaunchedEffect(target != null) {
        state.closing = target == null
        val spec = if (reduce) snap() else tween<Float>(Motion.DurationMs, easing = Motion.Easing)
        state.progress.animateTo(if (target != null) 1f else 0f, spec)
        if (target == null) shown = null
    }
    shown?.let { item ->
        CompositionLocalProvider(LocalDialogMotion provides state) { content(item) }
    }
}

/** Draws nothing. Drives the dialog window's fade, rise and dim from the host's progress. */
@Composable
fun DialogWindowMotion() {
    val state = LocalDialogMotion.current ?: return
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    val risePx = with(LocalDensity.current) { Motion.Rise.toPx() }
    val baseDim = remember(window) { window.attributes.dimAmount }
    fun apply(v: Float) {
        val decor = window.decorView
        decor.alpha = v
        decor.translationY = (1f - v) * risePx
        window.setDimAmount(baseDim * v)
    }
    DisposableEffect(window) {
        window.setWindowAnimations(-1) // our fade replaces the system dialog animation
        apply(state.progress.value)
        onDispose { }
    }
    LaunchedEffect(window) { snapshotFlow { state.progress.value }.collect { apply(it) } }
    // while it is leaving, taps must not reach the dialog (no double Delete)
    LaunchedEffect(window) {
        snapshotFlow { state.closing }.collect { closing ->
            if (closing) window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        }
    }
}
