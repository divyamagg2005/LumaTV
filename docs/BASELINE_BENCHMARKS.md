# Phase 02 measurements

All memory columns are KiB. Heap columns use Alloc from dumpsys meminfo. Baseline values came from the original device verification. Baseline interaction history and sampling delay are unknown.

| TV state | Total PSS | Dalvik allocated | Native allocated |
|---|---:|---:|---:|
| Supplied upstream baseline | 7,790 | 3,947 | 2,947 |
| Debug immediately after launch | 6,031 | 3,111 | 2,930 |
| Debug idle before Apps | 6,081 | 3,065 | 2,947 |
| After first Apps and Back | 8,948 | 4,380 | 3,434 |
| Later on home after three visits | 8,746 | 4,274 | 3,100 |

Idle before discovery was 1,709 KiB below baseline. The final sample was 956 KiB above (+12.3%). Three seconds after the second and third returns PSS reached 12,867 and 12,897 KiB respectively. Private clean memory was 5,216 KiB at both points and later fell to 1,424 KiB. This accounts for most of the transient difference. AppInfo eagerly loads icons during discovery. These samples cannot establish the cause of retained memory or a regression against upstream under identical usage.

One new process (PID 16630) reported 287 ms from Launcher.onCreate entry to first focus and 4,972 KiB PSS at focus. ADB am start -W reported 701 ms TotalTime. These measure different intervals. Neither measures frame rate.

Repeat with identical app inventory, fresh empty slots, same wallpaper and equal idle intervals on both builds. Record Memory before Apps and after each Apps/Back cycle, then again after idle. Compare multiple runs before attributing a change to the refactor.