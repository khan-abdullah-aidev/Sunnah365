# Building and releasing Sunnah365

## What this project is

A native Android app (Kotlin + Jetpack Compose), package `com.sunnah365.learn`,
built to update the existing Play Store listing rather than create a new one.

- **Offline by design.** The manifest declares no `INTERNET` permission at all,
  so the app cannot make a network call even by accident. No ads, no analytics,
  no cloud sync, no Firebase, no third-party backend.
- **All content is bundled** in `app/src/main/assets/content/days.json` — see
  [CONTENT_EDITING.md](CONTENT_EDITING.md).
- **Progress is stored locally** in app-private storage (DataStore).

## Prerequisites

- JDK 17
- Android SDK with platform `android-35` and build-tools `35.0.0`
- Gradle 8.9 (or use Android Studio, which brings its own)

Point the build at your SDK by creating `local.properties`:

```
sdk.dir=/path/to/android-sdk
```

## Everyday builds

```bash
./gradlew assembleDebug
```

## Release build

The release build is signed with **your existing Play App Signing upload key**.
This project never generates a keystore of its own — you supply it.

Set these four properties (either in `~/.gradle/gradle.properties`, which keeps
them out of the repo, or as environment variables of the same name):

```
SUNNAH365_KEYSTORE_PATH=/absolute/path/to/upload-keystore.jks
SUNNAH365_KEYSTORE_PASSWORD=...
SUNNAH365_KEY_ALIAS=...
SUNNAH365_KEY_PASSWORD=...
```

Then:

```bash
./gradlew bundleRelease
```

The upload artifact is `app/build/outputs/bundle/release/app-release.aab`.

If those properties are absent the release build still runs but produces an
**unsigned** artifact — useful for size checks, not uploadable.

### Never commit the keystore

Keep the `.jks` file and its passwords out of version control. If the upload key
is lost, Play Console recovery is a slow manual process.

## Uploading as an update (not a new listing)

The listing is matched by package name, which is already fixed to
`com.sunnah365.learn` in `app/build.gradle.kts`. Two things to check each release:

1. **`versionCode` must be higher than the currently published one.** Look up the
   live value in Play Console → Production → Releases, then set
   `versionCode` in `app/build.gradle.kts` above it. Play rejects a re-used code.
2. **`versionName`** is the human-facing string ("1.0.1"). Bump it for your own
   clarity; Play does not enforce it.

Upload the `.aab` to the existing Sunnah365 app in Play Console. Because the
package name matches and the upload key is the same, it installs as an update.

### `minSdk` note

This build targets `minSdk 26`. If the currently published app allows older
devices, those users will stop receiving updates. Check the live app's
`minSdk` in Play Console before shipping; if it's lower and you need to keep
those users, lower it here and add a raster launcher icon fallback.

## Size budget

The brief caps the app at 20MB. Current levers, if it ever creeps up:

- `resourceConfigurations` is limited to `en`/`hi`, dropping other locales.
- R8 minification and resource shrinking are on for release.
- Fonts are the largest asset (~1.1MB total). They are already subset to Latin +
  Devanagari and pinned to single weights; the Devanagari faces are the bulk and
  must keep their shaping tables, so don't subset them further by glyph.
- Google Play serves per-device slices from the `.aab`, so a user's actual
  download is smaller than the full artifact.

Check the size of what you're about to upload:

```bash
ls -lh app/build/outputs/bundle/release/app-release.aab
```
