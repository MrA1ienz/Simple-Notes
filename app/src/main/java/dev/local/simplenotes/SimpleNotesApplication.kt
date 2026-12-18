// Application entry point: prepares the repositories before any screen runs.
package dev.local.simplenotes

import android.app.Application

class SimpleNotesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}
