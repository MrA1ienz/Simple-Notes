# ERRORS — every problem met, and how it was fixed

Never delete entries. Search this file before fixing a new error.

## Entry format

```
## E-001 — YYYY-MM-DD — Phase NX.Y — <short name>
- **Symptom:** exact error text or wrong behaviour.
- **Where:** command / screen / file.
- **Cause:** the real reason.
- **Fix:** what was changed (files).
- **Avoid next time:** one-line lesson.
```

---

## Known traps (check these first)

| # | Trap | What happens | Prevention |
|---|---|---|---|
| T1 | **Auto-save timing** | Text lost when the app is swiped away | Save in `ON_STOP` (lifecycle), not only on a button or in `onDestroy` |
| T2 | **Duplicate on edit** | Editing creates a second copy | Keep the note's ID/file name while editing and overwrite it |
| T3 | **Unsafe file names** | Crash or lost note when the heading has `/` `:` etc. | Turn the heading into a safe file name. Keep the real title inside the file |
| T4 | **Same heading twice** | The second note overwrites the first | Add a suffix (`Grocery (2)`) or use a unique ID as the file name |
| T5 | **Empty notes saved** | B2 fills with blank cards | Don't save when both heading and body are empty |
| T6 | **List numbering drift** | Numbers wrong after deleting/inserting lines | Renumber the whole list after every edit |
| T7 | **Share format** | Share sends nothing, or a file other apps can't open | `ACTION_SEND` with `text/plain` and `EXTRA_TEXT` |
| T8 | **Gradle / JDK mismatch** | Build fails asking for another Java | JDK 21. Set `JAVA_HOME` if needed |

---

## Error log

## E-001 — 2026-12-09 — Phase N1.1 — TextFieldValue not found
- **Symptom:** `e: WriteViewModel.kt: Unresolved reference 'TextFieldValue'` (43 errors, all from this one).
- **Where:** `./gradlew assembleDebug`, `ui/write/WriteViewModel.kt` and `WriteScreen.kt`.
- **Cause:** wrong import package. `TextFieldValue` lives in `androidx.compose.ui.text.input`, not `androidx.compose.ui.text`.
- **Fix:** changed the import in `WriteViewModel.kt` and added the same import to `WriteScreen.kt`.
- **Avoid next time:** `TextRange` is in `androidx.compose.ui.text`; `TextFieldValue` is in `androidx.compose.ui.text.input`.

## E-002 — 2026-12-09 — Phase N1.2 — findStartDestination not found
- **Symptom:** `Unresolved reference 'findStartDestination'` and `Cannot access 'var inclusive': it is private in 'NavOptionsBuilder'`.
- **Where:** `MainActivity.kt`, `goToBrowse()`.
- **Cause:** `findStartDestination` is an extension on `NavGraph.Companion`; the wrong import made the whole `popUpTo` call mis-resolve.
- **Fix:** `import androidx.navigation.NavGraph.Companion.findStartDestination`.
- **Avoid next time:** one unresolved symbol can cause a second, unrelated-looking error in the same statement.

## E-003 — 2026-12-09 — Phase N0.1 — Compose needs a newer compileSdk
- **Symptom:** `Dependency 'androidx.compose.foundation:foundation-layout-android:1.13.1' requires ... compile against version 37.1 or later ... :app is currently compiled against android-37.0.`
- **Where:** `./gradlew assembleDebug`, task `:app:checkDebugAarMetadata`.
- **Cause:** Compose BOM 2026.12.00 is built against API 37.1; the SDK only had `platforms;android-37.0`.
- **Fix:** installed `platforms;android-37.2` and added `compileSdkMinor = 2` next to `compileSdk = 37` in `app/build.gradle.kts` (targetSdk stays 37).
- **Avoid next time:** when an AAR says "compile against 37.1", install the minor platform, not just the next whole number.

## E-004 — 2026-12-09 — Phase N0.1 — sdkmanager installed nothing
- **Symptom:** `Warning: Failed to find package 'build-tools;37.1.0'` and the platform was not installed.
- **Where:** `sdkmanager "platforms;android-37.2" "build-tools;37.1.0"`.
- **Cause:** one unknown package makes sdkmanager fail the whole command, so the valid package was skipped too.
- **Fix:** installed each package in its own command. Build-tools 37.0.0 is enough for compileSdk 37.
- **Avoid next time:** run `sdkmanager --list | grep build-tools` before choosing a build-tools version.

## E-005 — 2026-12-09 — Phase N0.1 — Gradle wrapper task failed
- **Symptom:** `Directory '/tmp/wrap' does not contain a Gradle build.`
- **Where:** `gradle wrapper --gradle-version 9.9.3` in an empty folder.
- **Cause:** `wrapper` is a task of a Gradle build, and the folder had no settings file.
- **Fix:** created an empty `settings.gradle.kts`, ran `gradle wrapper` there, then copied `gradlew`, `gradlew.bat` and `gradle/wrapper/` into the project.
- **Avoid next time:** the project must have a settings file before any Gradle task runs.

