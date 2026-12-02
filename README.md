# VISION AI PLAYER

Native Android media player built with Kotlin, Jetpack Compose and AndroidX Media3 (ExoPlayer). Current candidate: **0.3.0** (version code 3). This is a local player; AI processing is not part of this release.

## Features

- Select local audio and video with Android's system document picker (Storage Access Framework).
- Play, pause, stop and seek with a playback progress slider and elapsed/total time.
- Render video in the app through Media3 PlayerView.
- Keep audio playback running when the activity is backgrounded or the screen is locked through Media3 MediaSessionService.
- Expose playback actions to Android media controls, lock screen and compatible Bluetooth/headset controls.
- Display connection and playback errors in the player interface.
- Persist display preferences and normalize invalid saved values safely.
- Provide descriptive accessibility semantics for the media surface, file picker and playback position.
- SIGNAL dark visual identity.

## SIGNAL palette

| Token | Color |
| --- | --- |
| Void Black | `#07090E` |
| Deep Graphite | `#101B2D` |
| Signal Blue | `#2768FF` |
| Ice White | `#DCEAFF` |
| Alert Red | `#E33A42` |

## Technical baseline

- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- Gradle 8.9 (provided by the CI workflow)
- JDK 17
- compileSdk / targetSdk 35
- minSdk 26 (Android 8.0)
- AndroidX Media3 1.8.1 (ExoPlayer, UI and Session)
- Jetpack Compose BOM 2024.12.01

Media3 1.8.1 is pinned for compatibility with this compileSdk 35 / AGP 8.7.3 baseline.

## Playback architecture

- `PlaybackService` owns ExoPlayer and the Media3 `MediaSession`.
- `MainActivity` connects through `MediaController`; it does not own the playback engine.
- Android's Storage Access Framework grants access only to files the user selects; no broad storage permission is requested.
- Android media playback foreground-service permissions are declared in the manifest.

On Android 13 and later, media-session notifications are handled as media notifications. Device settings and manufacturer behavior can affect lock-screen presentation.

## Build and download the APK

The GitHub Actions workflow is `.github/workflows/android-apk.yml`. Candidate builds use a versioned artifact containing the APK and `BUILD-METADATA.txt` with the source commit and SHA-256 checksum.

1. Open the repository's **Actions** tab.
2. Select **Android APK**.
3. Push to `fix/vision-player-delivery-v2` or open its pull request; Actions starts automatically.
4. Wait for unit tests, Android lint, APK build, package-ID check and APK signature verification to pass.
5. Open the successful run and download the `VISION-AI-PLAYER-v0.3.0` artifact.
6. Extract the ZIP to obtain `VISION-AI-PLAYER-v0.3.0-debug.apk` and `BUILD-METADATA.txt`.

The artifact is a debug APK for testing, not a Play Store release and not signed with a production key. Its version code is 3 so Android can distinguish it from the earlier 0.1.0 debug build. Artifacts are retained for 14 days.

## Local build

A Gradle Wrapper is not currently committed. Use Android Studio with JDK 17 and Gradle 8.9 installed, then run from the repository root:

```bash
gradle testDebugUnitTest
gradle lintDebug
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Install on Samsung Galaxy S24

1. Download the `VISION-AI-PLAYER-v0.3.0` artifact from a successful Actions run and extract the ZIP.
2. If an earlier CI debug build is installed and Android refuses the update because the CI debug signing certificate changed, uninstall the old **VISION AI PLAYER** debug app first. This resets its local display preferences.
3. Open `VISION-AI-PLAYER-v0.3.0-debug.apk` from **My Files**.
4. If Android blocks the installer, open **Settings → Security and privacy → More security settings → Install unknown apps**, then allow the app used to open the APK (for example, My Files or Chrome). Disable this permission again after installation.
5. Confirm installation and open **VISION AI PLAYER** from the app drawer. The top badge should show **BETA 0.3**.
6. Tap the folder icon, choose an audio or video file, and test play/pause, seek and stop.
7. For audio, lock the screen and verify playback and the system media controls. Bluetooth controls depend on the headset and Android settings.

The app's minSdk is 26 (Android 8.0); the Galaxy S24 meets this API-level requirement. Physical installation and playback still need confirmation on the target phone.

## Privacy and limitations

- Selected media is processed locally; the app does not upload files to a server.
- No API keys, paid services or cloud processing are included.
- Codec compatibility depends on Android/Media3 and the selected file.
- Background playback and lock-screen controls depend on Android version and device settings.
- No AI enhancement, restoration, upscaling, transcription or other AI feature is included in this MVP.
- No Play Store publishing or production signing configuration is included.

## Development

The responsive interface refresh is isolated on `feat/vision-player-ui-v03`. Review the pull request and validate the APK on the Galaxy S24 before merging. Do not treat CI success as proof of physical-device behavior.

See [project history and requirements](docs/PROJECT_MEMORY.md), [acceptance matrix](docs/ACCEPTANCE_MATRIX.md), and [free developer resources](docs/DEVELOPER_RESOURCES.md), and [audit of the user's other repositories](docs/USER_REPO_AUDIT.md).
