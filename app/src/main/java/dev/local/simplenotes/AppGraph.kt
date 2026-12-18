// Small hand-made container: one repository of each kind for the whole app. No DI library.
package dev.local.simplenotes

import android.content.Context
import dev.local.simplenotes.data.notes.NoteRepository
import dev.local.simplenotes.data.settings.SettingsRepository

object AppGraph {
    lateinit var notes: NoteRepository
        private set
    lateinit var settings: SettingsRepository
        private set

    /** Set in `MainActivity.onStop`: true when the Activity stopped only to be rotated. */
    @Volatile
    var leftForRotation: Boolean = false

    fun init(context: Context) {
        if (::notes.isInitialized) return
        notes = NoteRepository(context.applicationContext)
        settings = SettingsRepository(context.applicationContext)
    }
}
