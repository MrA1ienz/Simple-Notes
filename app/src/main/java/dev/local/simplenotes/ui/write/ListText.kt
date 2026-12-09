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

    /** Removes a leading "12. " or "• " so the body stays plain. */
    fun strip(line: String): String {
        val withoutNumber = NUMBER_PREFIX.replace(line, "")
        return BULLET_PREFIX.replace(withoutNumber, "")
    }

    /** Turns edited display text back into plain items. Blank lines are kept as empty items. */
    fun parse(text: String, style: ListStyle): List<String> = text.split("\n").map { strip(it) }

    /** Splits a stored body into list items. */
    fun fromBody(body: String): List<String> = body.split("\n")

    fun renderBody(body: String, style: ListStyle): String = render(fromBody(body), style)

    private val NUMBER_PREFIX = Regex("^\\d{1,4}\\.\\s?")
    private val BULLET_PREFIX = Regex("^[\\u2022\\-*]\\s?")
}
