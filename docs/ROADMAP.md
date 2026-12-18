# ROADMAP — SimpleNotes (start after the launcher)

**Current phase:** all phases built — waiting for the phone test. Styles: Classic/Polished/Minimal/Mono done (tags `after-classic`/`after-polished`/`after-minimal`/`after-mono`).
**Next step:** install, then test N0.1 in docs/TEST-CHECKLIST.md
**Last updated:** 2026-12-12 (session: no code changes; build verified green, signed release APK produced — still not phone-tested)

Tick `[x]` only when "Done when" passes on the phone. Commit after every tick.

> **Status on 2026-12-09:** every step below is written and `./gradlew assembleDebug` passes.
> **No step has been tested on the phone**, so no box is ticked. Two supporting notes:
> - `docs/ui/` has no N01–N06 pictures. The screens were built from `docs/UI.md` and the Stitch HTML in `refrence/`.
> - The whole app was built in one continuous run, so there is one build, not one per step (see AUDIT.md).

## Phase N0: Hello phone
- [ ] N0.1 Create the project by hand (Kotlin DSL, version catalog, Compose, M3, minSdk 33, `dev.local.simplenotes`) and the Gradle wrapper
**Done when:** the empty app installs and opens.
Built: yes. Tested: no.

## Phase N1: Write and save (B1)
- [ ] N1.1 Note file format + NoteRepository (save, load, list)
- [ ] N1.2 B1 screen: heading, line, body, Save button (styled per docs/UI.md from the start)
- [ ] N1.3 No heading → time-and-date name, marked "unnamed"
- [ ] N1.4 Auto-save on leaving. Empty notes are not saved. A new blank note each time it opens
**Done when:** a note survives swiping the app away and restarting the phone.
Built: yes. Tested: no.

## Phase N2: Saved notes (B2)
- [ ] N2.1 Card grid with name + preview
- [ ] N2.2 Date headings, newest to oldest
- [ ] N2.3 Named ⇄ unnamed switch
- [ ] N2.4 Press and hold → Rename / Delete (confirm)
**Done when:** 5 test notes appear in the right groups, and rename/delete work.
Built: yes. Tested: no.

## Phase N3: Read and share (B4)
- [ ] N3.1 Read-only view
- [ ] N3.2 Back / Edit (saves to the same note) / Share (plain text)
**Done when:** editing doesn't create a duplicate, and Share opens the Android share menu.
Built: yes (Share). Tested: no.

## Phase N4: List mode (B3)
- [ ] N4.1 Toggle whole note to list and back
- [ ] N4.2 Enter continues numbering/bullets
**Done when:** a 3-item list works in both directions, and numbering stays correct after deleting a line.
Built: yes. Tested: no.

## Phase N5: Settings + polish
- [ ] N5.1 Theme AMOLED (default) / Dark / Light
- [ ] N5.2 List style numbers / bullets
- [ ] N5.3 Compare every screen with docs/ui/ pictures and docs/UI.md, then fix differences
**Done when:** choices survive a restart, and a week of daily use passes with no lost notes.
Built: yes, except the picture comparison (the N01–N06 pictures are missing; compared against `refrence/` HTML and UI.md instead). Tested: no.

## Owner fixes (2026-12-11, tag `before-fixes`)
- Style setting: Settings → APPEARANCE has a "Style" row showing "Old" (the current look, default and only option); registry in `ui/theme/Style.kt` + `Style` enum in the settings repository for adding a look later.
- Built and JVM-tested (`assembleDebug`, `test`); phone test list is in the owner's reply.

## Styles (owner request, 2026-12-11)
- Settings → Style: Classic (default) / Polished / Minimal / Mono in DataStore, instant, works with AMOLED/Dark/Light. Tags: `before-styles`, `after-classic`, `after-polished`, `after-minimal`, `after-mono`. Built + JVM-tested; not phone-tested (emulator does not attach, E-STYLE-01/03).
