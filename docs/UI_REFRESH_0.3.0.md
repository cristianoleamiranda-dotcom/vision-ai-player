# VISION AI PLAYER 0.3.0 — Interface refresh

## Interface
- SIGNAL dark palette retained: Void, Graphite, Signal Blue and Ice.
- Portrait: 16:9 video stage, then a scrollable playback/control panel.
- Landscape: video stage and controls side by side to make use of short screen height.
- Clearer now-playing area and local-file picker action.
- Dedicated play/pause, stop, seek, time and fullscreen controls.
- FIT, FILL, ZOOM and AUTO / VERTICAL / HORIZONTAL preferences remain available and persistent.

## Playback boundary
The Media3 PlaybackService, MediaSession, MediaController, local document picker and background audio path are unchanged. This release is a UI/layout update, not an AI enhancement release.

## Validation
CI must pass unit tests, Android lint, assembleDebug, package/signature checks and artifact ZIP integrity. Physical-device checks remain pending until installed and tested on an Android phone.

CI artifact delivery is tied to the pull-request validation run.
