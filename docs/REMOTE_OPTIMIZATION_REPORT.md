# LumaTV 1.1.1 • reliability and input performance

## Release and access

Installed com.lumatv.launcher 207 over 206 on CVTE_MSD338_1G running Android 4.4.4. The signed production APK is launcher/build/outputs/apk/release/LumaTV-1.1.1.apk (2,365,661 bytes, 2.26 MiB). SHA-256 018F3D2113B442F613D499234E7A807CBB6E3D35AE4D32FB094B0EA754E3137C. Existing signer, minSdk 14, APK v1 and v2 verified. Release lint 0 errors, 12 warnings. Debug 207 ran first on port 8081, then was disabled and stopped. The production server retained the enabled preference and port 8080. Wallpaper and all six favorites matched [the production screen](screens/remote111-home.png).

Open http://192.168.1.5:8080 on the same home network. Reload old tabs once. No credentials or login. Every reachable device on the allowed private subnet can now control the TV. HTTP traffic is unencrypted. Do not send passwords or forward ports. Disable server from LumaTV settings to stop all access. See [setup](REMOTE_SETUP.md), [protocol](REMOTE_PROTOCOL.md), [architecture](REMOTE_ARCHITECTURE.md), [input](REMOTE_INPUT_ENGINE.md) and [rollback](ROLLBACK.md).

## Input results

Windows Chrome, actual TV-hosted debug service, 30 separate browser contexts and 264 actions. Percentiles use nearest rank. Different workloads limit comparison. The old 1170 ms reference combined 90 external keys while the new launcher sample measures native focus movement. Times below are milliseconds.

| Measurement | 1.1.0 median | 1.1.1 median | 1.1.1 p95 |
|---|---:|---:|---:|
| All admission round trips | 8 | 15.8 | 16.6 |
| Launcher direction completion, 180 moves | no isolated data | 16.2 | 24.4 |
| External completion, 18 keys | 1170 | 1127.5 | 1385 |
| Local library tap, 30 | — | 11.6 | 69.9 |
| Local pointer event to send | — | 0.1 | 0.3 |
| Local admission round trip | — | 16 | 16.6 |
| Local parse and route | — | 1 | 2 |
| Local queue including acknowledgement write | — | 2 | 3 |
| Local adapter including main-thread handoff | — | 3 | 10 |
| Local Android dispatch within adapter | — | 2 | 5 |
| External loopback establishment | — | 4 | 15 |
| External shell marker after handshake | — | 11 | 33 |
| External adapter | — | 1116 | 1376 |
| Remaining external command time per sample | — | 1100 | 1342 |

Admission is browser send to first response, including transport and backend work. No synchronized one-way measurement. Completion is browser send to adapter result. All 180 local direction samples changed the Activity focus. Earliest completion 11.1 ms, slowest 118.3 ms. Median dispatch start to next pre-draw 12 ms, p95 about 19 ms in [168 retained log samples](remote111-predraw.txt). These durations overlap. Pre-draw precedes screen presentation. No camera, physical pixel timing or isolated external Android dispatch measurement. Maximum queue wait 10 ms, highest admission 221.8 ms. No backlog failure in this sequence.

### Bottleneck

The external adapter opens a fixed loopback connection, waits for CNXN and submits a validated command. The debug-only shell marker measures until first output. On this TV /system/bin/input launches app_process with input.jar each time. A separate /proc/uptime comparison found 1060 ms for input help without an event, 1150 ms for one key and 1570 ms for five in one invocation. Startup dominates. External keys missed 150 ms. Fastest in the 30-minute run was 1013.7 ms. Holding the sole transport for a roughly 4 ms saving would block desktop development. Batching unknown future keys delays the first response and may send them into a different Activity. No persistent shell, elevated agent, repeated replay or daemon changes.

Local Activity dispatch now uses weak lifecycle tracking, foreground checks and the Android UI thread. Audio has its own small serial queue. HOME uses Android's native HOME intent. The browser sends one action per completed gesture and limits held buttons to outstanding completions. Two local directional gestures completed in 14.8 and 15 ms. Two absolute swipes took 255.2 and 283.5 ms including intentional motion. Two 850 ms holds produced six additional focus changes. This is touch emulation without a cursor. External swipes still incur command startup. No visual scroll displacement benchmark.

## Endurance and resource evidence

