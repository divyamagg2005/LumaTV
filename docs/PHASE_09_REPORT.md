Historical 1.1.0 report. For the current access model and release see [1.1.1](REMOTE_OPTIMIZATION_REPORT.md).

# Luma Remote • implementation checklist

- [x] 09A • prove LAN and cross-app control in debug
- [x] 09B • authenticated backend
- [x] 09C • browser UI
- [x] 09D • advanced input
- [x] 09E • integration and discovery
- [x] 09F • endurance and production release

- [ ] Physical phone confirmation

## Installed release

LumaTV 1.1.0 (206), com.lumatv.launcher, updated from the actual installed 1.0.2 (205). Android HOME preference remained intact. The [before](screens/remote-before.png) and [after](screens/remote-home.png) screens show the same six favorites, wallpaper and layout. Original launcher enabled. No boot mode, daemon, security, router or firmware changes. ADB client disconnected after setup so phone keys can use the single local transport.

## Pair a phone

Use home Wi-Fi and [open the remote](http://192.168.1.5:8080) or scan the [verified TV QR](screens/remote-production.png). Addresses can change. Open the sliders icon in LumaTV, choose Luma Remote, then Pair a device. Enter the six digits in the browser within two minutes. In Safari select Share, Add to Home Screen, Add if available. Open the shortcut and pair again if it uses separate storage. See [browser limitations](REMOTE_PWA_COMPATIBILITY.md). Plain HTTP exposes traffic to LAN observers. Only use on trusted networks and never send passwords.

## Features and implementation

TV-hosted HTML, CSS and JavaScript use same-origin HTTP and versioned WebSocket messages to the opt-in KitKat service. A paired session, capability checks, rate limits and serial queue precede native app, audio and system-intent adapters. Validated keys, English text and 720p touch commands use a fixed local daemon connection. A desktop ADB session can block this connection. [Architecture](REMOTE_ARCHITECTURE.md), [protocol](REMOTE_PROTOCOL.md), [controls](REMOTE_INPUT_ENGINE.md), [setup](REMOTE_SETUP.md), [mobile](screens/remote-mobile.png) and [desktop](screens/remote-desktop.png).

D-pad, Back, contextual Home/Menu, volume and zero/restore, favorites, search and launch, original launcher and touch gestures are available. OEM sources opened but a delayed vendor callback crashed once. Home may toggle back to the TV input. Keep the original remote available. No verified true mouse, scroll wheel, Unicode, media, channel, direct HDMI, remote screensaver control, streaming, standby or wake. User-reported Bootup mode untouched. The approved debug reboot test showed delayed startup. Android and networking must be available.

## Measurements

| Metric | Phase 07 reference | 1.1.0 production |
|---|---:|---:|
| APK MiB | 1.98 | 2.26 |
| Idle PSS KiB | 7043 | 10778 |
| Library sampled high KiB | 10268 | 21375 |
| Settled KiB | 9941 | 14267 |
| Launch ms | 819 | 883 after install |
| Lint errors / warnings | 0 / 12 | 0 / 13 |

Production PSS samples include the enabled service. Cold start was measured before enabling it. Debug endurance lasted 1804.566 seconds with 30 connection and settings/return cycles. Browser command admission median 8 ms and p95 32 ms. Key completion median 1170 ms, p95 1492 ms. No end-to-end display timing claim. See [validation and limits](PHASE_09F_REPORT.md).

## Artifacts and recovery

- launcher/build/outputs/apk/release/LumaTV-1.1.0.apk, SHA256 74183765E69A48A6608CDB654FDBEBA65DD3798A04290971AC0201CA10435771
- launcher/build/outputs/apk/debug/launcher-debug.apk, SHA256 97DDFB72DBDBAD53396F6ED1A0FA0ECBC3BC413EAA39A169DEF96D2408D32C54
- Both minSdk 14 and v1/v2 verified. Test-only components excluded. Debug HOME query only, no HOME filter.
- .build/recovery/LumaTV-1.0.0.apk and .build/recovery/LumaTV-1.0.2.apk retained. Checkpoints under .build/phase09.
- Disable server from Luma Remote settings. See [rollback](ROLLBACK.md) before attempting package recovery. A downgrade over version code 206 is blocked. No unattended uninstall.

Future work includes improving key latency, verifying source-picker reliability and independent Wi-Fi recovery, and testing more physical browsers. New adapters must retain explicit validation and consent.
