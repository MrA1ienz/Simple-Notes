# AUDIT — log of every change

Newest entry at the **top**. One entry per task. When a phase is finished, replace its entries with a 3–6 line summary under "Completed phases".

---

## 2026-12-12 — Session: verification + signed release (SN)
- **Did:** no bug fixes needed in SN (Step 1 bugs are launcher screens). Verified at HEAD: `./gradlew assembleDebug test` green. Checked the git history and code: Supreme (5th style) was already implemented and tagged `after-supreme` — verified the registry entry, docs/UI.md section and Settings -> Style rows; not redesigned. Signed release: keystore.properties (gitignored) now points at `/home/z/keys/personal-release.jks` (new key — the old `/home/pc` key does not exist on this machine); `./gradlew assembleRelease` built and apksigner-verified `app-release.apk`, copied to `~/Downloads/SimpleNotes-release.apk`. Still unverified on a phone (no device attached in the sandbox; adb absent).
- **Undo:** no code changed this session; `git diff before-next` shows docs only.

## 2026-12-11 — Style Supreme (SN)
- **Did:** 5th style `Supreme` (registry entry, enum value, `weightContrast` token, `supremeTypography`); Settings -> Style now two stacked pill rows (3+2) so 5 labels fit at font scale 1.3 (Classic's row layout therefore changed from one row to two). Build + tests green, no screen check. Undo: `git reset --hard before-supreme`.

## 2026-12-11 — Phase A (SN): review, NoteFormat fix + tests
- Emulator still segfaults, no phone attached: no screen checks. Read NoteRepository/NoteFormat; fixed CRLF double space in `singleLine`; added `NoteFormatTest` (5 tests). Build + 41 tests green. Undo: `git reset --hard before-supreme`.

## 2026-12-11 — Checks: contrast, touch targets, font scale
- **Contrast (computed from the theme hex values):** main text 16.0-19.3:1, secondary 5.1-7.8:1, button text on button fill 16.0-19.3:1 in AMOLED/Dark/Light — all pass 4.5:1 in every style (styles do not change text colours). The `faint` colour is 2.2-3.1:1 but is only used for disabled/placeholder text; raising it would change Classic, so it stays (pre-existing).
- **Touch targets:** open styles use >=48dp everywhere (tabs, text actions, `[ + ]`, toggles). Polished pills were 44dp (padding 13 + 18dp text) → now 15dp padding = 48dp. Classic pills stay ~30dp — pre-existing, owner-accepted in the UI-polish audit, and changing them would alter Classic. FL checked per screen: pill/timer buttons 56dp, chips 48dp, steppers 48dp, gear 48dp, menu rows 56dp.
- **Font scale 1.3 (no device — code review only):** SN 4-option Style row gets 11sp labels + 10dp padding so it fits; FL blocker rows already stack label-over-steppers; list rows ellipsize one line by design; clock/timer digits (96sp Classic/Minimal, 88sp Mono) can clip horizontally at 1.3 — same as Classic today, digits are never shrunk (UI.md rule).
- **Undo:** `git reset --hard before-mono`

## 2026-12-11 — SN Mono finished (tag `before-mono` → `after-mono`)
- **Did:** Mono on the Minimal open layout: platform-monospace typography (generated per style; Classic/Polished/Minimal Inter unchanged), `[ named ]` selected tab, `[*]` gear, `-- Today --` headers, `title - preview` lines, `[ + ]`, `<-` back, `[ list ]` toggle, `[ save ]`, read `[ back ] [ edit ] [ share ]`, `> Rename` first long-press item, dotted-leader settings rows with bracketed segmented values. JetBrains Mono is not bundled (no new files/deps) — platform monospace stands in.
- **Kept functional form:** Style row stays a 4-way segmented picker (reference mock shows a read-only `MONO` value from before four styles existed); with 4 options the filled-style pill padding drops to 10dp so the row fits (2-option rows keep 14/16dp).
- **Verified:** `./gradlew assembleDebug test` green per commit. No screenshots (E-STYLE-01/03).
- **Undo:** `git reset --hard before-mono`

## 2026-12-11 — SN Minimal + Mono groundwork (tag `before-minimal-sn` → `after-minimal`)
- **Did:** `Style.Minimal`/`Style.Mono` (saved by name; Classic/Polished values unchanged). Minimal: plain-line notes list (title + one-line preview under date labels, dividers), text tabs, thin `+` add button, write screen with full-width pill Save and plain `List` toggle, read screen text actions Back/Edit/Share, open long-press sheet, settings without panels. Theme: open styles get panel/raised = background; Minimal hairline `#1F1F1F` on AMOLED. Mono shares the open layout (monospace typography generated per style — Classic/Polished/Minimal Inter values identical to before).
- **Classic check:** token diff `before-styles..HEAD` re-verified — every Classic literal unchanged (corners 16/14/24, border 1dp, pick() classic args). No Classic fix needed in SN (unlike FL).
- **Kept Classic form (would need behaviour change):** write screen keeps the single list-mode toggle (reference shows separate Numbers/Bullets selectors, which would write the saved list-style setting); date headings keep the app's wording (`3 DECEMBER 2026`, mock shows `Dec 3 2026`).
- **Verified:** `./gradlew assembleDebug test` green per commit. No screenshots (emulator does not attach, E-STYLE-01/03 in ERRORS.md).
- **Undo:** `git reset --hard before-minimal-sn`

## 2026-12-11 — Handoff record (Classic + Polished done; Minimal/Mono not started)
- **Done (verified by git, supersedes the earlier draft of this entry):** tag `after-polished` (ae5c303) exists at HEAD; Classic (tag `after-classic`, c1339cb) and Polished are in the registry. Classic pixel-identity unverified (emulator segfaults, see docs/ERRORS.md).
- **Not done:** Minimal, Mono; any registry beyond Classic+Polished.

## 2026-12-11 — Styles Phase 2: Polished (owner request, tag `before-polished`)
- **Asked:** refined version of the current look, not a redesign; new Style option; Classic untouched.
- **Reference:** gemini/stitch folders are related monochrome mockups, not a polished copy of the current look, so the rules in the request were applied by judgement.
- **Did:** `SettingsRepository.kt` — `Style.Polished`. `ui/theme/Style.kt` — Polished tokens (card/button radius 16dp, `refined = true`) and `pick(classic, other)` helper. `Common.kt` / `BrowseScreen.kt` — radii and border width from tokens (same values in Classic). Polished only: segmented pills 48dp tall (was about 30dp), outline buttons at least 48dp, dialog rows 16dp padding (was 14).
- **Motion:** unchanged (Classic already has the 200ms motion; Polished uses the same tokens).
- **Not verified:** no emulator (E-STYLE-01); the 48dp pill height is computed from padding + text size, not measured. No contrast measurement, no 1.3 font-scale run.
- **Undo:** `git reset --hard before-polished`

## Log

## 2026-12-11 — Styles Phase 1: registry + Classic (owner request, tag `before-styles`)
- **Asked:** store the current look as "Classic" (renamed from "Old"); full style registry (corner radius, border width, panel filled/open, font, note text style, spacing scale, list mode, button style, divider style, motion on/off, duration/easing); Style row applies instantly from DataStore; Classic pixel-identical.
- **Did:** `SettingsRepository.kt` — `Style.Old` renamed `Classic`; legacy stored value "Old" migrates to Classic in `from()`. `ui/theme/Style.kt` — full `StyleTokens` (font, noteText, spacing 4/8/12/16/24/32, card/button/popup corners, border width, panelFilled, listMode, buttonStyle, dividerStyle, motion on/off + duration/easing). `Theme.kt` — `LocalStyle`, `motionSpec()` reads token duration/easing, `SimpleNotesTheme(themeMode, style)`. `SettingsScreen.kt` — Style row is now a SegmentedPills picker (applies instantly). No visual change in Classic.
- **Verified:** `./gradlew assembleDebug` and `./gradlew test` pass.
- **Undo:** `git reset --hard before-styles`

## 2026-12-11 — Style setting (owner request, tag `before-fixes`)
- **Asked:** Settings gets a "Style" row; the current look is named "Old", default and only option; small registry (enum + one theme-tokens object) so a new style can be added in one place without rewriting screens; no new looks.
- **Did:** `Style` enum (Old) + `style` field / key / `setStyle` in `data/settings/SettingsRepository.kt`; new `ui/theme/Style.kt` with `StyleTokens` (font) and `Styles.of(...)`; `Theme.kt` `Inter` made shared; APPEARANCE panel in `SettingsScreen.kt` now has a read-only Style row showing "Old" (hairline divider between the rows). No visual change.
- **Verified:** `./gradlew assembleDebug` and `./gradlew test` pass (needed a local `sdk.dir`; not committed). Not seen on a device (no phone connected).
- **Undo:** `git reset --hard before-fixes`

## 2026-12-10 — UI polish (owner request, tag `before-ui-polish`)
- **Asked:** small polish only; the look stays. Shared motion tokens, screen transition, dialog fade/rise, one press effect, spacing fixes, nothing animated that must react at once, no motion when "Remove animations" is on.
- **Audit (read from the code; no emulator was running, so no screenshots):**
  - NavHost used the default fade; all dialogs used the system dialog animation (no rise).
  - Press feedback was inconsistent: Material ripple on cards/buttons/dialog TextButtons, none designed.
  - Touch target under 48 dp: FilledButton (44 dp high). Segmented pills are about 36 dp high; NOT changed because enlarging them would change the look (left as is on purpose).
- **Did:** `Theme.kt` (Motion tokens, LocalReduceMotion, motionSpec), `MainActivity` (NavHost transitions), new `ui/theme/DialogMotion.kt`, `Common.kt` (`pressable`, `DialogAction`, FilledButton min height), `BrowseScreen` / `BrowseDialogs` / `WriteScreen` (dialogs and press effect). Commits: shared motion tokens, transitions, dialogs, press feedback, spacing fixes.
- **Not touched:** colours, fonts, icons, layout, features, behaviour, the note text field, list editing, saving logic, navigation routes and back-stack rules.
- **Verified:** `./gradlew assembleDebug` and `./gradlew test` pass. Not seen on a device (no emulator). Dialog motion uses `window.setWindowAnimations(-1)` and the window's alpha/dim; check on the phone that dialogs show one clean fade (no double animation).
- **Undo:** `git reset --hard before-ui-polish`

## 2026-12-10 — B2 "+" button (owner request)
- **Asked:** a plus button at the bottom of B2 (saved notes).
- **Did:** BrowseScreen: round 64 dp filled "+" button, bottom centre (ic_add.xml), opens a NEW blank B1 via MainActivity.startFreshNote() (same path as a fresh app open, back stack cleared). Grid got 112 dp bottom padding so the button never hides the last cards. New parameter BrowseScreen(onNewNote).
- **Test:** B2 → tap + → blank note; write, Back → note saved and listed; + visible with an empty list too.

## 2026-12-10 — Review round 7 fixes
- **Asked:** fix the two list-mode bugs of the seventh review and commit.
- **Did:** Enter at the end of a middle item now puts the cursor in the new item (E-032); a selection that starts or ends inside a prefix leaves no prefix pieces behind (E-033). Committed the earlier uncommitted work (fixes D-I, rounds 3-6) first, as its own commit.
- **Test:** `ListText` + `ListTextTest` compiled with kotlinc 2.2.10: 36/36 checks pass; 400,000 random edits (both styles) with no crash and no line without its prefix. **Run `./gradlew testDebugUnitTest assembleDebug`, then on the phone: "1. a / 2. b", Enter after "a", type "x" → "2. x".**

## 2026-12-10 — Review round 6 fixes
- **Asked:** fix the three bugs of the sixth review.
- **Did:** cleared note asks before delete, ON_STOP never deletes (E-029, replaces E-027); failed saves show "Could not save" instead of crashing (E-030); quick-note rename starts empty (E-031).
- **Test:** list rules still 30/30 on the JVM. **Android code not built here (no SDK): run `./gradlew assembleDebug testDebugUnitTest`, then on the phone: (1) Edit a note, clear it, lock the screen, unlock: the note is still in Browse; (2) Edit, clear, press Back: "Delete note?" appears; (3) Quick note → Rename → Save untouched: stays in Quick.**

## 2026-12-10 — Review round 5 fix
- **Asked:** fix the unreadable-note bug from the fifth review.
- **Did:** an existing but unreadable note is never written over or deleted; new text is saved as a separate note (E-028). `NoteRepository.exists()` added.
- **Test:** not compiled here (no Android SDK). Run `./gradlew assembleDebug testDebugUnitTest`. To check on the phone, make a note file unreadable (for example by removing read permission on the device with a debug build), open it in Edit, and confirm the original file is still there.

## 2026-12-10 — Review round 4 fix
- **Asked:** fix the cleared-note bug from the fourth review.
- **Did:** a saved note that is cleared is deleted, in the foreground (Save, Back) and in the background (Home) (E-027). A new blank note is still never written.
- **Decision for the owner:** clearing a saved note now removes it. If you would rather keep the file (for example, as an empty note), say so and this changes.
- **Test:** not compiled here (no Android SDK). Run `./gradlew assembleDebug testDebugUnitTest`, then test: Edit a note, clear it, press Back, and check it is gone from Browse.

## 2026-12-10 — Review round 3 fixes
- **Asked:** fix the two bugs from the third review and other bugs likely to appear.
- **Did:** Enter inside a prefix no longer splits it (E-025). System Back saves before leaving Write, and a double tap cannot pop two screens (E-026).
- **Test:** `ListText` compiled with kotlinc 2.2.10: 30 JVM checks pass; 400,000 random edits, no crash and no line without its prefix. **`WriteScreen.kt` and `MainActivity.kt` are not built here (no Android SDK): run `./gradlew assembleDebug testDebugUnitTest` and test Back from Edit on the phone.**
- **Still open (owner decision):** after Share, coming back gives a new blank note.

## 2026-12-10 — Re-review fixes D–J
- **Asked:** fix every bug from the re-review, plus anything else found. Never change the SN1 note format.
- **Did:** D atomic write (E-017) · E blank note after process kill (E-018) · F system-bar icons follow the theme (E-019) · G list mode: selection kept, Enter on an empty last item ends the list, typing inside a prefix (E-020–E-022) · H `allowBackup=false` (E-023) · I new note opens with `"write"` (E-024). 7 new JVM checks.
- **Test:** the list rules (`ListText.kt` + `ListTextTest.kt`) were compiled with kotlinc 2.2.10 and all 29 checks pass; a 400,000-edit random test found no crash and no line without a prefix. **The Android code was not built here (no Android SDK): run `./gradlew assembleDebug testDebugUnitTest` and test on the phone.**
- **Open decisions for the owner:** (1) `allowBackup=false` means no automatic move to a new phone. (2) "Enter on an empty item ends the list" is not in SPEC; kept as the checklist says. (3) Share returns to a blank note, because coming back from another app counts as a reopen; not changed.

## 2026-12-09 — Re-review fixes A–C
- **Asked:** fix three bugs found in the review fixes, one at a time, each with `assembleDebug`, `./gradlew test`, an ERRORS entry and a FUNCTION update. Never change the SN1 note file format.
- **Did:**
  A. `ListText.applyEdit`: a one-character Backspace on the prefix of the **first** item keeps the text and only redraws the prefix; an empty first item is dropped, and one empty item stays if it is the only one (E-014).
  B. The join/remove shortcuts now run only for a one-character Backspace on a prefix or a deletion of newlines only. Every other deletion (selection, cut, replace) is applied to the typed text and re-read, so deleted text cannot come back (E-015).
  C. `sessionKey` / `noteSession` removed. A blank note comes from a **new back stack entry**, which has its own ViewModelStore, so rotation after a reopen keeps the text (E-016).
- **Why this way:** the note format, the file names and the storage code are untouched. Each rule now lives in one place: list edits in `ListText.applyEdit`, fresh-note state in the navigation entry.
- **Test:** `./gradlew assembleDebug` and `./gradlew test` after every fix → BUILD SUCCESSFUL, 22/22 JVM checks. **Nothing has been tested on the phone.**
- **Commit:** `Fix A: first list item Backspace`, `Fix B: deleted selection stays deleted`, `Fix C: rotation keeps the note`.

## 2026-12-09 — Code review fixes 1–6 + housekeeping
- **Asked:** fix six bugs from a code review, one at a time, each with a clean `assembleDebug`, an ERRORS entry and a FUNCTION update; then split `BrowseScreen.kt`, finish the AGENTS.md layout and log it here. Never change the note file format (SN1).
- **Did:**
  1. `MainActivity`: `startDestination = "write?noteId={noteId}"`, graph route `root`, `goToBrowse()` pops to `graph.id` (E-008).
  2. `WriteViewModel`: a quick note loads with an empty heading + date-title placeholder, `createdAt` kept (E-009).
  3. `ListText.strip(line, style)` removes only the current style's prefix; `ensureListRendered` draws from the stored body (E-010).
  4. `ListText.applyEdit` reads one keystroke: damaged prefix deletes the item, Backspace at the start of an item joins it above (E-011).
  5. `MainActivity.onRestart` → wait for `NoteRepository.awaitBackgroundSaves()`, new `noteSession` key, fresh B1 with an empty back stack (E-012).
  6. `BrowseViewModel.groups` groups by `LocalDate`; `NoteFormat.dayHeading` adds the year when it is not this year (E-013).
- **Why this way:** the note format, the file names and the folder stay exactly as they were, so notes already on the phone keep working. Every fix keeps its rule in one place: routes in constants, list rules in `ListText`, date labels in `NoteFormat`.
- **Also:** `BrowseScreen.kt` split into `BrowseScreen.kt` (217 lines) + `BrowseDialogs.kt` (141 lines); `AGENTS.md` §3 now shows `AppGraph.kt` and `SimpleNotesApplication.kt`; JUnit 4.13.2 added as `testImplementation` for JVM checks (owner's request in Fix 3, see DEPENDENCIES.md).
- **Test:** `./gradlew assembleDebug` after every fix → BUILD SUCCESSFUL. `./gradlew testDebugUnitTest` → 14/14 checks on the JVM. **Nothing has been tested on the phone.**
- **Commit:** `Fix 1: navigation start destination` … `Fix 6: date groups use the real date`, then `Review housekeeping`.

## 2026-12-09 — Phase N5.3 — Full build, docs and checklist
- **Asked:** build every phase N0–N5 in one run, do not stop for testing.
- **Did:** settings screen (theme + list style), `MainActivity` navigation for all four destinations, `docs/TEST-CHECKLIST.md`, all five docs updated, FUNCTION entries for every file.
- **Why this way:** one continuous run means there is **one** build, at the end, not one per step. The commits below are per phase, but only the final tree was compiled. Stated here so the history is not misread.
- **Test:** `./gradlew assembleDebug` → BUILD SUCCESSFUL. Unit-level check of `NoteFormat`, `ListText`, day headings (8 checks) → 8/8 passed on the JVM. **Nothing has run on the phone.**
- **Commit:** `SimpleNotes: full build, pending phone test`

## 2026-12-09 — Phase N4.1–N4.2 — List mode
- **Asked:** whole note toggles to a list and back; Enter continues numbering.
- **Did:** `ListText` (render/parse/strip), list mode in `WriteViewModel` (toggle, `ensureListRendered`, caret shift after a re-render), list button in B1.
- **Why this way:** the body is stored **without** prefixes; the screen adds them and re-renders after every edit. That makes renumbering after a deleted line automatic (T6) and blocks text on a line without its number.
- **Test:** JVM checks: render, parse round trip, delete-line renumber, Enter adds "4.", lost prefix comes back, bullets, toggle off. All passed. ⏳ not phone-tested.
- **Commit:** `Phase N4: built, not yet phone-tested`

## 2026-12-09 — Phase N3.1–N3.2 — Read and share
- **Asked:** read-only view; Back / Edit / Share.
- **Did:** `ui/read/ReadScreen.kt`; Edit opens B1 with the note id; Share uses `ACTION_SEND` + `text/plain` + `EXTRA_TEXT`.
- **Why this way:** Edit passes the existing id, so the save overwrites the same file (T2).
- **Test:** build only. ⏳ not phone-tested.
- **Commit:** `Phase N3: built, not yet phone-tested`

## 2026-12-09 — Phase N2.1–N2.4 — Saved notes
- **Asked:** card grid, date headings, Named/Quick switch, long-press rename/delete.
- **Did:** `ui/browse/BrowseViewModel.kt`, `ui/browse/BrowseScreen.kt`; rename rewrites the file under a new safe name then deletes the old one; delete asks first.
- **Why this way:** rename-and-delete of the old file keeps the "file name = heading" rule and cannot lose the note, because the new file is written before the old one goes.
- **Test:** build only. ⏳ not phone-tested.
- **Commit:** `Phase N2: built, not yet phone-tested`

## 2026-12-09 — Phase N1.1–N1.4 — Write and save
- **Asked:** note file format, repository, B1, unnamed notes, auto-save, no empty notes.
- **Did:** `Note`, `NoteFormat`, `NoteRepository`, `WriteViewModel`, `WriteScreen`, `ListText`, theme + common UI, `AppGraph`, `SimpleNotesApplication`.
- **Why this way:** one UTF-8 text file per note in `filesDir/notes/`, with a small `SN1` header for title, created/modified time, named flag and list flag. **Format locked after N1:** the reader also accepts files with no header (whole file = body, title from the file name), so any note written before or after this build stays readable. Renaming changes the file name; the header keeps the real title.
- **Test:** `assembleDebug` passed after the two import fixes (E-001, E-002). JVM checks: format round trip with a `/` and `:` in the title, legacy file, date-name fallback. ⏳ not phone-tested.
- **Commit:** `Phase N1: built, not yet phone-tested`

## 2026-12-09 — Phase N0.1 — Project and build
- **Asked:** create the project by hand.
- **Did:** Gradle Kotlin DSL, version catalog, wrapper 9.9.3, AGP 9.5.3 with built-in Kotlin, Compose BOM 2026.12.00, minSdk 33, compileSdk 37.2, package `dev.local.simplenotes`, manifest, Inter font, six vector icons, black window theme.
- **Why this way:** AGP 9 removed the need for the standalone `kotlin-android` plugin, and Compose 1.13 needs API 37.1+ (E-003).
- **Test:** `./gradlew assembleDebug` → BUILD SUCCESSFUL. `adb devices` shows no phone in this environment, so install and open are **not** checked.
- **Commit:** `Phase N0.1: built, not yet phone-tested`

## (start) — Setup — Starter kit created
- **Did:** created AGENTS.md, docs/SPEC.md, ROADMAP.md, FUNCTION.md, AUDIT.md, ERRORS.md, .gitignore. No code yet.
- **Test:** n/a.
- **Commit:** `Starter kit`

---

## Completed phases (summaries)
_(none yet: no phase has passed its "Done when" on the phone)_
