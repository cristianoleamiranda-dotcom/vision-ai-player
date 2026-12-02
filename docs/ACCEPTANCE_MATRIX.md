# VISION AI PLAYER — Acceptance matrix

| Requirement | Implementation / test evidence | Verification still required |
| --- | --- | --- |
| Select local audio and video | Android OpenDocument picker with audio/video MIME types; Storage Access Framework | Select and play representative files on Galaxy S24 |
| Play / pause / stop / seek | MediaController controls and Compose progress slider | Test with audio and video; confirm seek behavior |
| Elapsed time and duration | Media3 position/duration display and formatter unit tests | Confirm with short and long files |
| Playback errors | Player.Listener error state | Test unsupported/corrupt media |
| FIT / FILL / ZOOM | PlayerView FIT or aspect-preserving ZOOM resize; ZOOM adds 1.25x | Test portrait, landscape and differing aspect ratios |
| Orientation AUTO / PORTRAIT / LANDSCAPE | Requested orientation setting and persisted preference | Rotate device and relaunch app |
| Fullscreen / Back | Immersive system-bar handling and BackHandler | Enter fullscreen, press Back, verify system bars return |
| Preference persistence | SharedPreferences; invalid values normalized by PlayerDisplaySettings | Change options, close/reopen app |
| Compact landscape layout | Scrollable short-landscape layout | Verify no clipped controls on device |
| Accessibility | Semantics descriptions on media surface, file picker and playback position; icon controls have descriptions | Manually inspect with TalkBack and Switch Access |
| Background audio | MediaSessionService owns ExoPlayer and MediaSession | Lock screen, notification controls and compatible Bluetooth headset |
| Distinct installable update | versionName 0.3.0, versionCode 3, visible BETA 0.3 badge | Confirm Android updates prior debug build rather than presenting a confusing identical version |
| Build integrity | CI unit tests, lint, assembleDebug, apksigner, aapt and ZIP integrity | Review latest successful Actions run and artifact metadata |
| Local-first / no paid dependency | No API key, network upload or paid service in MVP scope | Review future dependency changes before adding services |

## Evidence labels

- **Automated:** proven by the corresponding passing GitHub Actions step and test report.
- **Code inspected:** implementation is present, but runtime behavior is not yet proven.
- **Device pending:** requires a physical Android device and user-visible interaction.

Do not mark a device-pending item complete from a successful CI build.