## E-006 — 2026-12-09 — Phase N5.3 — Gradle daemon disappeared
- **Symptom:** `Gradle build daemon disappeared unexpectedly (it may have been killed or may have crashed)` during `testDebugUnitTest`.
- **Where:** a copy of the project used for a throwaway logic test.
- **Cause:** not enough memory: a 2 GB Gradle heap plus a 1.5 GB Kotlin daemon on a 4 GB machine.
- **Fix:** stopped the old daemons and ran again with `-Xmx1100m --no-daemon`. The real project keeps `-Xmx1536m`.
- **Avoid next time:** on a small machine, use `./gradlew --stop` before a long build and keep one build at a time.

## E-007 — 2026-12-09 — Phase N5.3 — `docs/ui/` pictures are missing
- **Symptom:** `docs/ui/` contains only `.keep`; N01–N06.png do not exist.
- **Where:** `docs/ui/`.
- **Cause:** the pictures were never added to the kit that was handed over.
- **Fix:** none possible here. Every screen was built from `docs/UI.md` plus the six Stitch HTML sheets in `refrence/`, which show the same layout. **Not a crash; the owner may still add the pictures.**
- **Avoid next time:** check `docs/ui/` before the first screen task.

## E-008 — 2026-12-09 — Review fix 1 — start destination did not resolve
- **Symptom:** possible crash at start or when the grid button is tapped: `IllegalStateException` from `findStartDestination()` (`No start destination defined via startDestinationRoute`).
- **Where:** `MainActivity.kt`: `NavHost(startDestination = "write")` and `goToBrowse()`.
- **Cause:** the write screen is registered as `write?noteId={noteId}`, so a destination named `write` does not exist. `graph.findStartDestination()` throws when it cannot find the start node.
- **Fix:** `startDestination = WRITE_ROUTE` (`"write?noteId={noteId}"`; the optional argument falls back to `null`). The graph got its own route `root` so it has a real id, and `goToBrowse()` now does `popUpTo(navController.graph.id) { inclusive = false }`. All routes are constants; `onEdit` still pops to `browse`.
- **Avoid next time:** a route with an optional argument is a different string from its own name. Use the full pattern, also in `startDestination`.

## E-009 — 2026-12-09 — Review fix 2 — editing a quick note gave it a name
- **Symptom:** a note saved with no heading (a "Quick" note, titled with its date) moved to "Named" as soon as it was opened for editing and saved, and its date title was frozen as a real title.
- **Where:** `ui/write/WriteViewModel.kt` (load), `data/notes/NoteRepository.kt` (`save` decides `named` from the heading).
- **Cause:** the loader put `note.title` — which for a quick note is only the generated date title — into the heading field. An empty heading means "unnamed", so the generated title looked like text the owner had typed.
- **Fix:** an unnamed note now loads with an **empty** heading and keeps its `createdAt`, and the empty field shows the date title as grey placeholder text (`headingPlaceholder`). `unnamed` is set from `note.named`. A note becomes named only when a heading is actually typed.
- **Avoid next time:** a value the app generates (a date title, a file name) must never be loaded into an input field, because the save code cannot tell it from user input.

## E-010 — 2026-12-09 — Review fix 3 — list mode ate the owner's own text
- **Symptom:** "-5 degrees" became "5 degrees", a line "* star" lost its star, and a bullet note reopened as "eggs" instead of "3. eggs".
- **Where:** `ui/write/ListText.kt` (`strip`), `ui/write/WriteViewModel.kt` (`ensureListRendered`).
- **Cause:** `strip` removed a number prefix **and then** a bullet prefix, and the bullet pattern also matched `-` and `*`. So text that only looked like a prefix was deleted. `ensureListRendered` also re-read the display text instead of the stored body.
- **Fix:** `strip(line, style)` now removes exactly one prefix and only for the current style: numbers = `^\d+\. `, bullets = `^• `. `ensureListRendered` draws `ListText.renderBody` from the stored, prefix-free body, once per style (`renderedStyle`). JVM checks in `app/src/test/.../ListTextTest.kt`.
- **Avoid next time:** a cleanup rule must match exactly what the app itself writes — no looser, and only for the style in use.

## E-011 — 2026-12-09 — Review fix 4 — Backspace could not delete a list item
- **Symptom:** in list mode, Backspace on an empty item (`2. `) did nothing: the number came back at once. Two items could not be joined either.
- **Where:** `ui/write/WriteViewModel.kt` (`onListBodyChange`), `ui/write/ListText.kt`.
- **Cause:** every keystroke was stripped and re-drawn, so a deleted prefix was put back immediately. The code never asked *what* the edit meant.
- **Fix:** `ListText.applyEdit(current, next, cursor, style)` returns `ListEdit(text, cursor)` and reads the change: a damaged prefix (`2.` with no space, a lone `•`, nothing left) removes the item and puts the cursor at the end of the item above; text deleted at the start of an item (or the newline before it) joins it to the item above; anything else is normal typing with renumbering. `onListBodyChange` now only calls it.
- **Avoid next time:** when the app re-draws what the owner types, read the edit first — a re-render that ignores intent undoes the owner's deletion.

