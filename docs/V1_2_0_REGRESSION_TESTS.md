# 1.2.0 regression evidence

21 December 2026 · CVTE_MSD338_1G on API 19, real TV and desktop Chrome over the home LAN. No physical phone or IR capture. See [inventory](REMOTE_BUTTON_CAPABILITIES.md) and [menu evidence](MANUFACTURER_MENU_INTEGRATION.md).

## New controls

- Debug browser verification used an editable address field in com.android.browser. Twenty rapid taps produced exactly 01234567899887766000. All ten separate digit commands appended 0123456789 in order. Nothing was submitted. Initial individual command completion 1101.1–1278.9 ms versus 5.7–19.7 ms admission. The final endurance build repeated an independent six-digit check in six cycles. Six malformed payloads were rejected.
- Remote TV Menu from the launcher showed TV Setting, Picture, Sound, Time and Setting in both final debug and production. Isolated 1 reached main_menu. No factory code run. No proof of service sequence acceptance. Tuner controls omitted.
- Volume down hold switched tabs at 840 ms. Level went from 50 to 47, stayed 47 after switching and returned to 50 with three presses. Mute and restore completed. Socket close and page hiding call the same stopHold cleanup. Mid-hold physical Wi-Fi failure untested.
- Mobile, tablet, small portrait, landscape and desktop viewport checks passed without horizontal overflow or sub-44 px visible buttons on Remote. The compact CSS fixes a bottom tab overlap. Screenshots are from Chrome viewport simulation on the layout candidate. The last changes adjusted TV Menu waiting and feedback.

## Endurance

Run tools/remote-soak.cjs with TVURL pointing to the debug listener, then node tools/remote-stats.cjs docs/remote120.ndjson. [Raw data](remote120.ndjson). Duration 1800.719 seconds. 30 browser contexts, 30 library visits and returns, six Settings launches, 18 external keys, 180 confirmed launcher focus changes, 12 volume commands and 12 numeric batches. All 288 commands completed. The URL bar contained the ordered suffix 112200 six times. No automatic numeric testing in factory settings. No failed command or observed fatal exception or ANR in the final sampled logs. Log rotation limits coverage.

| Minute | PSS KiB | Threads | TCP listener/established entries | CPU sample |
|---|---:|---:|---:|---:|
|0|8271|17|1|1.7%|
|5|10693|20|1|0.1%|
|10|10971|20|1|2.2%|
|15|10974|21|1|0.1%|
|20|11121|21|1|0.1%|
|25|11250|21|1|8.4%|
|30|11243|21|1|0.1%|

Same PID throughout. CPU ticks 125 to 5435. Warm PSS grew 550 KiB from minute five. No continuing thread growth in final 15 minutes. No claim of long-term stability. Queue median 2 ms, p95 3, max 7. Median command admission 16.5 ms, p95 29.3. Local direction completion median 18.9 ms, p95 38.9, max 72.5. External key completion median 1171.4 ms. Numeric batch median admission 18 ms and completion 1321.7 ms, nearest rank excluding browser collection and waiting behind previous commands. None measures display latency.

## Preserved paths

Actual debug checks covered launch, library, search keyboard, Recent list, external settings and return, Control Centre, wallpaper controls, Enhanced and motion status, manual clock saver and directional dismissal, touchpad directions and held buttons, absolute taps and swipes, keyboard entry of Luma120 in the browser, original launcher Source card, two clients, reopen, socket reconnect, browser offline simulation and service restart. Protocol smoke rejected wrong Host, Origin, unsupported commands and malformed requests. Old generic Menu dispatch and manual customization paths remain in source. No destructive preference reset, photo reimport, favorites reordering, full weather test, HDMI switching, automatic idle timeout or reboot performed for 1.2.0. No regression observed in tested paths. The boot receiver and factory Bootup configuration were not modified. Actual AC behavior remains untested.

Production installed over 207 with debug listener off. HOME preference and manufacturer launcher enabled. [Before](screens/remote120-before.png) and [after](screens/remote120-after.png) show the same favorites and wallpaper. Enhanced graphics and reduced motion off matched. Remote server stayed enabled through a cold launch. Pairing-free protocol, app library tap, Back, TV Menu and isolated 1 verified. No setting changed in CVTE menus. Desktop ADB disconnected and production health verified.