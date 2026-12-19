# 09F • validation

CVTE_MSD338_1G, API 19. The debug test build ran tools/remote-endurance.cjs through desktop Chrome on Wi-Fi. The browser paired once and reloaded with the same session across 30 WebSocket connections. Each cycle sent Right, Left, Android Settings and Home. It checked authenticated HTTP status about every ten seconds between bursts. Elapsed 1,804,566 ms. All 120 actions returned ok. Foreground HOME checked every five cycles, not every individual frame. PID 3093 stayed constant. Available log buffer showed no Luma crash or ANR. Log rotation limits historical coverage.

| Metric | Median ms | p95 ms | Max ms |
|---|---:|---:|---:|
| Command admission | 8 | 32 | 219 |
| Command completion | 1140 | 1424 | 2034 |
| Key completion | 1170 | 1492 | 2034 |
| Settings completion | 26 | 40 | 262 |
| Authentication | 21 | 42 | 655 |

Nearest rank, browser timestamps. Key completion includes local daemon connection and KitKat input process startup on each operation. Acknowledgement meets the network goal while held navigation remains slow. No measured visual latency or sustained FPS. A persistent general shell is deliberately excluded.

| Seconds | PSS KiB | Java allocated KiB | Native allocated KiB | Threads |
|---:|---:|---:|---:|---:|
|4|4312|3177|1728|15|
|304|4845|2952|1685|14|
|604|4817|3047|1741|15|
|904|4870|3168|1798|15|
|1204|4926|3258|1837|15|
|1504|4966|2956|1691|15|
|1804|4950|3065|1746|15|

One listening/established tcp6 entry on 8080 at each checkpoint. Net PSS +638 KiB, +105 after warmup. Sampling covers the background debug service while production HOME runs separately. Cold debug app listing peaked at a sampled 24,071 KiB in 09B. No long-term stability guarantee or continuous CPU trace. Raw [measurements](remote-endurance.ndjson) can be summarized with `node tools/remote-results.cjs docs/remote-endurance.ndjson`.

The targets test launched com.cvte.tv.androidsetting via catalog, original InspireMainActivity and InputSourceActivity. ActivityManager confirmed all three, and the picker held focus. Earlier checks covered two clients, bad origin, unauthorized and malformed messages, duplicates, audio restoration, touch and text. No media receiver, true mouse, channel or power tests.

Development only: build with -PremoteFixture to include tools/remote-fixture in debug. The DUMP-protected Probe opens a short-lived code for private run-as access. Set TVURL and TVPIN in a transient process only. Use tools/remote-test.cjs, tools/remote-ui.cjs and tools/remote-endurance.cjs with playwright-core 1.56.1 under .build/remote-tests. Endurance temporarily releases and reconnects the desktop client. Keep the TV free during the run. New runs should use a fresh build/endurance.ndjson. No test fixture in either distribution APK.

Final release lint 0 errors and 13 warnings. Twelve inherited items cover legacy Exif and support library, resource reflection, existing shortcut receiver, layouts, button order and RTL. The additional SecureRandom warning concerns API 18 and earlier. Remote start is restricted to API 19. Neither remote service nor boot receiver is exported.
## Production follow-up

Normal debug installed without the fixture. Launch 1162 ms. Test pairing removed through Manage paired devices, debug server disabled. Production 206 installed in place with Release.ps1 Install and existing certificate. Production launch after install 883 ms. The explicit MAIN HOME launch resolved to LumaTV in 593 ms and preferred-xml retained its record. One Home key press brought up TV_HOME. The vendor routes this key contextually. Existing favorites and wallpaper matched the before/after images. No private preference dump or forced data migration. Manufacturer launcher remained enabled. Production RemoteSettings displayed Ready, QR decoded, one service and /health version 1 after disconnecting desktop ADB.

No Luma crash or ANR identified. A subsequent review of AndroidRuntime found **one manufacturer crash** at 17:56:49 in com.cvte.tv.hotkey.InputSourceActivity.savaCurrentInputSource line 302 from a delayed callback at line 343 after the targets test. Source selection is partial. Opening the picker succeeded but reliable completion is unproven. The request uses the same launcher flag as Control Centre. The vendor exception invalidates any blanket zero-crash claim. Avoid relying on the picker unattended. Use the physical remote as fallback. No direct switching or manufacturer modification attempted.

Production PSS samples in KiB with server on were 10479 in the panel, 10778 idle after settings, 21375 and 14156 in library, 14228 shortly after Back and 14267 later. Peak sampled library Java allocation 4769 KiB, native allocation 10677 KiB at the first library sample. Baseline comparisons are directional because sample times differ. Library native allocation fell to 4407 KiB by the next sample. CPU usage, visual input delay, long-term leaks, auto recovery after forced network interruption, actual external editor input and sustained frame rate remain unverified.
