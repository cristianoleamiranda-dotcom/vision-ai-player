# VISION AI PLAYER

Native Android media-player MVP built with Kotlin, Jetpack Compose and AndroidX Media3 (ExoPlayer).

## Current scope

- Open audio and video files through Android's system document picker.
- Play, pause and stop local media.
- Display video through Media3 PlayerView.
- Show playback position, duration and a seek slider.
- Dark SIGNAL interface: Void Black, Deep Graphite, Signal Blue and Ice White.
- Uses Android's Storage Access Framework; no broad storage permission is requested.

**Important:** despite the product name, this MVP does not yet include AI enhancement, restoration, upscaling, transcription or cloud processing. It currently provides local media playback only.

## Technical baseline

- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- compileSdk / targetSdk 35
- minSdk 26 (Android 8.0)
- AndroidX Media3 1.10.1 (compatible with the current compileSdk 35 toolchain)
- Jetpack Compose BOM 2024.12.01

Media3 1.11.1 requires compileSdk 36 or later. This MVP stays on 1.10.1 until the Android Gradle Plugin, Gradle and compile SDK toolchain are upgraded together.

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
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

## Install on a Samsung Galaxy S24

1. Download the APK artifact from a successful Actions run.
2. Extract the ZIP on the phone.
3. Open the APK and allow installation from that source if Android asks.
4. Launch **VISION AI PLAYER** and select a local audio or video file.

## Privacy and limitations

- Media is selected locally using Android's document picker.
- The app does not currently upload selected files to a server.
- Playback compatibility depends on Android/Media3 codec support and the selected file's format.
- No release signing configuration or Play Store publishing setup is included.

## Development branch

`feat/vision-ai-player-mvp`

Changes should be reviewed in the pull request before merging into `main`.
