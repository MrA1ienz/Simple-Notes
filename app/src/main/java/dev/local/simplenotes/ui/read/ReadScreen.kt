// B4 - Read only view with Back, Edit and Share.
package dev.local.simplenotes.ui.read

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.local.simplenotes.AppGraph
import dev.local.simplenotes.R
import dev.local.simplenotes.data.notes.Note
import dev.local.simplenotes.data.notes.NoteFormat
import dev.local.simplenotes.data.settings.AppSettings
import dev.local.simplenotes.ui.theme.HairlineDivider
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.OutlineButton
import dev.local.simplenotes.ui.theme.TopIconButton
import dev.local.simplenotes.ui.theme.LocalStyle
import dev.local.simplenotes.ui.theme.buttonLabel
import dev.local.simplenotes.ui.theme.pressable
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.semantics.Role
import dev.local.simplenotes.ui.write.ListText
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ReadScreen(noteId: String, onBack: () -> Unit, onEdit: (String) -> Unit) {
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val settings by AppGraph.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    var loaded by remember(noteId) { mutableStateOf(false) }
    val note by produceState<Note?>(initialValue = null, noteId) {
        value = withContext(Dispatchers.IO) { AppGraph.notes.load(noteId) }
        loaded = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        if (!LocalStyle.current.panelFilled) {
            // Minimal/Mono read actions: plain text Back / Edit (Mono: [ back ] [ edit ]).
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.pressable(role = Role.Button, onClickLabel = "Back", onClick = onBack)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(buttonLabel("Back"), style = MaterialTheme.typography.labelLarge, color = colors.text) }
                Box(
                    modifier = Modifier.pressable(role = Role.Button, onClickLabel = "Edit note") { onEdit(noteId) }
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(buttonLabel("Edit"), style = MaterialTheme.typography.labelLarge, color = colors.text) }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopIconButton(R.drawable.ic_back, "Back", onClick = onBack)
                TopIconButton(R.drawable.ic_edit, "Edit note", onClick = { onEdit(noteId) })
            }
        }

        Spacer(Modifier.height(24.dp))

        val current = note
        if (!loaded) {
            // Nothing yet: avoids a short "not found" flash while the file is read.
            return@Column
        }
        if (current == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Note not found", style = MaterialTheme.typography.bodyLarge, color = colors.secondary)
            }
            return@Column
        }

        Text(
            text = current.title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.text,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = NoteFormat.fullDate(current.createdAt),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondary,
        )
        Spacer(Modifier.height(16.dp))
        HairlineDivider(Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (current.isList) {
                ListText.fromBody(current.body).forEachIndexed { index, item ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = ListText.prefix(index, settings.listStyle).trimEnd(),
                            style = if (!LocalStyle.current.panelFilled) LocalStyle.current.noteText else MaterialTheme.typography.bodyLarge,
                            color = colors.secondary,
                            fontWeight = FontWeight.Normal,
                        )
                        Text(
                            text = item,
                            style = if (!LocalStyle.current.panelFilled) LocalStyle.current.noteText else MaterialTheme.typography.bodyLarge,
                            color = colors.text,
                        )
                    }
                }
            } else {
                Text(
                    text = current.body,
                    style = if (!LocalStyle.current.panelFilled) LocalStyle.current.noteText else MaterialTheme.typography.bodyLarge,
                    color = colors.text,
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (!LocalStyle.current.panelFilled) {
                // Minimal/Mono: plain text Share action.
                Box(
                    modifier = Modifier.pressable(role = Role.Button, onClickLabel = "Share") {
                        val shareBody = if (current.isList) {
                            ListText.renderBody(current.body, settings.listStyle)
                        } else {
                            current.body
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, current.title)
                            putExtra(Intent.EXTRA_TEXT, current.title + "\n\n" + shareBody)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share note"))
                    }
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(buttonLabel("Share"), style = MaterialTheme.typography.labelLarge, color = colors.text) }
            } else OutlineButton(
                text = "Share",
                icon = R.drawable.ic_share,
                onClick = {
                    val shareBody = if (current.isList) {
                        ListText.renderBody(current.body, settings.listStyle)
                    } else {
                        current.body
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, current.title)
                        putExtra(Intent.EXTRA_TEXT, current.title + "\n\n" + shareBody)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share note"))
                },
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
