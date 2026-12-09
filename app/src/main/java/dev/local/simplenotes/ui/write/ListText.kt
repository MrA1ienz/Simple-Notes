// List mode text rules: add, remove and renumber "1." / bullet prefixes, and read one edit.
// The note body is always stored without prefixes; the screen adds them for display.
package dev.local.simplenotes.ui.write

import dev.local.simplenotes.data.settings.ListStyle

/** New text and cursor after one edit in list mode. Both are ready for the text field. */
data class ListEdit(val text: String, val cursor: Int, val endList: Boolean = false)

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

    /**
     * Turns one edit in list mode into the new drawn text and the new cursor.
     *
     * Normal typing keeps every line's number or bullet, renumbered from 1. Only two kinds of
     * deletion are read as an intent (E-011, E-015):
     *  - a deletion of newlines only joins the two lines around them;
     *  - a one-character Backspace on a line's prefix removes that item, or joins it onto the
     *    item above, or (on the first line) only draws the prefix again.
     * Every other deletion — a selection, a cut, a replace — is applied to the typed text and
     * then re-read, so nothing that was deleted can come back.
     */
    fun applyEdit(current: String, next: String, cursor: Int, style: ListStyle): ListEdit {
        val oldLines = current.split("\n")
        val oldItems = oldLines.map { strip(it, style) }
        val start = commonPrefix(current, next)
        val removed = current.substring(start, current.length - commonSuffix(current, next, start))
        val inserted = next.substring(start, next.length - commonSuffix(current, next, start))

        val lineIndex = current.take(start).count { it == '\n' }
        val inLine = start - (current.lastIndexOf('\n', start - 1) + 1)
        val prefixLen = prefixLength(oldLines[lineIndex.coerceIn(0, oldLines.size - 1)], style)

        // Enter on the empty LAST item ends the list: the empty item is dropped (E-021).
        if (removed.isEmpty() && inserted == "\n" && lineIndex == oldItems.size - 1 &&
            oldItems[lineIndex].isEmpty() && inLine == oldLines[lineIndex].length
        ) {
            val kept = oldItems.dropLast(1)
            val plain = if (kept.isEmpty()) "" else kept.joinToString("\n") + "\n"
            return ListEdit(plain, plain.length, endList = true)
        }

        // A newline inserted at column 0 of a later line is really the Enter typed at the END of
        // the line above (the diff cannot tell the two apart). It is not "inside a prefix", so
        // it goes to the typing path below, which uses the real cursor (E-032).
        val enterAtEndOfLineAbove = inLine == 0 && lineIndex > 0 && inserted.startsWith("\n")

        // Text typed inside a prefix ("1" | ". a") is moved to just after the prefix (E-022).
        // This includes Enter: the newline goes after the prefix, so no prefix is split (E-025).
        if (removed.isEmpty() && inserted.isNotEmpty() && inLine < prefixLen && !enterAtEndOfLineAbove) {
            val at = start - inLine + prefixLen
            val moved = current.substring(0, at) + inserted + current.substring(at)
            val movedItems = moved.split("\n").map { strip(it, style) }
            return ListEdit(render(movedItems, style), cursorInRendered(movedItems, moved, at + inserted.length, style))
        }

        if (removed.isNotEmpty() && inserted.isEmpty()) {
            val singleBackspace = removed.length == 1
            if (removed.all { it == '\n' } && lineIndex < oldItems.size - 1) {
                // The newline between two lines went: join the two items (drop the second prefix).
                return joinWithPrevious(oldItems, lineIndex + 1, style)
            }
            if (singleBackspace && inLine < prefixLen) {
                // The prefix of this line was hit: an empty item goes away, a full one joins above.
                return when {
                    lineIndex == 0 -> firstItemPrefixHit(oldItems, style)
                    oldItems[lineIndex].isEmpty() -> removeItem(oldItems, lineIndex, style)
                    else -> joinWithPrevious(oldItems, lineIndex, style)
                }
            }
        }

        // A selection, a cut or a replace whose edge sits INSIDE a drawn prefix: widen that edge
        // to the end of the prefix, so no piece of a prefix ("2", ". ") is left behind as note
        // text (E-033). A start inside a prefix keeps that prefix; an end inside one removes it.
        if (removed.isNotEmpty()) {
            val oldEnd = start + removed.length
            val from = afterPrefixIfInside(current, oldLines, start, style)
            val to = maxOf(afterPrefixIfInside(current, oldLines, oldEnd, style), from)
            if (from != start || to != oldEnd) {
                val typed = current.substring(0, from) + inserted + current.substring(to)
                val typedItems = typed.split("\n").map { strip(it, style) }
                return ListEdit(render(typedItems, style), cursorInRendered(typedItems, typed, from + inserted.length, style))
            }
        }

        // Typing, a selection, a cut or a replace: take the typed text as it is, then redraw the
        // prefixes. Never rebuild from the old items here, or deleted text comes back (E-015).
        val items = next.split("\n").map { strip(it, style) }
        return ListEdit(render(items, style), cursorInRendered(items, next, cursor, style))
    }

    /**
     * [offset] in [current], moved to just after its line's prefix when it falls strictly inside
     * that prefix (after its first character, before its end). Any other offset is returned as is.
     */
    private fun afterPrefixIfInside(current: String, lines: List<String>, offset: Int, style: ListStyle): Int {
        val lineStart = current.lastIndexOf('\n', offset - 1) + 1
        val line = lines[current.take(offset).count { it == '\n' }.coerceIn(0, lines.size - 1)]
        val col = offset - lineStart
        val len = prefixLength(line, style)
        return if (col in 1 until len) lineStart + len else offset
    }

    /** Where a cursor in the typed text belongs in the redrawn text. */
    private fun cursorInRendered(
        items: List<String>,
        typed: String,
        cursor: Int,
        style: ListStyle,
    ): Int {
        val safe = cursor.coerceIn(0, typed.length)
        val lineIndex = typed.take(safe).count { it == '\n' }
        val lineStart = typed.lastIndexOf('\n', safe - 1) + 1
        val line = typed.split("\n").getOrElse(lineIndex) { "" }
        val inItem = (safe - lineStart - prefixLength(line, style)).coerceAtLeast(0)
        return positionOf(items, style, lineIndex, inItem)
    }

    /** Offset of [offset] characters into item [index], measured in the drawn text. */
    private fun positionOf(items: List<String>, style: ListStyle, index: Int, offset: Int): Int {
        if (items.isEmpty()) return 0
        val line = index.coerceIn(0, items.size - 1)
        var pos = 0
        for (i in 0 until line) pos += prefix(i, style).length + items[i].length + 1
        return pos + prefix(line, style).length + offset.coerceIn(0, items[line].length)
    }

    /**
     * Backspace hit the prefix of the FIRST item. Nothing is above it, so the text stays and
     * only the prefix is drawn again (E-014). An empty first item is dropped, unless it is the
     * only item: then one empty item stays, so a list always has at least one line.
     */
    private fun firstItemPrefixHit(items: List<String>, style: ListStyle): ListEdit {
        if (items[0].isNotEmpty()) {
            return ListEdit(render(items, style), positionOf(items, style, 0, 0))
        }
        val left = items.drop(1).ifEmpty { listOf("") }
        return ListEdit(render(left, style), positionOf(left, style, 0, 0))
    }

    /** Joins item [index] onto item [index] - 1; the cursor stays at the join. */
    private fun joinWithPrevious(items: List<String>, index: Int, style: ListStyle): ListEdit {
        val joined = items.toMutableList()
        val above = joined[index - 1]
        joined[index - 1] = above + joined[index]
        joined.removeAt(index)
        return ListEdit(render(joined, style), positionOf(joined, style, index - 1, above.length))
    }

    /** Drops one item and puts the cursor at the end of the item above it. */
    private fun removeItem(items: List<String>, index: Int, style: ListStyle): ListEdit {
        val left = items.toMutableList()
        left.removeAt(index)
        if (left.isEmpty()) left.add("")
        val line = (index - 1).coerceIn(0, left.size - 1)
        return ListEdit(render(left, style), positionOf(left, style, line, left[line].length))
    }

    private fun commonPrefix(current: String, next: String): Int {
        var i = 0
        while (i < current.length && i < next.length && current[i] == next[i]) i++
        return i
    }

    private fun commonSuffix(current: String, next: String, from: Int): Int {
        var end = 0
        while (end < current.length - from && end < next.length - from &&
            current[current.length - 1 - end] == next[next.length - 1 - end]
        ) end++
        return end
    }

    private val NUMBER_PREFIX = Regex("^\\d+\\. ")
    private val BULLET_PREFIX = Regex("^\u2022 ")
}
