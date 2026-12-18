// Holds the note being written (B1): heading, body lines, list mode and the file ID.
package dev.local.simplenotes.ui.write

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.local.simplenotes.data.notes.NoteFormat
import dev.local.simplenotes.data.notes.NoteRepository
import dev.local.simplenotes.data.settings.ListStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WriteViewModel(
    private val repo: NoteRepository,
    startId: String?,
) : ViewModel() {

    var heading by mutableStateOf(TextFieldValue(""))
    var body by mutableStateOf(TextFieldValue(""))
    var listMode by mutableStateOf(false)
    var createdAt by mutableLongStateOf(System.currentTimeMillis())

    /** File ID of the note. Kept while editing so a save never makes a copy (trap T2). */
    @Volatile
    var id: String? = startId
        private set

    /** Changes when the note has been read from disk, so the screen can add list prefixes. */
    var loadToken by mutableIntStateOf(0)

    /** True when the note on screen has no heading of its own (a "quick" note). */
    private var unnamed by mutableStateOf(false)

    /** The style currently drawn in the body text, or null when the body has no prefixes. */
    private var renderedStyle: ListStyle? = null

    private var loaded = false

    /**
     * Grey text inside the empty heading field. A quick note shows the date title it will
     * keep, so the owner can see that leaving the heading empty keeps the note unnamed.
     */
    val headingPlaceholder: String
        get() = if (unnamed) NoteFormat.defaultTitle(createdAt) else "Title"

    init {
        if (startId != null) {
            viewModelScope.launch {
                val (note, onDisk) = withContext(Dispatchers.IO) { repo.load(startId) to repo.exists(startId) }
                if (note == null && onDisk) {
                    // The file exists but cannot be read. It is never written or deleted, so new
                    // text becomes a separate note (E-028).
                    id = null
                }
                if (note != null && heading.text.isEmpty() && body.text.isEmpty()) {
                    // A quick note keeps an EMPTY heading; only typing makes it a named note.
                    heading = TextFieldValue(if (note.named) note.title else "")
                    unnamed = !note.named
                    body = TextFieldValue(note.body)
                    listMode = note.isList
                    createdAt = note.createdAt
                }
                loaded = true
                loadToken++
            }
        } else {
            loaded = true
        }
    }

    /** Body without list prefixes, ready to store. */
    fun bodyForSave(style: ListStyle): String =
        if (listMode) ListText.parse(body.text, style).joinToString("\n") else body.text

    fun isBlank(style: ListStyle): Boolean =
        heading.text.isBlank() && bodyForSave(style).isBlank()

    /** Adds or removes the list prefixes on the whole note. */
    fun toggleList(style: ListStyle) {
        val plain = bodyForSave(style)
        val items = ListText.fromBody(plain).ifEmpty { listOf("") }
        listMode = !listMode
        renderedStyle = if (listMode) style else null
        body = if (listMode) {
            val rendered = ListText.render(items, style)
            TextFieldValue(rendered, TextRange(rendered.length))
        } else {
            TextFieldValue(items.joinToString("\n"))
        }
    }

    /**
     * Draws the numbers/bullets once after a list note is loaded, straight from the stored,
     * prefix-free body (`ListText.renderBody`), never by re-reading its own display text.
     * Safe to call twice; a change of list style re-draws from the plain items.
     */
    fun ensureListRendered(style: ListStyle) {
        if (!listMode) return
        val previous = renderedStyle
        if (previous == style) return
        val plain = if (previous == null) {
            body.text
        } else {
            ListText.parse(body.text, previous).joinToString("\n")
        }
        renderedStyle = style
        val rendered = ListText.renderBody(plain, style)
        if (rendered != body.text) {
            body = TextFieldValue(rendered, TextRange(rendered.length))
        }
    }

    /**
     * Handles one edit in list mode. Every line keeps its number or bullet, renumbered from 1.
     * A damaged prefix is read as "delete this item" or "join it to the one above" (E-011).
     */
    fun onListBodyChange(value: TextFieldValue, style: ListStyle) {
        // Same text, only the cursor or the selection moved: keep the value as the field sent it,
        // or a selection would be collapsed at once and could never be used (E-020).
        if (value.text == body.text) {
            renderedStyle = style
            body = value
            return
        }
        val edit = ListText.applyEdit(body.text, value.text, value.selection.min, style)
        val cursor = TextRange(edit.cursor.coerceIn(0, edit.text.length))
        if (edit.endList) {
            // Enter on an empty last item: the list ends and the rest becomes normal text.
            listMode = false
            renderedStyle = null
            body = TextFieldValue(edit.text, cursor)
            return
        }
        renderedStyle = style
        body = TextFieldValue(edit.text, cursor)
    }

    /** Blocking save, meant for Dispatchers.IO. Returns the file ID, or null when nothing was saved. */
    /**
     * True when a note that already has a file was emptied. The screen asks before deleting it;
     * it is never deleted without that question (SPEC B2 confirm step, E-029).
     */
    fun isClearedSavedNote(style: ListStyle): Boolean = loaded && id != null && isBlank(style)

    /** Deletes the file of a cleared note. Only called after the owner said yes. */
    fun deleteClearedNote() {
        val old = id ?: return
        repo.delete(old)
        id = null
    }

    fun saveBlocking(style: ListStyle): String? {
        // A blank note is never written. A cleared saved note keeps its old file until the
        // owner confirms the delete (E-029).
        if (isBlank(style)) return null
        val savedId = repo.save(id, heading.text, bodyForSave(style), listMode, createdAt)
        if (savedId != null) id = savedId
        return savedId
    }

    /** Fire-and-forget save for ON_STOP, so the text survives the app being swiped away. */
    fun saveInBackground(style: ListStyle) {
        if (!loaded) return
        // Blank (for example the text was cleared and the screen locked): touch nothing, so a
        // note is never deleted without the confirm question (E-029).
        if (isBlank(style)) return
        repo.saveInBackground(id, heading.text, bodyForSave(style), listMode, createdAt) { savedId ->
            if (savedId != null) id = savedId
        }
    }
}
