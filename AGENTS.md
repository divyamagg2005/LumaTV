# LumaTV engineering requirements

- Keep the complete launcher usable on Android 4.4.4 API 19. Preserve minSdk 14 and APK v1 signing. Guard newer APIs and test fallback paths.
- Use native Java and lightweight framework views. Justify any new runtime dependency with measured cost and need. No Compose, Flutter, React Native or WebView home screen.
- Use the wrapper, at most two Gradle workers and a 1 GiB Gradle heap. No IDE or emulator prerequisite.
- Never require root, firmware changes or modification of the manufacturer launcher. Keep debug out of HOME and preserve rollback. Only manage our developer package through the device script.
- Avoid unnecessary services, polling, continuous bitmap processing and unbounded caches. Scope listeners to visible UI. Measure PSS on the TV against docs/BASELINE_BENCHMARKS.md.
- Design for 1280 x 720 mdpi with scalable dp/sp, weighted layouts and safe edges. Review from the couch with arrows, OK, Menu and Back. Require predictable focus, visible return focus, legible labels and a focus cue independent of color.
- Use the installed Apple Design skill for design reviews. Adapt hierarchy, contrast, consistency and feedback to TV. LumaTV should use its own visual language of quiet backgrounds, clear type and a restrained luminous focus outline. Avoid live blur and costly motion. No Phase 03 visuals without approval.
- Preserve Apache 2.0 LICENSE, NOTICE, upstream headers and attribution. Identify modifications. Keep logs free of secrets.
## Luma Remote
- Keep opt-in LAN-only HTTP and WebSocket operation, exact origin and host checks, bounded connections and explicit adapter allowlists. Since 1.1.1 all local clients have control without login when enabled. Never forward ports. Keep external inputs typed, never silently retry. Use native dispatch only on resumed, focused app windows. Never log text payloads.
- No remote shell API, arbitrary intents, ADB configuration changes, boot mode changes or unverified power controls. Maintain the native launcher path when remote is off.
- Use the remoteFixture Gradle property only for controlled debug testing. Never distribute the fixture. Test the ordinary debug APK before shipping. See docs/REMOTE_SETUP.md and docs/REMOTE_ARCHITECTURE.md.

## Backward compatibility
- Inventory existing launcher, remote, protocol and preference behavior before every update. Extend it additively. Preserve working controls and fast paths, startup, HOME and recovery. Test old and new workflows on debug before release. Block deployment on regressions and document unsupported additions.
