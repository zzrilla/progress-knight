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
- **Mobile UI.** Status header with lifespan bar, coins, income / expenses / net per day and
  multipliers; bottom navigation;
  cards with category-coloured progress bars; level-up pulse; tap a job or skill to work on it,
  long-press for its description. Dark and light themes, plus an optional "keep screen awake".
- **IBM Plex type.** Plex Sans for the interface, Plex Serif for headings and the amulet story,
  Plex Mono for save strings (SIL Open Font License, see `licenses/`).

Like the web version, the game only advances while it is open (there is no offline progress).

## Build

Requirements: JDK 17+ and the Android SDK (or just open the `android/` folder in Android Studio).

```sh
cd android
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # engine tests
```

Every push builds both APKs in GitHub Actions (the **Android** workflow); download them from the
run's artifacts.

## Releases

Signed APKs are published as [GitHub Releases](../../../releases). The release key must stay the
same forever: Android refuses to install an update signed with a different key. Keep a backup
of `progress-knight-release.jks` and its passwords somewhere safe.

To let CI sign and publish releases, add these repository secrets
(Settings → Secrets and variables → Actions):

| Secret | Value |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | `base64 -w0 progress-knight-release.jks` |
| `RELEASE_STORE_PASSWORD` | keystore password |
| `RELEASE_KEY_ALIAS` | `progressknight` |
| `RELEASE_KEY_PASSWORD` | key password |

Then either push a tag (`git tag v1.0.1 && git push origin v1.0.1`) or run the **Android**
workflow manually with a version number. Bump the version for every release.

For local release builds, put the same values in an untracked `android/keystore.properties`
(`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Without a key, `assembleRelease` falls
back to the debug key, which is fine for testing but not for publishing.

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
