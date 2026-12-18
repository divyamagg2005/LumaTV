# Phase 06 · LumaTV reliability review

## Artifact and scope

The Gradle wrapper ran with at most two workers. LumaTV.ps1 Build and Install both invoked APK verification. The debug artifact is launcher/build/outputs/apk/debug/launcher-debug.apk, 4,340,580 bytes (4.14 MiB). SHA-256 131C1585B3A244C6D0A48C37753A9D046E66E90F8DEA0DEF1AD24E5573F04C69. Package com.lumatv.launcher.debug, minimum SDK 14, API 19 execution, JAR v1 and v2 signatures verified. No HOME intent filter in debug. Manufacturer launcher, preferred HOME, network debugging and firmware settings were left alone.

[Performance and cache design](PERFORMANCE.md) · [Endurance protocol and full data](ENDURANCE_TESTS.md)

## Static analysis

Gradle :launcher:lintDebug passed with 0 errors and 12 warnings. The 27 incoming warnings were reviewed individually by category. No lint baseline or new suppression was used. Two interim errors regarding Toast duration and AppCompat image inheritance were corrected using the framework duration constant and existing support library. The debug running-low constant is guarded at API 16.

| Incoming finding | Count | Disposition |
|---|---:|---|
| ApplySharedPref | 2 | Verify PIN attempt persistence before success and use apply for the retry clock correction. |
| ExifInterface | 1 | Retain the KitKat framework reader for existing orientation handling. AndroidX would add a new dependency. |
| RedundantLabel | 1 | Inherit LumaTV application label. |
| GradleDependency | 1 | Keep the tested support-v7 25.4.0. A support stack upgrade needs its own regression pass. |
| DiscouragedApi | 1 | Legacy shortcut resource names are supplied by other packages, so static IDs cannot replace that lookup. |
| ExportedReceiver | 1 | Retain compatibility with third-party legacy shortcut requests. This TV did not advertise an INSTALL_SHORTCUT permission. Reject unavailable, protected, internal and nonexported targets, excessively long names and additional pending requests. A request still requires confirmation. Sender authenticity is not guaranteed. |
| DataExtractionRules | 1 | Disabled app backup, including modern cloud and device transfer exclusions. This also excludes preference migration via Android backup. In-place updates retain preferences. |
| StaticFieldLeak | 3 | Static weak-owner tasks for wallpaper reset, PIN save and verification. |
| UseCompoundDrawables | 1 | Keep dynamic battery image and label sizing separate. |
| MergeRootFrame | 1 | Retain the layered wallpaper, dimming, scrim and fragment host. |
| Overdraw | 1 | Lint infers the theme statically. Grid mode clears the window drawable at runtime. |
| UnusedResources | 2 | Removed obsolete slot seed array and unused button style. |
| UselessParent | 1 | Flattened battery row. |
| ButtonOrder | 1 | Preserve existing remote spatial order for folder actions and trailing Cancel. |
| ButtonStyle | 4 | Apply native borderless action style. |
| ContentDescription | 1 | Decorative battery icon is redundant with the adjacent level text. Empty favorites now announce the slot number. |
| RtlHardcoded | 4 | Keep physical left/right in the current LTR-only home. Full RTL support remains separate work. |

No NewApi errors or unguarded inlined API warnings remained. The exported receiver and LTR-only navigation are residual limitations. Package replacement, folder editing, PIN and legacy shortcut edge cases were reviewed in code without destructive changes to the TV.


## Hardware findings

