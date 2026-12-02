# Free developer resources used for VISION AI PLAYER

The following resources are public learning material or open-source references. They do not require paid subscriptions to read or study. Any hosted CI service can still have usage limits; this project does not rely on a paid CI tier.

## Android media and playback

- [AndroidX Media3 repository](https://github.com/androidx/media) — official AndroidX media libraries, ExoPlayer, UI and MediaSession. Apache-2.0.
- [Media3 migration guide and sample-app references](https://developer.android.com/media/media3/exoplayer/migration-guide) — official developer guidance and links to the Media3 session demo and UAMP.
- [Jetpack Media3 documentation](https://developer.android.com/media/media3) — official Media3 concepts and implementation guides.
- [Android UAMP repository](https://github.com/android/uamp) — historical multi-form-factor audio-player reference. **Deprecated and no longer maintained**; use for architectural study only, not as the current implementation baseline.

## Accessibility and quality

- [Compose accessibility semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics) — accessible descriptions and semantic information for assistive technologies.
- [Compose accessibility testing](https://developer.android.com/develop/ui/compose/accessibility/testing) — automated semantics checks and manual TalkBack/Switch Access testing.
- [Android app accessibility testing](https://developer.android.com/guide/topics/ui/accessibility/testing) — device-level inspection and testing guidance.

## Git, GitHub and repository workflow

- [GitHub Skills](https://skills.github.com/) — free interactive courses, including Introduction to GitHub, pull-request review, merge conflicts and branching.
- [Introduction to GitHub exercise](https://github.com/skills/introduction-to-github) — practice branches, commits and pull requests.
- [GitHub Git and GitHub learning resources](https://docs.github.com/en/get-started/start-your-journey/git-and-github-learning-resources) — official documentation, courses and training links.
- [Learn Git Branching](https://learngitbranching.js.org/) — interactive Git branching practice.

## Browser debugging tool

- [Chrome DevTools MCP](https://github.com/ChromeDevTools/chrome-devtools-mcp) — open-source MCP server for browser automation, console inspection, network debugging and performance traces. Apache-2.0. Useful for web surfaces and browser QA; it does not replace Android emulator/device testing.

## How these resources are applied

- Media3 is the playback engine and session architecture reference.
- Compose semantics guidance informs the accessibility additions.
- GitHub Skills and Learn Git Branching inform branch/PR discipline: implement on a feature branch, inspect the diff, validate CI, and leave merge decisions explicit.
- Chrome DevTools MCP is recorded for future web-based QA, not claimed as an Android testing tool.
