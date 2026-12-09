// State for B2: the note list, the Named/Quick filter, rename and delete.
package dev.local.simplenotes.ui.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.local.simplenotes.data.notes.Note
import dev.local.simplenotes.data.notes.NoteFormat
import dev.local.simplenotes.data.notes.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class NoteGroup(val label: String, val notes: List<Note>)

class BrowseViewModel(private val repo: NoteRepository) : ViewModel() {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _showNamed = MutableStateFlow(true)
    val showNamed: StateFlow<Boolean> = _showNamed.asStateFlow()

    fun setShowNamed(named: Boolean) {
        _showNamed.value = named
    }

    fun refresh() {
        viewModelScope.launch {
            _notes.value = withContext(Dispatchers.IO) { runCatching { repo.list() }.getOrDefault(_notes.value) }
        }
    }

    fun rename(id: String, newTitle: String) {
        viewModelScope.launch {
            // A failed write (phone full) must not crash the app (E-030).
            withContext(Dispatchers.IO) { runCatching { repo.rename(id, newTitle) } }
            refresh()
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { runCatching { repo.delete(id) } }
            refresh()
        }
    }

    /**
     * Notes of one kind, grouped by their real creation date, newest first.
     * The heading is worked out from that date, so a group can never hold two days and
     * another year gets its year in the heading (E-013).
     */
    fun groups(notes: List<Note>, named: Boolean): List<NoteGroup> =
        notes.filter { it.named == named }
            .groupBy { NoteFormat.dateOf(it.createdAt) }
            .toList()
            .sortedByDescending { (date, _) -> date }
            .map { (date, list) ->
                NoteGroup(NoteFormat.dayHeading(date), list.sortedByDescending { it.createdAt })
            }
}
