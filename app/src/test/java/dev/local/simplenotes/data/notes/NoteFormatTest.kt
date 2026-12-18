// NoteFormatTest - round-trip and fallback checks for the SN1 note file format.
package dev.local.simplenotes.data.notes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteFormatTest {

    private fun note(body: String, title: String = "Shopping: milk") = Note(
        id = "a.txt", title = title, body = body, createdAt = 1000L, modifiedAt = 2000L,
        named = true, isList = true,
    )

    @Test fun roundTripKeepsEverything() {
        val n = note("one\ntwo\n--\nthree\n")
        val back = NoteFormat.decode("a.txt", NoteFormat.encode(n), 0L)
        assertEquals(n, back)
    }

    @Test fun emptyBodySurvives() {
        val back = NoteFormat.decode("a.txt", NoteFormat.encode(note("")), 0L)
        assertEquals("", back.body)
    }

    @Test fun titleWithColonKeepsColon() {
        val back = NoteFormat.decode("a.txt", NoteFormat.encode(note("x")), 0L)
        assertEquals("Shopping: milk", back.title)
    }

    @Test fun fileWithoutHeaderBecomesBody() {
        val back = NoteFormat.decode("My_note-abc.txt", "just text", 5L)
        assertEquals("just text", back.body)
        assertEquals("My note", back.title)
        assertEquals(5L, back.createdAt)
        assertFalse(back.isList)
    }

    @Test fun singleLineRemovesNewlines() {
        assertEquals("a b c", NoteFormat.singleLine(" a\nb\r\nc "))
        assertTrue(NoteFormat.singleLine("\n").isEmpty())
    }
}
