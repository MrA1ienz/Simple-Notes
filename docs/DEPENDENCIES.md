# DEPENDENCIES — everything SimpleNotes needs

Add **only** what is listed here. Anything new needs the owner's OK and gets added to this file.

## 1. Tools on the laptop
Same as FocusLauncher (see ../SETUP.md): JDK 21, Android SDK (platform-tools, newest platform, build-tools), Gradle wrapper, Git.
Built and checked with: JDK 21, Gradle 9.9.3 (wrapper), Android platform 37.2, build-tools 37.0.0.

## 2. Gradle plugins
Android Gradle Plugin · Kotlin Compose compiler plugin. (**No KSP**, because there's no database.)

> **Note for AGP 9:** the standalone `org.jetbrains.kotlin.android` plugin is **not** used. AGP 9 has built-in Kotlin support, and the plugin crashes on it.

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
| Test only: `junit:junit` | JVM checks of the list rules (`./gradlew testDebugUnitTest`). Approved by the owner in the code review (Fix 3). Never shipped in the app |

## 4. Bundled files
Inter font (Regular, Medium, Light) in `res/font/`. Outline icons as vector drawables in `res/drawable/` (grid, list, settings, back, edit, share, app icon). No `material-icons-extended`.

## 5. Built into Android
Note files (`Context.filesDir`), sharing (`Intent.ACTION_SEND`, `text/plain`). Dates use `java.time` (fine on minSdk 33).

## 6. Permissions
**None.** No internet and no storage permission (the app's private folder needs none).

## 7. Explicitly NOT used
Room/SQLite, Hilt/Koin, Firebase, any internet library, XML layouts. JUnit is here **only** as `testImplementation` for JVM checks of pure Kotlin logic; no instrumented or Compose UI test library.

## Chosen versions (filled in by the AI in Phase N0)

| Item | Version |
|---|---|
| compileSdk / targetSdk | 37 with `compileSdkMinor = 2` / 37 |
| minSdk | 33 |
| AGP | 9.5.3 |
| Kotlin (built-in, via AGP) | 2.2.10 |
| Compose compiler plugin | 2.2.10 |
| Compose BOM | 2026.12.00 |
| Gradle | 9.9.3 |
| core-ktx | 1.19.1 |
| activity-compose | 1.13.0 |
| lifecycle | 2.11.1 |
| navigation-compose | 2.10.2 |
| datastore-preferences | 1.3.0 |
| kotlinx-coroutines-android | 1.11.0 |
| build-tools | 37.0.0 |
| JDK | 21 |
| JUnit | 4.13.2 (test only) |

If the laptop installed a different newest platform, change `compileSdk` / `compileSdkMinor` / `targetSdk` in `app/build.gradle.kts` to match, and record it here.
