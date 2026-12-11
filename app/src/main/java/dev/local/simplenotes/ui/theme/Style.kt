// Style.kt - one look's tokens. Add a style to the enum in SettingsRepository and one entry here.
package dev.local.simplenotes.ui.theme

import androidx.compose.ui.text.font.FontFamily
import dev.local.simplenotes.data.settings.Style

/** The values one style controls today. Add a field here when a new look needs more than a font. */
data class StyleTokens(val font: FontFamily)

/** Style -> tokens. One entry per enum value; screens read tokens, never a style name. */
object Styles {
    private val tokens = mapOf(Style.Old to StyleTokens(font = Inter))

    fun of(style: Style): StyleTokens = tokens.getValue(style)
}