[Raw results](remote111.ndjson) from tools/remote-soak.cjs. Run node tools/remote-stats.cjs to summarize. 1800.571 s, 30 library open and Back cycles, six external settings launches and returns, 180 alternating navigation moves and credential-free status heartbeats. One listener at each between-browser sample, same PID 15317. PSS in KiB at five-minute checkpoints was 7953, 10749, 10848, 11011, 11101, 11117 and 11196. Threads rose from 16 to 21. Warm PSS grew 447 KiB after minute five. No long-term leak conclusion. Cumulative process CPU ticks increased from 110 to 5091. Sampled dumpsys CPU was 0–0.6% between cycles. No peak CPU claim. No final validation crash or ANR found in available logs. Buffers can rotate.

Debug launch 927 ms. Production install launch 1072 ms against the earlier 883 ms. Production PSS 7796 KiB idle, 12559 in the library and 12874 after Back. Sampled high is below 30 MiB. No continuous peak sampling. Production ten-key smoke ranged 16.7–79.2 ms with a nearest-rank median of 41.8 ms. Two production clients adjusted and restored volume in 43.9 and 32.1 ms. No debug stage telemetry is returned in production.

## Recovery checks

Desktop Chrome passed new and reopened contexts, obsolete credential removal, two concurrent clients, reload, socket close and simulated browser offline/online. A TV-side debug server restart caused an existing browser to reconnect. Production protocol checks also rejected wrong Host and Origin, invalid keys and coordinates, malformed JSON, retired pairing and unsupported commands. Physical Safari, phone locking, home-screen shortcuts and an actual Wi-Fi outage are unverified. Returning tabs discard stale sockets. A URL change still requires opening the new address. Health was unavailable four seconds after replacement and succeeded after launch.

## Manufacturer sources

Reproduced the previous hotkey picker crash during investigation at 18:18:44 in com.cvte.tv.hotkey.InputSourceActivity.savaCurrentInputSource after about 17 seconds idle. Back before timeout worked. The final code routes Sources to the original InspireMainActivity Source card. It remained foreground beyond 20 seconds without a new exception. Select the Source card if the manufacturer launcher remembers another tab. Watch current input remains separate. No CVTE software changes or direct input commands. Actual port switching through that card was not retested.
## Production reboot and launch evidence

One user-approved reboot. No AC cycle. No TV interaction was required for service recovery. The service was unavailable at 125 seconds of uptime while Android delivered boot broadcasts. ActivityManager explicitly logged starting the production process for RemoteBoot at 19:06:07.760. Health responded about 149.4 seconds after issuing reboot. A Chrome page already open before reboot recovered at 155.3 seconds from monitor start. The manufacturer's TvSettingActivity remained foreground, with production service PSS 3798 KiB. One RemoteService and the original HOME preference were present. The manufacturer launcher was enabled. No ADB, network or factory power settings changed.

After automatic recovery, a separate browser HOME action opened the preferred launcher. Admission took 170.7 ms, the intent adapter finished at 452.1 ms and ActivityManager displayed the launcher in 2193 ms. This first post-boot display missed the 1500 ms target. A subsequent forced cold launch took 2217 ms. At that time dumpsys cpuinfo reported load 17.9 and two Google services using 44% and 31% CPU. Contention is plausible but these measurements cannot isolate its contribution. The server became available after this launcher restart. No other apps were stopped or tuned.

## Reproduction

Use the existing PowerShell workflow with up to two workers. Set TVURL to the debug URL displayed on the TV, with the debug launcher focused. Run tools/remote-test.cjs for access checks, tools/remote-ui.cjs for browser layouts, tools/remote-bench.cjs with ui, local, gesture or restart for focused tests. Run tools/remote-soak.cjs for the 30-minute sequence, starting at the first favorite. It temporarily releases the desktop ADB client for the external command measurements. The browser tools use development-only playwright-core in .build/remote-tests. No test fixtures or browser runtime are required on the TV.

[Mobile browser](screens/remote111-mobile.png) � [Desktop browser](screens/remote111-desktop.png) � [Touch controls](screens/remote111-touch.png)

After an additional 150-second observation period, the last identical cold launch took 971 ms at 19:10:31 with PSS 8345 KiB. The log buffer showed no new fatal exception or ANR. HOME still resolved to production. The HTTP and WebSocket smoke checks passed again and /health returned version 1 after releasing the desktop ADB client. Startup performance varies materially with time since boot.

Recovery APK .build/recovery/LumaTV-1.1.0.apk was verified before building. Use Rollback.ps1 RemoteHelp for disabling network access. Android normally refuses code 206 over installed 207. See docs/ROLLBACK.md for non-destructive recovery options. The signed update is also preserved under .build/recovery/LumaTV-1.1.1.apk.
