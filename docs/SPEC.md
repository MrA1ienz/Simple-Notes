# SPEC — SimpleNotes (final, agreed with owner)

A minimal notes app for personal use. Separate from the launcher. No extras ("no bloat").

## B1 — Write (main screen)
- **Opens to a new blank note every time**, including when the app is reopened.
- **Heading** at the top, separated from the body by a line. The heading becomes the note's name.
- No heading → the note is named with its **time and date**, and is treated as "unnamed."
- Buttons: **Save**, **go to B2** (left), **List / B3** (top right).
- **Auto-save** when the user leaves: swiping the app away, switching to B2, Home, etc. An empty note is not saved.
- Editing an existing note (from B4 → Edit) saves back to the **same** note, not a new copy.

## B3 — List button (on B1)
- Tap → the **whole note** becomes a list. Every line starts with a number (`1.` `2.` …) or a bullet (`•`), as chosen in settings.
- Pressing Enter starts the next item automatically (1 → 2). Text can't be written on a line without its number/bullet.
- Tap again → back to normal text (the numbers/bullets are removed).
- Works like a Markdown list, but done for the user.

## B2 — Saved notes
- Grid of cards: note name + a short preview. Tap → B4.
- **Grouped under date headings, newest to oldest.**
- A **switch at the top**: named notes (e.g. "Grocery") ⇄ unnamed notes (date-named quick thoughts).
- **Press and hold a card** → Rename / Delete (with a confirm step for Delete).
- **Settings** button (top right).
- No search.

## B4 — Read
- Read-only view of the note.
- 3 buttons:
  1. **Back to B2**
  2. **Edit**: opens the note in B1
  3. **Share**: Android's normal share menu, sending the note as plain text

## Settings
- Theme: **AMOLED (pure black, default)** / Dark (dark grey) / Light.
- List style: **numbers (1.)** or **bullets (•)**.

## Storage
- Each note is one **plain text file** in the app's private storage (`filesDir/notes/`), on the phone only.
- The file name is a safe version of the heading. The real title, the created time and the "named / unnamed" flag must be kept reliably (e.g. in the first line or a small header) so renaming and date grouping work.
- Nothing ever leaves the phone except through Share.

## Look and feel
- Defined in `docs/UI.md`: same pure-monochrome look as FocusLauncher, Inter font. Reference screens in `docs/ui/`.
