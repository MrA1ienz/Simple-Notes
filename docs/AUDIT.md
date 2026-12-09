# AUDIT — log of every change

Newest entry at the **top**. One entry per task. When a phase is finished, replace its entries with a 3–6 line summary under "Completed phases".

---

## Log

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
