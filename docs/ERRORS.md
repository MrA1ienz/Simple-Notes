# ERRORS — every problem met, and how it was fixed

Never delete entries. Search this file before fixing a new error.

## E-ENV-01 (2026-12-12): sandbox build environment — JRE without javac, Maven Central 429, OOM with two JVMs
- **Error:** on the new sandbox: (a) only a JRE was installed, Gradle failed with "does not provide the required capabilities: [JAVA_COMPILER]"; (b) Maven Central answered HTTP 429 (rate limit) for some artifacts, making dependency resolution fail intermittently ("was not found in any of the following sources" on the first look); (c) running two builds at once (or release after debug with daemons alive) had the OOM killer take the Gradle daemon at ~1.2 GB RSS on a 4 GB host.
- **Fix:** (a) full Temurin JDK 21 at `/home/z/jdk`, builds run with `JAVA_HOME=/home/z/jdk`; (b) retry `./gradlew` until artifacts are cached (failures are transient; the Gradle cache makes later runs immune); (c) run one build at a time with `JAVA_HOME=/home/z/jdk ./gradlew ... -Dorg.gradle.jvmargs="-Xmx1100m -XX:MaxMetaspaceSize=384m" -Dkotlin.compiler.execution.strategy=in-process -Dorg.gradle.workers.max=1` (CLI -D overrides this repo's gradle.properties on this machine only) and `./gradlew --stop` first if daemons are left over.
- **Avoid next time:** these are machine problems, not app problems — on the owner's laptop with a real JDK none of this applies. local.properties / keystore.properties are machine-specific and already gitignored.

## E-A-01 (2026-12-11): Pasted CRLF title got a double space
- **Symptom:** a title containing "\r\n" (pasted from Windows text) was stored as "a  b" (two spaces).
- **Cause:** `NoteFormat.singleLine` replaced "\n" and "\r" separately, each with a space.
- **Fix:** one regex `[\r\n]+` -> single space. Test: `NoteFormatTest.singleLineRemovesNewlines` (plus round-trip tests for the SN1 format).
- **Phase A note:** no emulator or phone (see E-STYLE-01), so Phase A is code review + tests only; nothing visual was checked.

## E-STYLE-03 (2026-12-11): Handoff audit + refactor brace error
- **Handoff verification:** git shows SN `after-polished` (ae5c303) exists — the earlier handoff draft claiming otherwise was wrong (corrected in AUDIT). Emulator still never attaches (`adb devices` empty) despite `-gpu swiftshader_indirect`; verification is builds + token review only.
- **Error:** in ReadScreen's new open-style Share branch an extra `}` was left after the `else OutlineButton(...)` call, failing the build with a syntax error at the end of the file.
- **Fix:** removed the stray brace; build green. **Avoid:** when converting a single-expression branch to if/else, re-count braces in the touched block before building.

## E-STYLE-01 (2026-12-11): Emulator segfaults — no on-screen verification
- **Error:** `emulator -avd Pixel_8` exits with SIGSEGV (code 139) on this host in every tried configuration (default GPU, `-gpu swiftshader_indirect`, `-gpu off`, `-feature -Vulkan`, headless). Log: crash after "full startup".
- **Cause:** host emulator/graphics-stack bug (AMD Radeon Vega 8 / RADV, emulator 37.3.10), not app code.
- **Fix:** none on this machine. Verification is `./gradlew assembleDebug` + `./gradlew test`; phone checks by the owner with `./gradlew installDebug`.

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

## E-017 — 2026-12-10 — Re-review fix D — a crash during a save could lose the note
- **Symptom:** none seen. Found in review: the process dies between "delete old file" and "rename temp file" and the note exists only as an unlisted `.txt.tmp`.
- **Where:** `data/notes/NoteRepository.kt` (`writeAtomically`).
- **Cause:** the old file was deleted before the temp file was renamed over it, and the temp file was never forced to disk.
- **Fix:** write the temp file, `fd.sync()`, then `Files.move(ATOMIC_MOVE, REPLACE_EXISTING)`; the old file is never deleted first. A plain copy is the fallback.
- **Avoid next time:** `rename` already replaces a file atomically; deleting first only opens a gap.

## E-018 — 2026-12-10 — Re-review fix E — a killed app reopened on the old screen
- **Symptom:** Home, Android reclaims the app, reopen from Recents: Browse / Read / Edit appears instead of a blank note (SPEC B1).
- **Where:** `MainActivity.kt`, `AppGraph.kt`.
- **Cause:** only `onRestart()` started a blank note. After a process kill or a background destroy the Activity is rebuilt through `onCreate(savedInstanceState)` and the saved back stack comes back.
- **Fix:** `onStop` stores `isChangingConfigurations` in `AppGraph.leftForRotation`; `onCreate` sets `freshAfterRestore` when it has saved state and the last stop was not a rotation; a `LaunchedEffect(Unit)` waits for pending saves and calls `startFreshNote()`.
- **Avoid next time:** "reopened" has three paths: `onRestart`, rebuilt from saved state, cold start. Rotation is the only one that must keep the screen.

## E-019 — 2026-12-10 — Re-review fix F — Light theme with a dark phone theme had invisible status icons
- **Symptom:** Light theme on a phone set to dark mode: white status-bar and navigation icons on a white screen.
- **Where:** `MainActivity.kt`.
- **Cause:** `enableEdgeToEdge()` picks the icon colour from the phone's theme, not from the app's theme.
- **Fix:** `DisposableEffect(settings.theme)` calls `enableEdgeToEdge` with `SystemBarStyle.light` for Light and `SystemBarStyle.dark` otherwise.
- **Avoid next time:** system-bar icon colour must follow the app theme setting.

## E-020 — 2026-12-10 — Re-review fix G — text could not be selected in list mode
- **Symptom:** long-press a word in list mode and the selection vanished at once.
- **Where:** `ui/write/WriteViewModel.kt` (`onListBodyChange`).
- **Cause:** every field change, even a cursor-only change, was rebuilt as a collapsed cursor at `selection.min`.
- **Fix:** if the text did not change, `body = value` is kept as the field sent it (selection included).
- **Avoid next time:** an edit handler must pass selection-only changes through untouched.

## E-021 — 2026-12-10 — Re-review fix G — Enter on an empty item never ended the list
- **Symptom:** Enter on an empty last item just added another empty item.
- **Where:** `ui/write/ListText.kt` (`applyEdit`), `WriteViewModel.onListBodyChange`.
- **Cause:** no rule for it.
- **Fix:** `applyEdit` returns `ListEdit(endList = true)` when Enter is pressed at the end of the empty last item; the ViewModel drops that item, turns list mode off and leaves the cursor on a fresh line. Enter on an empty item in the middle still adds an item. Tests added.
- **Avoid next time:** SPEC is silent on how a list ends; this follows the owner's checklist.

## E-022 — 2026-12-10 — Re-review fix G — typing inside a prefix copied the prefix into the text
- **Symptom:** cursor before `1. a`, type `x`: the item became `1. x1. a`.
- **Where:** `ui/write/ListText.kt` (`applyEdit`).
- **Cause:** `strip()` could not find the damaged prefix, so it stayed in the item.
- **Fix:** a pure insertion (no newline) that lands inside a prefix is moved to just after the prefix. Tests added.
- **Avoid next time:** the cursor can sit anywhere in the drawn text, including inside the prefix.

## E-023 — 2026-12-10 — Re-review fix H — notes were included in cloud backup
- **Symptom:** none visible. SPEC Storage: "Nothing ever leaves the phone except through Share."
- **Where:** `AndroidManifest.xml`.
- **Cause:** `android:allowBackup="true"`.
- **Fix:** `allowBackup="false"`. **Consequence for the owner:** notes are not carried to a new phone automatically.
- **Avoid next time:** the manifest is part of the "no network" promise.

## E-024 — 2026-12-10 — Re-review fix I — new note was opened with the route pattern
- **Symptom:** possible, not seen on the phone: after a reopen, `noteId` could arrive as the text `{noteId}`, and the note would be saved as a file without `.txt` that Browse never lists.
- **Where:** `MainActivity.kt` (`startFreshNote`).
- **Cause:** `navigate("write?noteId={noteId}")` passes the placeholder text instead of "no value".
- **Fix:** `NEW_NOTE_ROUTE = "write"` is used to open a new note; `WRITE_ROUTE` stays the start destination only.
- **Avoid next time:** `startDestination` takes the pattern; `navigate()` takes a real destination with real values.

## E-025 — 2026-12-10 — Review round 3 fix — Enter inside a number split the prefix
- **Symptom:** list mode, cursor after the `1` of `1. a`, Enter gave `1. 1` / `2. . a`.
- **Where:** `ui/write/ListText.kt` (`applyEdit`, typing path).
- **Cause:** the E-022 move excluded inserts containing a newline, so Enter fell through to the normal typing path and split the prefix.
- **Fix:** any insert that starts inside a prefix is moved to after the prefix, newlines included. Test `enterInsideThePrefixKeepsThePrefixWhole` added (30 checks pass).
- **Avoid next time:** a rule for "inside the prefix" must cover every kind of insert, not only typed letters.

## E-026 — 2026-12-10 — Review round 3 fix — system Back lost the text of a note opened from Edit
- **Symptom:** Saved notes → note → Edit → type → phone Back: back on Saved notes, text gone.
- **Where:** `ui/write/WriteScreen.kt`, `MainActivity.kt`.
- **Cause:** saving ran only on ON_STOP or the Save/Saved-notes buttons. Back pops the screen without stopping the Activity, so the ViewModel was discarded unsaved.
- **Fix:** `BackHandler` runs the same blocking save as the Save button, then `onLeave` pops the screen (or closes the app when Write is the only screen). A `leaving` flag stops a double tap from popping two screens.
- **Avoid next time:** every way out of a screen (button, Back, Home) must save the text first.

## E-027 — 2026-12-10 — Review round 4 fix — a cleared note came back with its old text
- **Symptom:** Edit a saved note, delete its heading and body, press Save or Back or Home. Reopening it showed the old text again.
- **Where:** `ui/write/WriteViewModel.kt` (`saveBlocking`, `saveInBackground`), `data/notes/NoteRepository.kt`.
- **Cause:** a blank note is never saved (T5), so the cleared note was skipped and its old file stayed on disk.
- **Fix:** when a saved note (one with a file id, already loaded) is blank, its file is deleted, in the foreground for Save/Back and in the background for Home (`NoteRepository.deleteInBackground`, waited for by `awaitBackgroundSaves`). A new blank note is still never written.
- **Avoid next time:** "not saved" and "still saved" are different: a blank note that already has a file must delete it.

## E-028 — 2026-12-10 — Review round 5 fix — an unreadable note could be deleted or overwritten
- **Symptom:** a note file that exists but cannot be read was deleted when the app was left (E-027 logic), or overwritten by saving.
- **Where:** `ui/write/WriteViewModel.kt` (init load), `data/notes/NoteRepository.kt` (`exists`).
- **Cause:** `load()` returns null both for a missing file and for a read error, and the ViewModel treated both as "empty note with this id".
- **Fix:** the ViewModel checks whether the file exists. If it exists but cannot be read, the note's id is cleared, so nothing is written over or deleted from that file, and any new text is saved as a separate note.
- **Avoid next time:** "could not read" and "does not exist" must not look the same to the code that saves or deletes.

## E-029 — 2026-12-10 — Review round 6 fix — a cleared note was deleted without asking (replaces E-027)
- **Symptom:** Edit a note, clear all its text, let the screen lock: the note was deleted for good, with no question.
- **Where:** `ui/write/WriteViewModel.kt`, `ui/write/WriteScreen.kt`.
- **Cause:** E-027 deleted any blank saved note at ON_STOP, and ON_STOP also fires on screen lock and Home. SPEC B2 asks for a confirm step before a delete.
- **Fix:** ON_STOP never deletes; a blank note is simply not written, so the old file stays. Save, Saved notes and Back on a cleared saved note ask "Delete note?" — Delete removes the file, Keep leaves the saved version as it was. `NoteRepository.deleteInBackground` removed.
- **Avoid next time:** a delete must come from a question the owner answered, never from a lifecycle event.

## E-030 — 2026-12-10 — Review round 6 fix — a failed save crashed the app and lost the text
- **Symptom:** phone storage full, tap Save / Saved notes / Back: the app crashed and the typed text was gone.
- **Where:** `ui/write/WriteScreen.kt` (`leave`), `ui/browse/BrowseViewModel.kt`.
- **Cause:** the save ran in a coroutine with no error handling, so an `IOException` crashed the process.
- **Fix:** every save/delete from B1 runs in `runCatching`; on failure the screen stays and shows "Could not save" with the text still there. Rename, delete and list in B2 are wrapped too.
- **Avoid next time:** file writes can fail; a failure must keep the owner on the screen with their text.

## E-031 — 2026-12-10 — Review round 6 fix — renaming a quick note made it named without typing
- **Symptom:** Quick tab → long-press → Rename → Save without typing: the note moved to Named with its date as title.
- **Where:** `ui/browse/BrowseScreen.kt`, `ui/browse/BrowseDialogs.kt`.
- **Cause:** the generated date title was put into the input field (the E-009 trap again).
- **Fix:** a quick note's rename field starts empty and shows the date title as grey placeholder; an empty or unchanged title does nothing.
- **Avoid next time:** see E-009 — generated values are placeholders, never input text.

## E-032 — 2026-12-10 — Review round 7 fix — Enter on a middle item put the cursor in the next item
- **Symptom:** list "1. a / 2. b", Enter after "a", type "x": the result was "1. a / 2.  / 3. xb" instead of "1. a / 2. x / 3. b". Same on an empty middle item.
- **Where:** `ui/write/ListText.kt` (`applyEdit`).
- **Cause:** the new newline looks the same to the diff as a newline typed at column 0 of the NEXT line, which is "inside its prefix", so the E-025 rule moved it behind the next item's prefix and set the cursor there. The tests checked only the text, not the cursor.
- **Fix:** a newline inserted at column 0 of a later line skips the E-025 move and goes through the typing path, which uses the real cursor. Three tests with cursor checks added.
- **Avoid next time:** a list-edit test must check the cursor as well as the text.

## E-033 — 2026-12-10 — Review round 7 fix — deleting a selection left pieces of a prefix in the note
- **Symptom:** "1. ab / 2. cd", select "b" through the "2" of the next prefix, Delete: "1. a. cd" was saved. "1. a / 2. bc", select ". b", Delete: "2. 2c".
- **Where:** `ui/write/ListText.kt` (`applyEdit`, `afterPrefixIfInside`).
- **Cause:** `strip()` only removes a whole prefix, so a cut prefix stayed in the item as text.
- **Fix:** an edge of a deletion or replace that sits inside a prefix is moved to the end of that prefix (the start keeps its prefix, the end removes it), then the edit is applied and redrawn. Three tests added.
- **Avoid next time:** a selection can start or end anywhere in the drawn text, including inside a prefix.
