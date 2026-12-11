// The dialogs of B2: the long-press action panel, the rename dialog and the delete question.
package dev.local.simplenotes.ui.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import dev.local.simplenotes.ui.theme.DialogAction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.local.simplenotes.ui.theme.DialogWindowMotion
import dev.local.simplenotes.ui.theme.LocalAppColors
import dev.local.simplenotes.ui.theme.LocalStyle
import dev.local.simplenotes.ui.theme.pick
import dev.local.simplenotes.ui.theme.PanelBox
import dev.local.simplenotes.ui.theme.pressable
import dev.local.simplenotes.ui.theme.buttonLabel

@Composable
internal fun ActionPanel(onRename: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val colors = LocalAppColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        titleContentColor = colors.text,
        textContentColor = colors.secondary,
        shape = RoundedCornerShape(LocalStyle.current.popupCorner),
        title = {
            Text("NOTE", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
        },
        text = {
            DialogWindowMotion()
            Column {
                Box(
                    Modifier
                        .pressable(onClick = onRename)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .padding(vertical = 14.dp)
                ) {
                    Text(if (LocalStyle.current.bracketed) "> Rename" else "Rename", style = MaterialTheme.typography.bodyLarge, color = colors.text)
                }
                Box(
                    Modifier
                        .pressable(onClick = onDelete)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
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
            DialogAction(onClick = onDismiss) {
                Text(buttonLabel("Cancel"), color = colors.secondary)
            }
        },
    )
}

@Composable
internal fun RenameDialog(
    initial: String,
    placeholder: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalAppColors.current
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        titleContentColor = colors.text,
        shape = RoundedCornerShape(LocalStyle.current.popupCorner),
        title = { Text("Rename note", style = MaterialTheme.typography.titleMedium) },
        text = {
            DialogWindowMotion()
            PanelBox(Modifier.fillMaxWidth()) {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                    cursorBrush = SolidColor(colors.text),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = pick(14.dp, 16.dp)),
                    decorationBox = { inner ->
                        Box {
                            if (text.isEmpty()) {
                                Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = colors.faint)
                            }
                            inner()
                        }
                    },
                )
            }
        },
        confirmButton = {
            DialogAction(onClick = { onConfirm(text) }) {
                Text(buttonLabel("Save"), color = colors.text)
            }
        },
        dismissButton = {
            DialogAction(onClick = onDismiss) {
                Text(buttonLabel("Cancel"), color = colors.secondary)
            }
        },
    )
}

@Composable
internal fun ConfirmDeleteDialog(title: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = LocalAppColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        titleContentColor = colors.text,
        textContentColor = colors.secondary,
        shape = RoundedCornerShape(LocalStyle.current.popupCorner),
        title = { Text("Delete note?", style = MaterialTheme.typography.titleMedium, color = colors.text) },
        text = {
            DialogWindowMotion()
            Text(
                "\"$title\" will be removed for good.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondary,
            )
        },
        confirmButton = {
            DialogAction(onClick = onConfirm) {
                Text(buttonLabel("Delete"), color = colors.text, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            DialogAction(onClick = onDismiss) {
                Text(buttonLabel("Cancel"), color = colors.secondary)
            }
        },
    )
}
