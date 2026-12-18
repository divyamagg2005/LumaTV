# Phase 06 · Physical endurance run

## Protocol

CVTE_MSD338_1G, API 19 at 1280 × 720 mdpi. The only installed test target was com.lumatv.launcher.debug. The process was restarted before the sequence. Balanced, normal motion, Twilight and a three-minute idle timeout were in use. The debug app already had favorites. Four horizontal movements and Up selected Applications. [Endurance.ps1](../Endurance.ps1) checks the foreground activity and focus before starting, limits the run to 30 visits, and fails if rows are missing or Back fails to restore Applications. The first script invocation collided with PowerShell's read-only HOME variable before any cycles. The parameter was renamed and the complete test ran once.

Run from the project root with Applications focused. The script writes build/endurance.csv. The [archived CSV](phase06-memory.csv) contains 95 measurements. The clock on the TV read 18:30:20 at start and 18:34:35 at completion on December 18, 2026. All 30 open/populate/Back checks completed in PID 23532. This was an ADB key-event test on real hardware, not physical key timing or a soak test lasting hours.

Each visit samples after a nominal 900 ms, waits two more seconds, checks rows, samples again and returns. Cycles 2, 5, 10, 15, 20, 25 and 30 include Down and Up. Each home sample follows a one-second pause and a focus check. Cycles 3, 10, 20 and 30 have an additional six-second settle. ADB latency adds to these delays.

## Observations

All numbers below are KiB from dumpsys meminfo. Heap columns are Alloc. Dirty and clean columns in the CSV are private pages.

| Cycle | Open PSS | Populated PSS | Home PSS | Settled PSS | Settled Dalvik | Settled native |
|---|---:|---:|---:|---:|---:|---:|
| 1 | 10,473 | 10,542 | 10,897 | — | — | — |
| 3 | 10,225 | 10,233 | 10,065 | 9,921 | 4,165 | 3,781 |
| 10 | 10,437 | 10,053 | 10,369 | 10,133 | 4,166 | 3,808 |
| 20 | 10,561 | 10,185 | 10,457 | 10,217 | 4,165 | 3,816 |
| 30 | 10,568 | 10,244 | 10,532 | 10,276 | 4,166 | 3,825 |

The largest in-library reading was 10,628 at cycle 26. The largest reading including returns was 10,897 after visit 1. Initial PSS at the Applications button was 7,606. The first three matched visits peaked at 10,542 inside the library. Phase 05's three-visit peak of 21,643 was 11,101 higher. Cold transient allocations can fall between probes. The metadata path still measured a larger native allocator spike during separate instrumentation.

The four settled readings rose monotonically by 212, 84 and 59 KiB. Total drift was 355 KiB (3.6%). Settled Dalvik changed by 1 KiB and native allocation by 44 KiB. The samples show small decreasing increments, not proof of a flat footprint. No unbounded retention was demonstrated and a longer run would be needed to exclude slower growth. No forced collection was used.


## Follow-up on the shipped debug binary

The full run used SHA-256 3A9A85F55D7874600011FD3B673FC627161805D4460313130AF96D4DE886D0A3. A later change gates Search grid focus and selection styling. The final APK repeated the first three visits in Balanced (PID 26479) with the same movements and nominal delays plus a screenshot in visit two. It did not repeat the full 30. Each triple below gives PSS, Dalvik allocation and native allocation in KiB.

| Visit | Early | Populated | Return |
|---|---|---|---|
| 1 | 18347 / 3600 / 10238 | 12114 / 4341 / 4045 | 12354 / 4434 / 3945 |
| 2 | 10279 / 4171 / 3939 | 10275 / 4324 / 3940 | 10137 / 4418 / 3840 |
| 3 | 10302 / 4177 / 3963 | 10310 / 4331 / 3964 | 10037 / 4423 / 3860 |

After six seconds the reading was 9936 / 4100 / 3752. The native label high-water log reached 10,325 KiB. This time the early probe caught the transient. Use 18,347 as the observed library peak across both sequences. The 30-cycle peak alone overstates the reduction.

## Automatic clock

With the timeout enabled, no further input after cycle 30 led to automatic activation at 18:37:27.421 TV time. PSS was 10,400 KiB. Right at 18:37:49.481 dismissed the clock and left Applications focused. The key was consumed. This was the actual three-minute timer, independent of preview mode.


## Background timeout on final APK

A third external Settings launch kept the manufacturer Settings activity in front from 18:48:12 through 18:51:20 (188 seconds), with idle_clock verified true. No Clock visible event appeared. Launcher.onPause removes the idle runnable and the window focus guard prevents rearming. The test checks visible behavior and logs, without tracing every Handler dispatch. LumaTV PSS fell from 12,700 to 12,119 KiB, Dalvik allocation from 5,011 to 4,570 and native from 4,148 to 3,985. Back restored Applications. After restoring the original preferences and moving back to the first favorite the sample was 12,639 / 4,557 / 4,432 KiB.
