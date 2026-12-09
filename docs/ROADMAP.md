# ROADMAP — SimpleNotes (start after the launcher)

**Current phase:** N0
**Next step:** N0.1
**Last updated:** (AI fills this in)

Tick `[x]` only when "Done when" passes on the phone. Commit after every tick.

## Phase N0: Hello phone
- [ ] N0.1 Create the project by hand (Kotlin DSL, version catalog, Compose, M3, minSdk 33, `dev.local.simplenotes`) and the Gradle wrapper
**Done when:** the empty app installs and opens.

## Phase N1: Write and save (B1)
- [ ] N1.1 Note file format + NoteRepository (save, load, list)
- [ ] N1.2 B1 screen: heading, line, body, Save button (styled per docs/UI.md from the start)
- [ ] N1.3 No heading → time-and-date name, marked "unnamed"
- [ ] N1.4 Auto-save on leaving. Empty notes are not saved. A new blank note each time it opens
**Done when:** a note survives swiping the app away and restarting the phone.

## Phase N2: Saved notes (B2)
- [ ] N2.1 Card grid with name + preview
- [ ] N2.2 Date headings, newest to oldest
- [ ] N2.3 Named ⇄ unnamed switch
- [ ] N2.4 Press and hold → Rename / Delete (confirm)
**Done when:** 5 test notes appear in the right groups, and rename/delete work.

## Phase N3: Read and share (B4)
- [ ] N3.1 Read-only view
- [ ] N3.2 Back / Edit (saves to the same note) / Share (plain text)
**Done when:** editing doesn't create a duplicate, and Share opens the Android share menu.

## Phase N4: List mode (B3)
- [ ] N4.1 Toggle whole note to list and back
- [ ] N4.2 Enter continues numbering/bullets
**Done when:** a 3-item list works in both directions, and numbering stays correct after deleting a line.

## Phase N5: Settings + polish
- [ ] N5.1 Theme AMOLED (default) / Dark / Light
- [ ] N5.2 List style numbers / bullets
- [ ] N5.3 Compare every screen with docs/ui/ pictures and docs/UI.md, then fix differences
**Done when:** choices survive a restart, and a week of daily use passes with no lost notes.
