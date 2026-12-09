# FUNCTION — what every file does

Purpose: the AI reads this **instead of re-reading all the code**. It must stay accurate.
Update it in every task, for every file created, changed, renamed or deleted (AGENTS.md §6).

## Entry format (copy for each file)

```
### app/src/main/java/dev/local/simplenotes/ui/write/WriteScreen.kt
- **Does:** draws B1: heading, line, body, Save / List / go-to-B2 buttons.
- **Key parts:** `WriteScreen()` composable; `HeadingField()`; `BodyField()`.
- **Uses:** WriteViewModel (state), NoteRepository (files).
- **Used by:** MainActivity (start page).
- **Data:** reads theme + list style from SettingsRepository.
- **Watch out:** must stay under 300 lines; auto-save runs when the screen is left (ON_STOP).
- **Last changed:** Phase 1.2
```

Keep each entry short (3–8 lines). Group by folder, in the same order as AGENTS.md §3.

---

## Build & config files
_(none yet; Phase 0 adds settings.gradle.kts, build.gradle.kts, gradle/libs.versions.toml, AndroidManifest.xml …)_

## Kotlin source
_(none yet)_

