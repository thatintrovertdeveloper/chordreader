# Repository Guidelines

## Project Overview

Chord Reader is an Android app that fetches chord charts and tabulatures from the web, saves them, and displays them with chords highlighted. Chords can be transposed or capo-adjusted. This repository is a fork of Nolan Lawson's abandoned ChordReader, updated to work with ultimate-guitar.com. License: WTFPL (see `README.md`).

The UI is Kotlin with Jetpack Compose and Material 3. Chord parsing, the domain model, persistence, and web extraction remain Java. There is no DI framework. Do not add one unless explicitly asked.

## Architecture & Data Flow

Single-module app: Gradle `:app` maps to the `ChordReader/` directory (`settings.gradle.kts`). Namespace and applicationId: `com.rotsenacob.materialchordreader`.

Package layout under `ChordReader/src/main/java/com/rotsenacob/materialchordreader/`:

| Package | Purpose |
|---|---|
| `(root)` | Activities and `ChordWebpage` enum. `FindChordsActivity` is the only launcher entry point. `FindChordsActivity.kt`, `AboutActivity.kt`, `SettingsActivity.kt`. |
| `ui.main` | Compose main screen: `FindChordsScreen.kt`, `FindChordsUiState.kt`, dialogs, chord popup. |
| `ui.about`, `ui.settings` | Compose screens for About and Settings. |
| `ui.theme` | `Theme.kt`: Material 3 light/dark color schemes and `ChordReaderTheme`. |
| `chords` | Chord domain model: component enums (`ChordRoot`, `ChordQuality`, `ChordExtended`, `ChordAdded`, `ChordSuspended`, `NoteNaming`) and `Chord`. |
| `chords.regex` | Chord recognition pipeline: regex construction, tokenizer, parser, match holders. |
| `data` | UI theme data (`ColorScheme`) and search engine options (`SearchEngine`). |
| `db` | Manual SQLite persistence (`ChordReaderDBHelper`, `Transposition`). |
| `helper` | Android-facing utilities: files, preferences, chord dictionary, web extraction, transposition, theme wrapping. |
| `util` | Pure-Java/Android-light helpers: logging, string/array/list utilities, `StopWatch`, `EnumMultiMapBuilder`. |

Data flow:

1. **Search** — `FindChordsActivity.performSearch` saves the query to SQLite and loads a Google search URL in a `WebView`.
2. **Fetch** — `CustomWebViewClient.onPageFinished` debounces redirects, identifies the site (`ChordWebpage`), then injected JavaScript calls the `HTMLOUT.showHTML(...)` bridge; `@JavascriptInterface showHTML` posts HTML to the main `Handler`.
3. **Extract** — `WebPageExtractionHelper.extractChordChart` for known sites, else `extractLikelyChordChart` / page text; the user confirms via an editable Compose dialog.
4. **Display** — `ChordParser.findChordsInText` runs on a background `Thread`; saved transposition is applied; `buildUpChordDisplay` rebuilds the text with one range per chord. `FindChordsScreen` renders it as an `AnnotatedString`; chord taps open a fingering popup from `ChordDictionary`.
5. **Persist** — chart text goes to app-specific external storage via `SaveFileHelper`; capo/transpose go to SQLite via `ChordReaderDBHelper`.

Persistence specifics:

- DB `chord_reader.db`, version 1, tables `Queries(_id, query, timestamp)` and `Transpositions(_id, filename, transpose, capo)`. All access is `synchronized (ChordReaderDBHelper.class)`. Bump `DB_VERSION` and `onUpgrade` on schema changes; always `close()` helper instances.
- Saved charts live under `context.getFilesDir()/chord_reader` (legacy charts in `getExternalFilesDir(null)/chord_reader` are migrated once), accessed through `SaveFileHelper` methods that take a `Context`. Do not reintroduce public-storage or shared external-storage paths.

## Key Directories

