// B2 - Saved notes. Segmented Named/Quick filter, day groups, 2-column cards, long-press menu.
package dev.local.simplenotes.ui.browse

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.local.simplenotes.AppGraph
import dev.local.simplenotes.R
import dev.local.simplenotes.data.notes.Note
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.data.settings.ListStyle
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.PanelBox
import dev.local.simplenotes.ui.theme.SectionLabel
import dev.local.simplenotes.ui.theme.SegmentedPills
import dev.local.simplenotes.ui.theme.TopIconButton
import dev.local.simplenotes.ui.write.ListText

@Composable
fun BrowseScreen(
    onOpenNote: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val vm = viewModel<BrowseViewModel>(initializer = { BrowseViewModel(AppGraph.notes) })
    val notes by vm.notes.collectAsStateWithLifecycle()
    val named by vm.showNamed.collectAsStateWithLifecycle()
    val settings by AppGraph.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val colors = LocalAppColors.current

    var actionNote by remember { mutableStateOf<Note?>(null) }
    var renameNote by remember { mutableStateOf<Note?>(null) }
    var deleteNote by remember { mutableStateOf<Note?>(null) }

    // Reload every time the screen comes back, so new and edited notes appear.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        vm.refresh()
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val groups = remember(notes, named) { vm.groups(notes, named) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SegmentedPills(
                options = listOf("Named", "Quick"),
                selectedIndex = if (named) 0 else 1,
                onSelect = { vm.setShowNamed(it == 0) },
            )
            TopIconButton(R.drawable.ic_settings, "Settings", onClick = onOpenSettings)
        }

        Spacer(Modifier.height(16.dp))

        if (groups.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (named) "No named notes yet" else "No quick notes yet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondary,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                groups.forEach { group ->
                    item(key = "head-${group.label}", span = { GridItemSpan(maxLineSpan) }) {
                        SectionLabel(group.label, Modifier.padding(top = 8.dp))
                    }
                    items(group.notes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            style = settings.listStyle,
                            onClick = { onOpenNote(note.id) },
                            onLongClick = { actionNote = note },
                        )
                    }
                }
            }
        }
    }

    actionNote?.let { note ->
        ActionPanel(
            onRename = {
                actionNote = null
                renameNote = note
            },
            onDelete = {
                actionNote = null
                deleteNote = note
            },
            onDismiss = { actionNote = null },
        )
    }

    renameNote?.let { note ->
        RenameDialog(
            initial = note.title,
            onConfirm = { newTitle ->
                vm.rename(note.id, newTitle)
                renameNote = null
            },
            onDismiss = { renameNote = null },
        )
    }

    deleteNote?.let { note ->
        ConfirmDeleteDialog(
            title = note.title,
            onConfirm = {
                vm.delete(note.id)
                deleteNote = null
            },
            onDismiss = { deleteNote = null },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteCard(
    note: Note,
    style: ListStyle,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val preview = remember(note, style) {
        if (note.isList) ListText.renderBody(note.body, style) else note.body
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.panel)
            .border(BorderStroke(1.dp, colors.hairline), RoundedCornerShape(16.dp))
            .combinedClickable(
                onClickLabel = "Open note",
                onLongClickLabel = "Note actions",
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = note.title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = preview.trim(),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ActionPanel(onRename: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val colors = LocalAppColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        titleContentColor = colors.text,
        textContentColor = colors.secondary,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("NOTE", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
        },
        text = {
            Column {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onRename)
                        .padding(vertical = 14.dp)
                ) {
                    Text("Rename", style = MaterialTheme.typography.bodyLarge, color = colors.text)
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onDelete)
                        .padding(vertical = 14.dp)
                ) {
                    Text(
                        "Delete",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.text,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.secondary)
            }
        },
    )
}

@Composable
private fun RenameDialog(initial: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    val colors = LocalAppColors.current
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        titleContentColor = colors.text,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Rename note", style = MaterialTheme.typography.titleMedium) },
        text = {
            PanelBox(Modifier.fillMaxWidth()) {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                    cursorBrush = SolidColor(colors.text),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) {
                Text("Save", color = colors.text)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.secondary)
            }
        },
    )
}

@Composable
private fun ConfirmDeleteDialog(title: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = LocalAppColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        titleContentColor = colors.text,
        textContentColor = colors.secondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Delete note?", style = MaterialTheme.typography.titleMedium, color = colors.text) },
        text = {
            Text(
                "\"$title\" will be removed for good.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondary,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = colors.text, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.secondary)
            }
        },
    )
}
