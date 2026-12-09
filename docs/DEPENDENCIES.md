# DEPENDENCIES — everything SimpleNotes needs

Add **only** what is listed here. Anything new needs the owner's OK and gets added to this file.
Versions are picked by the AI in Phase N0 (newest stable versions that work together), written into `gradle/libs.versions.toml`, and copied into the table at the bottom.

## 1. Tools on the laptop
Same as FocusLauncher (see ../SETUP.md): JDK 21, Android SDK (platform-tools, newest platform, build-tools), Gradle wrapper, Git.

## 2. Gradle plugins
Android Gradle Plugin · Kotlin Android · Kotlin Compose compiler plugin. (**No KSP**, because there's no database.)

## 3. Libraries
| Library | Used for |
|---|---|
| `androidx.core:core-ktx` | Kotlin helpers |
| `androidx.activity:activity-compose` | Hosts Compose |
| Compose BOM + `ui`, `ui-graphics`, `ui-tooling-preview`, `foundation`, `material3` | Screens, grid, long-press, segmented controls |
| `androidx.lifecycle:lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` | ViewModels + auto-save on leaving (ON_STOP) |
| `androidx.navigation:navigation-compose` | Moving between B1 / B2 / B4 / Settings |
| `androidx.datastore:datastore-preferences` | Theme + list style |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | Saving files off the main thread |
| Debug only: `androidx.compose.ui:ui-tooling` | Previews |

## 4. Bundled files
Inter font (Regular, Medium, Light) in `res/font/`. Needed outline icons as vector drawables in `res/drawable/`. No `material-icons-extended`.

## 5. Built into Android
Note files (`Context.filesDir`), sharing (`Intent.ACTION_SEND`, `text/plain`).

## 6. Permissions
**None.** No internet and no storage permission (the app's private folder needs none).

## 7. Explicitly NOT used
Room/SQLite, Hilt/Koin, Firebase, any internet library, XML layouts.

## Chosen versions (filled in by the AI in Phase N0)
| Item | Version |
|---|---|
| compileSdk / targetSdk | |
| AGP | |
| Kotlin | |
| Compose BOM | |
