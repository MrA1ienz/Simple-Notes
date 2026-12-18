// B1 - Write. Heading, hairline, body, Save, saved-notes button, list-mode button.
package dev.local.simplenotes.ui.write

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import dev.local.simplenotes.ui.theme.DialogAction
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.local.simplenotes.AppGraph
import dev.local.simplenotes.R
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.ui.theme.FilledButton
import dev.local.simplenotes.ui.theme.HairlineDivider
import dev.local.simplenotes.ui.theme.AnimatedDialogHost
import dev.local.simplenotes.ui.theme.DialogWindowMotion
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.TopIconButton
import dev.local.simplenotes.ui.theme.LocalStyle
import dev.local.simplenotes.ui.theme.buttonLabel
import dev.local.simplenotes.ui.theme.pressable
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WriteScreen(noteId: String?, onOpenBrowse: () -> Unit, onLeave: () -> Unit) {
    // The key stays the same for the life of this back stack entry. A blank note comes from a
    // NEW entry (MainActivity.startFreshNote), not from a new key (E-012, E-016).
    val vm = viewModel<WriteViewModel>(
        key = "write-${noteId ?: "new"}",
        initializer = { WriteViewModel(AppGraph.notes, noteId) },
    )
    val colors = LocalAppColors.current
    val settings by AppGraph.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val style by rememberUpdatedState(settings.listStyle)
    val scope = rememberCoroutineScope()
    val bodyFocus = androidx.compose.runtime.remember { FocusRequester() }

    // Auto-save when the note is left: app swiped away, Home, phone locked (trap T1).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) vm.saveInBackground(style)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // System Back: save first (same blocking save as the Save button), then leave. Without this
    // the text of a note opened from Edit was lost (E-026). The flag stops a double tap from
    // popping two screens.
    var leaving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    // Where to go after the delete question for a cleared note; null = no question open.
    var askDelete by remember { mutableStateOf<(() -> Unit)?>(null) }

    /**
     * The one way out of B1 (Save, Saved notes, Back). A cleared saved note asks first (E-029).
     * A failed save stays on the screen and says so, so the text is not lost (E-030).
     */
    fun leave(then: () -> Unit) {
        if (leaving) return
        if (vm.isClearedSavedNote(style)) {
            askDelete = then
            return
        }
        leaving = true
        scope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { vm.saveBlocking(style) }.isSuccess }
            if (ok) then() else {
                leaving = false
                saveFailed = true
            }
        }
    }

    BackHandler { leave(onLeave) }

    AnimatedDialogHost(askDelete) { then ->
        AlertDialog(
            onDismissRequest = { askDelete = null },
            containerColor = colors.raised,
            title = { Text("Delete note?", style = MaterialTheme.typography.titleMedium, color = colors.text) },
            text = {
                DialogWindowMotion()
                Text(
                    "The note is empty. Delete it, or keep the saved version?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondary,
                )
            },
            confirmButton = {
                DialogAction(onClick = {
                    askDelete = null
                    leaving = true
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { runCatching { vm.deleteClearedNote() }.isSuccess }
                        if (ok) then() else {
                            leaving = false
                            saveFailed = true
                        }
                    }
                }) { Text(buttonLabel("Delete"), color = colors.text, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                DialogAction(onClick = {
                    // Keep: the old file stays as it was; nothing is written.
                    askDelete = null
                    leaving = true
                    then()
                }) { Text(buttonLabel("Keep"), color = colors.secondary) }
            },
        )
    }

    AnimatedDialogHost(if (saveFailed) true else null) {
        AlertDialog(
            onDismissRequest = { saveFailed = false },
            containerColor = colors.raised,
            title = { Text("Could not save", style = MaterialTheme.typography.titleMedium, color = colors.text) },
            text = {
                DialogWindowMotion()
                Text(
                    "The phone may be full. Your text is still here; free some space and try again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondary,
                )
            },
            confirmButton = {
                DialogAction(onClick = { saveFailed = false }) { Text(buttonLabel("OK"), color = colors.text) }
            },
        )
    }

    // A list note loaded from disk gets its numbers/bullets here, using the saved list style.
    androidx.compose.runtime.LaunchedEffect(vm.loadToken, style) {
        vm.ensureListRendered(style)
    }

    fun saveAndLeave(goToBrowse: Boolean) {
        leave { if (goToBrowse) onOpenBrowse() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        if (!LocalStyle.current.panelFilled) {
            // Minimal/Mono write header: saved-notes glyph left, list-mode as plain text.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (LocalStyle.current.bracketed) {
                    Box(
                        modifier = Modifier
                            .pressable(role = Role.Button, onClickLabel = "Saved notes") { saveAndLeave(true) }
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("<-", style = MaterialTheme.typography.labelLarge, color = colors.secondary) }
                } else {
                    TopIconButton(R.drawable.ic_grid, "Saved notes", onClick = { saveAndLeave(true) })
                }
                Box(
                    modifier = Modifier
                        .pressable(
                            role = Role.Button,
                            onClickLabel = if (vm.listMode) "List mode on" else "List mode off",
                        ) { vm.toggleList(style) }
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        buttonLabel("List"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (vm.listMode) colors.text else colors.secondary,
                        fontWeight = if (vm.listMode) FontWeight.Medium else FontWeight.Normal,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopIconButton(R.drawable.ic_grid, "Saved notes", onClick = { saveAndLeave(true) })
                TopIconButton(
                    icon = R.drawable.ic_list,
                    label = if (vm.listMode) "List mode on" else "List mode off",
                    active = vm.listMode,
                    onClick = { vm.toggleList(style) },
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        BasicTextField(
            value = vm.heading,
            onValueChange = { vm.heading = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineMedium.copy(color = colors.text),
            cursorBrush = SolidColor(colors.text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            decorationBox = { inner ->
                Box {
                    if (vm.heading.text.isEmpty()) {
                        Text(
                            text = vm.headingPlaceholder,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.faint,
                        )
                    }
                    inner()
                }
            },
        )

        Spacer(Modifier.height(16.dp))
        HairlineDivider(Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))

        BasicTextField(
            value = vm.body,
            onValueChange = { value ->
                if (vm.listMode) vm.onListBodyChange(value, style) else vm.body = value
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .focusRequester(bodyFocus),
            textStyle = (if (!LocalStyle.current.panelFilled) LocalStyle.current.noteText else MaterialTheme.typography.bodyLarge).copy(color = colors.text),
            cursorBrush = SolidColor(colors.text),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize()) {
                    if (vm.body.text.isEmpty()) {
                        Text(
                            text = "Write something",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.faint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                }
            },
        )

        if (LocalStyle.current.pillButtons) {
            // Minimal: one full-width pill Save.
            Box(Modifier.padding(vertical = 16.dp)) {
                FilledButton(text = "Save", onClick = { saveAndLeave(true) }, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                FilledButton(text = "Save", onClick = { saveAndLeave(true) })
            }
        }
    }
}
