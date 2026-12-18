# FUNCTION — what every file does

Purpose: the AI reads this **instead of re-reading all the code**. It must stay accurate.
Updated for the full build (N0–N5). Nothing here has been tested on the phone yet.

## Entry format (copy for each file)

```
### path
- **Does:** one line.
- **Key parts:** names worth knowing.
- **Uses:** other files.
- **Used by:** other files.
- **Watch out:** traps.
- **Last changed:** Phase X.Y
```

---

## Build & config files

### settings.gradle.kts
- **Does:** declares the `:app` module, Google + Maven Central repositories, and `FAIL_ON_PROJECT_REPOS`.
- **Uses:** `gradle/libs.versions.toml` (through plugins), AGP.
- **Watch out:** repository list must stay Google-first, or AGP resolves from the wrong place.
- **Last changed:** Phase N0.1

### build.gradle.kts (root)
- **Does:** declares the Android application and Compose compiler plugins with `apply false`.
- **Uses:** `gradle/libs.versions.toml`.
- **Watch out:** AGP 9 has built-in Kotlin, so `org.jetbrains.kotlin.android` is deliberately **not** used.
- **Last changed:** Phase N0.1

### gradle.properties
- **Does:** JVM memory, parallel builds, AndroidX flag, non-transitive R class.
- **Watch out:** `-Xmx1536m` keeps the build inside a 4 GB machine; raise it on a big laptop.
- **Last changed:** Phase N0.1

### gradle/libs.versions.toml
- **Does:** the single place for versions: AGP 9.5.3, Kotlin 2.2.10, Compose BOM 2026.12.00, lifecycle 2.11.1, navigation 2.10.2, DataStore 1.3.0, coroutines 1.11.0, JUnit 4.13.2 (JVM checks only).
- **Used by:** both build files and `app/build.gradle.kts`.
- **Watch out:** only libraries from `docs/DEPENDENCIES.md` may be added.
- **Last changed:** Phase N0.1

### app/build.gradle.kts
- **Does:** app module setup: namespace and applicationId `dev.local.simplenotes`, `compileSdk 37` with `compileSdkMinor = 2`, `targetSdk 37`, `minSdk 33`, Compose on, all dependencies, `testImplementation(libs.junit)`.
- **Watch out:** Compose 1.13.x refuses anything below API 37.1, so the minor version must stay.
- **Last changed:** Phase N0.1, JUnit added in Review fix 3

### app/src/main/AndroidManifest.xml
- **Does:** one activity, no permissions, black window theme, application class.
- **Watch out:** never add INTERNET; the app must stay offline. `allowBackup="false"`, so notes never go to a cloud backup (E-023).
- **Last changed:** Phase N1.2, re-review fixes D–J

### app/src/main/res/values/strings.xml
- **Does:** the app name.
- **Last changed:** Phase N0.1

### app/src/main/res/values/themes.xml
- **Does:** `Theme.SimpleNotes` (no action bar, black window, transparent system bars) so the start is already AMOLED black.
- **Last changed:** Phase N0.1

### app/src/main/res/drawable/ic_app_icon.xml
- **Does:** the launcher icon: black square with five white lines (a note).
- **Last changed:** Phase N0.1

### app/src/main/res/drawable/ic_grid.xml
- **Does:** 24dp grid icon (saved-notes button on B1).
- **Used by:** WriteScreen. **Last changed:** Phase N1.2

### app/src/main/res/drawable/ic_list.xml
- **Does:** 24dp numbered-list icon (list-mode button on B1).
- **Used by:** WriteScreen. **Last changed:** Phase N1.2

### app/src/main/res/drawable/ic_settings.xml
- **Does:** 24dp gear icon (Settings button on B2).
- **Used by:** BrowseScreen. **Last changed:** Phase N2.3

### app/src/main/res/drawable/ic_back.xml
- **Does:** 24dp back arrow (B4 and Settings).
- **Used by:** ReadScreen, SettingsScreen. **Last changed:** Phase N3.1