## E-012 — 2026-12-09 — Review fix 5 — reopening the app showed the old note
- **Symptom:** after pressing Home and returning to the app, the note that was left was still on B1. SPEC B1 wants a new blank note every time the app opens, and the old note in B2.
- **Where:** `MainActivity.kt`, `ui/write/WriteScreen.kt`, `data/notes/NoteRepository.kt`.
- **Cause:** nothing reacted to the activity coming back from STOPPED, and the WriteViewModel stayed in the back stack entry, so its old text was simply drawn again.
- **Fix:** `onRestart()` bumps `restartSignal` (rotation never calls it). A `LaunchedEffect` then waits for `NoteRepository.awaitBackgroundSaves()` (the ON_STOP save of the note just left), bumps `noteSession`, and opens `WRITE_ROUTE` with `popUpTo(graph.id)`. The new `sessionKey` goes into the ViewModel key, so no old text can come back. `saveInBackground` now returns a `Job` and remembers it in `lastSave`.
- **Avoid next time:** a new-note screen must own a new ViewModel; and a save that runs in the background must be waitable before the screen moves on.

## E-013 — 2026-12-09 — Review fix 6 — date groups ignored the year
- **Symptom:** notes from two different years sat under one "7 DECEMBER" heading, and the group order depended on the notes in it.
- **Where:** `ui/browse/BrowseViewModel.kt` (`groups`), `data/notes/NoteFormat.kt` (`dayHeading`).
- **Cause:** notes were grouped by the drawn text "d MMMM", which has no year. Two different days with the same text became one group.
- **Fix:** `NoteFormat.dateOf()` gives the real `LocalDate`; `groups()` groups by that and sorts newest first. `dayHeading(date)` shows "TODAY", "YESTERDAY", "7 DECEMBER" for the current year, and "7 DECEMBER 2025" for any other year.
- **Avoid next time:** group by the value, not by the label. Add the year to any date label that can be older than the current year.

## E-014 — 2026-12-09 — Review fix A — Backspace on the first item added a stray "1."
- **Symptom:** in list mode, Backspace on the first item showed "1. 1. eggs" (or "• • a"). On an empty first item a second prefix appeared.
- **Where:** `ui/write/ListText.kt` (`applyEdit`).
- **Cause:** prefix damage was only handled when `lineIndex > 0`. Line 0 fell through to the typing path, where `strip()` cannot remove a damaged prefix such as "1." (no space), so the broken prefix stayed in the item and a new prefix was drawn in front of it.
- **Fix:** a one-character Backspace that hits the prefix of line 0 now goes to `firstItemPrefixHit()`. The text stays and the cursor sits right after the prefix. An empty first item is dropped and the next item moves up; if it is the only item, one empty item stays, so a list always has at least one line.
- **Avoid next time:** every rule that talks about "the line above" must also say what happens on the first line.

## E-015 — 2026-12-09 — Review fix B — a deleted selection came back
- **Symptom:** in list mode, selecting "2. bread" and pressing Delete left "1. a2. bread" (or the deleted words glued onto the item above).
- **Where:** `ui/write/ListText.kt` (`applyEdit`, `joinWithPrevious`, `removeItem`).
- **Cause:** the join/remove shortcuts fired for any deletion that started at column 0 of a later item or inside its prefix, and they rebuilt the list from the OLD items. What the owner had just deleted was never looked at.
- **Fix:** the shortcuts now run only for a one-character Backspace on a prefix, or for a deletion of newlines only. Every other deletion (a selection, a cut, a replace) is applied to the typed text and then re-read with `strip()` and redrawn, so deleted text cannot come back.
- **Avoid next time:** a shortcut that rebuilds state from the old value must check that the edit really is the one it was written for.

## E-016 — 2026-12-09 — Review fix C — rotation cleared the note after a reopen
- **Symptom:** type a note, press Home, open the app again (blank note, correct), type, then rotate the phone: the text was gone and the screen was empty.
- **Where:** `MainActivity.kt` (`noteSession`), `ui/write/WriteScreen.kt` (ViewModel key).
- **Cause:** `noteSession` was kept with plain `remember`, so it went back to 0 when the Activity was recreated (rotation, dark-mode change). The restored entry had its ViewModel under the key `write-new-1`, but the screen asked for `write-new-0`, so Compose made a new, empty ViewModel.
- **Fix:** `sessionKey` is gone. A blank note now comes from a **new back stack entry**: `startFreshNote()` pops the old entry and pushes a new one, and a new entry always has its own ViewModelStore. The key is `write-<noteId>` again, so a restored entry finds its own ViewModel and keeps the text.
- **Avoid next time:** a ViewModel key must be stable for the life of one back stack entry. To get fresh state, make a fresh entry, not a fresh key.
