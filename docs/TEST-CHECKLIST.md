# TEST CHECKLIST — SimpleNotes (phone test)

Do these in order, on the phone. Tick a box only when the "See" part really happens.
If something fails, write down the step number and what you saw.

**Before you start**
1. Connect the phone by USB and accept the "Allow USB debugging" prompt.
2. On the laptop, in `~/AndroidProjects/SimpleNotes`, run `./gradlew installDebug`.
3. Open the **SimpleNotes** app.

> Nothing here has been tested yet. This list is the test.

---

## Phase N0 — Hello phone

- [ ] **N0.1 App installs and opens**
  Tap the SimpleNotes icon on the home screen or in the app list.
  **See:** the screen is pure black with a small "Saved notes" (grid) icon at the top left and a list icon at the top right, a grey "Title" line, a hairline, a grey "Write something" line, and a white **Save** button at the bottom right. It does not crash.

---

## Phase N1 — Write and save (B1)

- [ ] **N1.1 A note is written to a file**
  Type a title `First note`, tap the body, type `Hello`, tap **Save**.
  **See:** you land on the saved-notes screen and a card titled "First note" shows "Hello".
- [ ] **N1.2 B1 looks right**
  Open the app again.
  **See:** title in Inter Medium ~22sp, a 1dp grey line under it, body at 16sp with room between lines, Save button white with black text, everything else monochrome (no colour anywhere).