### app/src/main/res/drawable/ic_edit.xml
- **Does:** 24dp pencil icon (Edit on B4).
- **Used by:** ReadScreen. **Last changed:** Phase N3.2

### app/src/main/res/drawable/ic_share.xml
- **Does:** 24dp share icon (Share button on B4).
- **Used by:** ReadScreen. **Last changed:** Phase N3.2
- **Watch out:** tint comes from Compose, never from the XML.

### app/src/main/res/font/inter_light.ttf
- **Does:** Inter Light (300). **Used by:** `ui/theme/Theme.kt`. **Last changed:** Phase N0.1

### app/src/main/res/font/inter_regular.ttf
- **Does:** Inter Regular (400). **Used by:** `ui/theme/Theme.kt`. **Last changed:** Phase N0.1

### app/src/main/res/font/inter_medium.ttf
- **Does:** Inter Medium (500). **Used by:** `ui/theme/Theme.kt`. **Last changed:** Phase N0.1
- **Watch out:** the font is bundled, so the app needs no network.

## Kotlin source

### app/src/main/java/dev/local/simplenotes/SimpleNotesApplication.kt
- **Does:** Application class. Calls `AppGraph.init(this)` once.
- **Used by:** AndroidManifest.
- **Last changed:** Phase N1.1

### app/src/main/java/dev/local/simplenotes/AppGraph.kt
- **Does:** tiny hand-made container holding the one `NoteRepository` and the one `SettingsRepository`.
- **Used by:** every screen and ViewModel.
- **Watch out:** no DI library. `init` is safe to call twice. `leftForRotation` is set by `MainActivity.onStop` and read by the next `onCreate` (E-018).
- **Last changed:** Phase N1.1, fix E

### app/src/main/java/dev/local/simplenotes/MainActivity.kt
- **UI polish:** NavHost has a short slide (1/8 screen) + fade for enter/exit/pop (shared tokens; none with "Remove animations").
- **Does:** single activity. Reads the theme from DataStore, hosts the NavHost with graph route `root`: `write?noteId=`, `browse`, `read/{noteId}`, `settings`.
- **Key parts:** `WRITE_ROUTE`, `BROWSE_ROUTE`, `ROOT_ROUTE`; `goToBrowse()` clears the whole back stack with `popUpTo(navController.graph.id) { inclusive = false }`; `onRestart()` bumps `restartSignal`, and a `LaunchedEffect` waits for the pending save and calls `startFreshNote()`; `freshAfterRestore` does the same when the Activity is rebuilt from saved state without a rotation; `NEW_NOTE_ROUTE` = `"write"`; the system-bar icon style follows the app theme.
- **Watch out:** `startDestination` must be the **full** route `write?noteId={noteId}`, never `write`; the argument default fills `noteId = null`. `onRestart()` is the only place that starts a new note, because rotation does not call it (E-012). A blank note comes from a **new back stack entry**, never from a new ViewModel key (E-016). Open a new note with `NEW_NOTE_ROUTE`, never with the `{noteId}` pattern itself (E-024). A process kill or background destroy brings the old back stack back, so `onCreate` must start a blank note unless the stop was a rotation (E-018).
- **Last changed:** Review fixes 1, 5, fix C, fixes E, H, I

### app/src/main/java/dev/local/simplenotes/data/notes/Note.kt
- **Does:** the note model: id (file name), title, body, createdAt, modifiedAt, named, isList, `isEmpty`.
- **Used by:** repository, all screens.
- **Last changed:** Phase N1.1

### app/src/main/java/dev/local/simplenotes/data/notes/NoteFormat.kt
- **Does:** the note file format. Writes the `SN1` header (title, created, modified, named, list, `--`) and reads it back. Also date helpers: `dateOf`, `defaultTitle`, `fullDate`, `dayHeading`.
- **Key parts:** `dateOf(epochMillis)` = the real `LocalDate` used for grouping; `dayHeading` = "TODAY" / "YESTERDAY" / "7 DECEMBER" / "7 DECEMBER 2025".
- **Watch out:** **format is locked after N1.** Files without the header are still read as plain text, so older notes never break. A heading for another year must keep its year (E-013).
- **Last changed:** Phase N1.1 (date group headings used from N2.2), Review fix 6

