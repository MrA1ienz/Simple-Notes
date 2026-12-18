<div align="center">

# SimpleNotes

A minimal Android notes app that opens straight to a blank page.

![Android](https://img.shields.io/badge/Android-13%2B-black?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-black?logo=kotlin&logoColor=white)
![No Internet](https://img.shields.io/badge/Internet%20permission-none-black)
![License: MIT](https://img.shields.io/badge/License-MIT-black)

<img src="docs/ui/screenshots/Screenshot1.jpg" width="30%" alt="SimpleNotes screenshot" />
<img src="docs/ui/screenshots/Screenshot%202.jpg" width="30%" alt="SimpleNotes screenshot" />
<img src="docs/ui/screenshots/Screenshot%203.jpg" width="30%" alt="SimpleNotes screenshot" />

</div>

## Contents

- [About](#about)
- [Features](#features)
- [Styles and themes](#styles-and-themes)
- [Getting started](#getting-started)
- [Privacy and storage](#privacy-and-storage)
- [Building from source](#building-from-source)
- [Project layout](#project-layout)
- [Tech stack](#tech-stack)
- [Known limitations](#known-limitations)
- [Contributing](#contributing)
- [License](#license)

## About

Open SimpleNotes and you get an empty note, ready to type. There's no folder to pick and no title to fill in first. Leave the screen and the note is saved.

Your notes are listed by date, newest first, and split into named notes and quick ones. Everything is stored as plain text on your phone, and the app has no internet permission.

## Features

### Writing

Every time you open the app it starts a new blank note. You can give it a heading, or skip that and it's labelled with the time and date and marked as unnamed. The note saves automatically when you leave the screen.

A list button turns the whole note into a numbered or bulleted list and back again.

### Browsing

Your notes appear in a grid, grouped by date with the newest first. A switch at the top moves between **Named** notes (ones you gave a heading) and **Quick** notes (the unnamed ones). The + button at the bottom starts a new note.

Long-press a note to rename or delete it.

### Reading

Tap a note to open it read-only, so you can't change it by accident. From there you can go back, switch to editing, or share the text to any app through Android's share sheet.

## Styles and themes

Settings has three choices that work together:

| Setting | Options |
|---|---|
| Style | Classic (default), Polished, Minimal, Mono |
| Theme | AMOLED (default), Dark, Light |
| List style | Numbered or bullets |

<!-- Add "Supreme" to the Style row once that style is in the app. -->

The styles change the look only. Classic is the original design, Polished refines it with gentle motion, Minimal drops boxes and fills for plain text and thin dividers, and Mono uses monospace type, square corners and bracketed buttons. Your choice applies at once and is saved.

## Getting started

### Requirements

Android 13 (API 33) or newer. Tested on a Samsung Galaxy S20 FE running One UI 5.1.

### Install

1. Download `SimpleNotes-release.apk` from the [Releases](../../releases) page.
2. Open it on your phone and allow installs from your browser or file manager if Android asks.

> [!IMPORTANT]
> If a debug build is already installed, uninstall it first. Debug and release builds are signed with different keys, so one can't update the other. Uninstalling deletes your notes, so share or copy out anything you want to keep before you do.

## Privacy and storage

SimpleNotes has no internet permission, so it has no analytics, tracking, ads, accounts or sync. Notes are saved as plain text files in the app's private storage on your phone, and settings are stored there too. Nothing leaves the phone unless you share a note yourself.

## Building from source

You need JDK 17 and the Android SDK with API 33 or newer. Android Studio installs the SDK for you.

```bash
git clone https://github.com/A1ienz/Simple-Notes.git
cd Simple-Notes
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To install it on a connected phone:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Release build

Release signing reads `keystore.properties` from the project root. Git ignores this file; never commit it.

```properties
storeFile=/absolute/path/to/your-release.jks
storePassword=...
keyAlias=release
keyPassword=...
```

```bash
./gradlew assembleRelease
```

Debug builds don't need the file.

## Project layout

```
.
├── app/
│   └── src/main/java/.../
│       ├── MainActivity.kt         # Single activity and navigation
│       ├── ui/write/               # Writing screen and list handling
│       ├── ui/browse/              # Notes grid, rename and delete dialogs
│       └── data/notes/             # Reading and saving note files
├── docs/                           # Spec, UI guide, audit and error log
│   └── ui/screenshots/
├── gradle/                         # Version catalog and Gradle wrapper
├── AGENTS.md                       # Working rules used during development
└── build.gradle.kts
```

The `docs` folder has the full notes:

| File | Contents |
|---|---|
| `docs/SPEC.md` | What each feature does |
| `docs/UI.md` | Layout, styles and design tokens |
| `docs/FUNCTION.md` | How each function works |
| `docs/ERRORS.md` | Bugs found, with cause and fix |
| `docs/AUDIT.md` | Change history and review notes |
| `docs/TEST-CHECKLIST.md` | Manual test steps for a phone |

## Tech stack

Kotlin with Jetpack Compose and Material 3, in a single activity using ViewModel and StateFlow. Notes are plain text files and settings live in DataStore. The build uses Gradle Kotlin DSL with a version catalog. There is no database, no dependency-injection framework and no network library.

## Known limitations

- There is no sync or cloud backup. Uninstalling the app or clearing its storage deletes your notes.
- Lists apply to the whole note, not to part of it.

## Contributing

Issues and pull requests are welcome. Before you open a pull request:

- run `./gradlew assembleDebug`;
- log any bug fix in `docs/ERRORS.md` with its symptom, cause and fix;
- keep to black, white and grey, without gradients, glow or emoji.

The app stays offline, so pull requests that add the internet permission won't be merged.

## License

[MIT](LICENSE)