- [ ] **N1.3 A note with no heading gets a date name**
  Leave the title empty, type `quick thought`, tap **Save**.
  **See:** the card is named like `9 December, 14:05` (today's date and time). Switch B2 to **Quick** (see N2.3) and the note is there; it is not in **Named**.
- [ ] **N1.4 Auto-save, empty notes, fresh start** (this is the "Done when" test)
  1. Type title `Auto`, body `saved on leave`, then press Home (do not tap Save).
  2. Open the app again, tap the grid icon, and look at the list.
     **See:** the "Auto" card is there with "saved on leave".
  3. Close the app from the recent-apps screen (swipe it away). Open it again. Open the list.
     **See:** "Auto" is still there and unchanged.
  4. **Restart the phone**, open SimpleNotes, open the list.
     **See:** every note is still there.
  5. Open the app, touch nothing, press Back.
     **See:** no new blank card appears in the list (empty notes are not saved).
  6. Open the app once more.
     **See:** the screen is blank again, not the last note.

---

## Phase N2 — Saved notes (B2)

Make these five notes first (title / body), so the groups can be checked:
`Grocery` / `1. Milk` · `Morning pages` / `Quiet start` · `Book list` / `1. Deep Work` · `Weekend trip` / `Train at 08:15` · and one with **no title**, body `no title here`.

- [ ] **N2.1 Cards show name and preview**
  Tap the grid icon on B1.
  **See:** two cards per row, each with the note name and up to 3 lines of the body. Cards are #121212 with a thin grey border, 16dp corners.
- [ ] **N2.2 Date headings, newest first**
  Look at the list.
  **See:** one heading above each group: **TODAY**, then **YESTERDAY**, then an older date like **7 DECEMBER**. Newest groups are on top; inside a group, newest notes are first.
- [ ] **N2.3 Named ⇄ Quick switch**
  Tap **Quick** at the top left, then **Named**.
  **See:** Quick shows only the untitled note (the date-named one); Named shows the four titled notes. The selected pill is white with black text.
- [ ] **N2.4 Long press → Rename / Delete**
  1. Press and hold the `Grocery` card.
     **See:** a small panel with **Rename**, **Delete** (bold, still white) and **Cancel**.
  2. Tap **Rename**, clear the text, type `Shopping`, tap **Save**.
     **See:** the card is now called "Shopping" with the same body. No second copy appears.
  3. Press and hold a note, tap **Delete**.
     **See:** a confirm panel "Delete note?" with **Delete** and **Cancel**. Tap **Cancel** first — the note is still there. Repeat and tap **Delete** — the card disappears and stays gone after going back and forward.
  **Done when:** the five test notes appear in the right groups and rename/delete work.

---

## Phase N3 — Read and share (B4)

- [ ] **N3.1 Read-only view**
  Tap the `Shopping` card.
  **See:** back arrow (left), pencil (right), the title, the date like `9 December, 10:42` in grey, a hairline, the body, and a centred outlined **Share** button. The text cannot be edited here.
- [ ] **N3.2 Back, Edit, Share**
  1. Tap the back arrow.
     **See:** you are back on the note list.
  2. Open the note again, tap the pencil, change the body to `Milk and eggs`, tap **Save**.
     **See:** you return to the list and there is **one** card, not two, with the new body. **This is the "no duplicate on edit" check.**
  3. Open the note and tap **Share**.
     **See:** the Android share menu opens (Messages, Gmail, Copy, etc.) and the shared text is the title plus the note body as plain text.
  **Done when:** editing does not create a duplicate and Share opens the Android share menu.

---

## Phase N4 — List mode (B3)

- [ ] **N4.1 Whole note becomes a list, and back**
  1. On B1 type title `List test`, body `Milk` (one line). Tap the list icon at the top right.
     **See:** the line becomes `1. Milk`, with the "1." in grey and the text in white. The list icon turns into a filled white circle.
  2. Tap the list icon again.
     **See:** the number is gone and the body is plain `Milk`. The circle is empty again.
- [ ] **N4.2 Enter continues numbering, delete renumbers** (this is the "Done when" test)
  1. With list mode on and `1. Milk`, put the cursor at the end and press Enter, type `Eggs`, Enter, type `Bread`.
     **See:** `1. Milk`, `2. Eggs`, `3. Bread`.
  2. Delete the whole second line (`2. Eggs`) with backspace.
     **See:** the remaining lines are `1. Milk` and `2. Bread` — the numbers are correct again, not `1.` and `3.`.
  3. Try to remove the `1.` in front of a line.
     **See:** it comes straight back; a line can never lose its number.
  4. Tap Save, open the note, tap the pencil.
     **See:** the note still opens in list mode with numbers in front of every line.
  **Done when:** a 3-item list works in both directions and numbering stays correct after deleting a line.

---

## Phase N5 — Settings + polish

- [ ] **N5.1 Theme**
  Open the list, tap the gear (top right), tap **Dark**, then **Light**, then **AMOLED**.
  **See:** Dark = dark grey background (#121212), Light = white background with black text, AMOLED = pure black. Panels change with the theme. No colour anywhere, including Delete.
- [ ] **N5.2 List style**
  In Settings tap **• Bullets**, go back, open a note in list mode (or make a new one and tap the list icon).
  **See:** dots instead of numbers. Tap **1. Numbers** and check again — numbers are back. The saved-notes cards in a list note also show the chosen style.
- [ ] **N5.3 Choices survive a restart; screens match the guide**
  1. Set the theme to **Dark** and the list style to **Bullets**. Swipe the app away and open it again, then open Settings.
     **See:** Dark and Bullets are still selected.
  2. Check each screen against `docs/UI.md`: 24dp side padding, 8dp spacing, 16dp card corners, 14dp button corners, hairline borders, Inter font, grey secondary text, no colour, no shadows.
     **See:** no screen shows a colour, a gradient or a shadow. Touch targets are at least 48dp.
     Note: `docs/ui/` has no N01–N06 pictures, so there is nothing to compare the screens with beyond `refrence/` and `docs/UI.md`.
  **Done when:** choices survive a restart, and a week of daily use passes with no lost notes (keep using it for a week before ticking the last part).

---

## The five checks the owner asked for

| Check | Where it is |
|---|---|
| A note survives swiping the app away | N1.4, step 3 |
| Empty notes are not saved | N1.4, step 5 |
| Editing a note does not create a duplicate | N3.2, step 2 |
| Share opens the Android share menu | N3.2, step 3 |
| Numbered lists stay correct after deleting a line | N4.2, step 2 |

## If a test fails
Note the step number, what you tapped and what you saw. Then paste it to the AI with:
"Test N4.2 failed: <what happened>." Do not tick that box.
