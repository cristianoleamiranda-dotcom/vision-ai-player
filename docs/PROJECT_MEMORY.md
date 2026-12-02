# VISION AI PLAYER — Project memory and source of truth

Last reconciled: 2026-12-02

## Product objective

A native Android local media player built with Kotlin, Jetpack Compose and AndroidX Media3. The MVP plays user-selected local audio and video, adapts to phone orientation and display size, and supports background audio through a MediaSession.

**This MVP is not an AI media-enhancement product yet.** It does not perform upscaling, restoration, transcription, cloud processing or generative AI.

## Requirements recovered from the conversation

The accepted product scope includes:

- Local audio/video selection through Android's Storage Access Framework.
- Play, pause, stop, seek, elapsed time, duration and visible playback errors.
- Responsive/adaptive layout, including short landscape screens without clipped controls.
- Orientation options: AUTO, PORTRAIT and LANDSCAPE.
- Video display modes: FIT, FILL (aspect-preserving crop) and ZOOM (additional 1.25x magnification).
- Fullscreen playback, Android Back to exit, and restoration of system bars.
- Persist display preferences across app launches.
- Accessibility semantics and usable controls.
- MediaSessionService background audio, including lock-screen and compatible Bluetooth/media controls.
- Automated tests and a verifiable debug APK/ZIP.
- No API keys, paid services, Play Store publishing, or changes to unrelated repositories.

## Repository history — what actually happened

| Change | Actual scope | Evidence |
| --- | --- | --- |
| PR #1 — Build VISION AI PLAYER Android MVP scaffold | Created the initial native player, Media3 service, local picker and playback controls. | GitHub PR #1 |
| PR #2 — Add responsive display controls and orientation settings | Added FIT/FILL/ZOOM, fullscreen and orientation controls. | Merge commit `4c691e2` |
| PR #3 — Fix player scaling, fullscreen exit and persistent display settings | Modified `MainActivity.kt`: FILL crop, 1.25x ZOOM, Back handling, system-bar restoration, saved display preferences and compact landscape layout. | Merge commit `e71db3c`; PR #3 |
| PR #4 — Build VISION AI PLAYER Android MVP | **Did not implement player features.** It changed CI, README and added formatter tests only. | PR #4 changed files list |

The previous delivery incorrectly described PR #4 and its APK as if new application functionality had been implemented. That was a reporting error. The APK from that run was built from the already-existing app code.

## Current correction branch

Branch: `fix/vision-player-delivery-v2`

Base: `main` after PR #4 merge.

This branch makes the deliverable distinguishable and closes small gaps left by the earlier work:

- Bumps Android version to 0.2.0 / versionCode 2, so Android can identify it as an update to the prior debug build.
- Changes the visible in-app badge from BETA 0.1 to BETA 0.2.
- Adds accessibility descriptions for the media surface, file picker and playback-position control.
- Normalizes invalid or stale saved scale/orientation values.
- Adds unit tests for preference normalization and zoom scaling.
- Packages the APK with build metadata and SHA-256 provenance in a versioned ZIP.
- Adds this project memory, an acceptance matrix and a free developer-resource index.

No changes are made directly to `main` by this branch. The correction must be reviewed in its pull request and must not be auto-merged.

## Decision log and boundaries

- Preserve local-first playback; do not upload user media.
- Keep the app usable without credentials, API keys, subscriptions or external services.
- Do not label the MVP as AI-enabled; the name VISION AI PLAYER is the product name, not proof of AI functionality.
- A green CI build proves build/test/signature checks only. It does not prove installation, playback, TalkBack or Bluetooth behavior on a physical Galaxy S24.
- Physical-device validation remains a separate acceptance step.
- Keep future handoffs grounded in this file, the acceptance matrix and current GitHub branch/PR state; repository evidence overrides stale conversation summaries.
