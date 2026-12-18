# Phase 04 · Glass on KitKat

CVTE_MSD338_1G, Android 4.4.4 API 19, accelerated 1280 × 720 mdpi, 48 MiB memory class. The debug package remains separate from HOME. The manufacturer launcher and system wallpaper were not modified.

## Matched TV runs

| Mode | ADB start ms | Creation to focus ms | Idle PSS KiB | Highest sampled interaction PSS KiB | Settled PSS KiB |
|---|---:|---:|---:|---:|---:|
| Phase 03 reference | 783 | 370 | 7,798 | 21,136 | 9,886 |
| Performance | 642 | 307 | 11,249 | 12,475 | 9,784 |
| Balanced | 909 | 465 | 7,301 | 12,679 | 10,015 |
| Enhanced | 676 | 323 | 7,560 | 12,884 | 10,505 |

| Dalvik / native allocated KiB | Idle | At highest interaction PSS | Settled |
|---|---:|---:|---:|
| Performance | 3,216 / 3,603 | 4,508 / 3,993 | 4,350 / 3,781 |
| Balanced | 3,272 / 3,425 | 4,569 / 4,068 | 4,402 / 3,792 |
| Enhanced | 3,235 / 3,422 | 4,658 / 4,071 | 4,925 / 3,858 |

Each row used a debug process restart with saved preferences, LumaTV.ps1 Launch, a short idle and screenshot, four horizontal focus changes and Up, then three Applications/Back cycles. Read dumpsys meminfo about 900 ms into loading, again after two seconds, and a second after returning. The second visit included Down/Up and a screenshot. The last sample followed six more seconds of idle. The process IDs were 7564, 6785 and 8050 respectively. The Balanced run was repeated after a case-insensitive PowerShell match picked up the table header. Only numeric TOTAL rows are reported.

All three matched samples met the stated memory and launch targets. Balanced settled 129 KiB above Phase 03. Results vary with page residency, package caches and system load. Another Balanced idle reading was 12,164 KiB. Do not infer that the more expensive modes use less memory or that brief peaks disappeared. **The first launch after package installation missed the 1.5 s goal** at 1,919 ms, 1,123 ms to focus. Two subsequent Balanced starts took 1,047 and 909 ms. Keep Balanced as the default. Performance is available for immediate remote selection.

## Frame timing and native allocation

Five focus probes per animated mode yielded 19 Balanced callback intervals in 734.547 ms (38.7 ms mean, 66.7 ms maximum) and 36 Enhanced intervals in 664.272 ms (18.5 ms mean, 33.3 ms maximum). Performance skipped scale animations and probes. These are UI thread callback estimates. A sustained 30 FPS presentation rate was not demonstrated. The Enhanced fallback threshold did not trigger during this run.

The first Balanced discovery started with 3,487 KiB native allocation, measured 3,332 KiB after package queries, reached 10,137 KiB during AppInfo icon/label loading and finished that loop at 3,500 KiB. Enhanced similarly went from 3,493 to 10,147 to 3,510 KiB. Another Balanced visit ended the loop near 9,864 KiB before settling. This localizes a transient cost to resource loading, without distinguishing icon decoding from label/resource work. Package queries alone did not explain it. The glass sample was reused across visits. No unbounded icon cache was added.

## Build and validation

LumaTV.ps1 Build and Install both ran verification. Min SDK 14, v1 and v2 signatures passed, debug has no HOME activity filter. APK size 4,324,178 bytes (4.12 MiB), SHA-256 8E93298DC9A39FACA4999E0114C3D5B8B18A8AC37CAFEDCFF60934B386DF7101. Output is launcher/build/outputs/apk/debug/launcher-debug.apk.

Gradle :launcher:lintDebug passed with 0 errors and 27 warnings. The new API 16 callback class is isolated and annotated, and status layout weights were corrected. Remaining findings comprise three lifecycle leak warnings, two preferences writes, two legacy resource/EXIF calls, one dependency warning, two backup/export findings and 17 layout, style, accessibility, localization and resource findings. No NewApi or InlinedApi findings. No largeHeap or additional runtime dependencies.

## Visual review

[Before](screens/phase04-before.png) · [Performance](screens/performance.png) · [Balanced](screens/balanced.png) · [Enhanced](screens/enhanced.png) · [Settings](screens/glass-settings.png) · [Quality](screens/quality.png) · [Library](screens/library-balanced.png) · [Menu](screens/glass-menu.png)

The Apple Design skill review emphasized a single grouped navigation layer, contrast and persistent selection. The outer dock and clock use softer edges than the bright focus ring. The settings list and native menu preserve dense readable text. The native menu still shows its dark interior inside the material frame. The library keeps its plain background. Long app names still ellipsize.

Switching modes changed the renderer within the same process. Confirmed 160 × 90 and 256 × 144 sample logs. [Reduced motion settings](screens/reduce-settings.png) and the [system wallpaper fallback](screens/reduced.png) show the unscaled outlined tile after directional movement, with no new focus probes. Only LumaTV's own Twilight switch was toggled. Custom photo imports, extreme bright backgrounds, forced memory pressure and long-term endurance were not tested.

Restored Balanced, Twilight and normal motion in PID 8050. The sample regenerated at 160 × 90 and focus callbacks resumed. Opened [CVTE Settings from the library](screens/glass-selection.png) without making any changes. Back restored Applications focus and Down returned to the first favorite. No matching fatal exception appeared in the sampled LumaTV.ps1 Logs buffer. Input was sent over ADB. The signed debug build remains installed. Press Home to leave it or use LumaTV.ps1 Uninstall to remove the debug package and its private data only.