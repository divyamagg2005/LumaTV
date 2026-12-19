# LumaTV system integrations · Phase 05

## CVTE intent inventory

Read-only checks on CVTE_MSD338_1G used adb shell dumpsys package, pm path and aapt dump xmltree on the installed system APK manifests. Local inspection copies were kept out of the source tree. No hidden binder calls, firmware changes, default changes or privileged settings are required.

| Entry | Advertised contract | TV observation |
|---|---|---|
| TV sources | android.intent.action.INPUTSOURCE with DEFAULT, com.cvte.tv.hotkey/.InputSourceActivity | Opened the OEM input picker. Back dismissed it without switching. |
| Original TV launcher | MAIN with HOME, com.cvte.tv.inspire.oversea/.InspireMainActivity | Opened the original source card screen explicitly. No chooser or preferred-activity change. |
| Wi-Fi | android.settings.WIFI_SETTINGS | CVTE AndroidSettingActivity with NetworkMenuCard focused. Use OK to continue. |
| System settings | android.settings.SETTINGS | Same root activity and network card on this firmware. |
| Image picker | ACTION_OPEN_DOCUMENT on 19+, GET_CONTENT on 14–18, OPENABLE image/* | DocumentsUI returned a readable URI on KitKat. |

No verified public port-selection or live TV action was identified. The modern TV Input Framework is outside this runtime. Control Centre checks resolution, exported status, absence of a required permission and, for CVTE entries, the system app flag and exact component. It hides missing or protected targets. Other TVs may omit these entries. LumaTV debug has no HOME filter.

## Volume and network

Media volume uses the public AudioManager music stream, with Left/Right to step and OK to save the current positive level and set zero. Restore uses the previous level clamped to the current maximum. This is a media volume operation, not hardware mute detection. Unsupported or fixed streams fall back to a status label where identifiable. MODIFY_AUDIO_SETTINGS is a normal permission. No Wi-Fi toggling or network provisioning is performed. The network label describes the active transport, without claiming internet reachability.

## Optional weather

Off by default. Settings offers seven city presets. On opening Control Centre with a city selected, its coarse coordinates are sent to the [Open-Meteo forecast API](https://open-meteo.com/en/docs) for current temperature in Celsius. No device location permission or location sensor is used. The INTERNET permission is declared. For distribution review the provider terms, attribution and the inherited upstream privacy page before release.

At most one attempt per city per hour with a 24-hour labeled fallback. Only an active panel can accept the result. Cached values are private preferences. The request uses platform HttpsURLConnection, no redirects, six-second connect and read timeouts, and an 8 KiB character limit. No custom trust manager or hostname verifier is installed. KitKat TLS negotiation or trust failures, network errors and invalid responses leave cached or unavailable text. No persistent polling or background service.

## Private data and rollback

History is a separate SharedPreferences file with eight package names maximum, ordered by last accepted LumaTV launch request. It is not system task history. Reopening routes through normal protection and discovery checks. The image picker copies up to 32 MiB privately, validates before replacement and requires no continuing URI grant. A disabled photo remains available locally. Choosing Twilight or the system wallpaper changes the LumaTV presentation. The upstream explicit system wallpaper actions remain separate.

Press Home to leave debug. LumaTV.ps1 Uninstall removes only com.lumatv.launcher.debug and its private data. Keep the manufacturer launcher enabled.


## HDMI handoff fix in 1.0.2 (205)

Use [Controls → TV sources](screens/hdmi-controls.png), highlight [HDMI 1](screens/hdmi-test.png) with the arrows and press OK. The original picker could tune HDMI while returning to the opaque Controls panel. CVTE InputSourceActivity.onClickSource checks the boolean isFromLauncher. When the verified TV_HOME viewer is available, the updated launcher supplies that flag so CVTE opens video after selection. Watch current input opens the verified viewer directly without changing ports.

On 19 December 2026 the installed release opened the picker from Controls and selecting HDMI 1 resumed TvSettingActivity at 12:05:35. Source index 3 reported HDMI 1 connected with stable signal. Watch current input independently restored the same foreground activity and signal at 12:06:44. Production remained preferred HOME. APK v1/v2 verified, release lint 0 errors and 12 warnings. Recovery copy SHA-256 B82B4CE980131D08478A67DFD8875D71F64BBA88C6CD7B03D907D3D8A262A837.

The interim 1.0.1 two-activity approach was superseded. A CVTE hotkey timeout crashed while reading an unfocused row at InputSourceActivity.java:302. The final test used explicit selection and OK. The OEM timeout code is unchanged. Avoid waiting for automatic selection, especially when no row is highlighted.


## Version 1.1.1

The previous direct hotkey picker crashed again in its delayed save callback on this firmware. Both Control Centre and Luma Remote now use InspireMainActivity and its Source card. Watch current input still opens TvSettingActivity. The physical remote's own source button remains manufacturer-controlled. No direct port selection commands or firmware changes.