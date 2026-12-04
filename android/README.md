# Progress Knight for Android

A native Android version of Progress Knight, written in Kotlin with Jetpack Compose and Material 3.

| Jobs | Skills | Shop | Light theme |
|---|---|---|---|
| ![](docs/jobs-dark.png) | ![](docs/skills-dark.png) | ![](docs/shop-dark.png) | ![](docs/jobs-light.png) |

## What's in it

- **Same game.** `game/` is a line-by-line port of `js/main.js` and `js/classes.js`: the same
  formulas, unlocks, rebirths and evil. CI plays the same 31,000 ticks through the original
  web game (in headless Chromium) and through the Kotlin engine, and fails if any number differs.
- **Local saves.** Progress is stored as JSON in the app's private storage (`files/save.json`),
  written atomically every 3 seconds and whenever the app leaves the screen. It is also included in
  Android backup and device-to-device transfer.
- **Export / import.** Settings → Export copies a save string to the clipboard. Import accepts
  strings from this app **and from the web version's export box**, so you can carry a run over.
- **Mobile UI.** Status header with lifespan bar, coins and multipliers; bottom navigation;
  cards with category-coloured progress bars; level-up pulse; tap a job or skill to work on it,
  long-press for its description. Dark and light themes, plus an optional "keep screen awake".

Like the web version, the game only advances while it is open (there is no offline progress).

## Build

Requirements: JDK 17+ and the Android SDK (or just open the `android/` folder in Android Studio).

```sh
cd android
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # engine tests
```

The release build (`./gradlew assembleRelease`) is minified and signed with the debug key so it
installs directly; configure your own signing key before publishing to a store.

Every push builds both APKs in GitHub Actions (the **Android** workflow); download them from the
run's artifacts.

## Layout

```
app/src/main/java/com/progressknight/
  game/Data.kt     static content: jobs, skills, items, requirements, descriptions
  game/Game.kt     the simulation (pure Kotlin, unit-testable)
  game/Save.kt     save format, web-save import, atomic file storage
  game/Format.kt   number and coin formatting
  ui/              Compose screens, theme, view model (20 ticks/s game loop)
scripts/parity.js  runs the reference playthrough against the web game
```