### app/src/main/java/dev/local/simplenotes/data/notes/NoteRepository.kt
- **Does:** saves, loads, lists, renames and deletes note files in `filesDir/notes/`. `save` overwrites the same file when an id is given (no duplicate). `rename` writes the new file first, then deletes the old one. `saveInBackground` writes off the main thread, reports the saved id and returns its `Job`.
- **Key parts:** `uniqueName()` = safe title + unique suffix; `writeAtomically()` = temp file, `fd.sync()`, then one atomic move that replaces the old file (the old file is never deleted first, E-017); `awaitBackgroundSaves()` = waits for `lastSave` (B1 uses it before it opens a blank note).
- **Watch out:** empty notes are never written (trap T5); file names are made safe (T3) and unique (T4). Never start a new note before `awaitBackgroundSaves()` returns (E-012).
- **Last changed:** Phase N1.1, background callback in N1.4, rename in N2.4, Review fix 5, fix D

### app/src/main/java/dev/local/simplenotes/data/settings/SettingsRepository.kt
- **Does:** DataStore (Preferences) for theme (AMOLED/Dark/Light), list style (numbers/bullets) and style preset ("Old"), plus the `AppSettings` data class and the three enums.
- **Used by:** theme, settings screen, browse cards, read view.
- **Last changed:** Style setting (style / setStyle)

### app/src/main/java/dev/local/simplenotes/ui/theme/Color.kt
- **Does:** the three palettes from docs/UI.md as `AppColors` objects: AMOLED, Dark, Light.
- **Last changed:** Phase N1.2

### app/src/main/java/dev/local/simplenotes/ui/theme/Theme.kt
- **Does:** type scale in the style's font (`typographyFor(font)`; Inter except Mono = platform monospace), `SimpleNotesTheme(themeMode, style)` (open styles: panel/raised = background, style line colour as hairline on AMOLED), `LocalAppColors`, `LocalStyle` (style tokens; corners and motion read from them). UI polish: also the motion tokens (`Motion`: 200 ms, one easing, press scale 0.97, 8 dp rise), `LocalReduceMotion` (true when Android's "Remove animations" is on; updates live) and `motionSpec()`. `Inter` is now shared with `Style.kt`.
- **Watch out:** Material 3 colours are only a thin mapping; screens must read `LocalAppColors`.
- **Last changed:** Style setting

