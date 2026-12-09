// JVM checks for the list rules: only this app's own prefix is removed, the owner's text stays.
// Run with: ./gradlew testDebugUnitTest
package dev.local.simplenotes.ui.write

import dev.local.simplenotes.data.settings.ListStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class ListTextTest {

    // ---------- Fix 3: strip removes only the current style's prefix ----------

    @Test
    fun numbersModeKeepsMinusText() {
        assertEquals("-5 degrees", ListText.strip("1. -5 degrees", ListStyle.Numbers))
    }

    @Test
    fun bulletsModeKeepsStarText() {
        assertEquals("* star", ListText.strip("\u2022 * star", ListStyle.Bullets))
    }

    @Test
    fun bulletsModeKeepsNumberText() {
        assertEquals("3. eggs", ListText.strip("\u2022 3. eggs", ListStyle.Bullets))
    }

    @Test
    fun numbersModeKeepsBulletText() {
        assertEquals("\u2022 dot", ListText.strip("1. \u2022 dot", ListStyle.Numbers))
    }

    @Test
    fun emptyItemIsKept() {
        assertEquals(listOf("a", "", "c"), ListText.parse("1. a\n2. \n3. c", ListStyle.Numbers))
        assertEquals("1. a\n2. \n3. c", ListText.renderBody("a\n\nc", ListStyle.Numbers))
    }

    @Test
    fun storedBodyIsNotChangedByRenderingAndParsing() {
        val body = "-5 degrees\n* star\n3. eggs\n\u2022 dot\n"
        val drawn = ListText.renderBody(body, ListStyle.Bullets)
        assertEquals(body, ListText.parse(drawn, ListStyle.Bullets).joinToString("\n"))
    }

    // ---------- Fix 4: Backspace on an item ----------

    @Test
    fun backspaceOnEmptyLastItemRemovesIt() {
        val drawn = ListText.renderBody("a\n", ListStyle.Numbers) // "1. a\n2. "
        val edit = ListText.applyEdit(drawn, "1. a\n2.", cursor = 6, style = ListStyle.Numbers)
        assertEquals("1. a", edit.text)
        assertEquals(4, edit.cursor)
    }

    @Test
    fun backspaceOnEmptyMiddleItemRemovesIt() {
        val drawn = ListText.renderBody("a\n\nc", ListStyle.Numbers) // "1. a\n2. \n3. c"
        val edit = ListText.applyEdit(drawn, "1. a\n2.\n3. c", cursor = 7, style = ListStyle.Numbers)
        assertEquals("1. a\n2. c", edit.text)
        assertEquals(4, edit.cursor)
        assertEquals("a\nc", ListText.parse(edit.text, ListStyle.Numbers).joinToString("\n"))
    }

    @Test
    fun backspaceAtStartOfItemMergesBothItems() {
        val drawn = ListText.renderBody("a\nb", ListStyle.Numbers) // "1. a\n2. b"
        val edit = ListText.applyEdit(drawn, "1. a\n2.b", cursor = 7, style = ListStyle.Numbers)
        assertEquals("1. ab", edit.text)
        assertEquals(4, edit.cursor)
    }

    @Test
    fun backspaceBeforeThePrefixJoinsTheLineAbove() {
        val drawn = ListText.renderBody("a\nb", ListStyle.Numbers) // "1. a\n2. b"
        val edit = ListText.applyEdit(drawn, "1. a2. b", cursor = 5, style = ListStyle.Numbers)
        assertEquals("1. ab", edit.text)
        assertEquals(4, edit.cursor)
    }

    @Test
    fun typingKeepsThePrefixAndTheCursor() {
        val edit = ListText.applyEdit("1. a", "1. ab", cursor = 5, style = ListStyle.Numbers)
        assertEquals("1. ab", edit.text)
        assertEquals(5, edit.cursor)
    }

    @Test
    fun enterStartsANewItem() {
        val edit = ListText.applyEdit("1. a", "1. a\n", cursor = 5, style = ListStyle.Numbers)
        assertEquals("1. a\n2. ", edit.text)
        assertEquals(8, edit.cursor)
    }

    @Test
    fun backspaceOnEmptyBulletItemRemovesIt() {
        val drawn = ListText.renderBody("a\n", ListStyle.Bullets) // "• a\n• "
        val edit = ListText.applyEdit(drawn, "• a\n•", cursor = 5, style = ListStyle.Bullets)
        assertEquals("• a", edit.text)
        assertEquals(3, edit.cursor)
    }

    // ---------- Fix A: Backspace on the FIRST item ----------

    @Test
    fun backspaceOnTheOnlyEmptyItemKeepsOneEmptyItem() {
        val edit = ListText.applyEdit("1. ", "1.", cursor = 2, style = ListStyle.Numbers)
        assertEquals("1. ", edit.text)
        assertEquals(3, edit.cursor)
    }

    @Test
    fun backspaceOnTheFirstItemKeepsItsText() {
        val edit = ListText.applyEdit("1. eggs", "1.eggs", cursor = 2, style = ListStyle.Numbers)
        assertEquals("1. eggs", edit.text)
        assertEquals(3, edit.cursor)
    }

    @Test
    fun backspaceOnTheFirstBulletItemKeepsItsText() {
        val edit = ListText.applyEdit("\u2022 a", "\u2022a", cursor = 1, style = ListStyle.Bullets)
        assertEquals("\u2022 a", edit.text)
        assertEquals(2, edit.cursor)
    }

    @Test
    fun backspaceOnAnEmptyFirstItemDropsIt() {
        val edit = ListText.applyEdit("1. \n2. b", "1.\n2. b", cursor = 2, style = ListStyle.Numbers)
        assertEquals("1. b", edit.text)
        assertEquals(3, edit.cursor)
    }

    // ---------- Fix B: a deleted selection stays deleted ----------

    @Test
    fun deletingAWholeItemLeavesAnEmptyItem() {
        val current = ListText.renderBody("a\nbread", ListStyle.Numbers) // "1. a\n2. bread"
        val edit = ListText.applyEdit(current, "1. a\n", cursor = 5, style = ListStyle.Numbers)
        assertEquals("1. a\n2. ", edit.text)
        assertEquals(8, edit.cursor)
    }

    @Test
    fun deletingCharactersInsideAnItemKeepsTheRest() {
        val edit = ListText.applyEdit("1. bread", "1. brd", cursor = 6, style = ListStyle.Numbers)
        assertEquals("1. brd", edit.text)
        assertEquals(6, edit.cursor)
    }

    @Test
    fun deletingASelectionAcrossTwoItemsDoesNotBringTextBack() {
        val current = ListText.renderBody("a\nb", ListStyle.Numbers) // "1. a\n2. b"
        val edit = ListText.applyEdit(current, "1. ", cursor = 3, style = ListStyle.Numbers)
        assertEquals("1. ", edit.text)
        assertEquals(3, edit.cursor)
    }

    @Test
    fun deletingASelectionAcrossTwoItemsKeepsTheTextThatIsLeft() {
        val current = ListText.renderBody("ab\ncd", ListStyle.Numbers) // "1. ab\n2. cd"
        val edit = ListText.applyEdit(current, "1. ad", cursor = 4, style = ListStyle.Numbers)
        assertEquals("1. ad", edit.text)
        assertEquals(4, edit.cursor)
    }

    // ---------- Fix 3: strip needs the whole prefix ----------

    @Test
    fun stripNeedsTheFullPrefixWithItsSpace() {
        // A number with no space after the dot is not our prefix, so nothing is removed.
        assertEquals("2.eggs", ListText.strip("2.eggs", ListStyle.Numbers))
        assertEquals("-5", ListText.strip("-5", ListStyle.Numbers))
        assertEquals("* star", ListText.strip("* star", ListStyle.Bullets))
    }

    // ---------- E-021: Enter on an empty last item ends the list ----------

    @Test
    fun enterOnEmptyLastItemEndsTheList() {
        val edit = ListText.applyEdit("1. a\n2. ", "1. a\n2. \n", cursor = 9, style = ListStyle.Numbers)
        assertEquals(true, edit.endList)
        assertEquals("a\n", edit.text)
        assertEquals(2, edit.cursor)
    }

    @Test
    fun enterOnTheOnlyEmptyItemEndsTheListWithNoText() {
        val edit = ListText.applyEdit("\u2022 ", "\u2022 \n", cursor = 3, style = ListStyle.Bullets)
        assertEquals(true, edit.endList)
        assertEquals("", edit.text)
    }

    @Test
    fun enterOnAnEmptyMiddleItemStaysInTheList() {
        val edit = ListText.applyEdit("1. a\n2. \n3. c", "1. a\n2. \n\n3. c", cursor = 9, style = ListStyle.Numbers)
        assertEquals(false, edit.endList)
        assertEquals("1. a\n2. \n3. \n4. c", edit.text)
    }

    @Test
    fun enterAtTheEndOfAnItemBeforeAnEmptyLastItemStaysInTheList() {
        val edit = ListText.applyEdit("1. a\n2. ", "1. a\n\n2. ", cursor = 5, style = ListStyle.Numbers)
        assertEquals(false, edit.endList)
        assertEquals("1. a\n2. \n3. ", edit.text)
    }

    // ---------- E-022: typing inside a prefix goes after the prefix ----------

    @Test
    fun typingBeforeThePrefixGoesAfterIt() {
        val edit = ListText.applyEdit("1. a", "x1. a", cursor = 1, style = ListStyle.Numbers)
        assertEquals("1. xa", edit.text)
        assertEquals(4, edit.cursor)
    }

    @Test
    fun typingInTheMiddleOfThePrefixGoesAfterIt() {
        val edit = ListText.applyEdit("1. a\n2. b", "1. a\n2x. b", cursor = 7, style = ListStyle.Numbers)
        assertEquals("1. a\n2. xb", edit.text)
        assertEquals(9, edit.cursor)
    }

    @Test
    fun enterAtTheStartOfAnItemStillSplitsIt() {
        val edit = ListText.applyEdit("1. a", "\n1. a", cursor = 1, style = ListStyle.Numbers)
        assertEquals("1. \n2. a", edit.text)
    }

    // ---------- E-025: Enter inside a prefix does not split the prefix ----------

    @Test
    fun enterInsideThePrefixKeepsThePrefixWhole() {
        val edit = ListText.applyEdit("1. a", "1\n. a", cursor = 2, style = ListStyle.Numbers)
        assertEquals("1. \n2. a", edit.text)
        assertEquals(7, edit.cursor)
    }

    // ---------- E-032: Enter at the end of a middle item puts the cursor in the new item ----------

    @Test
    fun enterAtTheEndOfAMiddleItemPutsTheCursorInTheNewItem() {
        val edit = ListText.applyEdit("1. a\n2. b", "1. a\n\n2. b", cursor = 5, style = ListStyle.Numbers)
        assertEquals("1. a\n2. \n3. b", edit.text)
        assertEquals(8, edit.cursor) // right after "2. "
    }

    @Test
    fun enterOnAnEmptyMiddleItemPutsTheCursorInTheNewItem() {
        val edit = ListText.applyEdit("1. a\n2. \n3. c", "1. a\n2. \n\n3. c", cursor = 9, style = ListStyle.Numbers)
        assertEquals("1. a\n2. \n3. \n4. c", edit.text)
        assertEquals(12, edit.cursor) // right after "3. "
    }

    @Test
    fun enterAtTheEndOfAMiddleBulletItemPutsTheCursorInTheNewItem() {
        val edit = ListText.applyEdit("• a\n• b", "• a\n\n• b", cursor = 4, style = ListStyle.Bullets)
        assertEquals("• a\n• \n• b", edit.text)
        assertEquals(6, edit.cursor)
    }

    // ---------- E-033: a selection edge inside a prefix leaves no prefix pieces ----------

    @Test
    fun selectionEndingInsideTheNextPrefixJoinsTheItemsCleanly() {
        // "1. ab / 2. cd": select "b\n2" and delete.
        val edit = ListText.applyEdit("1. ab\n2. cd", "1. a. cd", cursor = 4, style = ListStyle.Numbers)
        assertEquals("1. acd", edit.text)
        assertEquals(4, edit.cursor)
    }

    @Test
    fun selectionStartingInsideAPrefixKeepsThatPrefix() {
        // "1. a / 2. bc": select ". b" and delete.
        val edit = ListText.applyEdit("1. a\n2. bc", "1. a\n2c", cursor = 6, style = ListStyle.Numbers)
        assertEquals("1. a\n2. c", edit.text)
        assertEquals(8, edit.cursor)
    }

    @Test
    fun replacingASelectionThatEndsInsideAPrefix() {
        // "1. ab / 2. cd": select "b\n2" and type "x".
        val edit = ListText.applyEdit("1. ab\n2. cd", "1. ax. cd", cursor = 5, style = ListStyle.Numbers)
        assertEquals("1. axcd", edit.text)
        assertEquals(5, edit.cursor)
    }
}
