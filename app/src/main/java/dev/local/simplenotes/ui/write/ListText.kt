// List mode text rules: add, remove and renumber "1." / bullet prefixes.
// The note body is always stored without prefixes; the screen adds them for display.
package dev.local.simplenotes.ui.write

import dev.local.simplenotes.data.settings.ListStyle

object ListText {

    fun prefix(index: Int, style: ListStyle): String = when (style) {
        ListStyle.Numbers -> "${index + 1}. "
        ListStyle.Bullets -> "\u2022 "
    }

    /** Adds a prefix to every line. Numbers are always in order from 1. */
    fun render(items: List<String>, style: ListStyle): String =
        items.mapIndexed { index, item -> prefix(index, style) + item }.joinToString("\n")

    /**
     * Removes the one prefix this app draws for [style], and nothing else.
     * Numbers mode removes only "12. "; bullets mode removes only "• ".
     * A "-", a "*" or a "3." typed by the owner is text, not a prefix (E-010).
     */
    fun strip(line: String, style: ListStyle): String = when (style) {
        ListStyle.Numbers -> NUMBER_PREFIX.replace(line, "")
        ListStyle.Bullets -> BULLET_PREFIX.replace(line, "")
    }

    /** Length of the prefix at the start of a displayed line, or 0 when the line has none. */
    fun prefixLength(line: String, style: ListStyle): Int = when (style) {
        ListStyle.Numbers -> NUMBER_PREFIX.find(line)?.value?.length ?: 0
        ListStyle.Bullets -> BULLET_PREFIX.find(line)?.value?.length ?: 0
    }

    /** Turns edited display text back into plain items. Blank lines are kept as empty items. */
    fun parse(text: String, style: ListStyle): List<String> = text.split("\n").map { strip(it, style) }

    /** Splits a stored body into list items. */
    fun fromBody(body: String): List<String> = body.split("\n")

    /** Draws numbers or bullets on a stored, prefix-free body. */
    fun renderBody(body: String, style: ListStyle): String = render(fromBody(body), style)

    private val NUMBER_PREFIX = Regex("^\\d+\\. ")
    private val BULLET_PREFIX = Regex("^\u2022 ")
}