See [the comparison table](PERFORMANCE.md#hardware-comparison) for both builds. Thirty populated library visits completed in one process with focus restored each time. Settled PSS drifted upward 355 KiB over four checkpoints. Settled Dalvik rose 1 KiB. This does not establish zero growth. The final Search revision repeated three visits. Short focus samples included intervals up to 50 ms. Sustained display rate remains unknown.

The initial upgrade over a running instance produced an Android package lookup failure during replacement at 18:25:51 (PID 21103, unable to instantiate android.app.Application). The next process launched. For subsequent installs the workflow stopped only com.lumatv.launcher.debug before running Install. The package replacement race remains a reason to close the debug app first. An earlier Search test inadvertently opened AirPlay because the grid took focus. No AirPlay settings were edited.

## Weather and offline behavior

With the Delhi preset the TV reported SSLHandshakeException followed by SSLProtocolException at 18:40:51. A host curl request with validation enabled returned the expected current temperature field. The TV failed during TLS negotiation before HTTP parsing. The logs cannot isolate the precise cipher, protocol, certificate chain or intermediary. No custom trust manager, insecure fallback or credentials were used. Weather remains optional and off. A working secure TV fetch is unverified.

F9 exposed NONE (simulated) in [Control Centre](screens/phase06-offline.png) and logged “weather offline, no request”. Library opening, directional input and Back worked. Simulation was then cleared. This exercises launcher logic only. ADB stayed connected over Wi-Fi and no actual network outage was induced.

## Visual review at 1280 × 720

Review used the installed Apple Design Skill for hierarchy, focus legibility, spacing and restraint, retaining Twilight. These are physical framebuffer captures. Ambient glare and sofa-distance legibility still depend on the installation.

- [Home](screens/phase06-home.png) keeps the clock separate from the dock. Dark surfaces hold contrast across the horizon and the pale outline stays inside the safe area.
- [Library](screens/library-phase06-final.png) has aligned icon boxes and one clear selected tile. Long titles can truncate, including Simple TV. [Settings selected](screens/phase06-external.png) shows fourth-row reachability. Opening that tile twice brought com.cvte.tv.androidsetting to the foreground. Back restored Applications both times.
- [Control Centre](screens/phase06-centre.png) separates status from actions. The long volume row has a full-width focus outline. Small diagnostic text is secondary.
- [Search](screens/phase06-search.png) now gates result focus until Down on the bottom keyboard row. A typed A filtered the list, [Down selected the first result](screens/phase06-results.png) and [Up restored the last key](screens/phase06-key.png). Reopening started at A. No competing highlights remained.
- [Wallpaper](screens/phase06-wallpaper.png) uses the system preference highlight with clear disabled scaling. Secondary descriptions are smaller than home text. The global restore action was left alone.
- [Clock](screens/phase06-clock.png) uses restrained blue-gray on black and a safe inset. See the automatic activation test in [Endurance](ENDURANCE_TESTS.md).

- [Favorite context menu](screens/phase06-menu.png) keeps the target app name visible. The active row is bright above a dimmed dock. Back dismissed it without editing a favorite.

## Mode changes and sampled workload

Balanced was the initial default for the benchmark. The saved personal preference at the start of this work was Enhanced. [Performance with Reduce motion](screens/phase06-performance.png) was tested with [the system wallpaper](screens/phase06-system.png). Horizontal focus movement still worked. The log showed quality 0, Twilight false and reduced true. Restoring Twilight and Enhanced produced a 256 × 144 glass sample with normal motion. Only LumaTV's wallpaper choice changed.

| Checkpoint | PSS KiB | Dalvik Alloc KiB | Native Alloc KiB |
|---|---:|---:|---:|
| Weather after handshake failure, endurance build | 12,618 | 4,822 | 4,642 |
| Simulated offline, endurance build | 12,793 | 4,732 | 4,373 |
| Search after keyboard return, final | 11,078 | 4,544 | 4,257 |
| Wallpaper preferences, final | 11,762 | 4,680 | 4,445 |
| LumaTV behind external settings, first / second | 12,032 / 12,020 | 4,673 / 4,400 | 3,871 / 3,875 |
| Return from second launch | 12,218 | 4,568 | 4,149 |
| Performance, reduced motion | 12,189 | 4,555 | 4,408 |
| Enhanced, Twilight restored | 12,870 | 4,684 | 4,437 |
| Favorite menu | 12,922 | 4,883 | 4,574 |

Across the documented workload including the library, 18,347 KiB was below the 25 MiB goal. Phase 05's broader sample reached 29,240 KiB. The broader sequences and sampling points differ, so this is not a controlled percentage improvement. A later Enhanced sample after the menu was 12,922 KiB with Dalvik 4,952. The under-12 MiB settled result applies to the matched Balanced library test. Enhanced after broader use was above that threshold. Dalvik allocations remained well below the 48 MiB class at these checkpoints.

## Reproduction and safety

Run LumaTV.ps1 Build, Verify, Install and Launch on Windows from the project root, using the debug package. Use Memory and Logs for spot checks. Keep volume and device settings unchanged. Use Endurance.ps1 only with Applications focused as described in the protocol. To roll back, exit to the existing manufacturer HOME. The Uninstall action targets only the debug package and removes its local data. Retain a same-key previous APK for an in-place rollback where compatible. No deployment, ADB configuration or remote-control service is part of Phase 06.


## Final device state

The [background timeout check](ENDURANCE_TESTS.md#background-timeout-on-final-apk) passed. Final event-buffer inspection contained only the earlier replacement crash for LumaTV, with no matching ANR or later crash. Logs are bounded. Enhanced, normal motion, Twilight, idle clock off and weather off were restored. Balanced remains the initial default. The debug app was left open. External launches can update local Recent ordering.
