// Note file format (v1, locked after Phase N1):
//   SN1
//   title: <real title, one line>
//   created: <epoch millis>
//   modified: <epoch millis>
//   named: 0|1
//   list: 0|1
//   --
//   <body, plain text, one line per list item>
// Older/unknown files without the SN1 header are still readable: the whole file
// becomes the body and the title comes from the file name.
package dev.local.simplenotes.data.notes

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object NoteFormat {
    const val MAGIC = "SN1"
    const val SEPARATOR = "--"

    private val titleFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale.ENGLISH)
    private val dayFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)
    private val dayWithYearFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)

    fun encode(note: Note): String = buildString {
        append(MAGIC).append('\n')
        append("title: ").append(singleLine(note.title)).append('\n')
        append("created: ").append(note.createdAt).append('\n')
        append("modified: ").append(note.modifiedAt).append('\n')
        append("named: ").append(if (note.named) 1 else 0).append('\n')
        append("list: ").append(if (note.isList) 1 else 0).append('\n')
        append(SEPARATOR).append('\n')
        append(note.body)
    }

    /** Reads a note. Never throws: a broken header falls back to plain text. */
    fun decode(id: String, raw: String, fileModified: Long): Note {
        val lines = raw.split("\n")
        if (lines.firstOrNull()?.trim() != MAGIC) {
            val title = titleFromFileName(id)
            return Note(
                id = id,
                title = title,
                body = raw,
                createdAt = fileModified,
                modifiedAt = fileModified,
                named = title.isNotBlank(),
                isList = false,
            )
        }
        var title = ""
        var created = fileModified
        var modified = fileModified
        var named = true
        var isList = false
        var bodyStart = lines.size
        for (i in 1 until lines.size) {
            val line = lines[i]
            if (line.trim() == SEPARATOR) {
                bodyStart = i + 1
                break
            }
            val key = line.substringBefore(':', "").trim()
            val value = line.substringAfter(':', "").trim()
            when (key) {
                "title" -> title = value
                "created" -> created = value.toLongOrNull() ?: created
                "modified" -> modified = value.toLongOrNull() ?: modified
                "named" -> named = value == "1"
                "list" -> isList = value == "1"
            }
        }
        val body = if (bodyStart >= lines.size) "" else lines.subList(bodyStart, lines.size).joinToString("\n")
        return Note(
            id = id,
            title = title,
            body = body,
            createdAt = created,
            modifiedAt = modified,
            named = named,
            isList = isList,
        )
    }

    fun singleLine(text: String): String = text.replace("\n", " ").replace("\r", " ").trim()

    /** Name used when the heading is empty, for example "9 December, 10:42". */
    fun defaultTitle(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(titleFormatter)

    /** Timestamp shown on B4, for example "9 December, 10:42". */
    fun fullDate(epochMillis: Long): String = defaultTitle(epochMillis)

    /** The calendar day of a note. Grouping uses this, not the drawn text (E-013). */
    fun dateOf(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()

    /** Heading for B2 groups: "TODAY", "YESTERDAY", "7 DECEMBER" or "7 DECEMBER 2025". */
    fun dayHeading(epochMillis: Long, today: LocalDate = LocalDate.now()): String =
        dayHeading(dateOf(epochMillis), today)

    fun dayHeading(date: LocalDate, today: LocalDate = LocalDate.now()): String = when {
        date == today -> "TODAY"
        date == today.minusDays(1) -> "YESTERDAY"
        date.year == today.year -> date.format(dayFormatter).uppercase(Locale.ENGLISH)
        else -> date.format(dayWithYearFormatter).uppercase(Locale.ENGLISH)
    }

    fun titleFromFileName(id: String): String =
        id.substringBeforeLast('.').substringBeforeLast('-').replace('_', ' ').trim()

    @Suppress("unused")
    private fun stamp(epochMillis: Long): LocalDateTime =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDateTime()
}
