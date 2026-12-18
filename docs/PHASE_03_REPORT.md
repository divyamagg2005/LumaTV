# Phase 03 · TV verification

The debug APK remains installed on CVTE_MSD338_1G at 192.168.1.5:5555. Android 4.4.4 API 19, 1280 × 720 mdpi, hardware acceleration and 48 MiB memory class were reported by DeviceDiagnostics. No default HOME or manufacturer package was changed.

## What shipped

- Original static TwilightView landscape with optional system wallpaper, image override, shared scrim, time, date and network status. See [design system](DESIGN_SYSTEM.md).
- Setup seeds available media apps followed by launchable alternatives once on unconfigured profiles. An empty Phase 02 defaults marker with no other preferences counts as unconfigured. A deliberately cleared profile with only that marker is indistinguishable. Saved slot assignments and explicit settings take priority. Old custom multi-row layouts stay multi-row.
- ApplicationFragment retains preference keys, protection and launch routing. Menu or long OK opens editing. Left and right moves swap adjacent slots including wraparound. The application library uses AppCatalog, its existing asynchronous loader, a loading message, GridView and shared tile states.
- Returning from the library requests Applications focus when the launcher regains window focus. This also covers external launches. Review of device captures led to extra scale clearance and four fully visible library rows. No Phase 04 rendering work.

## Build and checks

Ran LumaTV.ps1 Build, Install and Launch. Build and Install invoke the same Test-DebugApk checks as Verify. Minimum SDK 14, debug package com.lumatv.launcher.debug, no HOME activity filter, v1 and v2 signatures passed. Output is launcher/build/outputs/apk/debug/launcher-debug.apk (4,318,906 bytes). SHA-256 8B64E529C6C94DA334AB4FAA4583D99C9A67C86F3FDE60C8B43D456E3314B343.

Gradle :launcher:lintDebug passed with two workers, zero errors and 27 warnings. Escaped the drive letter in ignored local.properties, corrected indentation and used a shared string for Leanback package queries. No NewApi or InlinedApi findings remain. Remaining warnings include legacy AsyncTask ownership, exported shortcut receiver, backup, resource, layout and dependency findings. No new runtime library.

## Measurements

Final process PID 19851. KiB are dumpsys meminfo PSS or allocated heap as labeled. The comparison is descriptive. Phase 02 had empty slots and the sampling intervals differed.

| Metric | Phase 02 | Phase 03 |
|---|---:|---:|
| APK MiB | 2.44 | 4.12 |
| Idle PSS KiB | 6,081 | 7,798 |
| Highest sampled interaction PSS KiB | 12,897 | 21,136 |
| Settled PSS KiB | 8,746 | 9,886 |
| ADB TotalTime ms | 701 | 783 |
| Creation to first focus ms | 287 | 370 |

Idle Dalvik/native allocations were 3,265/3,389 KiB. At the highest sampled PSS they were 4,360/10,323 KiB. Settled allocations were 4,548/3,763 KiB. Dalvik allocation stayed well below the memory class. PSS includes shared and native pages. Library loading still has a transient native cost. Early samples about 900 ms into three visits were 15,692, 21,136 and 19,957 KiB. Later in-library samples were 9,512, 10,064 and 10,190 KiB. These samples do not bound instantaneous peaks. The first Phase 03 upgrade including seeding took 1,004 ms on the earlier iteration. The final launch reused those favorites.

All sampled size, memory and launch targets passed. The TV reported frame counts without per-frame durations in gfxinfo. Stable 30 FPS remains unverified.

## Test record

ADB key events exercised arrows, OK, Menu and Back. Three library visits returned focus to Applications. Opened the external CVTE Android Settings activity, changed nothing, and returned to Applications focus. Opened LumaTV preferences and returned to Settings focus. Moved YouTube right and back left, restoring the original order. No matching fatal exception in sampled AndroidRuntime logs. Actual remote long-press timing, reduced motion toggle, custom photo imports, system wallpaper changes, non-default grids, protection and extended endurance remain untested. Readability was reviewed from native screenshots rather than a physical couch position.

| Captured view | Before | After |
|---|---|---|
| Home | [Phase 02](screens/before.png) | [Phase 03](screens/after.png) |
| Library | [Phase 02](screens/library-before.png) | [Phase 03](screens/library-after.png) |

Additional captures show [favorite editing](screens/edit.png) and [library selection](screens/selection.png).

Press Home to leave the test build. LumaTV.ps1 Uninstall removes only the debug package and its private data. To retain data, reinstall a compatible same-key build with Install instead.
