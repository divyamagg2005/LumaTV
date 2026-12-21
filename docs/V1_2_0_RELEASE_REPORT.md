# LumaTV 1.2.0 · deployed

Installed com.lumatv.launcher code 208 on CVTE_MSD338_1G. Open [Luma Remote](http://192.168.1.5:8080) on trusted Wi-Fi and refresh older tabs. Choose 123 for digits, Backspace and OK. Choose D-pad to return. TV Menu opens the original Picture and Sound menu. The original app Menu, source card, mute, five tabs and keyboard remain. Volume is a vertical rocker. Every reachable client on the local subnet can control the TV while enabled.

TV Menu took 6768 ms on production including a five-second focus delay. The subsequent 1 took 1596 ms and was logged by CVTE in main_menu. Android reported a single digit unhandled during debug. Service sequences remain unverified. No factory sequence was sent. No channel rocker without confirmed tuner behavior. No power control. See [button matrix](REMOTE_BUTTON_CAPABILITIES.md), [integration](MANUFACTURER_MENU_INTEGRATION.md) and [regression evidence](V1_2_0_REGRESSION_TESTS.md).

| Metric | 1.1.1 | 1.2.0 |
|---|---:|---:|
| Native direction completion median | 16.2 ms | 18.9 ms |
| External key completion median | 1127.5 ms | 1171.4 ms |
| Browser admission median | 15.8 ms | 16.5 ms |
| Production idle PSS | 7796 KiB | 7775 KiB |
| Production library sample | 12559 KiB | 11234 KiB |
| Release bytes | 2365661 | 2369757 |
| Lint errors / warnings | 0 / 12 | 0 / 12 |

Median native latency was 2.7 ms higher on this run. Fast path unchanged. Workloads differ and no causal conclusion follows. Debug Control Centre PSS 13003 KiB. Samples stayed below targets without continuous peak tracking. Debug startup 1122 ms. Production post-install am start reported ThisTime 793 ms and an anomalous TotalTime of 76277 ms. The cause was not established. An independent cold start returned 1393 ms for both values. The tested TV was left on its video activity.

## Artifacts

- launcher/build/outputs/apk/release/LumaTV-1.2.0.apk · SHA256 5379AD54B74526507D1C0AEB5F80BF225FD44FC8A0E9F6CAE8A3FE1642EA875D
- launcher/build/outputs/apk/debug/launcher-debug.apk · SHA256 1D71A65B0A54776CED75318F5E06E4DDB24C576F4D2E501B784C76315C59F4AA
- .build/recovery/LumaTV-1.1.1.apk · SHA256 018F3D2113B442F613D499234E7A807CBB6E3D35AE4D32FB094B0EA754E3137C
- minSdk 14. API 19 verified. v1 and v2 verified. Existing signer retained. No new dependencies. The 3 MiB preference is met by production only. Debug is 4991962 bytes.
- [Mobile](screens/remote120-mobile.png), [keypad](screens/remote120-keypad.png), [desktop](screens/remote120-desktop.png), [tablet](screens/remote120-keypad768.png). No physical Safari claim.

Disable the remote from LumaTV settings if needed. Rollback.ps1 Original opens Global Launcher. Restore refuses code 207 over 208. For a data-preserving rollback rebuild the previous stable sources at a higher code with the same key. Exact older APK installation requires separate consent for removal and data loss. See [rollback](ROLLBACK.md).