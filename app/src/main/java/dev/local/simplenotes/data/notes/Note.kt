// One note in memory. The ID is the note's file name inside filesDir/notes/.
package dev.local.simplenotes.data.notes

data class Note(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val modifiedAt: Long,
    val named: Boolean,
    val isList: Boolean,
) {
    /** True when the note has nothing to show. Such notes are never saved. */
    val isEmpty: Boolean get() = title.isBlank() && body.isBlank()
}