```text
ChordReader/
  build.gradle.kts
  proguard-rules.pro
  src/main/
    AndroidManifest.xml
    java/com/rotsenacob/materialchordreader/   # production code (Kotlin UI + Java core)
    res/                                 # themes, colors, strings, raw chord data
  src/test/java/com/rotsenacob/materialchordreader/test/   # JUnit 4 unit tests
gradle/libs.versions.toml                # version catalog
settings.gradle.kts                     # repositories + module mapping
```

Agent-skill directories (`agent/`, `.agents/`, `.claude/`, `skills-lock.json`) are local tooling, not app code. Do not wire them into the build.

## Development Commands

The Android SDK must be available via `ANDROID_HOME` / `ANDROID_SDK_ROOT`, or an untracked `local.properties` with `sdk.dir=...`.

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:assembleRelease        # unsigned release APK
./gradlew :app:testDebugUnitTest      # local JVM unit tests
./gradlew :app:lintDebug              # lint report
./gradlew build                      # full assemble + check
```

Run on a device/emulator:

```bash
adb install -r ChordReader/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.rotsenacob.materialchordreader/.FindChordsActivity
```

No custom Gradle tasks, scripts, hooks, or CI exist. Do not run `clean` as a verification step.

## Code Conventions & Common Patterns

- **Language/toolchain**: Kotlin for UI (`ui.*` packages, activities) and web extraction; Java for chord logic, parsing, DB, and file helpers. Java 17 source/target. Compose uses the Kotlin 2.2.10 Compose compiler plugin. Do not add dependencies casually.
- **Formatting**: Java files use tabs and same-line braces. Kotlin files use 4-space indentation and standard Kotlin formatting. Classes `UpperCamelCase`, methods/fields `lowerCamelCase`, constants `UPPER_SNAKE`. Enum constants are domain names such as `Major7`, `Add9`, `Sus4`, `PowerChord`.
- **Logging**: Java classes declare `private static UtilLogger log = new UtilLogger(SomeClass.class);`; Kotlin uses `private val log = UtilLogger(SomeClass::class.java)`. Use `log.d("fmt %s", arg)` / `log.e(e, "...")`. Do not use `android.util.Log` directly. `UtilLogger.DEBUG_MODE` is `false`, so `d/i/w` are no-ops; `e` always logs.
- **Error handling**: catch, log, return a benign default (`null`, `""`, `false`, empty list). Never fail silently; close cursors, streams and DB helpers in `finally`.
- **Threading**: main `Handler` plus plain `Thread` for background work. No coroutines, executors, or Rx.
- **State/UI**: Compose with `FindChordsUiState` (a `mutableStateOf` holder) in `ui.main`. No ViewBinding, no DI. Resource strings via `R.string.*` / `stringResource`.
- **Theming/insets**: activities override `attachBaseContext(Context)` with `ThemeHelper.wrap(newBase)` (maps the Dark/Light/Android color-scheme preference to day/night resources), call `enableEdgeToEdge()`, and use Compose `Scaffold` insets. The manifest uses `Theme.ChordReader.NoActionBar`; Compose supplies the app bars.
- **Resource IDs are non-final** in AGP 9: never use `R.id.*` in `switch` statements; use `if/else`.
- **JS bridge methods** passed to `addJavascriptInterface` must be annotated `@JavascriptInterface`, or they are invisible on API 17+.
- **Legacy APIs are intentional** where they remain (`Activity` subclasses, framework `WebView`, `PowerManager.WakeLock`, `android.preference.PreferenceManager`). Expect deprecation warnings; do not mass-modernize without a request.
- **Index arithmetic**: `ChordInText` offsets are global across `\n`-split lines and are reused when rebuilding displayed text. Off-by-one changes corrupt chord links.
- **Encoding**: sources contain non-ASCII chord aliases (Latin-1 mojibake in `NoteNaming`). Preserve file encoding when editing.

## Important Files

- `ChordReader/src/main/AndroidManifest.xml` — three activities, permissions (`INTERNET`, `WAKE_LOCK`), launcher `exported="true"`, cleartext traffic for arbitrary chord sites.
- `ChordReader/src/main/java/.../FindChordsActivity.kt` — main activity: WebView flow, search, file dialogs, transposition, chord parsing, theme/prefs.
- `.../ui/main/FindChordsScreen.kt` and `.../ui/main/FindChordsUiState.kt` — main Compose UI, dialogs, chord popup, state model.
- `.../AboutActivity.kt` / `.../ui/about/AboutScreen.kt` and `.../SettingsActivity.kt` / `.../ui/settings/SettingsScreen.kt` — Compose About and preferences.
- `.../ui/theme/Theme.kt` — Material 3 color schemes.
- `.../chords/regex/ChordParser.java` / `ChordRegexes.java` / `ChordRegex.java` / `ChordInText.java` / `TokenInText.java` — parsing pipeline and heuristics (`Am I`, `A lady`, `R.` filtering).
- `.../chords/Chord.java` and `NoteNaming.java` plus the component enums — chord model and alias tables.
- `.../helper/WebPageExtractionHelper.kt` — brittle site-specific HTML extraction.
- `.../helper/SaveFileHelper.java`, `.../db/ChordReaderDBHelper.java`, `.../helper/PreferenceHelper.java` — persistence and settings.
- `.../helper/TransposeHelper.java`, `.../helper/ChordDictionary.java`, `.../helper/DialogHelper.java` (transpose/capo bounds) — transposition and fingering data.
- `ChordReader/build.gradle.kts`, `gradle/libs.versions.toml`, `settings.gradle.kts` — build configuration.

## Runtime/Tooling Preferences

| Item | Value |
|---|---|
| AGP | 9.5.3 (`com.android.application`) |
| Gradle | wrapper 9.9.2 |
| Kotlin | 2.2.10 (AGP built-in KGP) |
| Compose | BOM 2026.06.01 (Compose 1.11.4, Material 3 1.4.0) |
| compileSdk / targetSdk | 36 / 36 |
| minSdk | 23 |
| JDK | 17 minimum (Java 17 compile options) |
| Unit tests | JUnit 4.13.2 |
| Version | versionCode 9, versionName 1.0.5 |

- Dependency repositories are centralised in `settings.gradle.kts` (`google()`, `mavenCentral()`, plus `gradlePluginPortal()` for plugins). `FAIL_ON_PROJECT_REPOS` is active: never add a module-level `repositories {}` block.
- Do not add `android.useAndroidX` or Jetifier flags.
- `.gitignore` covers `bin`, `gen`, `*~`, `.gradle/`, `build/`, `local.properties`, `.idea/`, `*.iml`, `.kotlin/`.

## Testing & QA

- Local JVM unit tests only (`src/test`); no `androidTest` source set, no Robolectric, no Mockito, no androidx.test. Adding an Android-dependent test requires new dependencies and `testOptions` configuration first.
- Run: `./gradlew :app:testDebugUnitTest`; HTML report at `ChordReader/build/reports/tests/testDebugUnitTest/index.html`.
- Existing suites (17 tests) cover only pure chord logic:
  - `RegexTest.java` (13) — chord parsing aliases, slash chords, sus/add/7/9/11/13/6/power chords, `containsLineWithChords`.
  - `NoteNamingsTest.java` (3) — English, Northern European, Southern European note naming.
  - `FilteringTest.java` (1) — free-text chord counting heuristics.
- Test conventions: package `com.rotsenacob.materialchordreader.test`, class names `*Test`, methods `testX`, private helpers (`testRegex`, `testNumChords`) around `assertEquals`.
- Chord logic must stay free of Android framework calls: `android.jar` stubs throw in local tests (`returnDefaultValues` is not enabled).
- Known gaps: transposition, `StringUtil`, `ChordDictionary`, `WebPageExtractionHelper`, `SaveFileHelper`, DB helpers, parser edge cases (null/empty input, mixed case, offset correctness), and all Compose UI / activity behavior.
- Lint currently has no errors. Fix lint errors before adding a baseline.
- No coverage threshold is enforced.
