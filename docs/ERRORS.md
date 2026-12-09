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
_(none yet)_
