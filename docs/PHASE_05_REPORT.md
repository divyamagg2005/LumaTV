# Phase 05 · TV tools and personalization

Tested on CVTE_MSD338_1G, Android 4.4.4 API 19, 1280 × 720 mdpi, accelerated, 48 MiB memory class. The debug APK remains installed. HOME registration, preferred launcher and firmware were left unchanged. No phone remote module or deployment work was performed.

## Evidence and limits

- [Home](screens/phase05-home.png) and [Control Centre](screens/centre.png) were captured via ADB. Up from the first tile and Left from Applications reaches Controls. Network status reported Wi-Fi. Android returned volume [15](screens/volume1.png), [0](screens/volume2.png) and [16](screens/volume3.png) during the adjustment and mute/restore test. Final level equals the starting level. This checks stream values, not audible output.
- Wi-Fi and system actions both launched CVTE AndroidSettingActivity with the Network card focused. The [source interface](screens/sources.png) opened and was dismissed without choosing a port. The original InspireMainActivity opened with its source card focused. Direct HDMI, AV and live TV switching are not implemented. See [system integrations](SYSTEM_INTEGRATIONS.md).
- [Search](screens/search.png) uses an on-screen Latin keyboard, digits, hyphen, space and delete. Initial testing exposed KitKat returning focus to GridView after each filter. The revised build kept keyboard focus on P after [typing AP](screens/results.png). The first result can also appear selected in the native grid. A search for S launched Settings and Back restored Search. [Recent](screens/recent.png) persisted across upgrade, reopened Settings and restored Recent focus. Only accepted package launches are tracked, up to eight distinct IDs. The keyboard does not cover all writing systems.
- A generated 3840 × 2160 JPEG was staged as Download/LumaTest05.jpg and selected in DocumentsUI. [Image settings](screens/photo-settings.png), [private image](screens/custom.png), [dimming choices](screens/dimming.png) and [40% dimming](screens/dimmed.png) were checked. The imported image survived the update. Restored Twilight, zero dimming, Balanced and normal motion. The private image remains available but inactive. The document picker itself is excluded from screenshots to avoid publishing account information.
- [Weather settings](screens/widgets.png) and [city selection](screens/city.png) were exercised with the Delhi preset. The TV showed [Unavailable](screens/weather.png) after 13 seconds. Weather was [turned off again](screens/restored.png). Live HTTPS success, cache reuse and a disconnected TV were not verified. ADB used Wi-Fi throughout. No certificate checks were relaxed.
- [Clock preview](screens/clock05.png) exited on Right, restoring Controls without activating it. The three-minute automatic trigger and every remote hardware key were not tested. Android can intercept Home or Power before the activity receives them. The idle feature remains off by default.
- Physical TV tests used ADB key events. Control Centre's graphics and motion shortcuts share the existing settings, but were not separately toggled in this run. Dock layout routes to existing settings. All preview images are actual TV captures. Review followed the Apple Design skill's focus, hierarchy and legibility guidance. Physical viewing distance was not measured.

## Balanced measurements

| Metric | Phase 04 | Phase 05 |
|---|---:|---:|
| Subsequent process start, ms | 909 | 808 |
| Creation to focus, ms | 465 | 404 |
| Idle process PSS, KiB | 7,301 | 7,490 |
| Highest sampled library PSS, KiB | 12,679 | 21,643 |
| Settled process PSS, KiB | 10,015 | 10,204 |
| APK MiB | 4.12 | 4.13 |

PID 14006 used Twilight and Balanced. A debug-only process restart, focus cycle and three library visits followed the Phase 04 protocol. Early PSS readings after approximately 900 ms were 12,682, 10,259 and 21,643 KiB. Later library readings were 12,905, 10,283 and 10,592 KiB. Back restored Applications. Six additional idle seconds followed the final one-second return sample. Dalvik/native allocated KiB were 3,333/3,432 idle, 4,441/10,438 at the library peak and 4,559/3,887 settled. Third visit icon and label instrumentation reached 9,899 KiB native allocation. No sustained FPS inference was made.

The highest sample across the broader feature tests was 29,240 KiB PSS during custom-image search on the first Phase 05 iteration, with 6,709 KiB Dalvik and 11,358 KiB native allocation. Final APK launch with the custom image took 1,079 ms and measured 12,945 KiB PSS after startup. Final two-letter search measured 12,327 KiB PSS and 6,635 KiB Dalvik. These are snapshots, not absolute peaks. The sampled targets passed.

## Artifact and checks

LumaTV.ps1 Build, Install and Launch succeeded. The built-in verification confirmed minSdk 14, package com.lumatv.launcher.debug, no HOME activity filter and APK v1/v2 signatures. The APK is launcher/build/outputs/apk/debug/launcher-debug.apk, 4,334,373 bytes. SHA-256 D90D6790C633770BDB06B09782C1291EA7BB12E4C5DCFDC29FB78645E3BC7BEB.

Lint finished with 0 errors and 27 warnings after moving new dynamic text into format resources. Remaining issues are three legacy AsyncTask lifecycle warnings, two preference writes, two resource/EXIF API advisories, one dependency advisory, two export/backup warnings and 17 layout, resource, style, accessibility and RTL warnings. No NewApi or InlinedApi issue remained. No matching fatal exception appeared in sampled logs. No new runtime dependency was added.
