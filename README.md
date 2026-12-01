# VISION AI PLAYER

Native Android media-player MVP built with Kotlin, Jetpack Compose and AndroidX Media3 (ExoPlayer).

## Current scope

- Open local audio and video files through Android's system document picker.
- Play, pause, stop and seek through a Compose interface.
- Render video through Media3 PlayerView.
- Run audio playback in a Media3 MediaSessionService after the activity is backgrounded or the screen is locked.
- Expose media controls to Android system surfaces, lock screen and compatible Bluetooth/headset controls through MediaSession.
- Use Android's Storage Access Framework; no broad storage permission is requested.
- Dark SIGNAL interface: Void Black, Deep Graphite, Signal Blue and Ice White.

**Important:** despite the product name, this MVP does not yet include AI enhancement, restoration, upscaling, transcription or cloud processing. It currently provides local media playback only. Background audio is the target use case; video playback is intended for the foreground UI.

## Technical baseline

- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- compileSdk / targetSdk 35
- minSdk 26 (Android 8.0)
- AndroidX Media3 1.10.1 (ExoPlayer, UI and Session)
- Jetpack Compose BOM 2024.12.01

Media3 1.11.1 requires compileSdk 36 or later. This MVP stays on 1.10.1 until the Android Gradle Plugin, Gradle and compile SDK toolchain are upgraded together.

## Background playback architecture

- `PlaybackService` owns the ExoPlayer instance and Media3 `MediaSession`.
- `MainActivity` connects to that session through `MediaController`; it does not own or release the playback engine.
- Media3 manages the media notification and foreground-service lifecycle while audio is playing.
- Android foreground-service permissions for media playback are declared in the manifest.

On Android 13 and later, media-session notifications are treated as media notifications by the platform. Device settings and manufacturer behavior can still affect notification visibility and lock-screen presentation.

## Build in GitHub Actions

The workflow is at `.github/workflows/android-apk.yml`.

1. Open the repository's **Actions** tab.
2. Select **Android APK**.
3. Choose **Run workflow** and select `feat/vision-ai-player-mvp`.
4. Wait for all build steps to finish successfully.
5. Open the completed run and download the `VISION-AI-PLAYER-APK` artifact.

The APK is a debug build for testing. It is not a Play Store release and is not signed with a production signing key.

## Build locally

The project currently uses the Gradle executable installed by GitHub Actions. A Gradle Wrapper is not yet committed. For a local build, use Android Studio with JDK 17 and Gradle 8.9 available, then run:

```bash
gradle testDebugUnitTest
gradle lintDebug
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

## Install on a Samsung Galaxy S24

1. Download the APK artifact from a successful Actions run.
2. Extract the ZIP on the phone.
3. Open the APK and allow installation from that source if Android asks.
4. Launch **VISION AI PLAYER**, select an audio file, start playback and lock the screen to test background playback.
5. Test pause/play from the lock screen and compatible Bluetooth headset controls.

## Privacy and limitations

- Media is selected locally using Android's document picker.
- The app does not currently upload selected files to a server.
- Playback compatibility depends on Android/Media3 codec support and the selected file's format.
- Lock-screen and Bluetooth control availability depends on Android version, connected device and system settings.
- No release signing configuration or Play Store publishing setup is included.
- Physical playback and lock-screen behavior still require validation on a real device.

## Development branch

`feat/vision-ai-player-mvp`

Changes should be reviewed in the pull request before merging into `main`.
