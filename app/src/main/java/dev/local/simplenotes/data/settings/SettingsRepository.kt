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

/** Named look preset. "Classic" is today's look and the default (was called "Old"). */
enum class Style(val label: String) {
    Classic("Classic"),
    Polished("Polished"),
    Minimal("Minimal"),
    Mono("Mono"),
    Supreme("Supreme");

    companion object {
        /** Unknown/missing = Classic. Legacy saved value "Old" migrates to Classic. */
        fun from(value: String?): Style = when (value) {
            null -> Classic
            "Old" -> Classic
            else -> entries.firstOrNull { it.name == value } ?: Classic
        }
    }
}

data class AppSettings(
    val theme: ThemeMode = ThemeMode.Amoled,
    val listStyle: ListStyle = ListStyle.Numbers,
    val style: Style = Style.Classic,
)

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val theme = stringPreferencesKey("theme")
        val listStyle = stringPreferencesKey("list_style")
        val style = stringPreferencesKey("style")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            theme = ThemeMode.from(prefs[Keys.theme]),
            listStyle = ListStyle.from(prefs[Keys.listStyle]),
            style = Style.from(prefs[Keys.style]),
        )
    }

    suspend fun setTheme(theme: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.theme] = theme.name }
    }

    suspend fun setListStyle(style: ListStyle) {
        context.settingsDataStore.edit { it[Keys.listStyle] = style.name }
    }

    suspend fun setStyle(style: Style) {
        context.settingsDataStore.edit { it[Keys.style] = style.name }
    }
}
