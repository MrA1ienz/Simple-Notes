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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.local.simplenotes.AppGraph
import dev.local.simplenotes.R
import dev.local.simplenotes.data.notes.Note
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.data.settings.ListStyle
import dev.local.simplenotes.ui.theme.AnimatedDialogHost
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.LocalStyle
import dev.local.simplenotes.ui.theme.pick
import dev.local.simplenotes.ui.theme.pressable
import dev.local.simplenotes.ui.theme.ListMode
import dev.local.simplenotes.ui.theme.HairlineDivider
import dev.local.simplenotes.ui.theme.buttonLabel
import dev.local.simplenotes.ui.theme.SectionLabel
import dev.local.simplenotes.ui.theme.SegmentedPills
import dev.local.simplenotes.ui.theme.TopIconButton
import dev.local.simplenotes.ui.write.ListText

@Composable
fun BrowseScreen(
    onOpenNote: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onNewNote: () -> Unit,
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

    Box(Modifier.fillMaxSize()) {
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
            } else if (LocalStyle.current.listMode == ListMode.TEXT) {
                // Minimal/Mono: plain lines under date labels, no cards.
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 112.dp),
                ) {
                    groups.forEach { group ->
                        item(key = "head-${group.label}") {
                            SectionLabel(group.label, Modifier.padding(top = 16.dp, bottom = 4.dp))
                        }
                        lazyItems(group.notes, key = { it.id }) { note ->
                            NoteLine(
                                note = note,
                                style = settings.listStyle,
                                onClick = { onOpenNote(note.id) },
                                onLongClick = { actionNote = note },
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    // room at the bottom so the + button never covers the last cards
                    contentPadding = PaddingValues(bottom = 112.dp),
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

        // "+" button, bottom centre: opens a new blank note (B1), like opening the app
        NewNoteButton(
            onClick = onNewNote,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp),
        )
    }

    AnimatedDialogHost(actionNote) { note ->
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

    AnimatedDialogHost(renameNote) { note ->
        // A quick note's date title is generated, so it is only a placeholder, never the start
        // text: saving an untouched field must not turn the note into a named one (E-031).
        RenameDialog(
            initial = if (note.named) note.title else "",
            placeholder = note.title,
            onConfirm = { newTitle ->
                if (newTitle.isNotBlank() && newTitle.trim() != note.title) vm.rename(note.id, newTitle)
                renameNote = null
            },
            onDismiss = { renameNote = null },
        )
    }

    AnimatedDialogHost(deleteNote) { note ->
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
            .pressable(
                onClickLabel = "Open note",
                onLongClickLabel = "Note actions",
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.panel)
            .border(BorderStroke(LocalStyle.current.borderWidth, colors.hairline), RoundedCornerShape(LocalStyle.current.cardCorner))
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteLine(
    note: Note,
    style: ListStyle,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val preview = remember(note, style) {
        if (note.isList) ListText.renderBody(note.body, style) else note.body
    }.trim().replace('\n', ' ')
    Column(
        modifier = Modifier
            .pressable(
                onClickLabel = "Open note",
                onLongClickLabel = "Note actions",
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 12.dp),
    ) {
        if (LocalStyle.current.bracketed) {
            Text(
                text = note.title + " - " + preview,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = preview,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    HairlineDivider(Modifier.fillMaxWidth())
}

@Composable
private fun NewNoteButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    val st = LocalStyle.current
    if (st.bracketed) {
        Box(
            modifier = modifier
                .pressable(role = Role.Button, onClickLabel = "New note", onClick = onClick)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(buttonLabel("+"), style = MaterialTheme.typography.titleMedium, color = colors.text)
        }
        return
    }
    if (!st.panelFilled) {
        // Minimal: a thin plain plus, no filled circle.
        Box(
            modifier = modifier
                .pressable(role = Role.Button, onClickLabel = "New note", onClick = onClick)
                .size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "+",
                style = androidx.compose.ui.text.TextStyle(fontSize = 32.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Light),
                color = colors.text,
            )
        }
        return
    }
    Box(
        modifier = modifier
            .pressable(role = Role.Button, onClickLabel = "New note", onClick = onClick)
            .size(64.dp)
            .clip(CircleShape)
            .background(colors.buttonFill)
            .border(BorderStroke(1.dp, colors.hairline), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_add),
            contentDescription = "New note",
            tint = colors.onButton,
            modifier = Modifier.size(28.dp),
        )
    }
}