### app/src/main/java/dev/local/simplenotes/ui/theme/Style.kt
- **Does:** `StyleTokens` (font, noteText, spacing scale 4/8/12/16/24/32, card/button/popup corners, border width, panelFilled, listMode, buttonStyle, dividerStyle, lineColor, bracketed, pillButtons, motion on/off + duration/easing) and `Styles.of(style)`. Classic (= today's look, was "Old"), Polished, Minimal (17sp Inter, open panels, TEXT list, pill Save, `#1F1F1F` lines) and Mono (platform monospace, square, PLAIN buttons, `[ save ]` labels via `buttonLabel()`, `#333333` lines) are the entries; `pick(classic, other)` returns the old literal in Classic; adding a look = one enum value (SettingsRepository) + one entry here. Exposed app-wide as `LocalStyle` (Theme.kt).
- **Last changed:** Style setting

### app/src/main/java/dev/local/simplenotes/ui/theme/DialogMotion.kt
- **Does:** `AnimatedDialogHost(target) { item -> dialog }` keeps a dialog composed while it fades out; `DialogWindowMotion()` (call once in a dialog slot, draws nothing) fades the dialog window with a tiny rise and dim, replacing the system dialog animation, and blocks touches while leaving. Used for the B2 action/rename/delete dialogs and the two B1 dialogs.
- **Watch out:** relies on `window.setWindowAnimations(-1)` of the dialog window; not seen on a device yet.
- **Last changed:** UI polish

### app/src/main/java/dev/local/simplenotes/ui/theme/Common.kt
- **Does:** shared pieces: `TopIconButton`, `HairlineDivider`, `FilledButton`, `OutlineButton`, `SegmentedPills`, `SectionLabel`, `PanelBox`. UI polish: `Modifier.pressable(...)` (the one press effect: scale 0.97, no ripple, optional long-press; put FIRST in the modifier chain) and `DialogAction` (text button for dialogs, replaces TextButton so there is no ripple); FilledButton is at least 48 dp high.
- **Last changed:** UI polish

### app/src/main/java/dev/local/simplenotes/ui/write/ListText.kt
- **Does:** list rules. `render` adds `1.` / `•`, `renderBody` draws a stored body, `strip` removes the one prefix of the current style, `parse` turns display text back into items, `prefixLength` measures a line's prefix, `applyEdit` reads one keystroke. Numbering restarts at 1 after every edit (trap T6).
- **Key parts:** `prefix`, `strip(line, style)`, `prefixLength(line, style)`, `renderBody`, `applyEdit(current, next, cursor, style)` -> `ListEdit(text, cursor, endList)`; Enter on the empty last item gives `endList = true` (E-021); text typed inside a prefix is moved behind it (E-022); `firstItemPrefixHit` = Backspace on the prefix of the first item (text stays, an empty first item is dropped).
- **Used by:** WriteScreen, WriteViewModel, BrowseScreen, ReadScreen.
- **Watch out:** the stored body never contains prefixes. Numbers mode strips only `12. `, bullets mode only `• `. A typed `-5`, `*star` or `3.` is the owner's text and must stay (E-010). `applyEdit` must keep the owner's text and only move it between items (E-011). Line 0 needs its own rule, because there is no item above it (E-014). The join/remove shortcuts are only for a one-character Backspace on a prefix or a deletion of newlines; every other deletion is applied to the typed text (E-015). A newline at column 0 of a later line is the Enter at the end of the line above, not an insert inside a prefix (E-032). A selection edge inside a prefix is moved to the end of that prefix (`afterPrefixIfInside`, E-033).
- **Last changed:** Phase N4.1, Review fixes 3–4, fixes A–B, fixes F–G, round 7 (E-032, E-033)

### app/src/test/java/dev/local/simplenotes/ui/write/ListTextTest.kt
- **Does:** JVM checks for the list rules: `-5 degrees`, `* star`, `3. eggs` in bullets, `• dot` in numbers, an empty item, a stored body that survives drawing and reading back, Backspace on an empty last item, an empty middle item, a join of two items, a join before the prefix, typing, Enter, Backspace on the first item, and deleting a whole item, characters inside an item and a selection across two items (22 checks).
- **Uses:** `ListText`, `ListStyle`.
- **Watch out:** runs on the JVM only (`./gradlew testDebugUnitTest`); it never touches a phone.

### app/src/main/java/dev/local/simplenotes/ui/write/WriteViewModel.kt
- **Does:** holds heading, body (`TextFieldValue`), list mode, createdAt and the file id. Loads an existing note once, saves (blocking and background), toggles list mode, adds prefixes after a load.
- **Key parts:** `unnamed` and `headingPlaceholder` — a quick note loads with an **empty** heading, and its date title is only grey placeholder text. `renderedStyle` + `ensureListRendered` draw the numbers/bullets once from the stored body. `onListBodyChange` delegates every keystroke to `ListText.applyEdit`.
- **Watch out:** `id` is kept and updated after every save so an edit never makes a copy (T2). `createdAt` is kept too, so a quick note's date title never changes. Nothing the app generates is ever put into the heading field (E-009).
- **Last changed:** Phase N1.1–N1.4, list mode N4.1, Review fixes 2–4

### app/src/main/java/dev/local/simplenotes/ui/write/WriteScreen.kt
- **Does:** B1. Grid button (left), list button (right, filled when active), title field, hairline, body field, Save button. Auto-saves in `ON_STOP`.
- **Key parts:** the empty title field shows `vm.headingPlaceholder` — "Title" for a new note, the date title for a quick note. The ViewModel key is `write-<noteId>`, stable for the life of the entry, so rotation keeps the text.
- **Uses:** WriteViewModel, NoteRepository (through the VM), ListText.
- **Watch out:** auto-save on `ON_STOP`, never `onDestroy` (T1). Empty notes are skipped.
- **Last changed:** Phase N1.2–N1.4, N4.1–N4.2, Review fixes 2, 5, fix C, review round 3 (E-026: BackHandler saves before leaving), round 6 (E-029 delete question, E-030 "Could not save")

### app/src/main/java/dev/local/simplenotes/ui/browse/BrowseViewModel.kt
- **Does:** note list state, Named/Quick filter, refresh, rename, delete, and `groups()` which groups notes by their real `LocalDate`, newest first.
- **Key parts:** `NoteGroup(label, notes)`; the label comes from `NoteFormat.dayHeading(date)`.
- **Watch out:** group by the date, never by the label text (E-013).
- **Last changed:** Phase N2.1–N2.4, Review fix 6

### app/src/main/java/dev/local/simplenotes/ui/browse/BrowseScreen.kt
- **Does:** B2. Segmented Named/Quick pills, settings button, date headings, 2-column cards (title + 3-line preview), and the three dialog states (action / rename / delete), which it hands to `BrowseDialogs.kt`.
- **Key parts:** `NoteCard`; `groups = vm.groups(notes, named)`; keys `head-<label>` and note id.
- **Watch out:** reloads on `ON_RESUME` so new notes appear; list previews use the chosen list style. Keep this file and `BrowseDialogs.kt` under ~300 lines.
- **Last changed:** Phase N2.1–N2.4, Review housekeeping

### app/src/main/java/dev/local/simplenotes/ui/browse/BrowseDialogs.kt
- **Does:** the three dialogs of B2: `ActionPanel` (long-press: Rename / Delete), `RenameDialog` and `ConfirmDeleteDialog`. All are `internal`, so they stay inside this module.
- **Uses:** `LocalAppColors`, `PanelBox`, Material 3 `AlertDialog`.
- **Used by:** `BrowseScreen`.
- **Watch out:** no saving happens here; the screen calls `vm.rename` / `vm.delete`.
- **Last changed:** Review housekeeping (moved out of `BrowseScreen.kt`)

### app/src/main/java/dev/local/simplenotes/ui/read/ReadScreen.kt
- **Does:** B4. Back, Edit, title, timestamp, hairline, body (list notes show numbers/bullets), centred Share button that opens `ACTION_SEND` with `text/plain`.
- **Watch out:** Share sends title + body as plain text (T7).
- **Last changed:** Phase N3.1–N3.2

### app/src/main/java/dev/local/simplenotes/ui/settings/SettingsScreen.kt
- **Does:** Settings. Back + title, APPEARANCE panel with theme pills and a read-only Style row ("Old" — the only look), LISTS panel with list-style pills. Writes straight to DataStore, so a change is saved at once.
- **Last changed:** Style setting

## Docs

### docs/TEST-CHECKLIST.md
- **Does:** one combined manual checklist for every roadmap step plus the five extra checks the owner asked for.
- **Last changed:** Phase N5.3

### app/src/test/java/dev/local/simplenotes/data/notes/NoteFormatTest.kt
- **Does:** unit tests for the SN1 note file format (round trip, empty body, colon in title, headerless file, singleLine).

### Supreme (SN) touched files
- `ui/theme/Style.kt`: new `Styles` entry Supreme + `weightContrast` token. `ui/theme/Theme.kt`: `typographyFor(font, weightContrast)` / `supremeTypography`. `data/settings/SettingsRepository.kt`: `Style.Supreme`. `ui/settings/SettingsScreen.kt`: Style row = two stacked SegmentedPills.
