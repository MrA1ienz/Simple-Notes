// Reads and writes note files in filesDir/notes/. One plain text file per note.
package dev.local.simplenotes.data.notes

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.atomic.AtomicInteger

class NoteRepository(private val context: Context) {

    private val dir: File
        get() = File(context.filesDir, "notes").also { if (!it.exists()) it.mkdirs() }

    /** Scope for fire-and-forget saves, so a save survives the screen closing. */
    private val background = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun list(): List<Note> {
        val files = dir.listFiles { file -> file.isFile && file.name.endsWith(".txt") } ?: return emptyList()
        return files.mapNotNull { file ->
            runCatching {
                val raw = file.readText(Charsets.UTF_8)
                NoteFormat.decode(file.name, raw, file.lastModified())
            }.onFailure { Log.w(TAG, "Skipped unreadable note ${file.name}", it) }.getOrNull()
        }.sortedByDescending { it.createdAt }
    }

    /** True when the file is on disk, even if it cannot be read (E-028). */
    fun exists(id: String): Boolean = File(dir, id).exists()

    fun load(id: String): Note? {
        val file = File(dir, id)
        if (!file.exists()) return null
        return runCatching {
            NoteFormat.decode(id, file.readText(Charsets.UTF_8), file.lastModified())
        }.onFailure { Log.w(TAG, "Could not read note $id", it) }.getOrNull()
    }

    /**
     * Saves the note. When [id] is set the same file is overwritten (no duplicate on edit).
     * Returns the file name, or null when the note was empty and nothing was written.
     */
    fun save(id: String?, title: String, body: String, isList: Boolean, createdAt: Long): String? {
        val cleanTitle = NoteFormat.singleLine(title)
        if (cleanTitle.isEmpty() && body.isBlank()) {
            Log.d(TAG, "Empty note not saved")
            return null
        }
        val named = cleanTitle.isNotEmpty()
        val finalTitle = if (named) cleanTitle else NoteFormat.defaultTitle(createdAt)
        val fileName = id ?: uniqueName(finalTitle)
        val note = Note(
            id = fileName,
            title = finalTitle,
            body = body,
            createdAt = createdAt,
            modifiedAt = System.currentTimeMillis(),
            named = named,
            isList = isList,
        )
        writeAtomically(File(dir, fileName), NoteFormat.encode(note))
        Log.d(TAG, "Saved note $fileName")
        return fileName
    }

    /** Last fire-and-forget save, so a new note can wait for it (see `awaitBackgroundSaves`). */
    @Volatile
    private var lastSave: Job? = null

    /** Saves without waiting. Used when the app is leaving (ON_STOP). */
    fun saveInBackground(
        id: String?,
        title: String,
        body: String,
        isList: Boolean,
        createdAt: Long,
        onSaved: (String?) -> Unit = {},
    ): Job {
        val job = background.launch {
            val savedId = runCatching { save(id, title, body, isList, createdAt) }
                .onFailure { Log.e(TAG, "Background save failed", it) }
                .getOrNull()
            onSaved(savedId)
        }
        lastSave = job
        return job
    }

    /**
     * Waits until the background saves have written their files. B1 calls this before it opens
     * a new blank note, so the note that was just left is already on disk (SPEC B1, E-012).
     */
    suspend fun awaitBackgroundSaves() {
        while (true) {
            val job = lastSave ?: return
            job.join()
            if (lastSave === job) return
        }
    }

    /** Gives the note a new title in a new file, then removes the old file. */
    fun rename(id: String, newTitle: String): String? {
        val note = load(id) ?: return null
        val cleanTitle = NoteFormat.singleLine(newTitle)
        if (cleanTitle.isEmpty()) return id
        val newId = uniqueName(cleanTitle)
        val renamed = note.copy(
            id = newId,
            title = cleanTitle,
            named = true,
            modifiedAt = System.currentTimeMillis(),
        )
        writeAtomically(File(dir, newId), NoteFormat.encode(renamed))
        val old = File(dir, id)
        if (old.exists() && !old.delete()) Log.w(TAG, "Could not delete old file $id")
        Log.d(TAG, "Renamed $id to $newId")
        return newId
    }

    fun delete(id: String): Boolean {
        val file = File(dir, id)
        val done = !file.exists() || file.delete()
        Log.d(TAG, "Delete $id -> $done")
        return done
    }

    /** Safe file name: a readable version of the title plus a unique suffix. */
    private fun uniqueName(title: String): String {
        val base = title
            .replace(Regex("[^A-Za-z0-9 _-]"), "-")
            .trim()
            .replace(Regex("\\s+"), "_")
            .trim('_', '-')
            .take(40)
            .ifEmpty { "note" }
        while (true) {
            val candidate = "$base-${nextId()}.txt"
            if (!File(dir, candidate).exists()) return candidate
        }
    }

    private fun nextId(): String {
        val stamp = System.currentTimeMillis().toString(36)
        return "$stamp${counter.incrementAndGet().toString(36)}"
    }

    /**
     * Writes the temp file, forces it to disk, then swaps it in with ONE rename that replaces
     * the old file. The old file is never deleted first, so a crash leaves either the old note
     * or the new one, never none (E-017).
     */
    private fun writeAtomically(target: File, text: String) {
        val temp = File(dir, target.name + ".tmp")
        FileOutputStream(temp).use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        try {
            Files.move(
                temp.toPath(), target.toPath(),
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING,
            )
        } catch (e: Exception) {
            Log.w(TAG, "Atomic move failed for ${target.name}, copying instead", e)
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
    }

    private companion object {
        const val TAG = "SimpleNotes"
        val counter = AtomicInteger(0)
    }
}
