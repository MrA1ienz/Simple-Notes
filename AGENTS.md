# AGENTS.md — Rulebook for the AI working on SimpleNotes

You are helping a **beginner** build a personal Android notes app by "vibe coding."
The owner tests on one phone and does not read Kotlin fluently. Follow every rule below.
If a request conflicts with these rules or with docs/SPEC.md, **stop and ask**. Don't guess.

## 1. Start of every session (read in this order)
1. This file.
2. `docs/ROADMAP.md`: find **Current phase** and the next unticked step.
3. `docs/FUNCTION.md`: learn what each file does **instead of reading all the code.**
4. `docs/ERRORS.md`: the "Known traps" section and any errors from the current phase.
5. Only the `docs/SPEC.md` sections the current step needs.
5b. For any task that draws or changes a screen: `docs/UI.md` (style guide) and the matching picture in `docs/ui/`.
6. Open code files **only** if you will change them.

## 2. Locked decisions (never change without the owner's explicit OK)
| Area | Decision |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3, single Activity |
| Build | Gradle Kotlin DSL, version catalog (`gradle/libs.versions.toml`), Gradle wrapper |
| Android versions | minSdk **33**. compileSdk/targetSdk = newest platform installed |
| Settings storage | Jetpack DataStore (Preferences) |
| Notes storage | **Plain text files** in the app's private folder (`filesDir/notes/`). No database |
| Code pattern | ViewModel + StateFlow. No dependency-injection library |
| Network | **None.** No INTERNET permission |
| Tooling | Command line only. Build with `./gradlew` |
| Package name | `dev.local.simplenotes` |
| Distribution | Personal use, installed by USB |
| Phone | Samsung Galaxy S20 FE 5G (SM-G781V), Android 13, One UI 5.1 |

Never add a new library without asking first. **`docs/DEPENDENCIES.md` is the complete allowed list.** If something new is approved, add it there.

## 3. Folder layout for the code
```
app/src/main/java/dev/local/simplenotes/
  MainActivity.kt
  SimpleNotesApplication.kt   application class (starts the container)
  AppGraph.kt                 app container, no DI library
  ui/theme/        AMOLED / Dark / Light
  ui/write/        B1 (write) + B3 list button
  ui/browse/       B2 (saved notes grid)
  ui/read/         B4 (read-only view)
  ui/settings/     settings
  data/notes/      reading/writing note files
  data/settings/   DataStore
```
- One screen or one job per file. Files under ~300 lines. Each file starts with a 1–3 line comment saying what it does.
- Log tag `"SimpleNotes"`.

## 4. How to work
- **Every screen follows `docs/UI.md`** (pure monochrome, Inter, greyscale icons). Never invent colours or styles. If a picture in `docs/ui/` exists for the screen, match it. Never paste Stitch's HTML code; rebuild the screen in Compose.
- **One roadmap step per task.** Smallest change that meets "Done when." Don't touch unrelated code.
- Give complete files or exact edits. No silent placeholders.
- After coding, tell the owner in plain language: what changed, the command to run, what to tap, and what they should see.
- Fix causes, not symptoms. Check ERRORS.md first.
- **Never lose a note.** Any change to saving, renaming or deleting must be tested with existing notes present.

## 5. End-of-task checklist (MANDATORY, every task)
1. **docs/FUNCTION.md:** update the entry for every file created/changed/renamed/deleted.
2. **docs/AUDIT.md:** one entry at the top.
3. **docs/ERRORS.md:** one entry per error met, including ones you fixed yourself.
3b. **docs/DEPENDENCIES.md:** if versions were chosen or a dependency/permission was added, update it.
4. **docs/ROADMAP.md:** tick steps, update "Current phase / Next step."
5. Suggest a commit message: `Phase NX.Y: <what now works>`.

If the docs and the code disagree, the code is the truth: fix the doc and note it in AUDIT.md.
SPEC.md changes only when the owner says so. Compress AUDIT.md per finished phase. Never delete ERRORS.md entries.
