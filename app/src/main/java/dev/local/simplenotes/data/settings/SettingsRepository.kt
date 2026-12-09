// Theme and list-style settings, kept in Jetpack DataStore (Preferences).
package dev.local.simplenotes.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { Amoled, Dark, Light;
    companion object {
        fun from(value: String?): ThemeMode = entries.firstOrNull { it.name == value } ?: Amoled
    }
}

enum class ListStyle { Numbers, Bullets;
    companion object {
        fun from(value: String?): ListStyle = entries.firstOrNull { it.name == value } ?: Numbers
    }
}

data class AppSettings(
    val theme: ThemeMode = ThemeMode.Amoled,
    val listStyle: ListStyle = ListStyle.Numbers,
)

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val theme = stringPreferencesKey("theme")
        val listStyle = stringPreferencesKey("list_style")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            theme = ThemeMode.from(prefs[Keys.theme]),
            listStyle = ListStyle.from(prefs[Keys.listStyle]),
        )
    }

    suspend fun setTheme(theme: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.theme] = theme.name }
    }

    suspend fun setListStyle(style: ListStyle) {
        context.settingsDataStore.edit { it[Keys.listStyle] = style.name }
    }
}
